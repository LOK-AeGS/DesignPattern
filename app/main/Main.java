package main;

import auth.RoleService;
import manager.ResourceBatchLoader;
import manager.ResourceType;
import observer.ConsoleDisplay;
import reservation.ReservationManager;
import resource.RentableResource;
import resource.ReservableResource;
import resource.TimeSlot;
import user.Admin;
import user.User;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Scanner;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoDatabase;

public class Main {

  private static final SimpleDateFormat DF = new SimpleDateFormat("yyyy-MM-dd");

  public static void main(String[] args) {
    //mongo db 코드
      try {
          String uri = "mongodb+srv://staran1227:7Gg8Ss1KNaouG1SE@cluster0.f7p4vnt.mongodb.net";
          MongoClient client = MongoClients.create(uri);

          MongoDatabase db = client.getDatabase("DesignPattern");
          System.out.println("Connected: " + db.getName());
      } catch (Exception e) {
          e.printStackTrace();
          System.out.println("Mongo 연결 실패: " + e.getMessage());
      }
      //여기까지
      
    ReservationManager manager = new ReservationManager();
    // (선택) 콘솔 옵저버 연결
    manager.registerObserver(new ConsoleDisplay());

    Scanner sc = new Scanner(System.in);
    RoleService role = new RoleService();

    // ===== 로그인 =====
    System.out.println("=== 로그인 ===");
    System.out.print("학번 입력 > ");
    String studentId = sc.nextLine().trim();
    System.out.print("이름 입력 > ");
    String name = sc.nextLine().trim();

    boolean isAdmin = role.isAdmin(studentId);

    if (isAdmin) {
      Admin admin = new Admin(studentId, name, "ADMIN");
      runAdminMenu(sc, manager, admin);
    } else {
      User user = new User(studentId, name);
      runUserMenu(sc, manager, user);
    }
  }

  /* =========================
     관리자 메뉴
     ========================= */
  private static void runAdminMenu(Scanner sc, ReservationManager manager, Admin admin) {
    while (true) {
      System.out.println("\n===== 관리자 모드 =====");
      System.out.println("1. 자원 등록");
      System.out.println("2. 자원 목록 보기");
      System.out.println("3. 파일에서 일괄 등록");
      System.out.println("0. 로그아웃");
      System.out.print("선택 > ");
      String sel = sc.nextLine().trim();

      switch (sel) {
        case "1": {
          System.out.println("[자원 타입] 1) 강의실(LECTURE)  2) 대여품(ITEM)");
          System.out.print("선택 > ");
          String t = sc.nextLine().trim();

          ResourceType type;
          switch (t) {
            case "1": type = ResourceType.LECTURE; break;
            case "2": type = ResourceType.ITEM;    break;
            default:
              System.out.println("잘못된 선택입니다.");
              continue;
          }

          System.out.print("자원 이름 > ");
          String name = sc.nextLine().trim();

          System.out.print("보증금(정수) > ");
          int deposit;
          try {
            deposit = Integer.parseInt(sc.nextLine().trim());
          } catch (NumberFormatException e) {
            System.out.println("숫자를 입력하세요.");
            continue;
          }

          admin.registerResource(manager, type, name, deposit);
          System.out.println("등록 완료!");
          break;
        }
        case "2":
          manager.showAllResources();
          break;
        case "3": {
          System.out.print("파일 경로 입력 (예: C:\\\\Users\\\\sunsu\\\\resources.txt) > ");
          String pathStr = sc.nextLine().trim();
          try {
            ResourceBatchLoader.load(java.nio.file.Path.of(pathStr), manager);
            System.out.println("파일 로딩 완료!");
            manager.showAllResources();
          } catch (Exception e) {
            System.out.println("로딩 실패: " + e.getMessage());
          }
          break;
        }

        case "0":
          System.out.println("로그아웃합니다.");
          return;
        default:
          System.out.println("올바른 메뉴를 선택하세요.");
      }
    }
  }

