package game.life.model;

import com.badlogic.gdx.math.MathUtils;

public final class CellModel {
    public static final int ALIVE_BIT = 1;

    public static final int SURVIVAL_SHIFT = 1;
    public static final int SURVIVAL_MASK = 0x1FF << SURVIVAL_SHIFT; // биты 1-9

    public static final int BIRTH_SHIFT = 10;
    public static final int BIRTH_MASK = 0x1FF << BIRTH_SHIFT;       // биты 10-18

    public static final int GENOME_MASK = SURVIVAL_MASK | BIRTH_MASK; // биты 1-18

    public static final int AGE_SHIFT = 20;
    public static final int MAX_AGE = 255;
    public static final int AGE_MASK = MAX_AGE << AGE_SHIFT;         // биты 20-27

    private static final int DEFAULT_SURVIVAL_BITS = (1 << 2) | (1 << 3); // S23
    private static final int DEFAULT_BIRTH_BITS = (1 << 3);

    private static final int MUTABLE_BIRTH_MASK = 0x1F8 << BIRTH_SHIFT; // биты 3..8 в блоке рождения
    private CellModel() {}

    public static int createDefault(boolean alive) {
       int cell = (DEFAULT_SURVIVAL_BITS << SURVIVAL_SHIFT) | (DEFAULT_BIRTH_BITS << BIRTH_SHIFT);
       return alive ? (cell | ALIVE_BIT) : cell;
    }

    private static int randomMutableBitPosition() {
        int slot = MathUtils.random(14);
        if (slot < 9) {
            return SURVIVAL_SHIFT + slot;
        }
        return BIRTH_SHIFT + 3 + (slot - 9);
    }

    public static int createMutatedDefault(boolean alive, int mutationCount) {
        int cell = createDefault(alive);
        for (int i = 0; i < mutationCount; i++) {
            int randomBit = randomMutableBitPosition();
            cell ^= (1 << randomBit);
        }
        return cell;
    }

    public static boolean isAlive(int cell) {
        return (cell & ALIVE_BIT) != 0;
    }

    public static int setAlive(int cell, boolean alive) {
        if (alive) {
            return cell | ALIVE_BIT;
        }
        return cell & ~(ALIVE_BIT | AGE_MASK);
    }

    public static int getAge(int cell) {
        return (cell >>> AGE_SHIFT) & MAX_AGE;
    }

    public static int incrementAge(int cell) {
        int age = getAge(cell);
        if (age < MAX_AGE) {
            age++;
        }
        return (cell & ~AGE_MASK) | (age << AGE_SHIFT);
    }

    public static boolean canSurvive(int cell, int neighbours) {
        if (neighbours < 0 || neighbours > 8) {
            return false;
        }
        return (cell & (1 << (SURVIVAL_SHIFT + neighbours))) != 0;
    }

    public static boolean canBeBirth(int cell, int neighbours) {
        if (neighbours < 0 || neighbours > 8) {
            return false;
        }
        return (cell & (1 << (BIRTH_SHIFT + neighbours))) != 0;
    }

    public static boolean isTooOld(int cell, int baseMaxLifespan) {
        int genomeBits = Integer.bitCount(cell & GENOME_MASK);
        int extraGenes = Math.max(0, genomeBits - 3);
        int effectiveMaxAge = Math.max(5, baseMaxLifespan - extraGenes * 6);
        return getAge(cell) >= effectiveMaxAge;
    }

    public static int evolveFromNeighbours(int[] neighbours, int count, EvolutionConfig config) {
        if (config == null) {
            config = new EvolutionConfig();
        }

        if (count < 2) {
            return createDefault(false);
        }

        int indexA = MathUtils.random(count - 1);
        int parentA = neighbours[indexA];

        int parentB = 0;
        boolean partnerFound = false;

        int startOffset = MathUtils.random(count - 1);
        int minDist = config.getMinGeneticDistance();
        int maxDist = config.getMaxGeneticDistance();

        for (int i = 0; i < count; i++) {
            int idx = (startOffset + i) % count;
            if (idx == indexA) continue;

            int candidate = neighbours[idx];
            int distance = Integer.bitCount((parentA ^ candidate) & GENOME_MASK);

            if (distance >= minDist && distance <= maxDist) {
                parentB = candidate;
                partnerFound = true;
                break;
            }
        }

        int childGenome;
        float mutationChance;

        if (partnerFound) {
            int weightA = getAge(parentA) + 2;
            int weightB = getAge(parentB) + 2;
            float probA = (float) weightA / (weightA + weightB);

            int sharedGenes = (parentA & parentB) & GENOME_MASK;
            int diffGenes = (parentA ^ parentB) & GENOME_MASK;

            int resolvedDiffs = 0;
            int tempDiff = diffGenes;

            while (tempDiff != 0) {
                int lowestBit = tempDiff & -tempDiff;
                int chosenParent = MathUtils.randomBoolean(probA) ? parentA : parentB;
                resolvedDiffs |= (chosenParent & lowestBit);
                tempDiff ^= lowestBit;
            }

            childGenome = sharedGenes | resolvedDiffs;
            mutationChance = config.getBaseMutationChance();
        } else {
            if (config.isStrictBarrier()) {
                return createDefault(false);
            }
            childGenome = parentA & GENOME_MASK;
            mutationChance = config.getStressMutationChance();
        }

        if (MathUtils.randomBoolean(mutationChance)) {
            int randomBit = randomMutableBitPosition();
            childGenome ^= (1 << randomBit);
        }

        int maxActiveGenes = 4;
        while (Integer.bitCount(childGenome) > maxActiveGenes) {
            int randomBit = SURVIVAL_SHIFT + MathUtils.random(17);
            childGenome &= ~(1 << randomBit);
        }

        return ALIVE_BIT | childGenome;
    }
}
