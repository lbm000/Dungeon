package rooms.elehre.circuit;

import engine.Game;
import engine.System;
import engine.utils.logging.DungeonLogger;

import java.util.ArrayList;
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

    // Collect the lamp of every slot. A slot without a LampComponent is an empty gap.
    List<LampComponent> lamps = new ArrayList<>();
    boolean anyEmpty = false;
    for (var entity : Game.entities(Set.of(CircuitSlotComponent.class)).toList()) {
      LampComponent lamp = entity.fetch(LampComponent.class).orElse(null);
      if (lamp == null) anyEmpty = true;
      else lamps.add(lamp);
    }
    // in case of no lamp in slot...
    if (lamps.isEmpty()) return;

    // Open circuit: a single empty slot breaks the series chain, no current flows anywhere.
    if (anyEmpty) {
      for (LampComponent lamp : lamps) lamp.current(0f);
      return;
    }

    float voltage = source.getVoltage();

    float rTotal = 0f;
    for (LampComponent lamp : lamps) rTotal += lamp.resistance();

    // Series: same current through all lamps.
    float current = rTotal > 0f ? voltage / rTotal : 0f;
    for (LampComponent lamp : lamps) lamp.current(current);
  }
}
