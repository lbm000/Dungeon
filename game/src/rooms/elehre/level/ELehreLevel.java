package rooms.elehre.level;

import engine.Entity;
import engine.Game;
import engine.level.DungeonLevel;
import engine.level.utils.DesignLabel;
import engine.level.utils.LevelElement;
import engine.utils.Point;
import feature.components.InventoryComponent;
import rooms.elehre.entities.LampBoxFactory;
import rooms.elehre.entities.LampFactory;
import rooms.elehre.entities.NoticeBoardFactory;
import rooms.elehre.entities.PhoneFactory;
import rooms.elehre.items.BatteryItem;
import rooms.elehre.resistance.ResistanceCalculator;

import java.util.*;

public class ELehreLevel extends DungeonLevel {

  // pool of possible values for current and battery voltages
  private static final float[] RATED_CURRENT = {0.1f, 0.2f, 0.5f, 1.0f};
  private static final float[] TARGET_BATTERY_VALUES = {1.5f, 3f, 4.5f, 6f, 9f, 12f};

  private static final String dialog_1 =
      "Listen, we don't have much time... Go to the end of the mine and rescue the miner, he's injured.\n\n "
          + "Be quick and don't stay in the dark !!!";

  private static final String dialog_2 =
      "From here on, the path gets harder. We don't know exactly where the miner is. \n"
          + "He can only be where the light reaches. Power it with the battery from your rescue kit. \n"
          + "Next to each light machine you'll find some notes. Read them before turning it on, or you might break it! \n";

  private static final String dialog_3 =
      "Great job, you made it this far!\n\n"
          + "The rescue team says the light machine here has no lamp. "
          + "To light up the path ahead, you'll have to build one.\n\n"
          + "The lamps in the box have no filament.\n "
          + "Build the filament: its material, length, thickness and temperature set the resistance.\n\n"
          + "Too little resistance and the lamp burns out. Too much and it barely glows.\n\n"
          + "Read the notes on the table first, or you might break the machine!";
  /*
   *TODO
   *list of positions must be new availed. Only the first variable position(arr[0] of light machine ist correct.
   *The others have a fixed path still yet
   * */
  private static final Point[] DOWN = {new Point(97, 50), new Point(50, 50), new Point(51, 4)};
  private static final Point[] UP = {new Point(97, 142), new Point(50, 142), new Point(51, 188)};

  private static final Random RANDOM = new Random();

  public ELehreLevel(
      LevelElement[][] layout, DesignLabel designLabel, Map<String, Point> namedPoints) {
    super(layout, designLabel, namedPoints, "ELehre");
  }

  @Override
  protected void onFirstTick() {
    // aleatory rated current values and "desired" voltage for each lamp
    List<Float> ratedCurrentValues =
        new ArrayList<>(
            List.of(RATED_CURRENT[0], RATED_CURRENT[1], RATED_CURRENT[2], RATED_CURRENT[3]));
    List<Float> desiredVoltageValues =
        new ArrayList<>(
            List.of(
                TARGET_BATTERY_VALUES[0],
                TARGET_BATTERY_VALUES[1],
                TARGET_BATTERY_VALUES[2],
                TARGET_BATTERY_VALUES[3],
                TARGET_BATTERY_VALUES[4],
                TARGET_BATTERY_VALUES[5]));

    Collections.shuffle(ratedCurrentValues, RANDOM);
    Collections.shuffle(desiredVoltageValues, RANDOM);

    boolean reversed = RANDOM.nextBoolean();
    Point[] lamp_positions = reversed ? DOWN : UP;

    // start lamp
    LampFactory.createCorridorLampWithBattery(
        new Point(120, 96),
        0.1f,
        9f,
        new BatteryItem(7f, 1f)); // start, will have already a battery

    Entity lamp1 =
        LampFactory.createMagneticFieldLamp(
            new Point(96, 96),
            ratedCurrentValues.get(3),
            desiredVoltageValues.get(3),
            reversed); // first
    PhoneFactory.create(new Point(118, 98), dialog_1, "items/elehre/rescue_team.png");

    // First playable light machine of level
    ELehreLightSourceComponent l1 = lamp1.fetch(ELehreLightSourceComponent.class).orElseThrow();
    NoticeBoardFactory.create(
        new Point(95, 94),
        NoticeBoardFactory.Orientation.LEFT,
        String.format(
            "Lighting machine specifications%n%n%n"
                + "Lamp resistance: %.1f Ohm%n"
                + "Ideal operating current: %.2f Ampere%n%n"
                + "Viewer able to show the direction of the magnetic field and "
                + "the direction of the electron movement inside the wire.",
            l1.resistance(), l1.ratedCurrent()),
        "items/elehre/miner_note_1.png");

    PhoneFactory.create(new Point(99, 98), dialog_2, "items/elehre/rescue_team.png");

    // Second light machine of level

    float machineCurrent = RANDOM.nextBoolean() ? 0.5f : 1.0f; // target current between 0.5 and 1
    float machineTargetResistance =
        ResistanceCalculator.randomTarget(3f, 12f); // R in specific interval
    float machineVoltage = machineTargetResistance * machineCurrent; // u = r*i
    boolean machineArrowReversed = RANDOM.nextBoolean(); // arrow direction, own draw

    Entity lamp2 =
        LampFactory.createMachineWithoutLamp(
            lamp_positions[0], machineCurrent, machineVoltage, machineArrowReversed); // second

    Point lampBoxPosition;
    Point tableInfo2Position;
    Point telephonePosition;
    NoticeBoardFactory.Orientation orientation;
    if (reversed) {
      lampBoxPosition = new Point(94f, 52f);
      tableInfo2Position = new Point(95f, 53f);
      orientation = NoticeBoardFactory.Orientation.BOTTOM;
      telephonePosition = new Point(93f, 52f);

    } else {
      lampBoxPosition = new Point(95f, 144f);
      tableInfo2Position = new Point(94f, 141f);
      orientation = NoticeBoardFactory.Orientation.BOTTOM;
      telephonePosition = new Point(94f, 144f); // ok
    }
    LampBoxFactory.create(lampBoxPosition);
    NoticeBoardFactory.create(
        tableInfo2Position,
        orientation,
        String.format(
            "Light machine%n%n"
                + "Battery voltage: %.1f V%n"
                + "Ideal operating current: %.2f A%n%n"
                + "Build a bulb whose resistance matches R = V / I.",
            machineVoltage, machineCurrent),
        "items/elehre/miner_note_2.png");

    PhoneFactory.create(telephonePosition, dialog_3, "items/elehre/rescue_team.png");

    Game.player()
        .flatMap(hero -> hero.fetch(InventoryComponent.class))
        .ifPresent(inv -> {
          inv.add(new BatteryItem(desiredVoltageValues.get(0), 1f));
          inv.add(new BatteryItem(desiredVoltageValues.get(1), 1f));
          inv.add(new BatteryItem(desiredVoltageValues.get(2), 1f));
          inv.add(new BatteryItem(desiredVoltageValues.get(3), 1f));
          inv.add(new BatteryItem(desiredVoltageValues.get(4), 1f));
          inv.add(new BatteryItem(desiredVoltageValues.get(5), 1f));
        });
  }
}
