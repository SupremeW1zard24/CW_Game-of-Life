package game.life.view;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import game.life.model.CellModel;

public class CellView {
    public static void drawFill(ShapeRenderer renderer, CellModel cell, float x, float y, float size){
        if (cell.isAlive()){
            renderer.setColor(Color.GREEN);
            renderer.rect(x, y, size, size);
        }
    }

    public static void drawBorder(ShapeRenderer renderer, float x, float y, float size){
        renderer.setColor(Color.GRAY);
        renderer.rect(x, y, size, size);
    }



}
