package game.life.view;

import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.kotcrab.vis.ui.widget.VisLabel;
import com.kotcrab.vis.ui.widget.VisSlider;
import com.kotcrab.vis.ui.widget.VisTable;
import com.kotcrab.vis.ui.widget.VisTextButton;
import com.kotcrab.vis.ui.widget.VisWindow;
import game.life.model.GridModel;

public class CataclysmWindow extends VisWindow {
    private int impactRadius = 35;

    public CataclysmWindow(final GridModel gridModel) {
        super("Cataclysms");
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
        content.defaults().pad(5f, 8f, 5f, 8f).fillX();

        // Слайдер радиуса зоны поражения
        VisTable radiusRow = new VisTable();
        VisLabel radiusTitle = new VisLabel("Blast Radius:");
        final VisSlider radiusSlider = new VisSlider(10, 120, 5, false);
        radiusSlider.setValue(impactRadius);
        final VisLabel radiusValue = new VisLabel(String.valueOf(impactRadius));

        radiusSlider.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                impactRadius = Math.round(radiusSlider.getValue());
                radiusValue.setText(String.valueOf(impactRadius));
            }
        });

        radiusRow.add(radiusTitle).padRight(6f);
        radiusRow.add(radiusSlider).width(110f).padRight(6f);
        radiusRow.add(radiusValue).width(30f);
        content.add(radiusRow).row();

        VisTextButton virusBtn = new VisTextButton("Viral Outbreak");
        virusBtn.setColor(0.95f, 0.45f, 0.45f, 1f);
        virusBtn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                gridModel.triggerViralOutbreak(impactRadius);
            }
        });
        content.add(virusBtn).row();

        VisTextButton meteorBtn = new VisTextButton("Meteor Strike (Clear)");
        meteorBtn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                gridModel.triggerMeteorStrike(impactRadius);
            }
        });
        content.add(meteorBtn).row();

        VisTextButton radiationBtn = new VisTextButton("Radiation Surge (Mutate)");
        radiationBtn.setColor(0.55f, 0.90f, 0.70f, 1f);
        radiationBtn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                gridModel.triggerRadiationSurge(impactRadius);
            }
        });
        content.add(radiationBtn).row();

        VisTextButton agingBtn = new VisTextButton("Heatwave (Aging +25)");
        agingBtn.setColor(0.95f, 0.80f, 0.45f, 1f);
        agingBtn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                gridModel.triggerAgingWave(impactRadius, 25);
            }
        });
        content.add(agingBtn).row();

        add(content).row();
        pack();
    }
}
