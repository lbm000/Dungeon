package rooms.elehre.entities;

import engine.Entity;
import engine.Game;
import engine.components.DrawComponent;
import engine.components.PositionComponent;
import engine.utils.Point;
import engine.utils.components.path.SimpleIPath;
import feature.components.CollideComponent;
import feature.hud.dialogs.DialogFactory;
import feature.interaction.InteractionComponent;
import java.util.function.BiConsumer;

public final class NoticeBoardFactory {

  private static final String NOTICE_SPOOL = "items/elehre/notice_spool_spritesheet.png";

  public enum Orientation {
    TOP("wall_top"),
    LEFT("wall_left"),
    BOTTOM("wall_bottom"),
    RIGHT("wall_right");

    private final String state;

    Orientation(String state) {
      this.state = state;
    }
  }

  private NoticeBoardFactory() {}

  public static Entity create(Point position, Orientation orientation, String text) {
    return build(
        position,
        orientation,
        (interacted, interactor) ->
            DialogFactory.showOkDialog(text, "Notes", () -> {}, interactor.id()));
  }

  public static Entity create(
      Point position, Orientation orientation, String text, String imagePath) {
    String script = "[speaker img=" + imagePath + "][tr speed=0]" + text;
    return build(
        position,
        orientation,
        (interacted, interactor) ->
            DialogFactory.showDialogDialog(script, () -> {}, interactor.id()));
  }

  private static Entity build(
      Point position, Orientation orientation, BiConsumer<Entity, Entity> onInteract) {
    Entity noticeBoard = new Entity("notice_board");
    noticeBoard.add(new PositionComponent(position));
    noticeBoard.add(new DrawComponent(new SimpleIPath(NOTICE_SPOOL), orientation.state));
    noticeBoard.add(new CollideComponent());
    noticeBoard.add(new InteractionComponent(onInteract));

    Game.add(noticeBoard);
    return noticeBoard;
  }
}
