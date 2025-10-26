package observer;

import reservation.Reservation;

public class AdminNotifier implements Observer {
  @Override
  public void update(Subject subject) {}
  public void sendNotificationToAdmin(Reservation res) {}
}
