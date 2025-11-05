package manager;

import resource.ReservableResource;
import resource.Resource;
import resource.SimpleLectureRoom;

public class LectureRoomFactory extends ResourceFactory {
  @Override
  public ReservableResource createResource(String name, int deposit) {
    // 필요 시 여기서 데코레이터로 감싸도 됨 (예: new ProjectorRoom(new SimpleLectureRoom(...)))
    return new SimpleLectureRoom(name, deposit);
  }
}
