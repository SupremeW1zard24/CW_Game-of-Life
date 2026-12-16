package game.life.model;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.MathUtils;

public class EvolutionConfig {
    public static final int DEFAULT_GRID_WIDTH = 1000;
    public static final int DEFAULT_GRID_HEIGHT = 700;
    public static final int MIN_GRID_SIZE = 20;
    public static final int MAX_GRID_SIZE = 2000;
    public static final int DEFAULT_MIN_GENETIC_DISTANCE = 0;
    public static final int DEFAULT_MAX_GENETIC_DISTANCE = 4;
    public static final float DEFAULT_BASE_MUTATION_CHANCE = 0.01f;
    public static final float DEFAULT_STRESS_MUTATION_CHANCE = 0.08f;
    public static final boolean DEFAULT_STRICT_BARRIER = true;
    public static final float DEFAULT_INITIAL_MUTANT_RATIO = 0.01f;
    public static final int DEFAULT_MAX_LIFESPAN = 90;
    public static final int DEFAULT_MAX_LOCAL_POPULATION = 11;
    public static final float DEFAULT_TWO_NEIGHBOUR_BIRTH_CHANCE = 0.08f;
    public static final float DEFAULT_CROWD_SURVIVAL_FACTOR = 0.25f;
    public static final int DEFAULT_METABOLIC_COST = 5;
    public static final float DEFAULT_VIRUS_OUTBREAK_CHANCE = 0.00003f;
    public static final float DEFAULT_VIRUS_SPREAD_CHANCE = 0.55f;
    public static final int DEFAULT_VIRUS_DURATION = 3;
    public static final float DEFAULT_INITIAL_DENSITY = 0.08f;
    public static final int DEFAULT_CLUSTER_RADIUS = 10;
    public static final float DEFAULT_CLUSTER_LOCAL_DENSITY = 0.38f;
    public static final int MIN_CLUSTER_RADIUS = 1;
    public static final int MAX_CLUSTER_RADIUS = 30;
    public static final int DEFAULT_SIMULATION_SPEED = 5;
    public static final float DEFAULT_AGE_DARKENING = 0.45f;

    private int gridWidth;
    private int gridHeight;
    private int maxGeneticDistance;
    private float baseMutationChance;
    private float stressMutationChance;
    private boolean strictBarrier;
    private float initialDensity;
    private float initialMutantRatio;
    private int maxLifespan;
    private int minGeneticDistance;
    private int maxLocalPopulation;
    private float twoNeighbourBirthChance;
    private float crowdSurvivalFactor;
    private int metabolicCost;
    private float virusOutbreakChance;
    private int virusDuration;
    private int clusterRadius;
    private float clusterLocalDensity;
    private float virusSpreadChance;
    private int simulationSpeed;

