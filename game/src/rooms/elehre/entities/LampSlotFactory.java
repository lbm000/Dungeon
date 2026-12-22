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
import rooms.elehre.circuit.CircuitSlotComponent;
import rooms.elehre.circuit.LampComponent;
import rooms.elehre.items.LampItem;

import java.util.List;


public final class LampSlotFactory {

  private static final String LAMP_SPRITE = "items/elehre/lamp_slot_spritesheet.png";

  /** Uniform ideal current shared by every corridor lamp. */
  private static final float RATED_CURRENT = 0.5f;

  private LampSlotFactory() {}

  public static Entity create(Point position) {
    Entity slot = new Entity("lamp_slot");
    slot.add(new PositionComponent(position));

    DrawComponent draw = new DrawComponent(new SimpleIPath(LAMP_SPRITE), "empty");
    addBrightnessTransitions(draw);
    slot.add(draw);

    slot.add(new CollideComponent());

    // Permanent marker ->  lets the CircuitSystem see this slot even while it is empty
    // check if the lamp is there will happen with LampComponent in applyLamp-Method
    slot.add(new CircuitSlotComponent());

    InventoryComponent socket = new InventoryComponent(1);
    slot.add(socket);

    // Interacting opens a dual inventory so the player can drop a LampItem into the socket.
    // When the dialog closes we read the socket and (re)build the slot's LampComponent.
    InteractionComponent interaction =
        new InteractionComponent((interacted, interactor) ->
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
                      DialogContextKeys.ON_CLOSE, ignored -> applyLamp(slot, socket));
                  interactor.add(ui);
                }));
    slot.add(interaction);

    Game.add(slot);
    return slot;
  }

  private static void applyLamp(Entity slot, InventoryComponent socket) {
    socket
        .itemOfClass(LampItem.class)
        .ifPresentOrElse(
            item -> {
              LampItem lamp = (LampItem) item;
              slot.remove(LampComponent.class);
              slot.add(new LampComponent(lamp.resistance(), RATED_CURRENT));
              slot.fetch(DrawComponent.class).ifPresent(draw -> draw.sendSignal("off"));
            },
            () -> {
              slot.remove(LampComponent.class);
              slot.fetch(DrawComponent.class).ifPresent(draw -> draw.sendSignal("empty"));
            });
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
}
