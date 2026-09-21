package dev.sameerkhan.customerhub;

import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

class CustomerHubApplicationTests {
  @Test void dashboardAggregatesProfilesAndTickets() {
    var service = new CustomerHubApplication.CustomerService();
    var profile = service.save(new CustomerHubApplication.Profile(null, "Asha Rao", "asha@example.com", "PREMIUM", null));
    service.openTicket(profile.id(), "Unable to export report");
    var dashboard = service.dashboard();
    assertThat(dashboard.customers()).isEqualTo(1);
    assertThat(dashboard.openTickets()).isEqualTo(1);
    assertThat(dashboard.plans()).containsEntry("PREMIUM", 1L);
  }
}
