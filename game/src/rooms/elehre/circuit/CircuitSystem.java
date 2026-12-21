package rooms.elehre.circuit;

import engine.Game;
import engine.System;
import engine.utils.logging.DungeonLogger;
import java.util.List;
import java.util.Set;


public class CircuitSystem extends System {


  public CircuitSystem() {
    super(LampComponent.class);
  }

  @Override
  public void execute() {
    if (Game.currentLevel().isEmpty()) return;

    // One source: the first battery holder found.
    BatteryHolderComponent source =
        Game.entities(Set.of(BatteryHolderComponent.class))
            .findFirst()
            .flatMap(entity -> entity.fetch(BatteryHolderComponent.class))
            .orElse(null);
    if (source == null) return;

    // Every lamp currently in the world, treated as a single series chain.
    List<LampComponent> lamps =
        filteredEntityStream(LampComponent.class)
            .map(entity -> entity.fetch(LampComponent.class).orElseThrow())
            .toList();
    if (lamps.isEmpty()) return;

    float voltage = source.getVoltage();

    float rTotal = 0f;
    for (LampComponent lamp : lamps) rTotal += lamp.resistance();

    // Series: same current through all lamps.
    float current = rTotal > 0f ? voltage / rTotal : 0f;
    for (LampComponent lamp : lamps) lamp.current(current);


  }
}
