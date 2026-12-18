package rooms.elehre.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.SelectBox;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import engine.Game;
import engine.utils.Scene2dElementFactory;
import feature.hud.UIUtils;
import feature.hud.dialogs.DialogContext;
import rooms.elehre.resistance.ResistanceCalculator;
import rooms.elehre.resistance.ResistanceCalculator.Material;

import java.util.function.Consumer;
import java.util.function.Function;

public final class ResistanceWirePanel extends Group {

  // Panel geometry (screen pixels).
  private static final float MARGIN = 24f;
  private static final float PAD = 16f;

  private static final Color PANEL = new Color(0.10f, 0.11f, 0.14f, 0.96f);

  private final Table root = new Table();
  private final Label resistanceLabel = Scene2dElementFactory.createLabel("", 22);

  // Start values shown by the calculator.
  private Material material = Material.COPPER;
  private float length = 1f;
  private float diameter = 0.8f;
  private int temperature = 20;

  // The resistance currently assembled, refreshed by recompute().
  private float currentResistance;
  // Set by the opener: delivers the built LampItem and closes the dialog.
  private Runnable onBuild;

  private ResistanceWirePanel() {
    // Draw in absolute stage coordinates so the panel lands where we compute it.
    setTransform(false);
    buildLayout();
    recompute();
  }

  public static Group build(DialogContext context) {
    return new ResistanceWirePanel();
  }

  public float builtResistance() {
    return currentResistance;
  }

  public void onBuild(Runnable action) {
    this.onBuild = action;
  }

  // Creates the visual structure of the window.
  private void buildLayout() {
    root.setBackground(UIUtils.tinted(PANEL));
    root.pad(PAD);
    root.add(Scene2dElementFactory.createLabel("Filament", 20)).left().row();
    root.add(resistanceLabel).left().padBottom(8).row();

    Table controls = new Table();
    controls
        .add(selectBox("Material", Material.values(), material, m -> m.label, m -> material = m))
        .pad(0, 0, 0, 8);
    controls
        .add(
            selectBox(
                "Length",
                ResistanceCalculator.LENGTHS,
                length,
                l -> ((int) (float) l) + " cm",
                l -> length = l))
        .pad(0, 8, 0, 8);
    controls
        .add(
            selectBox(
                "Diameter",
                ResistanceCalculator.DIAMETERS,
                diameter,
                d -> d + " mm",
                d -> diameter = d))
        .pad(0, 8, 0, 8);
    controls
        .add(
            selectBox(
                "Temperature",
                ResistanceCalculator.TEMPS,
                temperature,
                t -> t == 20 ? "cold" : "hot",
                t -> temperature = t))
        .pad(0, 8, 0, 0);
    root.add(controls).row();

    TextButton buildButton = Scene2dElementFactory.createButton("Build lamp", "green", 18);
    buildButton.addListener(
        new ChangeListener() {
          @Override
          public void changed(ChangeEvent event, Actor actor) {
            if (onBuild != null) onBuild.run();
          }
        });
    root.add(buildButton).padTop(10).row();

    root.add(Scene2dElementFactory.createLabel("ESC: close", 14)).left().padTop(6);
    addActor(root);
  }

  private <T> Table selectBox(
      String caption, T[] items, T selected, Function<T, String> formatter, Consumer<T> onPick) {
    SelectBox<T> box = Scene2dElementFactory.createSelectBox(formatter);
    box.setItems(items);
    box.setSelected(selected);
    box.addListener(
        new ChangeListener() {
          @Override
          public void changed(ChangeEvent event, Actor actor) {
            onPick.accept(box.getSelected());
            recompute();
          }
        });
    return labelled(caption, box);
  }

  private Table labelled(String caption, Actor control) {
    Table cell = new Table();
    cell.add(Scene2dElementFactory.createLabel(caption, 14)).left().padBottom(2).row();
    cell.add(control).width(130);
    return cell;
  }

  // Re-evaluates the formula and refreshes the label.
  private void recompute() {
    float r = ResistanceCalculator.resistance(material, length, diameter, temperature);
    currentResistance = r;

    resistanceLabel.setText(String.format("R = %.2f Ohm", r));
  }

  @Override
  public void draw(Batch batch, float parentAlpha) {
    setPosition(0, 0);
    setSize(Game.windowWidth(), Game.windowHeight());
    root.pack();
    root.setPosition(getWidth() - root.getWidth() - MARGIN, MARGIN);
    root.validate();
    super.draw(batch, parentAlpha);
  }
}