    // Цвета фенотипов и вируса
    private final Color fertilityColor = new Color();
    private final Color immunityColor = new Color();
    private final Color resilienceColor = new Color();
    private final Color infectedColor = new Color();
    private float ageDarkening;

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
        this.maxLocalPopulation = DEFAULT_MAX_LOCAL_POPULATION;
        this.twoNeighbourBirthChance = DEFAULT_TWO_NEIGHBOUR_BIRTH_CHANCE;
        this.crowdSurvivalFactor = DEFAULT_CROWD_SURVIVAL_FACTOR;
        this.metabolicCost = DEFAULT_METABOLIC_COST;
        this.virusOutbreakChance = DEFAULT_VIRUS_OUTBREAK_CHANCE;
        this.virusDuration = DEFAULT_VIRUS_DURATION;
        this.clusterRadius = DEFAULT_CLUSTER_RADIUS;
        this.clusterLocalDensity = DEFAULT_CLUSTER_LOCAL_DENSITY;
        this.virusSpreadChance = DEFAULT_VIRUS_SPREAD_CHANCE;
        this.simulationSpeed = DEFAULT_SIMULATION_SPEED;
        this.ageDarkening = DEFAULT_AGE_DARKENING;
        applyBioLabPalette();
    }

    public void applyBioLabPalette() {
        fertilityColor.set(0.24f, 0.90f, 0.28f, 1f);   // Изумрудно-лаймовый (экспансия)
        immunityColor.set(0.08f, 0.65f, 0.95f, 1f);    // Бирюзово-голубой (иммунитет)
        resilienceColor.set(0.95f, 0.78f, 0.18f, 1f);  // Янтарно-золотой (выносливость)
        infectedColor.set(0.96f, 0.20f, 0.28f, 1f);    // Алый (вирус)
    }

    public void applyCyberNeonPalette() {
        fertilityColor.set(0.10f, 0.95f, 0.75f, 1f);   // Неоновый мятный
        immunityColor.set(0.55f, 0.25f, 0.98f, 1f);    // Ультрафиолет
        resilienceColor.set(0.98f, 0.45f, 0.85f, 1f);  // Неоново-розовый
        infectedColor.set(1.00f, 0.18f, 0.10f, 1f);    // Лазерный красный
    }

    public void applyThermalPalette() {
        fertilityColor.set(0.98f, 0.88f, 0.20f, 1f);   // Ярко-жёлтый
        immunityColor.set(0.20f, 0.45f, 0.95f, 1f);    // Холодный синий
        resilienceColor.set(0.95f, 0.48f, 0.10f, 1f);  // Оранжевый
        infectedColor.set(0.95f, 0.10f, 0.35f, 1f);    // Малиновый
    }

    public void applyMonochromePalette() {
        fertilityColor.set(0.75f, 0.95f, 0.80f, 1f);   // Светло-зелёный
        immunityColor.set(0.20f, 0.55f, 0.35f, 1f);    // Глубокий хвойный
        resilienceColor.set(0.45f, 0.80f, 0.55f, 1f);  // Классический изумрудный
        infectedColor.set(0.95f, 0.22f, 0.22f, 1f);    // Красный индикатор
    }

    public Color getFertilityColor() {
        return fertilityColor;
    }

    public Color getImmunityColor() {
        return immunityColor;
    }

    public Color getResilienceColor() {
        return resilienceColor;
    }

    public Color getInfectedColor() {
        return infectedColor;
    }

    public float getAgeDarkening() {
        return ageDarkening;
    }

    public void setAgeDarkening(float ageDarkening) {
        this.ageDarkening = MathUtils.clamp(ageDarkening, 0f, 0.85f);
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

    public int getMaxLocalPopulation() {
        return maxLocalPopulation;
    }

    public void setMaxLocalPopulation(int maxLocalPopulation) {
        this.maxLocalPopulation = MathUtils.clamp(maxLocalPopulation, 4, 24);
    }

    public float getTwoNeighbourBirthChance() {
        return twoNeighbourBirthChance;
    }

    public void setTwoNeighbourBirthChance(float twoNeighbourBirthChance) {
        this.twoNeighbourBirthChance = MathUtils.clamp(twoNeighbourBirthChance, 0f, 1f);
    }

    public float getCrowdSurvivalFactor() {
        return crowdSurvivalFactor;
    }

    public void setCrowdSurvivalFactor(float crowdSurvivalFactor) {
        this.crowdSurvivalFactor = MathUtils.clamp(crowdSurvivalFactor, 0f, 1f);
    }

    public int getMetabolicCost() {
        return metabolicCost;
    }

    public void setMetabolicCost(int metabolicCost) {
        this.metabolicCost = MathUtils.clamp(metabolicCost, 1, 12);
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

    public int getClusterRadius() {
        return clusterRadius;
    }

    public void setClusterRadius(int clusterRadius) {
        this.clusterRadius = MathUtils.clamp(clusterRadius, MIN_CLUSTER_RADIUS, MAX_CLUSTER_RADIUS);
    }

    public float getClusterLocalDensity() {
        return clusterLocalDensity;
    }

    public void setClusterLocalDensity(float clusterLocalDensity) {
        this.clusterLocalDensity = MathUtils.clamp(clusterLocalDensity, 0.05f, 1f);
    }

    public float getVirusOutbreakChance() {
        return virusOutbreakChance;
    }

    public void setVirusOutbreakChance(float virusOutbreakChance) {
        this.virusOutbreakChance = MathUtils.clamp(virusOutbreakChance, 0f, 1f);
    }

    public int getVirusDuration() {
        return virusDuration;
    }

    public void setVirusDuration(int virusDuration) {
        this.virusDuration = MathUtils.clamp(virusDuration, 1, CellModel.MAX_VIRUS_TIMER);
    }

    public float getVirusSpreadChance() {
        return virusSpreadChance;
    }

    public void setVirusSpreadChance(float virusSpreadChance) {
        this.virusSpreadChance = MathUtils.clamp(virusSpreadChance, 0f, 1f);
    }

    public int getSimulationSpeed() {
        return simulationSpeed;
    }

    public void setSimulationSpeed(int simulationSpeed) {
        this.simulationSpeed = MathUtils.clamp(simulationSpeed, 1, 60);
    }
}
