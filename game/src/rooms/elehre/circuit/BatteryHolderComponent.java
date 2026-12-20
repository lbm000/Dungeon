package rooms.elehre.circuit;

import engine.Component;

public class BatteryHolderComponent implements Component {

  private float voltage;
  private float charge;


  public BatteryHolderComponent(float voltage, float charge) {
    this.voltage = voltage;
    this.charge = charge;
  }

  public void setVoltage(float voltage){
    this.voltage = voltage;
  }

  public void setCharge(float charge){
    this.charge = charge;
  }

  public float getVoltage(){
    return this.voltage;
  }

  public float getCharge(){
    return this.charge;
  }
}
