package rooms.elehre.items;

import engine.utils.components.draw.animation.Animation;
import engine.utils.components.path.SimpleIPath;
import feature.inventory.Item;
import feature.inventory.ItemRegistry;
import java.util.Locale;

public class LampItem extends Item {

  private final float resistance;

  public static final String TEXTURE = "items/elehre/lamp_item.png";

  static {
    ItemRegistry.register(LampItem.class);
  }

  public LampItem(float resistance) {
    super(
        String.format(Locale.US, "Lamp %.1f Ohm", resistance),
        String.format(Locale.US, "A bulb you built. Wire resistance: %.1f Ohm", resistance),
        new Animation(new SimpleIPath(TEXTURE)));
    this.resistance = resistance;
  }

  public float resistance() {
    return resistance;
  }
}
