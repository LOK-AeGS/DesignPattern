// src/user/Admin.java
package user;

import manager.ResourceType;
import reservation.ReservationManager;

public class Admin extends User {
  private String adminId;

  public Admin(String studentId, String name, String adminId) {
    super(studentId, name);
    this.adminId = adminId;
  }

  // 문자열 버전(호환)
  public void registerResource(ReservationManager manager, String type, String name, int deposit) {
    manager.registerResource(type, name, deposit);
  }

  // [신규] enum 버전(터미널 선택과 궁합 좋음)
  public void registerResource(ReservationManager manager, ResourceType type, String name, int deposit) {
    manager.registerResource(type, name, deposit);
  }

  public void deleteResource(resource.Resource resource) {}
  public void viewAllResources() {}
  public void modifyResource(resource.Resource resource) {}
}
