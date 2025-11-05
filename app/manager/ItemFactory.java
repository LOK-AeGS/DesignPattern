package manager;

import resource.RentableResource;
import resource.Resource;
import resource.SimpleItem;

public class ItemFactory extends ResourceFactory {
  @Override
  public RentableResource createResource(String name, int deposit) {
    return new SimpleItem(name, deposit);
  }
}

