package game.life.model;

import com.badlogic.gdx.math.MathUtils;

public final class CellModel {
    public static final int ALIVE_BIT = 1;

    public static final int FERTILITY_SHIFT = 1;
    public static final int FERTILITY_MASK = 0x3F << FERTILITY_SHIFT;   // биты 1-6: скорость размножения (0..6)

    public static final int IMMUNITY_SHIFT = 7;
    public static final int IMMUNITY_MASK = 0x3F << IMMUNITY_SHIFT;     // биты 7-12: иммунитет к вирусу (0..6)

    public static final int RESILIENCE_SHIFT = 13;
    public static final int RESILIENCE_MASK = 0x3F << RESILIENCE_SHIFT; // биты 13-18: устойчивость и срок жизни (0..6)

    public static final int GENOME_MASK = FERTILITY_MASK | IMMUNITY_MASK | RESILIENCE_MASK;

    public static final int AGE_SHIFT = 20;
    public static final int MAX_AGE = 255;
    public static final int AGE_MASK = MAX_AGE << AGE_SHIFT;            // биты 20-27

    public static final int VIRUS_SHIFT = 28;
    public static final int MAX_VIRUS_TIMER = 15;
    public static final int VIRUS_MASK = MAX_VIRUS_TIMER << VIRUS_SHIFT;

    private static final int DEFAULT_GENOME = (0b001111 << FERTILITY_SHIFT) | (0b000001 << IMMUNITY_SHIFT)
        | (0b000011 << RESILIENCE_SHIFT);

    private CellModel() {}

    public static int createDefault(boolean alive) {
        return alive ? (DEFAULT_GENOME | ALIVE_BIT) : DEFAULT_GENOME;
    }

    public static int createMutatedDefault(boolean alive, int mutationCount) {
        int cell = createDefault(alive);
        for (int i = 0; i < mutationCount; i++) {
            int randomBit = 1 + MathUtils.random(17);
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
        return cell & ~(ALIVE_BIT | AGE_MASK | VIRUS_MASK);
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

    public static int getFertility(int cell) {
        return Integer.bitCount(cell & FERTILITY_MASK);
    }

    public static int getImmunity(int cell) {
        return Integer.bitCount(cell & IMMUNITY_MASK);
    }

    public static int getResilience(int cell) {
        return Integer.bitCount(cell & RESILIENCE_MASK);
    }

    public static int getEffectiveMaxAge(int cell, int baseMaxLifespan, int metabolicCostFactor) {
        int fertility = getFertility(cell);
        int immunity = getImmunity(cell);
        int resilience = getResilience(cell);

        int bonus = resilience * 4;
        int cost = (fertility + immunity) * metabolicCostFactor;
        return Math.max(5, baseMaxLifespan + bonus - cost);
    }

    public static boolean isTooOld(int cell, EvolutionConfig config) {
        return getAge(cell) >= getEffectiveMaxAge(cell, config.getMaxLifespan(), config.getMetabolicCost());
    }

    public static boolean canSurvive(int cell, int neighbours, EvolutionConfig config) {
        if (neighbours < 2 || neighbours > 4) {
            return false;
        }
        if (neighbours == 2 || neighbours == 3) {
            return true;
        }
        int resilience = getResilience(cell);
        if (resilience < 3) {
            return false;
        }
        float baseChance = 0.35f + (resilience - 3) * 0.20f;
        return MathUtils.randomBoolean(baseChance * config.getCrowdSurvivalFactor());
    }

    public static boolean canBirthWithFertility(int avgFertility, int healthyNeighbours, EvolutionConfig config) {
        if (healthyNeighbours == 3) {
            float chance = 0.55f + (avgFertility / 6f) * 0.40f;
            return MathUtils.randomBoolean(chance);
        }
        if (healthyNeighbours == 2 && avgFertility >= 4) {
            float scale = (avgFertility - 3) / 3f;
            return MathUtils.randomBoolean(config.getTwoNeighbourBirthChance() * scale);
        }
        if (healthyNeighbours == 4 && avgFertility >= 5) {
            return MathUtils.randomBoolean(0.15f * config.getCrowdSurvivalFactor());
        }
        return false;
    }

    public static float getInfectionResistance(int cell) {
        int immunity = getImmunity(cell);
        return 1.0f - (immunity / 6f) * 0.85f;
    }

    public static int getVirusTimer(int cell) {
        return (cell >>> VIRUS_SHIFT) & MAX_VIRUS_TIMER;
    }

    public static boolean isInfected(int cell) {
        return isAlive(cell) && getVirusTimer(cell) > 0;
    }

    public static int infect(int cell, int duration) {
        if (!isAlive(cell)) return cell;
        int clamped = MathUtils.clamp(duration, 1, MAX_VIRUS_TIMER);
        return (cell & ~VIRUS_MASK) | (clamped << VIRUS_SHIFT);
    }

    public static int tickVirus(int cell) {
        int timer = getVirusTimer(cell);
        if (timer <= 1) {
            return setAlive(cell, false);
        }
        return (cell & ~VIRUS_MASK) | ((timer - 1) << VIRUS_SHIFT);
    }

    public static int createCustom(boolean alive, int fertility, int immunity, int resilience, int virusDuration) {
        int f = MathUtils.clamp(fertility, 0, 6);
        int i = MathUtils.clamp(immunity, 0, 6);
        int r = MathUtils.clamp(resilience, 0, 6);

        int fMask = (f == 0) ? 0 : ((1 << f) - 1);
        int iMask = (i == 0) ? 0 : ((1 << i) - 1);
        int rMask = (r == 0) ? 0 : ((1 << r) - 1);

        int cell = (fMask << FERTILITY_SHIFT) | (iMask << IMMUNITY_SHIFT) | (rMask << RESILIENCE_SHIFT);

        if (alive) {
            cell |= ALIVE_BIT;
            if (virusDuration > 0) {
                cell = infect(cell, virusDuration);
            }
        }
        return cell;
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
            int randomBit = 1 + MathUtils.random(17);
            childGenome ^= (1 << randomBit);
        }

        return ALIVE_BIT | (childGenome & GENOME_MASK);
    }
}
