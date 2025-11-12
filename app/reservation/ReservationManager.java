// src/reservation/ReservationManager.java
package reservation;

import java.util.*;
import observer.Observer;
import observer.Subject;
import resource.*;
import manager.*;

public class ReservationManager implements Subject {
  private final List<Reservation> reservations = new ArrayList<>();
  private final List<ReservableResource> reservableResources = new ArrayList<>();
  private final List<RentableResource> rentableResources = new ArrayList<>();
  private final List<Observer> observers = new ArrayList<>();

  // [신규] enum 직접 받는 오버로드(터미널 입력에서 안전)
  public void registerResource(ResourceType kind, String name, int deposit) {
    ResourceFactory factory = switch (kind) {
      case LECTURE -> new LectureRoomFactory();
      case ITEM -> new ItemFactory();
    };
    Resource created = factory.createResource(name, deposit);

    if (created instanceof ReservableResource rr) {
      reservableResources.add(rr);
    } else if (created instanceof RentableResource er) {
      rentableResources.add(er);
    }
    notifyObservers();
  }

  // 기존 String 버전도 유지(호환)
  public void registerResource(String type, String name, int deposit) {
    ResourceType kind = ResourceType.valueOf(type.toUpperCase());
    ResourceFactory factory = switch (kind) {
      case LECTURE -> new LectureRoomFactory();
      case ITEM    -> new ItemFactory();
    };

    Resource created = factory.createResource(name, deposit);

    if (created instanceof ReservableResource rr) {
      reservableResources.add(rr);
    } else if (created instanceof RentableResource er) {
      rentableResources.add(er);
    }

    // ✅ 파일에도 추가 저장
    manager.ResourceFileWriter.appendResource(type.toUpperCase(), name, deposit);

    notifyObservers();
  }

  public void showAllResources() {
    System.out.println("== 예약형 자원 ==");
    for (ReservableResource r : reservableResources) {
      System.out.printf("- %s (deposit=%d, available=%s)%n",
          r.getName(), r.getDeposit(), r.isAvailable());
    }

    System.out.println("== 대여형 자원 ==");
    for (RentableResource r : rentableResources) {
      System.out.printf("- %s (deposit=%d, inStock=%s)%n",
          r.getName(), r.isAvailable(), r.getDeposit());
    }
  }
  public void saveReservation(Reservation r) {
    // reservations 리스트에 추가
    // notifyObservers() 호출
  }
  public boolean hasTimeConflict(Resource resource, Date start, Date end) {
    // 해당 자원에 대해 시간 겹침 체크
    return reservations.stream().anyMatch(r ->
        r.getResource().equals(resource) &&
            r.isOverlapping(start, end)
    );
  }



  // Observer/기타 기본 뼈대
  public void addReservation(Reservation res) {
  }

  public List<Reservation> getReservationsByUser(String userId) {
    return new ArrayList<>();
  }

  public void getAvailability(String resourceId, Date date) {
  }

  public void addReservableResource(ReservableResource r) {
    reservableResources.add(r);
  }

  public void addRentableResource(RentableResource r) {
    rentableResources.add(r);
  }

  // Observer 구현
  @Override
  public void registerObserver(Observer o) {
    observers.add(o);
  }

  @Override
  public void removeObserver(Observer o) {
    observers.remove(o);
  }

  @Override
  public void notifyObservers() {
    for (Observer o : observers) o.update(this);
  }

  // 선택: 카운트 게터(옵저버 출력용)
  public int getReservableCount() {
    return reservableResources.size();
  }

  public int getRentableCount() {
    return rentableResources.size();
  }

  public java.util.List<resource.ReservableResource> getReservables() {
    return java.util.List.copyOf(reservableResources);
  }

  public java.util.List<resource.RentableResource> getRentables() {
    return java.util.List.copyOf(rentableResources);
  }
}

