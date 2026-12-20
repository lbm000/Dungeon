package rooms.elehre.entities;

import engine.Entity;
import engine.Game;
import engine.components.DrawComponent;
import engine.components.PositionComponent;
import engine.utils.components.path.SimpleIPath;
import feature.components.CollideComponent;
import feature.components.InventoryComponent;
import feature.components.UIComponent;
import feature.hud.dialogs.DialogContext;
import feature.hud.dialogs.DialogContextKeys;
import feature.hud.dialogs.DialogType;
import feature.interaction.InteractionComponent;
import rooms.elehre.circuit.BatteryHolderComponent;
import rooms.elehre.items.BatteryItem;

public class BatteryHolderFactory {

  private static final String spritesheet = "items/elehre/battery_receiver_spritesheet.png";

  private BatteryHolderFactory() {};


  public static Entity create(PositionComponent position){
    Entity batteryHolderEntity = new Entity("battery Holder");
    batteryHolderEntity.add(position);

    DrawComponent dc = new DrawComponent(new SimpleIPath(spritesheet),"empty");
    dc.stateMachine().addTransition("empty","battery","battery");
    batteryHolderEntity.add(dc);

    CollideComponent cc = new CollideComponent();
    batteryHolderEntity.add(cc);

    InventoryComponent invc = new InventoryComponent(1);
    batteryHolderEntity.add(invc);


    BatteryHolderComponent batteryHolderComponent = new BatteryHolderComponent(0f,0f);
    batteryHolderEntity.add(batteryHolderComponent);

    InteractionComponent ic = new InteractionComponent((interacted, interactor) -> {
      if (invc.count() > 0) return; // battery already inserted: locked forever, no more interaction
      interactor.fetch(InventoryComponent.class).ifPresent(heroInv -> {
        DialogContext context =
            DialogContext.builder()
                .type(DialogType.DefaultTypes.DUAL_INVENTORY)
                .put(DialogContextKeys.ENTITY, interactor.id())
                .put(DialogContextKeys.SECONDARY_ENTITY, interacted.id())
                .put(DialogContextKeys.OWNER_ENTITY, interactor.id())
                .build();

        UIComponent ui = new UIComponent(context, true, interactor.id());
        ui.registerCallback(
            DialogContextKeys.ON_CLOSE,
            ignored ->
                invc.itemOfClass(BatteryItem.class).ifPresent(item -> {
                  BatteryItem inserted = (BatteryItem) item;
                  batteryHolderComponent.setVoltage(inserted.voltage());
                  batteryHolderComponent.setCharge(inserted.usage());
                  dc.sendSignal("battery");
                }));
        interactor.add(ui);
      });
    });
    batteryHolderEntity.add(ic);

    Game.add(batteryHolderEntity);


    return batteryHolderEntity;
  }
}
