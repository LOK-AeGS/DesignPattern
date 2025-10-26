package user;

import reservation.ReservationManager;
import resource.Resource;

public class Admin extends User {
  private String adminId;
  private ReservationManager manager;

  public Admin(String studentId, String name, String adminId, ReservationManager manager) {
    super(studentId, name);
    this.adminId = adminId;
    this.manager = manager;
  }

  public void registerResource(Resource resource) {}
  public void deleteResource(Resource resource) {}
  public void viewAllResources() {}
  public void modifyResource(Resource resource) {}
}
