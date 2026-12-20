package game.life.view;

import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.Array;
import com.kotcrab.vis.ui.widget.VisCheckBox;
import com.kotcrab.vis.ui.widget.VisDialog;
import com.kotcrab.vis.ui.widget.VisLabel;
import com.kotcrab.vis.ui.widget.VisScrollPane;
import com.kotcrab.vis.ui.widget.VisSlider;
import com.kotcrab.vis.ui.widget.VisTable;
import com.kotcrab.vis.ui.widget.VisTextButton;
import com.kotcrab.vis.ui.widget.VisWindow;
import com.kotcrab.vis.ui.widget.file.FileChooser;
import com.kotcrab.vis.ui.widget.file.FileChooserAdapter;
import com.kotcrab.vis.ui.widget.file.FileTypeFilter;
import game.life.model.CellModel;
import game.life.model.EvolutionConfig;
import game.life.model.GridModel;
import game.life.model.SaveManager;
import java.util.Locale;
import java.util.function.Consumer;
import java.util.function.Supplier;

public class SettingsWindow extends VisWindow {
    private enum SettingsTab {
        SIMULATION("Поле"),
        BIOLOGY("Вирус и гены"),
        COLORS("Цвета");

        final String label;
        SettingsTab(String label) {
            this.label = label;
        }
    }

    private enum ColorTarget {
        FERTILITY("Плодовитость"),
        IMMUNITY("Иммунитет"),
        RESILIENCE("Выносливость"),
        VIRUS("Вирус");

        final String label;
        ColorTarget(String label) {
            this.label = label;
        }
    }

    private final EvolutionConfig config;
    private final GridModel gridModel;
    private final Runnable onGridResizeCallback;
    private final Runnable onResetCallback;
    private final VisTable tabsTable;
    private final VisTable contentTable;
    private final VisTable footerTable;

    private SettingsTab activeTab = SettingsTab.SIMULATION;
    private ColorTarget selectedColorTarget = ColorTarget.FERTILITY;

