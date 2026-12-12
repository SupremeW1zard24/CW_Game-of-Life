package game.life.model;

import com.badlogic.gdx.math.MathUtils;

public class CellModel {
    public static final int ALIVE = 1;
    public static final int CAN_REPRODUCE = 1 << 1;

    public static final int SURVIVAL_SHIFT = 2;
    public static final int BIRTH_SHIFT = 11;

    public static final int DEFAULT_SURVIVAL_MASK = ((1 << 2) | (1 << 3)) << SURVIVAL_SHIFT;
    public static final int DEFAULT_BIRTH_MASK = (1 << 3) << BIRTH_SHIFT;
    public static final int GENOME_MASK = 0x3FFFF << SURVIVAL_SHIFT;

    private CellModel() {}

    public static int createDefault(boolean isAlive) {
        return DEFAULT_SURVIVAL_MASK | DEFAULT_BIRTH_MASK | CAN_REPRODUCE | (isAlive ? ALIVE : 0);
    }

    public static int inheritFrom(int parentA, int parentB) {
        int diff = (parentA ^ parentB) & GENOME_MASK;
        int randomMask = MathUtils.random(0x3FFFF) << SURVIVAL_SHIFT;
        int childDna = (parentA ^ (diff & randomMask)) & GENOME_MASK;
        return childDna | CAN_REPRODUCE | ALIVE;
    }

    public static boolean canSurvive(int cell, int aliveNeighboursCount) {
        return (cell & (1 << (SURVIVAL_SHIFT + aliveNeighboursCount))) != 0;
    }

    public static boolean canBeBirth(int cell, int aliveNeighboursCount) {
        return (cell & (1 << (BIRTH_SHIFT + aliveNeighboursCount))) != 0;
    }

    public static int setAlive(int cell, boolean alive){
        return alive ? (cell | ALIVE) : (cell & ~ALIVE);
    }

    public static boolean isAlive(int cell) {
        return (cell & ALIVE) != 0;
    }


}
