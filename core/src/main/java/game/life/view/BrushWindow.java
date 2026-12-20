package game.life.view;

import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.kotcrab.vis.ui.widget.VisCheckBox;
import com.kotcrab.vis.ui.widget.VisLabel;
import com.kotcrab.vis.ui.widget.VisSlider;
import com.kotcrab.vis.ui.widget.VisTable;
import com.kotcrab.vis.ui.widget.VisTextButton;
import com.kotcrab.vis.ui.widget.VisWindow;
import game.life.controller.GridController;
import java.util.function.Consumer;

public class BrushWindow extends VisWindow {
    private final GridController gridController;

    public BrushWindow(final GridController gridController) {
        super("Генетика кисти");
        this.gridController = gridController;
        setMovable(true);

        VisTextButton closeButton = new VisTextButton("X");
        closeButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                setVisible(false);
            }
        });
        getTitleTable().add(closeButton).padRight(2f);

        VisTable content = new VisTable();
        content.defaults().pad(4f, 8f, 4f, 8f).left();

        addGeneSlider(content, "Плодовитость", gridController.getBrushFertility(), val ->
            gridController.setBrushGenetics(val,
                gridController.getBrushImmunity(),
                gridController.getBrushResilience(),
                gridController.isBrushInfected())
        );
        addGeneSlider(content, "Иммунитет", gridController.getBrushImmunity(), val ->
            gridController.setBrushGenetics(gridController.getBrushFertility(),
                val,
                gridController.getBrushResilience(),
                gridController.isBrushInfected())
        );
        addGeneSlider(content, "Выносливость", gridController.getBrushResilience(), val ->
            gridController.setBrushGenetics(gridController.getBrushFertility(),
                gridController.getBrushImmunity(),
                val,
                gridController.isBrushInfected())
        );

        final VisCheckBox infectedCheck = new VisCheckBox("Заражённая (вирус)", gridController.isBrushInfected());
        infectedCheck.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                gridController.setBrushGenetics(
                    gridController.getBrushFertility(),
                    gridController.getBrushImmunity(),
                    gridController.getBrushResilience(),
                    infectedCheck.isChecked()
                );
            }
        });
        content.add(infectedCheck).colspan(3).padTop(4f).row();

        add(content).row();
        pack();
    }

    private void addGeneSlider(VisTable table, String name, int initialValue, Consumer<Integer> setter) {
        VisLabel label = new VisLabel(name);
        final VisSlider slider = new VisSlider(0, 6, 1, false);
        slider.setValue(initialValue);
        final VisLabel valueLabel = new VisLabel(String.valueOf(initialValue));

        slider.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                int val = Math.round(slider.getValue());
                setter.accept(val);
                valueLabel.setText(String.valueOf(val));
            }
        });

        table.add(label).width(120f);
        table.add(slider).width(120f);
        table.add(valueLabel).width(24f).row();
    }
}
