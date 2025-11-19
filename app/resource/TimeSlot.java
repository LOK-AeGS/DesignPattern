package resource;

public class TimeSlot {
  private String slotName; // 예: "09:00~11:00", "13:00~15:00" 등

  public TimeSlot(String slotName) {
    this.slotName = slotName;
  }

  public String getSlotName() {
    return slotName;
  }

  @Override
  public String toString() {
    return slotName;
  }
}
