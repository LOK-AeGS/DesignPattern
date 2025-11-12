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

  public Reservation(User user, Resource resource,
                     Date startDate, Date endDate) {
    this.reservationId = reservationId;
    this.user = user;
    this.resource = resource;
    this.startDate = startDate;
    this.endDate = endDate;
    this.eventName = eventName;
    this.isReturned = false;
  }
  public boolean isOverlapping(Date otherStart, Date otherEnd) {
    if (otherStart == null) throw new IllegalArgumentException("otherStart is null");

    // 이 예약의 시간 구간
    Date aStart = this.startDate;
    Date aEnd   = (this.endDate != null) ? this.endDate
        : new Date(this.startDate.getTime() + 1); // 단일 시점(엔드 null) 방지용 1ms

    // 비교 대상 시간 구간
    Date bStart = otherStart;
    Date bEnd   = (otherEnd != null) ? otherEnd
        : new Date(otherStart.getTime() + 1);

    // 겹침 조건: aStart < bEnd && bStart < aEnd
    return aStart.before(bEnd) && bStart.before(aEnd);
  }

  public String getDetails() { return ""; }
  public void markReturned() { isReturned = true; }

  public void setReservationId(String id) { this.reservationId = id; }
  public String getReservationId() { return reservationId; }
  public User getUser() { return user; }
  public Resource getResource() { return resource; }

  public Date getStartDate() { return startDate; }
  public Date getEndDate() { return endDate; }



}
