package manager;

import resource.Resource;

public abstract class ResourceFactory {
  // 하위 팩토리(LectureRoomFactory/ItemFactory)가
  // 각각 ReservableResource / RentableResource로 공변 반환할 수 있음
  public abstract Resource createResource(String name, int deposit);
}
