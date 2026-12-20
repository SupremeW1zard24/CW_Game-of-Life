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
import game.life.model.GridModel;

public class CataclysmWindow extends VisWindow {
    private enum CataclysmType {
        VIRUS("Вспышка вируса"),
        METEOR("Метеорит (очистка)"),
        RADIATION("Радиация (мутация)"),
        AGING("Жара (старение +25)");

        final String label;
        CataclysmType(String label) {
            this.label = label;
        }
    }

    private int impactRadius = 35;
    private boolean clickMode = false;
    private CataclysmType activeType = CataclysmType.VIRUS;

    private final GridModel gridModel;
    private final GridController gridController;
    private final VisLabel statusLabel;

    public CataclysmWindow(final GridModel gridModel, final GridController gridController) {
        super("Катаклизмы");
        this.gridModel = gridModel;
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
        content.defaults().pad(5f, 8f, 5f, 8f).fillX();

        VisTable radiusRow = new VisTable();
        VisLabel radiusTitle = new VisLabel("Радиус:");
        final VisSlider radiusSlider = new VisSlider(10, 120, 5, false);
        radiusSlider.setValue(impactRadius);
        final VisLabel radiusValue = new VisLabel(String.valueOf(impactRadius));

        radiusSlider.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                impactRadius = Math.round(radiusSlider.getValue());
                radiusValue.setText(String.valueOf(impactRadius));
                if (clickMode && isVisible()) {
                    gridController.setCataclysmTargeting(true, impactRadius);
                }
            }
        });

        radiusRow.add(radiusTitle).padRight(6f);
        radiusRow.add(radiusSlider).width(110f).padRight(6f);
        radiusRow.add(radiusValue).width(30f);
        content.add(radiusRow).row();

        final VisCheckBox clickModeCheck = new VisCheckBox("Цель: клик по карте", false);
        clickModeCheck.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                clickMode = clickModeCheck.isChecked();
                updateClickHandler();
            }
        });
        content.add(clickModeCheck).row();

        statusLabel = new VisLabel("Режим: случайное место");
        statusLabel.setColor(0.65f, 0.85f, 0.75f, 1f);
        content.add(statusLabel).row();

        VisTextButton virusBtn = new VisTextButton(CataclysmType.VIRUS.label);
        virusBtn.setColor(0.95f, 0.45f, 0.45f, 1f);
        virusBtn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                onCataclysmButton(CataclysmType.VIRUS);
            }
        });
        content.add(virusBtn).row();

        VisTextButton meteorBtn = new VisTextButton(CataclysmType.METEOR.label);
        meteorBtn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                onCataclysmButton(CataclysmType.METEOR);
            }
        });
        content.add(meteorBtn).row();

        VisTextButton radiationBtn = new VisTextButton(CataclysmType.RADIATION.label);
        radiationBtn.setColor(0.55f, 0.90f, 0.70f, 1f);
        radiationBtn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                onCataclysmButton(CataclysmType.RADIATION);
            }
        });
        content.add(radiationBtn).row();

        VisTextButton agingBtn = new VisTextButton(CataclysmType.AGING.label);
        agingBtn.setColor(0.95f, 0.80f, 0.45f, 1f);
        agingBtn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                onCataclysmButton(CataclysmType.AGING);
            }
        });
        content.add(agingBtn).row();

        add(content).row();
        pack();
    }

    private void onCataclysmButton(CataclysmType type) {
        activeType = type;
        if (clickMode) {
            updateClickHandler();
        } else {
            triggerRandom(type);
        }
    }

    private void updateClickHandler() {
        if (clickMode && isVisible()) {
            gridController.setCataclysmClickHandler((gx, gy) -> triggerAt(activeType, gx, gy));
            gridController.setCataclysmTargeting(true, impactRadius);
            statusLabel.setText("Клик: " + activeType.label);
        } else {
            gridController.setCataclysmClickHandler(null);
            gridController.setCataclysmTargeting(false, 0);
            statusLabel.setText("Режим: случайное место");
        }
    }

    @Override
    public void setVisible(boolean visible) {
        super.setVisible(visible);
        updateClickHandler();
    }

    private void triggerRandom(CataclysmType type) {
        switch (type) {
            case VIRUS:
                gridModel.triggerViralOutbreak(impactRadius);
                break;
            case METEOR:
                gridModel.triggerMeteorStrike(impactRadius);
                break;
            case RADIATION:
                gridModel.triggerRadiationSurge(impactRadius);
                break;
            case AGING:
                gridModel.triggerAgingWave(impactRadius, 25);
                break;
        }
    }

    private void triggerAt(CataclysmType type, int gx, int gy) {
        switch (type) {
            case VIRUS:
                gridModel.triggerViralOutbreak(gx, gy, impactRadius);
                break;
            case METEOR:
                gridModel.triggerMeteorStrike(gx, gy, impactRadius);
                break;
            case RADIATION:
                gridModel.triggerRadiationSurge(gx, gy, impactRadius);
                break;
            case AGING:
                gridModel.triggerAgingWave(gx, gy, impactRadius, 25);
                break;
        }
    }
}
