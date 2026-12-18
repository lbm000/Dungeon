package rooms.elehre.items;

import engine.utils.components.draw.animation.Animation;
import engine.utils.components.path.SimpleIPath;
import feature.inventory.Item;
import feature.inventory.ItemRegistry;

public class BatteryItem extends Item {

  private final float voltage;
  private final float usage;

  public static final String TEXTURE = "items/elehre/battery.png";

  static {
    ItemRegistry.register(BatteryItem.class);
  }

  public BatteryItem(float voltage, float usage) {
    super(
        "Battery " + voltage + "V",
        "Charge:" + (int) (usage * 100) + "%",
        new Animation(new SimpleIPath(TEXTURE)));
    this.voltage = voltage;
    this.usage = usage;
  }

  public float voltage() {
    return voltage;
  }

  public float usage() {
    return usage;
  }
}
