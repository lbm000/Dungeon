package rooms.elehre.entities;

import engine.Entity;
import engine.Game;
import engine.components.DrawComponent;
import engine.components.PositionComponent;
import engine.utils.Point;
import engine.utils.components.draw.state.StateMachine;
import engine.utils.components.path.SimpleIPath;
import feature.components.CollideComponent;
import feature.hud.dialogs.DialogFactory;
import feature.interaction.InteractionComponent;

public final class PhoneFactory {

  private static final String PHONE = "items/elehre/telefon.png";

  private PhoneFactory() {}

  public static void create(Point position, String dialogText, String imagePath) {
    Entity phone = new Entity("phone");

    phone.add(new PositionComponent(position));

    DrawComponent draw = new DrawComponent(new SimpleIPath(PHONE), "ringing");
    StateMachine sm = draw.stateMachine();
    sm.addTransition("ringing", "offhook", "offhook");
    sm.addTransition("offhook", "hanging", "hanging");
    phone.add(draw);
    phone.add(new CollideComponent());

    InteractionComponent interaction =
        new InteractionComponent((interacted, interactor) -> {
          if (!draw.currentStateName().equals("ringing")) return;
          draw.sendSignal("offhook");
          interacted.remove(InteractionComponent.class);
          DialogFactory.showDialogDialog(
              "[speaker img=" + imagePath + "]" + dialogText,
              () -> draw.sendSignal("hanging"),
              interactor.id());
        });

    phone.add(interaction);
    Game.add(phone);
  }
}