  /* =========================
     사용자 메뉴
     - 강의실: reserve(date, slot, user)
     - 대여품: rent(user, startDate), returnItem(user)
     ========================= */
  private static void runUserMenu(Scanner sc, ReservationManager manager, User user) {
    while (true) {
      System.out.println("\n===== 사용자 모드 =====");
      System.out.println("1. 강의실 예약하기");
      System.out.println("2. 대여품 대여하기");
      System.out.println("3. 대여품 반납하기");
      System.out.println("4. 전체 자원 보기");
      System.out.println("0. 로그아웃");
      System.out.print("선택 > ");
      String sel = sc.nextLine().trim();

      switch (sel) {
        case "1": // 강의실 예약
          handleReserveLecture(sc, manager, user);
          break;
        case "2": // 대여
          handleRentItem(sc, manager, user);
          break;
        case "3": // 반납
          handleReturnItem(sc, manager, user);
          break;
        case "4":
          manager.showAllResources();
          break;
        case "0":
          System.out.println("로그아웃합니다.");
          return;
        default:
          System.out.println("올바른 메뉴를 선택하세요.");
      }
    }
  }

  /* ---- 강의실 예약 ---- */
  private static void handleReserveLecture(Scanner sc, ReservationManager manager, User user) {
    List<ReservableResource> list = manager.getReservables();
    if (list.isEmpty()) {
      System.out.println("예약 가능한 강의실이 없습니다. (관리자에게 문의)");
      return;
    }
    System.out.println("== 예약 가능 강의실 목록 ==");
    for (int i = 0; i < list.size(); i++) {
      System.out.printf("%d) %s (deposit=%d)\n", i + 1, list.get(i).getName(), list.get(i).getDeposit());
    }
    System.out.print("선택 번호 > ");
    int idx = safeIndex(sc, list.size());
    if (idx < 0) return;

    System.out.print("날짜(yyyy-MM-dd) > ");
    Date date = parseDate(sc.nextLine().trim());
    if (date == null) return;

    System.out.print("타임슬롯 이름(예: 09:00-11:00) > ");
    String slotName = sc.nextLine().trim();
    TimeSlot slot = new TimeSlot(slotName);

    boolean ok = list.get(idx).reserve(date, slot, user);
    System.out.println(ok ? "예약 성공!" : "예약 실패(가용 불가).");
    // 필요 시 Reservation 객체 생성/manager.addReservation(...) 연동
  }

  /* ---- 대여 ---- */
  private static void handleRentItem(Scanner sc, ReservationManager manager, User user) {
    List<RentableResource> list = manager.getRentables();
    if (list.isEmpty()) {
      System.out.println("대여 가능한 물품이 없습니다. (관리자에게 문의)");
      return;
    }
    System.out.println("== 대여 가능 물품 목록 ==");
    for (int i = 0; i < list.size(); i++) {
      System.out.printf("%d) %s (deposit=%d)\n", i + 1, list.get(i).getName(), list.get(i).getDeposit());
    }
    System.out.print("선택 번호 > ");
    int idx = safeIndex(sc, list.size());
    if (idx < 0) return;

    Date today = new Date();
    boolean ok = list.get(idx).rent(user, today);
    System.out.println(ok ? "대여 성공!" : "대여 실패(재고 부족).");
    // 필요 시 Reservation/대여기록 연동
  }

  /* ---- 반납 ---- */
  private static void handleReturnItem(Scanner sc, ReservationManager manager, User user) {
    List<RentableResource> list = manager.getRentables();
    if (list.isEmpty()) {
      System.out.println("대여 가능한 물품이 없습니다.");
      return;
    }
    System.out.println("== 반납 대상 물품 선택 ==");
    for (int i = 0; i < list.size(); i++) {
      System.out.printf("%d) %s\n", i + 1, list.get(i).getName());
    }
    System.out.print("선택 번호 > ");
    int idx = safeIndex(sc, list.size());
    if (idx < 0) return;

    list.get(idx).returnItem(user);
    System.out.println("반납 처리 완료!");
  }

  /* ---- 유틸 ---- */
  private static int safeIndex(Scanner sc, int size) {
    try {
      int n = Integer.parseInt(sc.nextLine().trim());
      if (n < 1 || n > size) {
        System.out.println("범위를 벗어났습니다.");
        return -1;
      }
      return n - 1;
    } catch (NumberFormatException e) {
      System.out.println("숫자를 입력하세요.");
      return -1;
    }
  }

  private static Date parseDate(String s) {
    try {
      return DF.parse(s);
    } catch (ParseException e) {
      System.out.println("날짜 형식이 올바르지 않습니다.");
      return null;
    }
  }
}
