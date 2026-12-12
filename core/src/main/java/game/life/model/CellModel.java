package game.life.model;

import com.badlogic.gdx.math.MathUtils;

public class CellModel {
    public static final int DEFAULT_SURVIVAL_MASK = (1 << 2) | (1 << 3);
    public static final int DEFAULT_BIRTH_MASK = (1 << 3);
    public static final int GENOME_MASK = 0x1FF;

    private boolean isAlive;
    private boolean canReproduce;
    private int survivalGenomeMask;
    private int birthGenomeMask;

    public CellModel(boolean isAlive, boolean canReproduce, int survivalGenomeMask, int birthGenomeMask){
        this.isAlive = isAlive;
        this.canReproduce = canReproduce;
        this.survivalGenomeMask = survivalGenomeMask & GENOME_MASK;
        this.birthGenomeMask = birthGenomeMask & GENOME_MASK;
    }

    public CellModel(boolean isAlive) {
        this(isAlive, true, DEFAULT_SURVIVAL_MASK, DEFAULT_BIRTH_MASK);
    }

    public void copyFrom(CellModel other){
        this.isAlive = other.isAlive;
        this.canReproduce = other.canReproduce;
        this.survivalGenomeMask = other.survivalGenomeMask;
        this.birthGenomeMask = other.birthGenomeMask;
    }

    public void inheritFrom(CellModel parentA, CellModel parentB) {
        int survivalDiff = parentA.survivalGenomeMask ^ parentB.survivalGenomeMask;
        this.survivalGenomeMask = (parentA.survivalGenomeMask ^ (survivalDiff & MathUtils.random(GENOME_MASK))) & GENOME_MASK;

        int birthDiff = parentA.birthGenomeMask ^ parentB.birthGenomeMask;
        this.birthGenomeMask = (parentA.birthGenomeMask ^ (birthDiff & MathUtils.random(GENOME_MASK))) & GENOME_MASK;

        this.isAlive = true;
        this.canReproduce = true;
    }

    public boolean canSurvive(int aliveNeighboursCount) {
        return (survivalGenomeMask & (1 << aliveNeighboursCount)) != 0;
    }

    public boolean canBeBirth(int aliveNeighboursCount) {
        return (birthGenomeMask & (1 << aliveNeighboursCount)) != 0;
    }

    public void setAlive(boolean isAlive){
        this.isAlive = isAlive;
    }

    public boolean isAlive() {
        return isAlive;
    }


}
