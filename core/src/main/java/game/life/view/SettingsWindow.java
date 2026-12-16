package game.life.view;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.kotcrab.vis.ui.widget.VisCheckBox;
import com.kotcrab.vis.ui.widget.VisLabel;
import com.kotcrab.vis.ui.widget.VisSlider;
import com.kotcrab.vis.ui.widget.VisTable;
import com.kotcrab.vis.ui.widget.VisTextButton;
import com.kotcrab.vis.ui.widget.VisWindow;
import game.life.model.CellModel;
import game.life.model.EvolutionConfig;
import game.life.model.GridModel;
import java.util.Locale;
import java.util.function.Consumer;
import java.util.function.Supplier;

public class SettingsWindow extends VisWindow {
    private enum ColorTarget {
        FERTILITY("Fertility"),
        IMMUNITY("Immunity"),
        RESILIENCE("Resilience"),
        VIRUS("Virus");

        final String label;
        ColorTarget(String label) {
            this.label = label;
        }
    }

    private final EvolutionConfig config;
    private final GridModel gridModel;
    private final Runnable onResetCallback;
    private final VisTable contentTable;
    private ColorTarget selectedColorTarget = ColorTarget.FERTILITY;

    public SettingsWindow(EvolutionConfig config, GridModel gridModel, Runnable onResetCallback) {
        super("Evolution Settings");
        this.config = config;
        this.gridModel = gridModel;
        this.onResetCallback = onResetCallback;

        setMovable(true);

        VisTextButton closeButton = new VisTextButton("X");
        closeButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                setVisible(false);
            }
        });
        getTitleTable().add(closeButton).padRight(2f);

        addListener(new InputListener() {
            @Override
            public boolean scrolled(InputEvent event, float x, float y, float amountX, float amountY) {
                return true;
            }
        });

        contentTable = new VisTable();
        contentTable.defaults().pad(3f, 8f, 3f, 8f).left();
        add(contentTable).row();

        rebuildControls();
        pack();
    }

    private Color getActiveColor() {
        switch (selectedColorTarget) {
            case IMMUNITY:
                return config.getImmunityColor();
            case RESILIENCE:
                return config.getResilienceColor();
            case VIRUS:
                return config.getInfectedColor();
            case FERTILITY:
            default:
                return config.getFertilityColor();
        }
    }

    private void rebuildControls() {
        contentTable.clearChildren();

        addSectionHeader("Simulation & Aging");
        addIntSlider("Speed (ticks/sec)", 1, 60, 1,
            config::getSimulationSpeed, config::setSimulationSpeed);
        addIntSlider("Max Lifespan", 5, CellModel.MAX_AGE, 1,
            config::getMaxLifespan, config::setMaxLifespan);
        addIntSlider("Max Local Pop (5x5)", 4, 24, 1,
            config::getMaxLocalPopulation, config::setMaxLocalPopulation);
        addFloatSlider("2-Neighbor Birth", 0f, 0.50f, 0.01f, "%.2f",
            config::getTwoNeighbourBirthChance, config::setTwoNeighbourBirthChance);
        addFloatSlider("Crowd Survival (4)", 0f, 1.00f, 0.05f, "%.2f",
            config::getCrowdSurvivalFactor, config::setCrowdSurvivalFactor);
        addIntSlider("Metabolic Cost", 1, 12, 1,
            config::getMetabolicCost, config::setMetabolicCost);

        addSectionHeader("Virus Regulation");
        addFloatSlider("Outbreak Chance", 0f, 0.0005f, 0.00001f, "%.5f",
            config::getVirusOutbreakChance, config::setVirusOutbreakChance);
        addFloatSlider("Spread Chance", 0f, 1f, 0.01f, "%.2f",
            config::getVirusSpreadChance, config::setVirusSpreadChance);
        addIntSlider("Virus Duration", 1, CellModel.MAX_VIRUS_TIMER, 1,
            config::getVirusDuration, config::setVirusDuration);

        addSectionHeader("Genetics & Mutations");
        addFloatSlider("Base Mutation", 0f, 0.5f, 0.005f, "%.3f",
            config::getBaseMutationChance, config::setBaseMutationChance);
        addFloatSlider("Stress Mutation", 0f, 0.5f, 0.01f, "%.2f",
            config::getStressMutationChance, config::setStressMutationChance);

        final VisLabel minDistName = new VisLabel("Min Genetic Dist");
        final VisSlider minDistSlider = new VisSlider(0, 18, 1, false);
        minDistSlider.setValue(config.getMinGeneticDistance());
        final VisLabel minDistVal = new VisLabel(String.valueOf(config.getMinGeneticDistance()));

        final VisLabel maxDistName = new VisLabel("Max Genetic Dist");
        final VisSlider maxDistSlider = new VisSlider(0, 18, 1, false);
        maxDistSlider.setValue(config.getMaxGeneticDistance());
        final VisLabel maxDistVal = new VisLabel(String.valueOf(config.getMaxGeneticDistance()));

        minDistSlider.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                int val = Math.round(minDistSlider.getValue());
                config.setMinGeneticDistance(val);
                int clamped = config.getMinGeneticDistance();
                if (Math.round(minDistSlider.getValue()) != clamped) {
                    minDistSlider.setValue(clamped);
                }
                minDistVal.setText(String.valueOf(clamped));
            }
        });

        maxDistSlider.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                int val = Math.round(maxDistSlider.getValue());
                config.setMaxGeneticDistance(val);
                maxDistVal.setText(String.valueOf(val));
                if (config.getMinGeneticDistance() > val) {
                    config.setMinGeneticDistance(val);
                    minDistSlider.setValue(val);
                    minDistVal.setText(String.valueOf(val));
                }
            }
        });

        contentTable.add(minDistName).width(150f);
        contentTable.add(minDistSlider).width(160f);
        contentTable.add(minDistVal).width(65f).row();

        contentTable.add(maxDistName).width(150f);
        contentTable.add(maxDistSlider).width(160f);
        contentTable.add(maxDistVal).width(65f).row();

        final VisCheckBox barrierCheck = new VisCheckBox("Strict Species Barrier", config.isStrictBarrier());
        barrierCheck.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                config.setStrictBarrier(barrierCheck.isChecked());
            }
        });
        contentTable.add(barrierCheck).colspan(3).padTop(2f).row();

        addSectionHeader("Colors & Theme");
        addFloatSlider("Age Darkening", 0f, 0.85f, 0.05f, "%.2f",
            config::getAgeDarkening, config::setAgeDarkening);

        // Кнопки пресетов палитр
        VisTable presetsRow = new VisTable();
        addThemeButton(presetsRow, "Bio Lab", () -> {
            config.applyBioLabPalette();
            rebuildControls();
            pack();
        });
        addThemeButton(presetsRow, "Cyber", () -> {
            config.applyCyberNeonPalette();
            rebuildControls();
            pack();
        });
        addThemeButton(presetsRow, "Thermal", () -> {
            config.applyThermalPalette();
            rebuildControls();
            pack();
        });
        addThemeButton(presetsRow, "Mono", () -> {
            config.applyMonochromePalette();
            rebuildControls();
            pack();
        });
        contentTable.add(presetsRow).colspan(3).center().padTop(2f).row();

        // Кнопки выбора редактируемого фенотипа
        VisTable targetRow = new VisTable();
        for (final ColorTarget target : ColorTarget.values()) {
            VisTextButton btn = new VisTextButton(target.label);
            if (target == selectedColorTarget) {
                btn.setColor(0.55f, 0.95f, 0.75f, 1f);
            }
            btn.addListener(new ChangeListener() {
                @Override
                public void changed(ChangeEvent event, Actor actor) {
                    selectedColorTarget = target;
                    rebuildControls();
                    pack();
                }
            });
            targetRow.add(btn).padRight(4f);
        }
        contentTable.add(targetRow).colspan(3).center().padTop(2f).row();

        // RGB-слайдеры для выбранного фенотипа + индикатор образца цвета
        final Color activeColor = getActiveColor();
        final VisLabel previewSwatch = new VisLabel(" [ ■ SAMPLE ] ");
        previewSwatch.setColor(activeColor);
        contentTable.add(previewSwatch).colspan(3).center().row();

        addColorChannelSlider("Color Red", () -> activeColor.r, val -> {
            activeColor.r = val;
            previewSwatch.setColor(activeColor);
        });
        addColorChannelSlider("Color Green", () -> activeColor.g, val -> {
            activeColor.g = val;
            previewSwatch.setColor(activeColor);
        });
        addColorChannelSlider("Color Blue", () -> activeColor.b, val -> {
            activeColor.b = val;
            previewSwatch.setColor(activeColor);
        });

        addSectionHeader("Initial Seeding (Restart)");
        addFloatSlider("Initial Density", 0.01f, 0.30f, 0.01f, "%.2f",
            config::getInitialDensity, config::setInitialDensity);
        addIntSlider("Cluster Radius", EvolutionConfig.MIN_CLUSTER_RADIUS, EvolutionConfig.MAX_CLUSTER_RADIUS, 1,
            config::getClusterRadius, config::setClusterRadius);
        addFloatSlider("Cluster Density", 0.05f, 1f, 0.02f, "%.2f",
            config::getClusterLocalDensity, config::setClusterLocalDensity);
        addFloatSlider("Initial Mutants", 0f, 0.5f, 0.01f, "%.2f",
            config::getInitialMutantRatio, config::setInitialMutantRatio);

        VisTable buttonsRow = new VisTable();
        VisTextButton resetDefaultsBtn = new VisTextButton("Reset Defaults");
        resetDefaultsBtn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                config.resetToDefaults();
                rebuildControls();
                pack();
                if (onResetCallback != null) {
                    onResetCallback.run();
                }
            }
        });

        VisTextButton restartFieldBtn = new VisTextButton("Restart Field");
        restartFieldBtn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                gridModel.randomize();
            }
        });

        buttonsRow.add(resetDefaultsBtn).padRight(10f);
        buttonsRow.add(restartFieldBtn);
        contentTable.add(buttonsRow).colspan(3).center().padTop(8f).padBottom(6f).row();
    }

    private void addThemeButton(VisTable row, String title, Runnable action) {
        VisTextButton btn = new VisTextButton(title);
        btn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                action.run();
            }
        });
        row.add(btn).padRight(5f);
    }

    private void addColorChannelSlider(String name, Supplier<Float> getter, Consumer<Float> setter) {
        addFloatSlider(name, 0f, 1f, 0.02f, "%.2f", getter, setter);
    }

    private void addSectionHeader(String title) {
        VisLabel header = new VisLabel("--- " + title + " ---");
        header.setColor(0.45f, 0.85f, 0.65f, 1f);
        contentTable.add(header).colspan(3).padTop(6f).row();
    }

    private void addIntSlider(String name, int min, int max, int step,
                              Supplier<Integer> getter, Consumer<Integer> setter) {
        final VisLabel nameLabel = new VisLabel(name);
        final VisSlider slider = new VisSlider(min, max, step, false);
        slider.setValue(getter.get());
        final VisLabel valueLabel = new VisLabel(String.valueOf(getter.get()));

        slider.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                int val = Math.round(slider.getValue());
                setter.accept(val);
                valueLabel.setText(String.valueOf(val));
            }
        });

        contentTable.add(nameLabel).width(150f);
        contentTable.add(slider).width(160f);
        contentTable.add(valueLabel).width(65f).row();
    }

    private void addFloatSlider(String name, float min, float max, float step, String format,
                                Supplier<Float> getter, Consumer<Float> setter) {
        final VisLabel nameLabel = new VisLabel(name);
        final VisSlider slider = new VisSlider(min, max, step, false);
        slider.setValue(getter.get());
        final VisLabel valueLabel = new VisLabel(String.format(Locale.US, format, getter.get()));

        slider.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                float val = slider.getValue();
                setter.accept(val);
                valueLabel.setText(String.format(Locale.US, format, val));
            }
        });

        contentTable.add(nameLabel).width(150f);
        contentTable.add(slider).width(160f);
        contentTable.add(valueLabel).width(65f).row();
    }
}
