package rooms.elehre.resistance;

import com.badlogic.gdx.math.MathUtils;
import java.util.ArrayList;
import java.util.List;

public final class ResistanceCalculator {

  private ResistanceCalculator() {}

  /** Conducting material with its resistivity at 20 C and its temperature coefficient. */
  public enum Material {
    COPPER("Copper", 0.0168f, 0.0039f),
    IRON("Iron", 0.10f, 0.0050f),
    CONSTANTAN("Constantan", 0.49f, 0.00001f);

    public final String label;
    // resistivity at 20grad
    final float rho20;
    // how much it increases per grade
    final float alpha; // 1/C

    Material(String label, float rho20, float alpha) {
      this.label = label;
      this.rho20 = rho20;
      this.alpha = alpha;
    }

    // resistivity based on a given temperature -> ρ(T) = ρ₂₀ · (1 + α·(T − 20))
    float rho(int tempC) {
      return rho20 * (1f + alpha * (tempC - 20f));
    }
  }

  // Discrete options the player can pick (3 x 3 x 2 combinations, temperature is cold/hot).
  public static final Float[] LENGTHS = {1f, 2f, 5f};
  public static final Float[] DIAMETERS = {0.2f, 0.4f, 0.8f};
  public static final Integer[] TEMPS = {20, 200};

  //  A = π·d²/4
  static float area(float diameterMm) {
    return MathUtils.PI * diameterMm * diameterMm / 4f;
  }

  // R = ρ · L / A
  public static float resistance(Material material, float lengthM, float diameterMm, int tempC) {
    return material.rho(tempC) * lengthM / area(diameterMm);
  }

  // pick a random possible value from pool of values
  public static float randomTarget(float minOhm, float maxOhm) {
    List<Float> candidates = new ArrayList<>();
    for (Material m : Material.values())
      for (float l : LENGTHS)
        for (float d : DIAMETERS)
          for (int t : TEMPS) {
            float r = resistance(m, l, d, t);
            if (r >= minOhm && r <= maxOhm) candidates.add(r);
          }
    return candidates.get(MathUtils.random(candidates.size() - 1));
  }
}
