package dev.sameerkhan.customerhub;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;

@SpringBootApplication
public class CustomerHubApplication {
  public static void main(String[] args) { SpringApplication.run(CustomerHubApplication.class, args); }

  public record Profile(UUID id, @NotBlank String name, @Email String email, String plan, Instant updatedAt) {}
  public record Ticket(UUID id, UUID profileId, String subject, String status, Instant createdAt) {}
  public record Dashboard(long customers, long openTickets, Map<String, Long> plans) {}

  @RestController
  @RequestMapping("/api")
  static class CustomerController {
    private final CustomerService service;
    CustomerController(CustomerService service) { this.service = service; }
    @PostMapping("/profiles") @ResponseStatus(HttpStatus.CREATED)
    Profile create(@Valid @RequestBody Profile profile) { return service.save(profile); }
    @GetMapping("/profiles")
    List<Profile> search(@RequestParam(defaultValue = "") String q) { return service.search(q); }
    @PostMapping("/profiles/{id}/tickets") @ResponseStatus(HttpStatus.CREATED)
    Ticket ticket(@PathVariable UUID id, @RequestBody Map<String,String> body) { return service.openTicket(id, body.get("subject")); }
    @GetMapping("/dashboard") Dashboard dashboard() { return service.dashboard(); }
  }

  @org.springframework.stereotype.Service
  static class CustomerService {
    private final Map<UUID, Profile> profiles = new ConcurrentHashMap<>();
    private final Map<UUID, Ticket> tickets = new ConcurrentHashMap<>();
    Profile save(Profile input) {
      UUID id = input.id() == null ? UUID.randomUUID() : input.id();
      Profile saved = new Profile(id, input.name(), input.email(), input.plan() == null ? "STANDARD" : input.plan(), Instant.now());
      profiles.put(id, saved); return saved;
    }
    List<Profile> search(String query) {
      String q = query.toLowerCase(Locale.ROOT);
      return profiles.values().stream().filter(p -> Stream.of(p.name(), p.email(), p.plan())
          .filter(Objects::nonNull).anyMatch(v -> v.toLowerCase(Locale.ROOT).contains(q)))
          .sorted(Comparator.comparing(Profile::updatedAt).reversed()).toList();
    }
    Ticket openTicket(UUID profileId, String subject) {
      if (!profiles.containsKey(profileId)) throw new NoSuchElementException("Profile not found");
      if (subject == null || subject.isBlank()) throw new IllegalArgumentException("Subject is required");
      Ticket ticket = new Ticket(UUID.randomUUID(), profileId, subject, "OPEN", Instant.now());
      tickets.put(ticket.id(), ticket); return ticket;
    }
    Dashboard dashboard() {
      Map<String,Long> plans = new TreeMap<>();
      profiles.values().forEach(p -> plans.merge(p.plan(), 1L, Long::sum));
      long open = tickets.values().stream().filter(t -> "OPEN".equals(t.status())).count();
      return new Dashboard(profiles.size(), open, plans);
    }
  }

  @RestControllerAdvice
  static class Errors {
    @ExceptionHandler(NoSuchElementException.class) @ResponseStatus(HttpStatus.NOT_FOUND)
    Map<String,String> missing(RuntimeException ex) { return Map.of("error", ex.getMessage()); }
    @ExceptionHandler(IllegalArgumentException.class) @ResponseStatus(HttpStatus.BAD_REQUEST)
    Map<String,String> invalid(RuntimeException ex) { return Map.of("error", ex.getMessage()); }
  }
}