    public SettingsWindow(EvolutionConfig config, GridModel gridModel,
                          Runnable onGridResizeCallback, Runnable onResetCallback) {
        super("Настройки эволюции");
        this.config = config;
        this.gridModel = gridModel;
        this.onGridResizeCallback = onGridResizeCallback;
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

        tabsTable = new VisTable();
        tabsTable.defaults().pad(2f, 4f, 4f, 4f);
        add(tabsTable).fillX().row();

        contentTable = new VisTable();
        contentTable.defaults().pad(3f, 8f, 3f, 8f).left();

        VisScrollPane scrollPane = new VisScrollPane(contentTable);
        scrollPane.setFadeScrollBars(false);
        scrollPane.setScrollingDisabled(true, false);
        scrollPane.addListener(new InputListener() {
            @Override
            public void exit(InputEvent event, float x, float y, int pointer, Actor toActor) {
                if (getStage() != null && pointer == -1) {
                    getStage().setScrollFocus(null);
                }
            }
        });
        add(scrollPane).maxHeight(360f).fillX().row();

        footerTable = new VisTable();
        footerTable.defaults().pad(6f, 6f, 4f, 6f);
        add(footerTable).center().row();

        rebuildTabs();
        rebuildControls();
        rebuildFooter();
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

    private void rebuildTabs() {
        tabsTable.clearChildren();
        for (final SettingsTab tab : SettingsTab.values()) {
            VisTextButton btn = new VisTextButton(tab.label);
            if (tab == activeTab) {
                btn.setColor(0.50f, 0.92f, 0.72f, 1f);
            }
            btn.addListener(new ChangeListener() {
                @Override
                public void changed(ChangeEvent event, Actor actor) {
                    activeTab = tab;
                    rebuildTabs();
                    rebuildControls();
                    pack();
                }
            });
            tabsTable.add(btn).expandX().fillX();
        }
    }

    private void rebuildFooter() {
        footerTable.clearChildren();

        VisTextButton resetDefaultsBtn = new VisTextButton("Сбросить настройки");
        resetDefaultsBtn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                config.resetToDefaults();
                rebuildControls();
                pack();
                if (onGridResizeCallback != null) onGridResizeCallback.run();
                if (onResetCallback != null) onResetCallback.run();
            }
        });

        VisTextButton restartFieldBtn = new VisTextButton("Перезапустить поле");
        restartFieldBtn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                gridModel.randomize();
            }
        });

        VisTextButton saveBtn = new VisTextButton("Сохранить поле...");
        saveBtn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                openSaveDialog();
            }
        });

        VisTextButton loadBtn = new VisTextButton("Загрузить поле...");
        loadBtn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                openLoadDialog();
            }
        });

        footerTable.add(resetDefaultsBtn);
        footerTable.add(restartFieldBtn).row();
        footerTable.add(saveBtn).fillX();
        footerTable.add(loadBtn).fillX();
    }

    private FileTypeFilter createSaveFilter() {
        FileTypeFilter filter = new FileTypeFilter(true);
        filter.addRule("Сохранение GameOfLife (*.golsave)", "golsave");
        return filter;
    }

    private void openSaveDialog() {
        if (getStage() == null) return;

        FileChooser chooser = new FileChooser(FileChooser.Mode.SAVE);
        chooser.setSelectionMode(FileChooser.SelectionMode.FILES);
        chooser.setFileTypeFilter(createSaveFilter());
        chooser.setListener(new FileChooserAdapter() {
            @Override
            public void selected(Array<FileHandle> files) {
                if (getStage() != null) getStage().setScrollFocus(null);
                if (files.isEmpty()) return;

                FileHandle file = files.first();
                if (!"golsave".equalsIgnoreCase(file.extension())) {
                    file = file.sibling(file.name() + ".golsave");
                }
                SaveManager.SaveResult result = SaveManager.save(gridModel, file);
                showMessageDialog(result.success ? "Сохранение" : "Ошибка", result.message);
            }

            @Override
            public void canceled() {
                if (getStage() != null) getStage().setScrollFocus(null);
            }
        });

        getStage().addActor(chooser.fadeIn());
    }

    private void openLoadDialog() {
        if (getStage() == null) return;

        FileChooser chooser = new FileChooser(FileChooser.Mode.OPEN);
        chooser.setSelectionMode(FileChooser.SelectionMode.FILES);
        chooser.setFileTypeFilter(createSaveFilter());
        chooser.setListener(new FileChooserAdapter() {
            @Override
            public void selected(Array<FileHandle> files) {
                if (getStage() != null) getStage().setScrollFocus(null);
                if (files.isEmpty()) return;

                FileHandle file = files.first();
                SaveManager.SaveResult result = SaveManager.load(gridModel, file);
                if (result.success) {
                    rebuildControls();
                    pack();
                    if (onGridResizeCallback != null) {
                        onGridResizeCallback.run();
                    }
                } else {
                    showMessageDialog("Ошибка загрузки", result.message);
                }
            }

            @Override
            public void canceled() {
                if (getStage() != null) getStage().setScrollFocus(null);
            }
        });

        getStage().addActor(chooser.fadeIn());
    }

    private void showMessageDialog(String title, String message) {
        if (getStage() == null) return;

        VisDialog dialog = new VisDialog(title);
        dialog.text(message);
        dialog.button("ОК");
        dialog.show(getStage());
    }

    private void rebuildControls() {
        contentTable.clearChildren();

        switch (activeTab) {
            case SIMULATION:
                buildSimulationTab();
                break;
            case BIOLOGY:
                buildBiologyTab();
                break;
            case COLORS:
                buildColorsTab();
                break;
        }
    }

    private void buildSimulationTab() {
        addSectionHeader("Размер поля");
        addIntSlider("Ширина поля", EvolutionConfig.MIN_GRID_SIZE, EvolutionConfig.MAX_GRID_SIZE, 10,
            config::getGridWidth, val -> {
                config.setGridWidth(val);
                if (onGridResizeCallback != null) onGridResizeCallback.run();
            });
        addIntSlider("Высота поля", EvolutionConfig.MIN_GRID_SIZE, EvolutionConfig.MAX_GRID_SIZE, 10,
            config::getGridHeight, val -> {
                config.setGridHeight(val);
                if (onGridResizeCallback != null) onGridResizeCallback.run();
            });

        addSectionHeader("Симуляция и старение");
        addIntSlider("Скорость (тиков/с)", 1, 60, 1,
            config::getSimulationSpeed, config::setSimulationSpeed);
        addIntSlider("Макс. срок жизни", 5, CellModel.MAX_AGE, 1,
            config::getMaxLifespan, config::setMaxLifespan);
        addIntSlider("Макс. плотность (5x5)", 4, 24, 1,
            config::getMaxLocalPopulation, config::setMaxLocalPopulation);
        addFloatSlider("Рождение от 2 соседей", 0f, 0.50f, 0.01f, "%.2f",
            config::getTwoNeighbourBirthChance, config::setTwoNeighbourBirthChance);
        addFloatSlider("Выживание (4 соседа)", 0f, 1.00f, 0.05f, "%.2f",
            config::getCrowdSurvivalFactor, config::setCrowdSurvivalFactor);
        addIntSlider("Цена метаболизма", 1, 12, 1,
            config::getMetabolicCost, config::setMetabolicCost);

        final VisCheckBox sporesCheck = new VisCheckBox("Авто-появление спор при вымирании",
            config.isAutoSporesEnabled());
        sporesCheck.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                config.setAutoSporesEnabled(sporesCheck.isChecked());
            }
        });
        contentTable.add(sporesCheck).colspan(3).padTop(4f).row();

        addSectionHeader("Начальный посев (при перезапуске)");
        addFloatSlider("Начальная плотность", 0.01f, 0.30f, 0.01f, "%.2f",
            config::getInitialDensity, config::setInitialDensity);
        addIntSlider("Радиус кластера", EvolutionConfig.MIN_CLUSTER_RADIUS, EvolutionConfig.MAX_CLUSTER_RADIUS, 1,
            config::getClusterRadius, config::setClusterRadius);
        addFloatSlider("Плотность кластера", 0.05f, 1f, 0.02f, "%.2f",
            config::getClusterLocalDensity, config::setClusterLocalDensity);
        addFloatSlider("Доля мутантов", 0f, 0.5f, 0.01f, "%.2f",
            config::getInitialMutantRatio, config::setInitialMutantRatio);
    }

    private void buildBiologyTab() {
        addSectionHeader("Регуляция вируса");
        addFloatSlider("Шанс вспышки", 0f, 0.0005f, 0.00001f, "%.5f",
            config::getVirusOutbreakChance, config::setVirusOutbreakChance);
        addFloatSlider("Шанс заражения", 0f, 1f, 0.01f, "%.2f",
            config::getVirusSpreadChance, config::setVirusSpreadChance);
        addIntSlider("Длительность вируса", 1, CellModel.MAX_VIRUS_TIMER, 1,
            config::getVirusDuration, config::setVirusDuration);

        addSectionHeader("Генетика и мутации");
        addFloatSlider("Базовая мутация", 0f, 0.5f, 0.005f, "%.3f",
            config::getBaseMutationChance, config::setBaseMutationChance);
        addFloatSlider("Стресс-мутация", 0f, 0.5f, 0.01f, "%.2f",
            config::getStressMutationChance, config::setStressMutationChance);

        final VisLabel minDistName = new VisLabel("Мин. ген. дистанция");
        final VisSlider minDistSlider = new VisSlider(0, 18, 1, false);
        minDistSlider.setValue(config.getMinGeneticDistance());
        final VisLabel minDistVal = new VisLabel(String.valueOf(config.getMinGeneticDistance()));

        final VisLabel maxDistName = new VisLabel("Макс. ген. дистанция");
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

        contentTable.add(minDistName).width(165f);
        contentTable.add(minDistSlider).width(150f);
        contentTable.add(minDistVal).width(60f).row();

        contentTable.add(maxDistName).width(165f);
        contentTable.add(maxDistSlider).width(150f);
        contentTable.add(maxDistVal).width(60f).row();

        final VisCheckBox barrierCheck = new VisCheckBox("Строгий видовой барьер", config.isStrictBarrier());
        barrierCheck.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                config.setStrictBarrier(barrierCheck.isChecked());
            }
        });
        contentTable.add(barrierCheck).colspan(3).padTop(4f).row();
    }

    private void buildColorsTab() {
        addSectionHeader("Палитра и отображение");
        addFloatSlider("Затемнение от возраста", 0f, 0.85f, 0.05f, "%.2f",
            config::getAgeDarkening, config::setAgeDarkening);

        VisTable presetsRow = new VisTable();
        addThemeButton(presetsRow, "Биолаб", () -> {
            config.applyBioLabPalette();
            rebuildControls();
            pack();
        });
        addThemeButton(presetsRow, "Кибер", () -> {
            config.applyCyberNeonPalette();
            rebuildControls();
            pack();
        });
        addThemeButton(presetsRow, "Термо", () -> {
            config.applyThermalPalette();
            rebuildControls();
            pack();
        });
        addThemeButton(presetsRow, "Моно", () -> {
            config.applyMonochromePalette();
            rebuildControls();
            pack();
        });
        contentTable.add(presetsRow).colspan(3).center().padTop(4f).row();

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
        contentTable.add(targetRow).colspan(3).center().padTop(4f).row();

        final Color activeColor = getActiveColor();
        final VisLabel previewSwatch = new VisLabel(" [ ■ ОБРАЗЕЦ ] ");
        previewSwatch.setColor(activeColor);
        contentTable.add(previewSwatch).colspan(3).center().row();

        addColorChannelSlider("Красный (R)", () -> activeColor.r, val -> {
            activeColor.r = val;
            previewSwatch.setColor(activeColor);
        });
        addColorChannelSlider("Зелёный (G)", () -> activeColor.g, val -> {
            activeColor.g = val;
            previewSwatch.setColor(activeColor);
        });
        addColorChannelSlider("Синий (B)", () -> activeColor.b, val -> {
            activeColor.b = val;
            previewSwatch.setColor(activeColor);
        });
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

    @Override
    public void setVisible(boolean visible) {
        super.setVisible(visible);
        if (!visible && getStage() != null) {
            getStage().setScrollFocus(null);
        }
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

        contentTable.add(nameLabel).width(165f);
        contentTable.add(slider).width(150f);
        contentTable.add(valueLabel).width(60f).row();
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

        contentTable.add(nameLabel).width(165f);
        contentTable.add(slider).width(150f);
        contentTable.add(valueLabel).width(60f).row();
    }
}
