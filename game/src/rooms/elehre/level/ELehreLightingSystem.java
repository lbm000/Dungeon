package rooms.elehre.level;

import engine.Game;
import engine.System;
import engine.components.DrawComponent;
import engine.components.PositionComponent;
import engine.level.Tile;
import engine.level.elements.ILevel;
import engine.level.utils.LevelUtils;
import engine.utils.Point;
import feature.components.HealthComponent;
import feature.health.Damage;
import feature.health.DamageType;
import rooms.elehre.circuit.LampComponent;

public class ELehreLightingSystem extends System {

  private static final int DAMAGE_IN_DARK = 1;

  private static final float OVERLOAD_RATIO = 1.3f;
  private static final float BRIGHT_RATIO = 0.9f;
  private static final float MEDIUM_RATIO = 0.5f;
  private static final float MAX_RADIUS = 50f;
  private static final float OVERLOAD_DRAIN_MULTIPLIER = 5f;

  private static final float ANIM_SPEED = 1f / 36f;
  private static final int FRAME_COLUMNS = 12;

  private static final int WHITE_TINT_BASE = 0xFFFFFF00;

  public ELehreLightingSystem() {
    super(ELehreLightSourceComponent.class, PositionComponent.class);
  }

  @Override
  public void execute() {
    if (Game.currentLevel().isEmpty()) return;

    darkenAllTiles();

    filteredEntityStream(ELehreLightSourceComponent.class, PositionComponent.class)
        .forEach(entity -> {
          ELehreLightSourceComponent light =
              entity.fetch(ELehreLightSourceComponent.class).orElseThrow();
          PositionComponent pos = entity.fetch(PositionComponent.class).orElseThrow();

          float I = light.current();
          float ratio = light.ratio();

          if (light.charge() > 0f && I > 0f) {

            if (ratio >= OVERLOAD_RATIO) {
              light.drainRate(ELehreLightSourceComponent.NORMAL_DRAIN * OVERLOAD_DRAIN_MULTIPLIER);
              light.charge(Math.max(0f, light.charge() - light.drainRate()));
            }

            if (light.charge() <= 0f) light.voltage(0f);
          }

          entity
              .fetch(DrawComponent.class)
              .ifPresent(draw -> {
                light.animPos(light.animPos() + I * ANIM_SPEED);
                if (light.animPos() >= 1f) light.animPos(light.animPos() - 1f);

                String state = brightnessState(ratio, light.reversed());
                if (!draw.currentStateName().equals(state)) draw.sendSignal(state);

                int targetFrame =
                    ((int) (light.animPos() * FRAME_COLUMNS) - 1 + FRAME_COLUMNS) % FRAME_COLUMNS;
                draw.currentAnimation().frameCount(targetFrame);
              });

          if (!light.isOff()) {
            float brightness = brightnessFromRatio(ratio);
            float radius = Math.min(ratio, 1f) * MAX_RADIUS;
            if (light.charge() <= 0.2f) {
              radius *= light.charge() / 0.2f;
            }
            illuminateAround(pos.position(), radius, brightness);
          }
        });


    // filter entities with LampComponent and get the ratio based on actual current divided by desired current
    filteredEntityStream(LampComponent.class).forEach(
      entity -> {
        LampComponent lc =  entity.fetch(LampComponent.class).orElseThrow();
        PositionComponent pos = entity.fetch(PositionComponent.class).orElseThrow();

        // circuitSystem stores the current value, so we can get the ratio
        float ratio = lc.ratio();

        entity.fetch(DrawComponent.class).ifPresent(draw -> {
          String state = brightnessState(ratio, false);          // false: LampComponent hasn't reversed
          if (!draw.currentStateName().equals(state)) draw.sendSignal(state);
        });

        if (!lc.isOff()) {
          float brightness = brightnessFromRatio(ratio);
          float radius = Math.min(ratio, 1f) * MAX_RADIUS;
          illuminateAround(pos.position(), radius, brightness);
        }

      }
    );

    darkenEntities();
    checkHero();
  }

  private void darkenEntities() {
    Game.entities(java.util.Set.of(DrawComponent.class, PositionComponent.class))
        .forEach(entity -> {
          if (entity.fetch(engine.components.PlayerComponent.class).isPresent()) return;

          PositionComponent pos = entity.fetch(PositionComponent.class).orElseThrow();
          DrawComponent draw = entity.fetch(DrawComponent.class).orElseThrow();

          int alpha = Game.tileAt(pos.position()).map(tile -> tile.tintColor() & 0xFF).orElse(0);

          draw.tintColor(WHITE_TINT_BASE | alpha);
        });
  }

  private String brightnessState(float ratio, boolean reversed) {
    String suffix = reversed ? "_reversed" : "";
    if (ratio > OVERLOAD_RATIO) return "overload" + suffix;
    if (ratio >= BRIGHT_RATIO) return "bright" + suffix;
    if (ratio >= MEDIUM_RATIO) return "medium" + suffix;
    if (ratio > 0f) return "dim" + suffix;
    return "off" + suffix;
  }

  private float brightnessFromRatio(float ratio) {
    if (ratio > OVERLOAD_RATIO) return 1.0f; // ratio > 1.3
    if (ratio >= BRIGHT_RATIO) return 1.0f; // ratio ≥ 0.9
    if (ratio >= MEDIUM_RATIO) return 0.7f; // ratio ≥ 0.5
    return 0.3f; // (>0)
  }

  private void darkenAllTiles() {
    ILevel level = Game.currentLevel().orElseThrow();
    for (Tile[] row : level.layout()) {
      for (Tile tile : row) {
        if (tile != null) tile.tintColor(WHITE_TINT_BASE);
      }
    }
  }

  private void illuminateAround(Point center, float radius, float brightness) {
    LevelUtils.tilesInRange(center, radius)
        .forEach(tile -> {
          if (tile == null) return;
          int tint = calculateTint(center.distance(tile.position()), radius, brightness);
          applyBrightestTint(tile, tint);
        });
  }

  private int calculateTint(double distance, float radius, float brightness) {
    double factor = 1.0;// - (distance / radius);
    int alpha = (int) (255 * factor * brightness);
    return WHITE_TINT_BASE | Math.clamp(alpha, 0, 255);
  }

  private void applyBrightestTint(Tile tile, int newTint) {
    int currentAlpha = tile.tintColor() & 0xFF;
    int newAlpha = newTint & 0xFF;
    if (newAlpha > currentAlpha) tile.tintColor(newTint);
  }

  private void checkHero() {
    Game.player()
        .flatMap(hero -> hero.fetch(PositionComponent.class))
        .ifPresent(pos ->
            Game.tileAt(pos.position())
                .ifPresent(tile -> {
                  boolean isFullyDark = (tile.tintColor() & 0xFF) == 0;
                  if (isFullyDark) {
                    Game.player()
                        .flatMap(hero -> hero.fetch(HealthComponent.class))
                        .ifPresent(health ->
                            health.receiveHit(new Damage(DAMAGE_IN_DARK, DamageType.MAGIC, null)));
                  }
                }));
  }
}
