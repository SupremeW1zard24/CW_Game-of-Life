package game.life.controller;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.math.MathUtils;

public class CameraController extends InputAdapter {
    private final OrthographicCamera camera;
    private final float worldWidth;
    private final float worldHeight;
    private int lastX, lastY;
    private boolean isDragging = false;

    public CameraController(OrthographicCamera camera, float worldWidth, float worldHeight) {
        this.camera = camera;
        this.worldWidth = worldWidth;
        this.worldHeight = worldHeight;
    }

    @Override
    public boolean touchDown(int screenX, int screenY, int pointer, int button) {
        if (button == Input.Buttons.RIGHT) {
            lastX = screenX;
            lastY = screenY;
            isDragging = true;
            return true;
        }
        return false;
    }

    @Override
    public boolean touchDragged(int screenX, int screenY, int pointer) {
        if (!isDragging) return false;

        float deltaX = screenX - lastX;
        float deltaY = screenY - lastY;

        camera.translate(-deltaX, deltaY);
        clampCamera();

        lastX = screenX;
        lastY = screenY;
        return true;
    }

    @Override
    public boolean touchUp(int screenX, int screenY, int pointer, int button) {
        if (button == Input.Buttons.RIGHT) {
            isDragging = false;
            return true;
        }
        return false;
    }

    public void clampCamera() {
        float halfW = camera.viewportWidth / 2f;
        float halfH = camera.viewportHeight / 2f;

        float maxX = Math.max(halfW, worldWidth - halfW);
        float maxY = Math.max(halfH, worldHeight - halfH);

        camera.position.x = MathUtils.clamp(camera.position.x, halfW, maxX);
        camera.position.y = MathUtils.clamp(camera.position.y, halfH, maxY);
    }
}
