package game.life.controller;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector3;

public class CameraController extends InputAdapter {
    private static final float MIN_ZOOM = 0.1f;
    private static final float MAX_ZOOM = 5.0f;
    private static final float ZOOM_STEP = 0.13f;

    private final OrthographicCamera camera;
    private final Vector3 mouseWorldBefore = new Vector3();
    private final Vector3 mouseWorldAfter = new Vector3();

    private float worldWidth;
    private float worldHeight;
    private int lastX, lastY;
    private boolean isDragging = false;

    public CameraController(OrthographicCamera camera, float worldWidth, float worldHeight) {
        this.camera = camera;
        this.worldWidth = worldWidth;
        this.worldHeight = worldHeight;
    }

    public void setWorldSize(float worldWidth, float worldHeight) {
        this.worldWidth = worldWidth;
        this.worldHeight = worldHeight;
        clampCamera();
        camera.update();
    }

    @Override
    public boolean scrolled(float amountX, float amountY) {
        mouseWorldBefore.set(Gdx.input.getX(), Gdx.input.getY(), 0);
        camera.unproject(mouseWorldBefore);

        float zoomFactor = 1f + amountY * ZOOM_STEP;
        camera.zoom = MathUtils.clamp(camera.zoom * zoomFactor, MIN_ZOOM, MAX_ZOOM);
        clampCamera();
        camera.update();

        mouseWorldAfter.set(Gdx.input.getX(), Gdx.input.getY(), 0);
        camera.unproject(mouseWorldAfter);

        camera.position.add(mouseWorldBefore.x - mouseWorldAfter.x, mouseWorldBefore.y - mouseWorldAfter.y, 0f);
        clampCamera();
        camera.update();

        return true;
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

        float deltaX = (screenX - lastX) * camera.zoom;
        float deltaY = (screenY - lastY) * camera.zoom;

        camera.translate(-deltaX, deltaY);
        clampCamera();
        camera.update();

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
        float halfW = (camera.viewportWidth * camera.zoom) * 0.5f;
        float halfH = (camera.viewportHeight * camera.zoom) * 0.5f;

        if (halfW * 2f >= worldWidth) {
            camera.position.x = worldWidth * 0.5f;
        } else {
            camera.position.x = MathUtils.clamp(camera.position.x, halfW, worldWidth - halfW);
        }

        if (halfH * 2f >= worldHeight) {
            camera.position.y = worldHeight * 0.5f;
        } else {
            camera.position.y = MathUtils.clamp(camera.position.y, halfH, worldHeight - halfH);
        }
    }
}
