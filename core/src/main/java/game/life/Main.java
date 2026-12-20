package game.life;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.kotcrab.vis.ui.VisUI;
import com.kotcrab.vis.ui.VisUI.SkinScale;
import com.kotcrab.vis.ui.widget.VisTable;
import com.kotcrab.vis.ui.widget.VisTextButton;
import game.life.controller.CameraController;
import game.life.controller.GridController;
import game.life.model.EvolutionConfig;
import game.life.model.GridModel;
import game.life.view.BrushWindow;
import game.life.view.CataclysmWindow;
import game.life.view.GridView;
import game.life.view.SettingsWindow;

/** {@link com.badlogic.gdx.ApplicationListener} implementation shared by all platforms. */
public class Main extends ApplicationAdapter {
    private static final float CELL_SIZE = 6f;

    private Stage stage;
    private EvolutionConfig evolutionConfig;
    private GridModel gridModel;
    private GridView gridView;
    private CameraController cameraController;
    private GridController gridController;
    private SettingsWindow settingsWindow;
    private CataclysmWindow cataclysmWindow;
    private BrushWindow brushWindow;

    private float timer = 0f;
    private boolean isPaused = false;

    @Override
    public void create() {
        evolutionConfig = new EvolutionConfig();
        gridModel = new GridModel(evolutionConfig);
        gridView = new GridView(gridModel, CELL_SIZE);

        VisUI.setSkipGdxVersionCheck(true);
        VisUI.load(SkinScale.X1);
        com.kotcrab.vis.ui.widget.file.FileChooser.setDefaultPrefsName("game.life.filechooser");

        stage = new Stage(new ScreenViewport());
        cameraController = new CameraController(
            gridView.getCamera(),
            gridModel.getWidth() * CELL_SIZE,
            gridModel.getHeight() * CELL_SIZE
        );
        gridController = new GridController(gridModel, gridView.getCamera(), CELL_SIZE);

        InputMultiplexer multiplexer = new InputMultiplexer();
        multiplexer.addProcessor(stage);
        multiplexer.addProcessor(cameraController);
        multiplexer.addProcessor(gridController);
        Gdx.input.setInputProcessor(multiplexer);

        VisTable root = new VisTable();
        root.setFillParent(true);
        stage.addActor(root);
        root.top().left();

        final VisTextButton pauseButton = new VisTextButton("Пауза");
        pauseButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                isPaused = !isPaused;
                pauseButton.setText(isPaused ? "Пуск" : "Пауза");
            }
        });
        root.add(pauseButton).padTop(10f).padLeft(10f);

        final VisTextButton drawButton = createDrawButton(pauseButton);
        root.add(drawButton).padTop(10f).padLeft(10f);

        final VisTextButton clearButton = new VisTextButton("Очистить");
        clearButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                gridModel.clear();
            }
        });
        root.add(clearButton).padTop(10f).padLeft(10f);

        Runnable onGridResize = () -> {
            gridModel.resize(evolutionConfig.getGridWidth(), evolutionConfig.getGridHeight());
            cameraController.setWorldSize(
                gridModel.getWidth() * CELL_SIZE,
                gridModel.getHeight() * CELL_SIZE
            );
        };

        settingsWindow = new SettingsWindow(evolutionConfig, gridModel, onGridResize, null);
        settingsWindow.setVisible(false);
        settingsWindow.setPosition(10f, Math.max(10f, Gdx.graphics.getHeight() - settingsWindow.getHeight() - 50f));
        stage.addActor(settingsWindow);

        final VisTextButton settingsButton = new VisTextButton("Настройки");
        settingsButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                boolean visible = !settingsWindow.isVisible();
                settingsWindow.setVisible(visible);
                if (visible) {
                    settingsWindow.toFront();
                }
            }
        });
        root.add(settingsButton).padTop(10f).padLeft(10f);

        cataclysmWindow = new CataclysmWindow(gridModel, gridController);
        cataclysmWindow.setVisible(false);
        cataclysmWindow.setPosition(
            Math.max(10f, Gdx.graphics.getWidth() - cataclysmWindow.getWidth() - 20f),
            Math.max(10f, Gdx.graphics.getHeight() - cataclysmWindow.getHeight() - 55f)
        );
        stage.addActor(cataclysmWindow);

        brushWindow = new BrushWindow(gridController);
        brushWindow.setVisible(false);
        brushWindow.setPosition(10f, Math.max(10f, Gdx.graphics.getHeight() - brushWindow.getHeight() - 55f));
        stage.addActor(brushWindow);

        final VisTextButton cataclysmButton = new VisTextButton("Катаклизмы");
        cataclysmButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                boolean visible = !cataclysmWindow.isVisible();
                cataclysmWindow.setVisible(visible);
                if (visible) {
                    cataclysmWindow.toFront();
                }
            }
        });
        root.add(cataclysmButton).padTop(10f).padLeft(10f);
    }

    private VisTextButton createDrawButton(VisTextButton pauseButton) {
        final VisTextButton drawButton = new VisTextButton("Кисть: ВЫКЛ");
        drawButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                boolean newState = !gridController.isEnabled();
                gridController.setEnabled(newState);
                drawButton.setText(newState ? "Кисть: ВКЛ" : "Кисть: ВЫКЛ");

                if (brushWindow != null) {
                    brushWindow.setVisible(newState);
                    if (newState) {
                        brushWindow.toFront();
                    }
                }

                if (newState && !isPaused) {
                    isPaused = true;
                    pauseButton.setText("Пуск");
                }
            }
        });
        return drawButton;
    }

    @Override
    public void resize(int width, int height) {
        if (width <= 0 || height <= 0) return;

        stage.getViewport().update(width, height, true);
        gridView.resize(width, height);
        cameraController.clampCamera();
    }

    @Override
    public void render() {
        ScreenUtils.clear(0.11f, 0.14f, 0.13f, 1f);
        if (!isPaused) {
            float currentStepInterval = 1.0f / evolutionConfig.getSimulationSpeed();
            timer += Gdx.graphics.getDeltaTime();
            if (timer >= currentStepInterval) {
                gridModel.update();
                timer = 0f;
            }
        }
        gridView.render();
        gridView.renderReticle(gridController);
        stage.act(Math.min(Gdx.graphics.getDeltaTime(), 1 / 30f));
        stage.draw();
    }

    @Override
    public void dispose() {
        VisUI.dispose();
        stage.dispose();
        gridView.dispose();
    }
}
