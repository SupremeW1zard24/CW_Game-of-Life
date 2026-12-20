package game.life.controller;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector3;
import game.life.model.CellModel;
import game.life.model.GridModel;
import java.util.function.BiConsumer;

public class GridController extends InputAdapter {
    private final GridModel gridModel;
    private final OrthographicCamera camera;
    private final float cellSize;
    private final Vector3 worldPos = new Vector3();

    private int gridX;
    private int gridY;
    private boolean isEnabled = false;
    private boolean paintState = true;
    private boolean isPainting = false;
    private int cataclysmRadius = 0;
    private boolean cataclysmTargeting = false;
    private int hoverGridX = -1;
    private int hoverGridY = -1;
    private boolean hoverInside = false;

    // Генетика кисти
    private int brushFertility = 4;
    private int brushImmunity = 1;
    private int brushResilience = 2;
    private boolean brushInfected = false;

    private BiConsumer<Integer, Integer> cataclysmClickHandler;

    public GridController(GridModel gridModel, OrthographicCamera camera, float cellSize) {
        this.gridModel = gridModel;
        this.camera = camera;
        this.cellSize = cellSize;
    }

    public void setCataclysmTargeting(boolean active, int radius) {
        this.cataclysmTargeting = active;
        this.cataclysmRadius = radius;
        if (!active) {
            hoverInside = false;
        }
    }

    public boolean isCataclysmTargeting() {
        return cataclysmTargeting;
    }

    public int getCataclysmRadius() {
        return cataclysmRadius;
    }

    @Override
    public boolean mouseMoved(int screenX, int screenY) {
        if (!cataclysmTargeting) {
            hoverInside = false;
            return false;
        }
        hoverInside = updateGridCords(screenX, screenY);
        if (hoverInside) {
            hoverGridX = gridX;
            hoverGridY = gridY;
        }
        return false;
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

    public void setBrushGenetics(int fertility, int immunity, int resilience, boolean infected) {
        this.brushFertility = MathUtils.clamp(fertility, 0, 6);
        this.brushImmunity = MathUtils.clamp(immunity, 0, 6);
        this.brushResilience = MathUtils.clamp(resilience, 0, 6);
        this.brushInfected = infected;
    }

    public int getBrushFertility() {
        return brushFertility;
    }

    public int getBrushImmunity() {
        return brushImmunity;
    }

    public int getBrushResilience() {
        return brushResilience;
    }

    public boolean isBrushInfected() {
        return brushInfected;
    }

    public void setCataclysmClickHandler(BiConsumer<Integer, Integer> handler) {
        this.cataclysmClickHandler = handler;
        if (handler != null) {
            isPainting = false;
        }
    }

    @Override
    public boolean touchDown(int screenX, int screenY, int pointer, int button) {
        if (button != Input.Buttons.LEFT) {
            return false;
        }

        if (cataclysmClickHandler != null) {
            if (updateGridCords(screenX, screenY)) {
                cataclysmClickHandler.accept(gridX, gridY);
                return true;
            }
            return false;
        }

        if (!isEnabled) {
            return false;
        }

        if (updateGridCords(screenX, screenY)) {
            paintState = !gridModel.isAliveAt(gridX, gridY);
            applyBrush(gridX, gridY);
            isPainting = true;
            return true;
        }
        return false;
    }

    @Override
    public boolean touchDragged(int screenX, int screenY, int pointer) {
        if (cataclysmClickHandler != null || !isEnabled || !isPainting) return false;

        if (updateGridCords(screenX, screenY)) {
            applyBrush(gridX, gridY);
            return true;
        }
        return false;
    }

    @Override
    public boolean touchUp(int screenX, int screenY, int pointer, int button) {
        if (button == Input.Buttons.LEFT && isPainting) {
            isPainting = false;
            return true;
        }
        return false;
    }

    private void applyBrush(int x, int y) {
        if (paintState) {
            int virusTimer = brushInfected ? Math.max(1, gridModel.getConfig().getVirusDuration()) : 0;
            int cell = CellModel.createCustom(true, brushFertility, brushImmunity, brushResilience, virusTimer);
            gridModel.setCellAt(x, y, cell);
        } else {
            gridModel.setAliveAt(x, y, false);
        }
    }

    private boolean updateGridCords(int screenX, int screenY) {
        worldPos.set(screenX, screenY, 0);
        camera.unproject(worldPos);

        int x = (int) Math.floor(worldPos.x / cellSize);
        int y = (int) Math.floor(worldPos.y / cellSize);

        if (x >= 0 && x < gridModel.getWidth() && y >= 0 && y < gridModel.getHeight()) {
            gridX = x;
            gridY = y;
            return true;
        }
        return false;
    }
}
