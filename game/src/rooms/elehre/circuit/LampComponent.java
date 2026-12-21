package rooms.elehre.circuit;

import engine.Component;

public class LampComponent implements Component {

  // Inputs: set at creation from the inserted LampItem and the uniform design spec.
  private final float resistance; // R in Ohms
  private final float ratedCurrent; // the lamp's ideal operating current

  // Outputs
  private float current = 0f; // I flowing through this lamp

  public LampComponent(float resistance, float ratedCurrent) {
    this.resistance = resistance;
    this.ratedCurrent = ratedCurrent;
  }

  public float resistance() {
    return resistance;
  }

  public float ratedCurrent() {
    return ratedCurrent;
  }

  public float current() {
    return current;
  }

  public void current(float current) {
    this.current = current;
  }

  public float voltageDrop() {
    return current * resistance;
  }

  public float ratio() {
    if (ratedCurrent <= 0f) return 0f;
    return current / ratedCurrent;
  }

  public boolean isOff() {
    return current <= 0f;
  }
}
