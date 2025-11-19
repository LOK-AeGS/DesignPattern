package reservation.factory;

import manager.DepositManager;
import reservation.Reservation;
import reservation.ReservationManager;
import resource.Resource;
import user.User;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Reservation 생성을 위한 Factory Method의 추상 Creator.
 * - create(...) 템플릿 메서드(최종 흐름)
 * - build(...) 팩토리 메서드(구체 예약 객체 생성은 하위 클래스가 담당)
 * - validate/applyPolicies/assignId/save/notify 훅 제공
 */
public abstract class ReservationFactory {

  protected final ReservationManager manager;
  protected final DepositManager depositManager; // 필요 없으면 null 전달

  private static final AtomicInteger SEQ = new AtomicInteger(1);
  private static final SimpleDateFormat ID_DF = new SimpleDateFormat("yyyyMMdd-HHmmss");

  public ReservationFactory(ReservationManager manager) {
    this(manager, null);
  }

  public ReservationFactory(ReservationManager manager, DepositManager depositManager) {
    if (manager == null) throw new IllegalArgumentException("ReservationManager is required");
    this.manager = manager;
    this.depositManager = depositManager;
  }

  /** 최종 생성 흐름(Template Method) */
  public final Reservation create(User user, Resource resource, Date start, Date end) {
    validate(user, resource, start, end);          // 입력/정책 검증
    Reservation reservation = build(user, resource, start, end); // <- Factory Method
    assignId(reservation);                         // 예약 ID 자동 생성
    applyPolicies(reservation);                    // 공통 정책/부가처리(보증금 등)
    save(reservation);                             // 매니저에 저장
    notifyObservers(reservation);                  // 옵저버 알림
    return reservation;
  }

  /** 팩토리 메서드: 구체 예약 객체 생성은 하위 클래스가 구현 */
  protected abstract Reservation build(User user, Resource resource, Date start, Date end);

  /** 공통/기본 검증 로직 (필요 시 하위에서 super 호출 후 확장) */
  protected void validate(User user, Resource resource, Date start, Date end) {
    if (user == null)      throw new IllegalArgumentException("user is null");
    if (resource == null)  throw new IllegalArgumentException("resource is null");
    if (start == null)     throw new IllegalArgumentException("start date is null");
    // end는 null 허용(단일 시점 예약/대여)
  }

  /** 예약 ID 자동 생성 */
  protected void assignId(Reservation r) {
    String id = "R-" + ID_DF.format(new Date()) + "-" + String.format("%03d", SEQ.getAndIncrement());
    r.setReservationId(id); // Reservation에 setter가 있어야 함
  }

  /** 정책 적용 훅(보증금 차감 등). 필요 없으면 그대로 둠. */
  protected void applyPolicies(Reservation r) {
    // 예) if (depositManager != null) depositManager.payDeposit(r.getUser(), r.getResource().getDeposit());
    // 예) 중복/겹침 체크는 validate 단계에서 처리하는 것을 권장
  }

  /** 저장 */
  protected void save(Reservation r) {
    manager.addReservation(r);
  }

  /** 옵저버 알림 */
  protected void notifyObservers(Reservation r) {
    manager.notifyObservers();
  }
}
