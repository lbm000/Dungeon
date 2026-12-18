package rooms.elehre.entities;

import com.badlogic.gdx.scenes.scene2d.Group;
import engine.Entity;
import engine.Game;
import engine.components.DrawComponent;
import engine.components.PositionComponent;
import engine.utils.Point;
import engine.utils.components.path.SimpleIPath;
import feature.components.CollideComponent;
import feature.components.InventoryComponent;
import feature.components.UIComponent;
import feature.hud.UIUtils;
import feature.hud.dialogs.DialogContext;
import feature.hud.dialogs.DialogContextKeys;
import feature.hud.dialogs.DialogFactory;
import feature.interaction.InteractionComponent;
import rooms.elehre.items.LampItem;
import rooms.elehre.ui.ELehreDialogTypes;
import rooms.elehre.ui.ResistanceWirePanel;

public final class LampBoxFactory {

  private static final String LAMP_BOX = "items/elehre/lamp_box.png";

  static {
    DialogFactory.register(ELehreDialogTypes.RESISTANCE_WIRE, ResistanceWirePanel::build);
  }

  private LampBoxFactory() {}

  public static Entity create(Point position) {
    Entity box = new Entity("lamp_box");
    box.add(new PositionComponent(position));
    box.add(new DrawComponent(new SimpleIPath(LAMP_BOX)));
    box.add(new CollideComponent());
    box.add(new InteractionComponent((interacted, interactor) -> openCalculator(interactor)));
    Game.add(box);
    return box;
  }

  private static void openCalculator(Entity interactor) {
    DialogContext context =
        DialogContext.builder()
            .type(ELehreDialogTypes.RESISTANCE_WIRE)
            .put(DialogContextKeys.OWNER_ENTITY, interactor.id())
            .build();

    UIComponent ui = DialogFactory.show(context, true, true, interactor.id());
    ui.registerCallback(DialogContextKeys.ON_CLOSE, ignored -> UIUtils.closeDialog(ui));

    Group dialog = ui.dialog();
    if (dialog instanceof ResistanceWirePanel panel) {
      panel.onBuild(() -> {
        interactor
            .fetch(InventoryComponent.class)
            .ifPresent(inv -> inv.add(new LampItem(panel.builtResistance())));
        UIUtils.closeDialog(ui);
      });
    }
  }
}
