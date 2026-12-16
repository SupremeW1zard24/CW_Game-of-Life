package game.life.model;

import com.badlogic.gdx.math.MathUtils;

public class EvolutionConfig {
    public static final int DEFAULT_GRID_WIDTH = 1000;
    public static final int DEFAULT_GRID_HEIGHT = 700;
    public static final int MIN_GRID_SIZE = 20;
    public static final int MAX_GRID_SIZE = 2000;
    public static final int DEFAULT_MAX_GENETIC_DISTANCE = 4;
    public static final float DEFAULT_BASE_MUTATION_CHANCE = 0.02f;
    public static final float DEFAULT_STRESS_MUTATION_CHANCE = 0.08f;
    public static final boolean DEFAULT_STRICT_BARRIER = false;
    public static final float DEFAULT_INITIAL_DENSITY = 0.10f;
    public static final float DEFAULT_INITIAL_MUTANT_RATIO = 0.01f;
    public static final int DEFAULT_MAX_LIFESPAN = 25;
    public static final int DEFAULT_MIN_GENETIC_DISTANCE = 1;

    private int gridWidth;
    private int gridHeight;
    private int maxGeneticDistance;        // 0-18: порог совместимости видов (расстояние Хэмминга)
    private float baseMutationChance;     // 0.0-1.0: шанс мутации при обычном скрещивании
    private float stressMutationChance;   // 0.0-1.0: шанс мутации при единоличном делении, если нет партнёра
    private boolean strictBarrier;        // true = запрет рождения при отсутствии совместимого соседа
    private float initialDensity;         // 0.0-1.0: плотность заполнения поля при старте
    private float initialMutantRatio;     // 0.0-1.0: доля клеток с мутировавшим геномом при старте
    private int maxLifespan;
    private int minGeneticDistance;        // 0-18: минимальное отличие геномов для скрещивания

    public EvolutionConfig() {
        resetToDefaults();
    }

    public int getGridWidth() {
        return gridWidth;
    }

    public void setGridWidth(int gridWidth) {
        this.gridWidth = MathUtils.clamp(gridWidth, MIN_GRID_SIZE, MAX_GRID_SIZE);
    }

    public int getGridHeight() {
        return gridHeight;
    }

    public void setGridHeight(int gridHeight) {
        this.gridHeight = MathUtils.clamp(gridHeight, MIN_GRID_SIZE, MAX_GRID_SIZE);
    }

    public void resetToDefaults() {
        this.gridWidth = DEFAULT_GRID_WIDTH;
        this.gridHeight = DEFAULT_GRID_HEIGHT;
        this.maxGeneticDistance = DEFAULT_MAX_GENETIC_DISTANCE;
        this.minGeneticDistance = DEFAULT_MIN_GENETIC_DISTANCE;
        this.baseMutationChance = DEFAULT_BASE_MUTATION_CHANCE;
        this.stressMutationChance = DEFAULT_STRESS_MUTATION_CHANCE;
        this.strictBarrier = DEFAULT_STRICT_BARRIER;
        this.initialDensity = DEFAULT_INITIAL_DENSITY;
        this.initialMutantRatio = DEFAULT_INITIAL_MUTANT_RATIO;
        this.maxLifespan = DEFAULT_MAX_LIFESPAN;

    }

    public int getMaxGeneticDistance() {
        return maxGeneticDistance;
    }

    public int getMinGeneticDistance() {
        return minGeneticDistance;
    }

    public int getMaxLifespan() {
        return maxLifespan;
    }

    public void setMaxGeneticDistance(int maxGeneticDistance) {
        this.maxGeneticDistance = MathUtils.clamp(maxGeneticDistance, 0, 18);
    }

    public void setMinGeneticDistance(int minGeneticDistance) {
        this.minGeneticDistance = MathUtils.clamp(minGeneticDistance, 0, this.maxGeneticDistance);
    }

    public float getBaseMutationChance() {
        return baseMutationChance;
    }

    public void setMaxLifespan(int maxLifespan) {
        this.maxLifespan = MathUtils.clamp(maxLifespan, 5, CellModel.MAX_AGE);
    }

    public void setBaseMutationChance(float baseMutationChance) {
        this.baseMutationChance = MathUtils.clamp(baseMutationChance, 0f, 1f);
    }

    public float getStressMutationChance() {
        return stressMutationChance;
    }

    public void setStressMutationChance(float stressMutationChance) {
        this.stressMutationChance = MathUtils.clamp(stressMutationChance, 0f, 1f);
    }

    public boolean isStrictBarrier() {
        return strictBarrier;
    }

    public void setStrictBarrier(boolean strictBarrier) {
        this.strictBarrier = strictBarrier;
    }

    public float getInitialDensity() {
        return initialDensity;
    }

    public void setInitialDensity(float initialDensity) {
        this.initialDensity = MathUtils.clamp(initialDensity, 0f, 1f);
    }

    public float getInitialMutantRatio() {
        return initialMutantRatio;
    }

    public void setInitialMutantRatio(float initialMutantRatio) {
        this.initialMutantRatio = MathUtils.clamp(initialMutantRatio, 0f, 1f);
    }
}
