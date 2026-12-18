package rooms.elehre.entities;

import engine.Entity;
import engine.Game;
import engine.components.DrawComponent;
import engine.components.PositionComponent;
import engine.utils.Point;
import engine.utils.components.draw.state.StateMachine;
import engine.utils.components.path.SimpleIPath;
import feature.components.CollideComponent;
import feature.components.InventoryComponent;
import feature.components.UIComponent;
import feature.hud.dialogs.DialogContext;
import feature.hud.dialogs.DialogContextKeys;
import feature.hud.dialogs.DialogType;
import feature.interaction.InteractionComponent;
import rooms.elehre.items.BatteryItem;
import rooms.elehre.items.LampItem;
import rooms.elehre.level.ELehreLightSourceComponent;

import java.util.List;

public final class LampFactory {

  private static final String EMERGENCY_LIGHT = "items/elehre/emergency_light_spritesheet.png";
  private static final String EMERGENCY_LIGHT_ARROW =
      "items/elehre/emergency_light_arrow_spritesheet.png";
  private static final String MAGNETIC_FIELD_LIGHT =
      "items/elehre/light_magnetic_field_spritesheet.png";

  private LampFactory() {}

  public static Entity createCorridorLampWithBattery(
      Point position, float ratedCurrent, float desiredVoltage, BatteryItem fixedBattery) {
    return createLamp(position, ratedCurrent, desiredVoltage, EMERGENCY_LIGHT, fixedBattery, false);
  }

  public static Entity createMagneticFieldLamp(
      Point position, float ratedCurrent, float desiredVoltage, boolean poleReversed) {
    return createLamp(
        position, ratedCurrent, desiredVoltage, MAGNETIC_FIELD_LIGHT, null, poleReversed);
  }

  public static Entity createMachineWithoutLamp(
      Point position, float ratedCurrent, float desiredVoltage, boolean poleReversed) {
    Entity machine = new Entity("light_machine_without_lamp");
    machine.add(new PositionComponent(position));

    // Starts in the "empty" state (no lamp). Uses the arrow sheet so the "bright" state can show
    // the correct direction
    DrawComponent draw = new DrawComponent(new SimpleIPath(EMERGENCY_LIGHT_ARROW), "empty");
    addBrightnessTransitions(draw);

    InventoryComponent lampSocket = new InventoryComponent(1);

    // Interacting opens a dual inventory so the player can drop the LampItem they built at the
    // LampBoxFactory into the socket. When the dialog closes we rebuild the machine's light
    InteractionComponent interaction =
        new InteractionComponent((interacted, interactor) -> {
          interactor
              .fetch(InventoryComponent.class)
              .ifPresent(heroInv -> {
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
                        applyLamp(machine, lampSocket, desiredVoltage, ratedCurrent, poleReversed));
                interactor.add(ui);
              });
        });

    machine.add(draw);
    machine.add(new CollideComponent());
    machine.add(lampSocket);
    machine.add(interaction);
    Game.add(machine);
    return machine;
  }

  private static Entity createLamp(
      Point position,
      float ratedCurrent,
      float desiredVoltage,
      String spritesheet,
      BatteryItem fixedBattery,
      boolean poleReversed) {
    Entity lamp = new Entity("corridor_light");
    lamp.add(new PositionComponent(position));

    DrawComponent draw = new DrawComponent(new SimpleIPath(spritesheet), "off");
    addBrightnessTransitions(draw);

    InventoryComponent lampInventoryComponent = new InventoryComponent(1);
    ELehreLightSourceComponent lsc =
        new ELehreLightSourceComponent(desiredVoltage, ratedCurrent, poleReversed);

    InteractionComponent lampInteractionComponent =
        new InteractionComponent((interacted, interactor) -> {
          if (lampInventoryComponent.count() > 0) return;

          interactor
              .fetch(InventoryComponent.class)
              .ifPresent(heroInv -> {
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
                    ignored -> applyBattery(lampInventoryComponent, lsc));
                interactor.add(ui);
              });
        });

    lamp.add(draw);
    lamp.add(new CollideComponent());
    lamp.add(lampInventoryComponent);
    lamp.add(lsc);
    lamp.add(lampInteractionComponent);

    if (fixedBattery != null) {
      lampInventoryComponent.add(fixedBattery);
      applyBattery(lampInventoryComponent, lsc);
    }
    Game.add(lamp);

    return lamp;
  }

  private static void addBrightnessTransitions(DrawComponent draw) {
    StateMachine sm = draw.stateMachine();
    List<String> states = sm.states().stream().map(s -> s.name).toList();
    for (String from : states) {
      for (String to : states) {
        if (!from.equals(to)) {
          sm.addTransition(from, to, to);
        }
      }
    }
  }

  private static void applyLamp(
      Entity machine,
      InventoryComponent socket,
      float desiredVoltage,
      float ratedCurrent,
      boolean poleReversed) {
    socket
        .itemOfClass(LampItem.class)
        .ifPresentOrElse(
            item -> {
              LampItem lamp = (LampItem) item;
              ELehreLightSourceComponent lsc =
                  new ELehreLightSourceComponent(
              desiredVoltage, ratedCurrent, lamp.resistance(), poleReversed);
              lsc.voltage(desiredVoltage); // embedded battery
              lsc.charge(1f);
              lsc.drainRate(ELehreLightSourceComponent.NORMAL_DRAIN);
              machine.remove(ELehreLightSourceComponent.class);
              machine.add(lsc);
            },
            () -> {
              machine.remove(ELehreLightSourceComponent.class);
              machine.fetch(DrawComponent.class).ifPresent(draw -> draw.sendSignal("empty"));
            });
  }

  private static void applyBattery(InventoryComponent socket, ELehreLightSourceComponent lsc) {
    socket
        .itemOfClass(BatteryItem.class)
        .ifPresent(item -> {
          BatteryItem battery = (BatteryItem) item;
          lsc.voltage(battery.voltage());
          lsc.charge(battery.usage());
          lsc.drainRate(ELehreLightSourceComponent.NORMAL_DRAIN);
        });
  }
}
