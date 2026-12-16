package game.life.view;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import game.life.model.CellModel;

public final class CellView {
    private static final Color CELL_COLOR = new Color(0.22f, 0.78f, 0.52f, 1f);

    public static void drawFill(ShapeRenderer renderer, int cell, float x, float y, float size){
        if (CellModel.isAlive(cell)){
            renderer.setColor(CELL_COLOR);
            renderer.rect(x, y, size, size);
        }
    }

}
