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
import com.kotcrab.vis.ui.util.dialog.Dialogs;
import com.kotcrab.vis.ui.widget.VisTable;
import com.kotcrab.vis.ui.widget.VisTextButton;
import com.kotcrab.vis.ui.widget.VisWindow;
import game.life.controller.CameraController;
import game.life.controller.GridController;
import game.life.model.GridModel;
import game.life.view.GridView;

/** {@link com.badlogic.gdx.ApplicationListener} implementation shared by all platforms. */
public class Main extends ApplicationAdapter {
    private Stage stage;
    private GridModel gridModel;
    private GridView gridView;
    private float timer = 0f;
    private float stepInterval = 0.2f;
    private boolean isPaused = false;
    private CameraController cameraController;
    private GridController gridController;

    @Override
    public void create () {
        int gridWidth = 350;
        int gridHeight = 250;
        float cellSize = 6f;

        gridModel = new GridModel(gridWidth, gridHeight);
        gridView = new GridView(gridModel, cellSize);
        VisUI.setSkipGdxVersionCheck(true);
        VisUI.load(SkinScale.X1);

        stage = new Stage(new ScreenViewport());
        cameraController = new CameraController(
            gridView.getCamera(),
            gridWidth * cellSize,
            gridHeight * cellSize
        );

        gridController = new GridController(gridModel, gridView.getCamera(), cellSize);

        InputMultiplexer multiplexer = new InputMultiplexer();
        multiplexer.addProcessor(stage);
        multiplexer.addProcessor(cameraController);
        multiplexer.addProcessor(gridController);
        Gdx.input.setInputProcessor(multiplexer);

        multiplexer.addProcessor(stage);
        multiplexer.addProcessor(cameraController);
        Gdx.input.setInputProcessor(multiplexer);

        VisTable root = new VisTable();
        root.setFillParent(true);
        stage.addActor(root);
        root.top().left();
        final VisTextButton pauseButton = new VisTextButton("Pause");
        pauseButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                isPaused = !isPaused;
                pauseButton.setText(isPaused ? "Resume" : "Pause");
            }
        });
        root.add(pauseButton).padTop(10f).padLeft(10f);

        final VisTextButton drawButton = createDrawButton(pauseButton);
        root.add(drawButton).padTop(10f).padLeft(10f);
    }

    private VisTextButton createDrawButton(VisTextButton pauseButton) {
        final VisTextButton drawButton = new VisTextButton("Draw: OFF");
        drawButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                boolean newState = !gridController.isEnabled();
                gridController.setEnabled(newState);
                drawButton.setText(newState ? "Draw: ON" : "Draw: OFF");

                if (newState && !isPaused) {
                    isPaused = true;
                    pauseButton.setText("Resume");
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
    public void render () {
        ScreenUtils.clear(0f, 0f, 0f, 1f);
        if (!isPaused) {
            timer += Gdx.graphics.getDeltaTime();
            if (timer >= stepInterval) {
                gridModel.update();
                timer = 0f;
            }
        }
        gridView.render();
        stage.act(Math.min(Gdx.graphics.getDeltaTime(), 1 / 30f));
        stage.draw();
    }

    @Override
    public void dispose () {
        VisUI.dispose();
        stage.dispose();
        gridView.dispose();
    }
}
