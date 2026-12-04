package game.life.view;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import game.life.model.CellModel;
import game.life.model.GridModel;

public class GridView {
    private final GridModel gridModel;
    private final float cellSize;
    private final ShapeRenderer shapeRenderer;
    private final OrthographicCamera camera;

    public GridView(GridModel gridModel, float cellSize){
        this.gridModel = gridModel;
        this.cellSize = cellSize;
        this.shapeRenderer = new ShapeRenderer();
        camera = new OrthographicCamera();
        camera.setToOrtho(false, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
    }

    public void render(){

        camera.update();
        shapeRenderer.setProjectionMatrix(camera.combined);

        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        for (int y = 0; y < gridModel.getHeight(); y++){
            for (int x = 0; x < gridModel.getWidth(); x++){
                CellModel cell = gridModel.getCurrentAt(x, y);
                CellView.drawFill(shapeRenderer, cell, x * cellSize, y * cellSize, cellSize);
            }
        }
        shapeRenderer.end();
        shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
        for (int y = 0; y < gridModel.getHeight(); y++){
            for (int x = 0; x < gridModel.getWidth(); x++){
                CellView.drawBorder(shapeRenderer, x * cellSize, y * cellSize, cellSize);
            }
        }
        shapeRenderer.end();
    }


    public void dispose() {
        shapeRenderer.dispose();
    }

    public void resize(int width, int height) {
        camera.setToOrtho(false, width, height);
    }

    public OrthographicCamera getCamera() {
        return camera;
    }



}
