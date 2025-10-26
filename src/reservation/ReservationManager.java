package reservation;

import java.util.*;
import observer.*;
import observer.Observer;
import resource.*;

public class ReservationManager implements Subject {
  private List<Reservation> reservations = new ArrayList<>();
  private List<ReservableResource> reservableResources = new ArrayList<>();
  private List<RentableResource> rentableResources = new ArrayList<>();
  private List<Observer> observers = new ArrayList<>();

  public void addReservation(Reservation res) {}
  public List<Reservation> getReservationsByUser(String userId) { return new ArrayList<>(); }
  public void getAvailability(String resourceId, Date date) {}
  public void showAllReservations() {}

  public void addReservableResource(ReservableResource r) {}
  public void addRentableResource(RentableResource r) {}

  @Override public void registerObserver(Observer o) { observers.add(o); }
  @Override public void removeObserver(Observer o) { observers.remove(o); }
  @Override public void notifyObservers() {}
}
