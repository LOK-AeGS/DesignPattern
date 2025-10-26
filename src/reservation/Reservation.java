package reservation;

import java.util.Date;
import resource.Resource;
import user.User;

public class Reservation {
  private String reservationId;
  private User user;
  private Resource resource;
  private Date startDate;
  private Date endDate;
  private String eventName;
  private boolean isReturned;

  public Reservation(String reservationId, User user, Resource resource,
                     Date startDate, Date endDate, String eventName) {
    this.reservationId = reservationId;
    this.user = user;
    this.resource = resource;
    this.startDate = startDate;
    this.endDate = endDate;
    this.eventName = eventName;
    this.isReturned = false;
  }

  public String getDetails() { return ""; }
  public void markReturned() { isReturned = true; }

  public String getReservationId() { return reservationId; }
  public User getUser() { return user; }
  public Resource getResource() { return resource; }
}
