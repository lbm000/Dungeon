package rooms.elehre.ui;

import feature.hud.dialogs.DialogType;

public enum ELehreDialogTypes implements DialogType {
  RESISTANCE_WIRE("resistance_wire");

  private final String typeName;

  ELehreDialogTypes(String typeName) {
    this.typeName = typeName;
  }

  @Override
  public String type() {
    return typeName;
  }
}
