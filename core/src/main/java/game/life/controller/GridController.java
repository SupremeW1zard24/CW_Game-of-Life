package game.life.controller;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.math.Vector3;
import game.life.model.CellModel;
import game.life.model.GridModel;

public class GridController extends InputAdapter {
    private final GridModel gridModel;
    private final OrthographicCamera camera;
    private final float cellSize;
    private final Vector3 worldPos = new Vector3();

    private boolean isEnabled = false;
    private boolean paintState = true;
    private boolean isPainting = false;

    public GridController(GridModel gridModel, OrthographicCamera camera, float cellSize) {
        this.gridModel = gridModel;
        this.camera = camera;
        this.cellSize = cellSize;
    }

    public void setEnabled(boolean enabled) {
        this.isEnabled = enabled;
        if (!enabled) {
            isPainting = false;
        }
    }

    public boolean isEnabled() {
        return isEnabled;
    }

    @Override
    public boolean touchDown(int screenX, int screenY, int pointer, int button) {
        if (!isEnabled || button != Input.Buttons.LEFT) {
            return  false;
        }

        CellModel cell = getCellAt(screenX, screenY);

        if (cell != null) {
            paintState = !cell.isAlive();
            cell.setAlive(paintState);
            isPainting = true;
            return true;
        }
        return false;
    }

    @Override
    public boolean touchDragged(int screenX, int screenY, int pointer) {
        if (!isEnabled || !isPainting) return false;

        CellModel cell = getCellAt(screenX, screenY);
        if (cell != null) {
            cell.setAlive(paintState);
            return true;
        }
        return false;
    }

    @Override
    public boolean touchUp(int screenX, int screenY, int pointer, int button) {
        if (button == Input.Buttons.LEFT) {
            isPainting = false;
            return true;
        }
        return false;
    }

    private CellModel getCellAt(int screenX, int screenY) {
        worldPos.set(screenX, screenY, 0);
        camera.unproject(worldPos);

        int x = (int) (worldPos.x / cellSize);
        int y = (int) (worldPos.y / cellSize);

        if (x >= 0 && x < gridModel.getWidth() && y >= 0 && y < gridModel.getHeight()) {
            return gridModel.getCurrentAt(x, y);
        }
        return  null;

    }

}
