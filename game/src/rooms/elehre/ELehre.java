package rooms.elehre;

import engine.Entity;
import engine.Game;
import engine.game.GameLoop;
import engine.level.loader.DungeonLoader;
import engine.utils.Tuple;
import engine.utils.settings.ClientSettings;
import engine.utils.settings.SettingValue;
import feature.components.Debugger;
import feature.entities.CharacterClass;
import feature.entities.EntityFactory;
import feature.systems.*;
import rooms.elehre.circuit.CircuitSystem;
import rooms.elehre.level.ELehreLevel;
import rooms.elehre.level.ELehreLightingSystem;

import java.io.IOException;

public class ELehre {

  private static final boolean DEBUG_MODE = true;
  private static final int START_LEVEL = 0;

  public static void main(String[] args) {
    configGame();
    onSetup();

    Game.windowTitle("E-lehre");
    Game.run();
  }

  private static void onSetup() {
    Game.userOnSetup(() -> {
      DungeonLoader.addLevel(Tuple.of("elehre", ELehreLevel.class));
      createSystems();
      try {
        createHero();
      } catch (IOException e) {
        throw new RuntimeException(e);
      }
      DungeonLoader.loadLevel(START_LEVEL);
    });
  }

  private static void createHero() throws IOException {
    Entity hero = EntityFactory.newHero(CharacterClass.ELEHRE_RESCUER);
    Game.add(hero);
  }

  @SuppressWarnings("unchecked")
  private static void configGame() {
    Game.disableAudio(true);
    GameLoop.skipStandaloneCharacterSelection();
    ((SettingValue<Boolean>) ClientSettings.getSetting(ClientSettings.KEY_REDUCE_EFFECTS))
        .value(true);
  }

  private static void createSystems() {
    if (DEBUG_MODE) Game.add(new LevelEditorSystem());
    Game.add(new ManaRestoreSystem());
    Game.add(new StaminaRestoreSystem());
    Game.add(new AISystem());
    Game.add(new ProjectileSystem());
    Game.add(new HealthSystem());
    Game.add(new SpikeSystem());
    Game.add(new PathSystem());
    Game.add(new LeverSystem());
    Game.add(new PressurePlateSystem());
    Game.add(new IdleSoundSystem());
    Game.add(new CircuitSystem());
    Game.add(new ELehreLightingSystem());
    if (DEBUG_MODE) Game.add(new Debugger());
  }
}
