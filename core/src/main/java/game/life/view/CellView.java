package game.life.view;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import game.life.model.CellModel;
import game.life.model.EvolutionConfig;

public final class CellView {
    private static final Color TEMP_COLOR = new Color();

    private CellView() {}

    public static void drawFill(ShapeRenderer renderer, int cell, float x, float y, float size, EvolutionConfig config) {
        if (!CellModel.isAlive(cell)) {
            return;
        }

        if (CellModel.isInfected(cell)) {
            renderer.setColor(config.getInfectedColor());
        } else {
            float fert = CellModel.getFertility(cell);
            float imm = CellModel.getImmunity(cell);
            float res = CellModel.getResilience(cell);
            float sum = fert + imm + res;

            float wF, wI, wR;
            if (sum > 0f) {
                wF = fert / sum;
                wI = imm / sum;
                wR = res / sum;
            } else {
                wF = wI = wR = 1f / 3f;
            }

            Color cF = config.getFertilityColor();
            Color cI = config.getImmunityColor();
            Color cR = config.getResilienceColor();

            int age = CellModel.getAge(cell);
            float ageRatio = MathUtils.clamp(age / (float) Math.max(1, config.getMaxLifespan()), 0f, 1f);
            float freshness = 1.0f - ageRatio * config.getAgeDarkening();

            float r = MathUtils.clamp((cF.r * wF + cI.r * wI + cR.r * wR) * freshness, 0f, 1f);
            float g = MathUtils.clamp((cF.g * wF + cI.g * wI + cR.g * wR) * freshness, 0f, 1f);
            float b = MathUtils.clamp((cF.b * wF + cI.b * wI + cR.b * wR) * freshness, 0f, 1f);

            TEMP_COLOR.set(r, g, b, 1f);
            renderer.setColor(TEMP_COLOR);
        }

        renderer.rect(x, y, size, size);
    }
}
