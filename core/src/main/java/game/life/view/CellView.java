package game.life.view;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import game.life.model.CellModel;

import java.nio.channels.CancelledKeyException;

public class CellView {
    private static final Color CELL_COLOR = new Color(0.22f, 0.78f, 0.52f, 1f);
    private static final Color GRID_LINE_COLOR = new Color(0.14f, 0.16f, 0.19f, 1f);

    public static void drawFill(ShapeRenderer renderer, int cell, float x, float y, float size){
        if (CellModel.isAlive(cell)){
            renderer.setColor(CELL_COLOR);
            renderer.rect(x, y, size, size);
        }
    }

    public static void drawBorder(ShapeRenderer renderer, float x, float y, float size){
        renderer.setColor(GRID_LINE_COLOR);
        renderer.rect(x, y, size, size);
    }

}
