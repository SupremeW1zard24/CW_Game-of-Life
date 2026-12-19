package game.life.view;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import game.life.model.EvolutionConfig;
import game.life.model.GridModel;

public class GridView {
    private static final Color GRID_LINE_COLOR = new Color(0.11f, 0.15f, 0.14f, 1f);
    private static final Color WORLD_BORDER_COLOR = new Color(0.32f, 0.78f, 0.62f, 1f);
    private static final Color FIELD_BG_COLOR = new Color(0.04f, 0.06f, 0.06f, 1f);

    private final GridModel gridModel;
    private final float cellSize;
    private final ShapeRenderer shapeRenderer;
    private final OrthographicCamera camera;

    public GridView(GridModel gridModel, float cellSize) {
        this.gridModel = gridModel;
        this.cellSize = cellSize;
        this.shapeRenderer = new ShapeRenderer();

        camera = new OrthographicCamera();
        camera.setToOrtho(false, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        camera.position.set((gridModel.getWidth() * cellSize) * 0.5f, (gridModel.getHeight() * cellSize) * 0.5f, 0f);
        camera.update();
    }

    public void centerCamera() {
        camera.position.set((gridModel.getWidth() * cellSize) * 0.5f, (gridModel.getHeight() * cellSize) * 0.5f, 0f);
        camera.update();
    }

    public void render() {
        camera.update();
        shapeRenderer.setProjectionMatrix(camera.combined);

        float worldWidth = gridModel.getWidth() * cellSize;
        float worldHeight = gridModel.getHeight() * cellSize;

        float halfWidth = (camera.viewportWidth * camera.zoom) * 0.5f;
        float halfHeight = (camera.viewportHeight * camera.zoom) * 0.5f;

        int startX = MathUtils.clamp((int) ((camera.position.x - halfWidth) / cellSize) - 1, 0, gridModel.getWidth());
        int endX = MathUtils.clamp((int) ((camera.position.x + halfWidth) / cellSize) + 1, 0, gridModel.getWidth());
        int startY = MathUtils.clamp((int) ((camera.position.y - halfHeight) / cellSize) - 1, 0, gridModel.getHeight());
        int endY = MathUtils.clamp((int) ((camera.position.y + halfHeight) / cellSize) + 1, 0, gridModel.getHeight());

        EvolutionConfig config = gridModel.getConfig();

        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        // Фон самого поля (темнее внешнего фона экрана)
        shapeRenderer.setColor(FIELD_BG_COLOR);
        shapeRenderer.rect(0f, 0f, worldWidth, worldHeight);

        for (int y = startY; y < endY; y++) {
            for (int x = startX; x < endX; x++) {
                int cell = gridModel.getCurrentAt(x, y);
                CellView.drawFill(shapeRenderer, cell, x * cellSize, y * cellSize, cellSize, config);
            }
        }
        shapeRenderer.end();

        if (cellSize / camera.zoom >= 4f) {
            shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
            shapeRenderer.setColor(GRID_LINE_COLOR);

            float lineStartX = startX * cellSize;
            float lineEndX = endX * cellSize;
            float lineStartY = startY * cellSize;
            float lineEndY = endY * cellSize;

            for (int x = startX; x <= endX; x++) {
                float posX = x * cellSize;
                shapeRenderer.line(posX, lineStartY, posX, lineEndY);
            }
            for (int y = startY; y <= endY; y++) {
                float posY = y * cellSize;
                shapeRenderer.line(lineStartX, posY, lineEndX, posY);
            }
            shapeRenderer.end();
        }

        // Выделенная граница поля (видна при любом масштабе)
        shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
        shapeRenderer.setColor(WORLD_BORDER_COLOR);
        shapeRenderer.rect(0f, 0f, worldWidth, worldHeight);
        shapeRenderer.end();
    }

    public void dispose() {
        shapeRenderer.dispose();
    }

    public void resize(int width, int height) {
        camera.viewportWidth = width;
        camera.viewportHeight = height;
        camera.update();
    }

    public OrthographicCamera getCamera() {
        return camera;
    }
}
