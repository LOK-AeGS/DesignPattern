package ui;

import reservation.ReservationManager;
import reservation.factory.ItemReservationFactory;
import reservation.factory.LectureReservationFactory;
import reservation.factory.ReservationFactory;
import resource.RentableResource;
import resource.ReservableResource;
import resource.TimeSlot;
import user.User;

import javax.swing.*;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.Date;

public class UserFrame extends JFrame {
  private final ReservationManager manager;
  private final User user;

  private final DefaultListModel<String> reservableModel = new DefaultListModel<>();
  private final DefaultListModel<String> rentableModel   = new DefaultListModel<>();
  private final JList<String> reservableList = new JList<>(reservableModel);
  private final JList<String> rentableList   = new JList<>(rentableModel);

  private final JTextField dateField = new JTextField(new SimpleDateFormat("yyyy-MM-dd").format(new Date()));
  private final JTextField slotField = new JTextField("09:00-11:00");

  public UserFrame(ReservationManager manager, User user) {
    this.manager = manager;
    this.user = user;

    setTitle("사용자 모드 - " + user.getName());
    setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    setSize(680, 480);
    setLocationRelativeTo(null);

    // 좌: 강의실, 우: 대여품
    var left = new JPanel(new BorderLayout(6,6));
    left.setBorder(BorderFactory.createTitledBorder("강의실 예약"));
    left.add(new JScrollPane(reservableList), BorderLayout.CENTER);

    var reservePanel = new JPanel(new GridLayout(1, 0, 6, 6));
    reservePanel.add(new JLabel("날짜(yyyy-MM-dd)"));
    reservePanel.add(dateField);
    reservePanel.add(new JLabel("슬롯"));
    reservePanel.add(slotField);
    var reserveBtn = new JButton("예약하기");
    reservePanel.add(reserveBtn);
    left.add(reservePanel, BorderLayout.SOUTH);

    var right = new JPanel(new BorderLayout(6,6));
    right.setBorder(BorderFactory.createTitledBorder("대여/반납"));
    right.add(new JScrollPane(rentableList), BorderLayout.CENTER);
    var rentBtn = new JButton("대여");
    var returnBtn = new JButton("반납");
    var rrBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT));
    rrBtns.add(rentBtn); rrBtns.add(returnBtn);
    right.add(rrBtns, BorderLayout.SOUTH);

    var root = new JPanel(new GridLayout(1,2,8,8));
    root.setBorder(BorderFactory.createEmptyBorder(12,12,12,12));
    root.add(left); root.add(right);
    setContentPane(root);

    // 목록 로드
    reloadLists();

    // 강의실 예약 (Factory 적용)
    reserveBtn.addActionListener(e -> {
      int idx = reservableList.getSelectedIndex();
      if (idx < 0) {
        JOptionPane.showMessageDialog(this, "강의실을 선택하세요.");
        return;
      }

      ReservableResource resource = manager.getReservables().get(idx);

      String slotText = slotField.getText().trim();
      TimeSlot slot = new TimeSlot(slotText);

      try {
        Date date = new SimpleDateFormat("yyyy-MM-dd").parse(dateField.getText().trim());

        ReservationFactory factory = new LectureReservationFactory(manager);
        factory.create(user, resource, date, null, slot);   // end = null

        JOptionPane.showMessageDialog(this, "예약 성공!");
      } catch (Exception ex) {
        JOptionPane.showMessageDialog(this, "날짜 형식이 올바르지 않습니다.");
      }
    });

    // 대여 (Factory 적용)
    rentBtn.addActionListener(e -> {
      int idx = rentableList.getSelectedIndex();
      if (idx < 0) {
        JOptionPane.showMessageDialog(this, "대여품을 선택하세요.");
        return;
      }

      RentableResource item = manager.getRentables().get(idx);


      ReservationFactory factory = new ItemReservationFactory(manager);
      TimeSlot slot = null;
      factory.create(user, item, new Date(), null, slot);

      JOptionPane.showMessageDialog(this, "대여 성공!");
    });

    // 반납은 팩토리 X (생성 아님)
    returnBtn.addActionListener(e -> {
      int idx = rentableList.getSelectedIndex();
      if (idx < 0) {
        JOptionPane.showMessageDialog(this, "대여품을 선택하세요.");
        return;
      }

      RentableResource item = manager.getRentables().get(idx);
      item.returnItem(user);

      JOptionPane.showMessageDialog(this, "반납 처리 완료");
    });
  }

  private void reloadLists() {
    reservableModel.clear();
    manager.getReservables().forEach(r ->
        reservableModel.addElement("%s (deposit=%d)".formatted(r.getName(), r.getDeposit())));

    rentableModel.clear();
    manager.getRentables().forEach(r ->
        rentableModel.addElement("%s (deposit=%d)".formatted(r.getName(), r.getDeposit())));
  }
}
