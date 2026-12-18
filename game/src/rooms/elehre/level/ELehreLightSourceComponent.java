package rooms.elehre.level;

import engine.Component;

public class ELehreLightSourceComponent implements Component {

  public static final float NORMAL_DRAIN = 0.0005f;

  // Light bulb properties (data only).
  private final float desiredVoltage;
  private final float ratedCurrent;
  private final float resistance;
  private float voltage = 0f;
  private float charge = 0f;
  private float drainRate = 0f;
  private final boolean reversed;
  private float animPos = 0f;

  public ELehreLightSourceComponent(float desiredVoltage, float ratedCurrent, boolean reversed) {
    this(
      desiredVoltage,
      ratedCurrent,
      ratedCurrent > 0 ? desiredVoltage / ratedCurrent : 0f,
      reversed);
  }

  public ELehreLightSourceComponent(
    float desiredVoltage, float ratedCurrent, float resistance, boolean reversed) {
    this.desiredVoltage = desiredVoltage;
    this.ratedCurrent = ratedCurrent;
    this.resistance = resistance;
    this.reversed = reversed;
  }

  public float current() {
    if (resistance <= 0f) return 0f;
    return voltage / resistance;
  }

  public float ratio() {
    if (ratedCurrent <= 0f) return 0f;
    return current() / ratedCurrent;
  }

  public boolean isOff() {
    return current() <= 0f;
  }


  public float desiredVoltage() {
    return desiredVoltage;
  }

  public float ratedCurrent() {
    return ratedCurrent;
  }

  public float resistance() {
    return resistance;
  }

  public boolean reversed() {
    return reversed;
  }

  public float voltage() {
    return voltage;
  }

  public void voltage(float voltage) {
    this.voltage = voltage;
  }

  public float charge() {
    return charge;
  }

  public void charge(float charge) {
    this.charge = charge;
  }

  public float drainRate() {
    return drainRate;
  }

  public void drainRate(float drainRate) {
    this.drainRate = drainRate;
  }

  public float animPos() {
    return animPos;
  }

  public void animPos(float animPos) {
    this.animPos = animPos;
  }

}
