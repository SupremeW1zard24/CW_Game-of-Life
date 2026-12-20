package game.life.model;

import com.badlogic.gdx.math.MathUtils;

public final class GridModel {
    private int width;
    private int height;
    private int[] currentGrid;
    private int[] nextGrid;
    private boolean hasInfectedNeighbour;
    private int healthyNeighboursCount;
    private boolean suppressSporesAfterClear = false;

    private final EvolutionConfig config;
    private final int[] aliveNeighboursBuffer = new int[8];

    public GridModel(EvolutionConfig config) {
        this(
            (config != null ? config : new EvolutionConfig()).getGridWidth(),
            (config != null ? config : new EvolutionConfig()).getGridHeight(),
            config
        );
    }

    public GridModel(int width, int height) {
        this(width, height, new EvolutionConfig());
    }

    public GridModel(int width, int height, EvolutionConfig config) {
        if (width <= 0 || height <= 0) {
            throw new IllegalArgumentException("Grid dimensions must be positive: " + width + "x" + height);
        }
        this.width = width;
        this.height = height;
        this.config = (config != null) ? config : new EvolutionConfig();
        this.currentGrid = new int[width * height];
        this.nextGrid = new int[width * height];
        randomize();
    }

    public void randomize() {
        clear();
        suppressSporesAfterClear = false;

        float density = config.getInitialDensity();
        if (density <= 0f) {
            return;
        }

        float mutantRatio = config.getInitialMutantRatio();
        int clusterRadius = config.getClusterRadius();
        float localDensity = config.getClusterLocalDensity();

        double clusterArea = Math.PI * clusterRadius * clusterRadius;
        int totalCells = width * height;
        int clusterCount = Math.max(1, (int) Math.round((totalCells * density) / (clusterArea * localDensity)));

        int maxCenterX = Math.max(clusterRadius, width - 1 - clusterRadius);
        int maxCenterY = Math.max(clusterRadius, height - 1 - clusterRadius);
        int radiusSq = clusterRadius * clusterRadius;

        for (int c = 0; c < clusterCount; c++) {
            int centerX = (clusterRadius <= maxCenterX)
                ? MathUtils.random(clusterRadius, maxCenterX) : width / 2;
            int centerY = (clusterRadius <= maxCenterY)
                ? MathUtils.random(clusterRadius, maxCenterY) : height / 2;

            for (int dy = -clusterRadius; dy <= clusterRadius; dy++) {
                int ny = centerY + dy;
                if (ny < 0 || ny >= height) {
                    continue;
                }

                for (int dx = -clusterRadius; dx <= clusterRadius; dx++) {
                    if (dx * dx + dy * dy > radiusSq) {
                        continue;
                    }

                    int nx = centerX + dx;
                    if (nx < 0 || nx >= width) {
                        continue;
                    }

                    if (MathUtils.randomBoolean(localDensity)) {
                        int idx = ny * width + nx;
                        if (MathUtils.randomBoolean(mutantRatio)) {
                            currentGrid[idx] = CellModel.createMutatedDefault(true, MathUtils.random(1, 3));
                        } else {
                            currentGrid[idx] = CellModel.createDefault(true);
                        }
                    }
                }
            }
        }
    }

    private int countLocalNeighbours(int x, int y) {
        int count = 0;
        int minY = Math.max(0, y - 2);
        int maxY = Math.min(height - 1, y + 2);
        int minX = Math.max(0, x - 2);
        int maxX = Math.min(width - 1, x + 2);

        for (int ny = minY; ny <= maxY; ny++) {
            int rowOffset = ny * width;
            for (int nx = minX; nx <= maxX; nx++) {
                if (nx == x && ny == y) {
                    continue;
                }
                if (CellModel.isAlive(currentGrid[rowOffset + nx])) {
                    count++;
                }
            }
        }
        return count;
    }

    public void setCellAt(int x, int y, int cell) {
        int idx = indexOf(x, y);
        currentGrid[idx] = cell;
        if (CellModel.isAlive(cell)) {
            suppressSporesAfterClear = false;
        }
    }

    public void clear() {
        for (int i = 0; i < currentGrid.length; i++) {
            currentGrid[i] = CellModel.createDefault(false);
            nextGrid[i] = CellModel.createDefault(false);
        }
        suppressSporesAfterClear = true;
    }

    private int collectAliveNeighbours(int x, int y) {
        int totalCount = 0;
        healthyNeighboursCount = 0;
        hasInfectedNeighbour = false;

        int minY = Math.max(0, y - 1);
        int maxY = Math.min(height - 1, y + 1);
        int minX = Math.max(0, x - 1);
        int maxX = Math.min(width - 1, x + 1);

        for (int ny = minY; ny <= maxY; ny++) {
            int rowOffset = ny * width;
            for (int nx = minX; nx <= maxX; nx++) {
                if (nx == x && ny == y) {
                    continue;
                }
                int neighbour = currentGrid[rowOffset + nx];
                if (CellModel.isAlive(neighbour)) {
                    totalCount++;
                    if (CellModel.isInfected(neighbour)) {
                        hasInfectedNeighbour = true;
                    } else {
                        aliveNeighboursBuffer[healthyNeighboursCount++] = neighbour;
                    }
                }
            }
        }
        return totalCount;
    }

    private boolean canBeBornFromNeighbours(int healthyCount) {
        if (healthyCount < 2) {
            return false;
        }
        int totalFertility = 0;
        for (int i = 0; i < healthyCount; i++) {
            totalFertility += CellModel.getFertility(aliveNeighboursBuffer[i]);
        }
        int avgFertility = Math.round((float) totalFertility / healthyCount);
        return CellModel.canBirthWithFertility(avgFertility, healthyCount, config);
    }

    private int indexOf(int x, int y) {
        if (x < 0 || x >= width || y < 0 || y >= height) {
            throw new IndexOutOfBoundsException("Cell coordinates out of bounds: (" + x + ", " + y + ") for grid "
                + width + "x" + height);
        }
        return y * width + x;
    }

    public void resize(int newWidth, int newHeight) {
        if (newWidth <= 0 || newHeight <= 0 || (newWidth == width && newHeight == height)) {
            return;
        }

        int[] newCurrent = new int[newWidth * newHeight];
        int[] newNext = new int[newWidth * newHeight];

        for (int i = 0; i < newCurrent.length; i++) {
            newCurrent[i] = CellModel.createDefault(false);
            newNext[i] = CellModel.createDefault(false);
        }

        int offsetX = (newWidth - width) / 2;
        int offsetY = (newHeight - height) / 2;

        for (int y = 0; y < height; y++) {
            int ny = y + offsetY;
            if (ny < 0 || ny >= newHeight) {
                continue;
            }

            for (int x = 0; x < width; x++) {
                int nx = x + offsetX;
                if (nx < 0 || nx >= newWidth) {
                    continue;
                }

                newCurrent[ny * newWidth + nx] = currentGrid[y * width + x];
            }
        }

        this.width = newWidth;
        this.height = newHeight;
        this.currentGrid = newCurrent;
        this.nextGrid = newNext;
    }

    public void triggerViralOutbreak(int radius) {
        int[] center = findRandomLiveArea();
        triggerViralOutbreak(center[0], center[1], radius);
    }

    public void triggerMeteorStrike(int radius) {
        int[] center = findRandomLiveArea();
        triggerMeteorStrike(center[0], center[1], radius);
    }

    public void triggerRadiationSurge(int radius) {
        int[] center = findRandomLiveArea();
        triggerRadiationSurge(center[0], center[1], radius);
    }

    public void triggerAgingWave(int radius, int agePenalty) {
        int[] center = findRandomLiveArea();
        triggerAgingWave(center[0], center[1], radius, agePenalty);
    }

    public void triggerViralOutbreak(int cx, int cy, int radius) {
        int rSq = radius * radius;
        int duration = Math.max(3, config.getVirusDuration() + 1);

        for (int dy = -radius; dy <= radius; dy++) {
            int ny = cy + dy;
            if (ny < 0 || ny >= height) continue;
            for (int dx = -radius; dx <= radius; dx++) {
                if (dx * dx + dy * dy > rSq) continue;
                int nx = cx + dx;
                if (nx < 0 || nx >= width) continue;

                int idx = ny * width + nx;
                if (CellModel.isAlive(currentGrid[idx]) && MathUtils.randomBoolean(0.85f)) {
                    currentGrid[idx] = CellModel.infect(currentGrid[idx], duration);
                }
            }
        }
    }

    public void triggerMeteorStrike(int cx, int cy, int radius) {
        int rSq = radius * radius;

        for (int dy = -radius; dy <= radius; dy++) {
            int ny = cy + dy;
            if (ny < 0 || ny >= height) continue;
            for (int dx = -radius; dx <= radius; dx++) {
                if (dx * dx + dy * dy > rSq) continue;
                int nx = cx + dx;
                if (nx < 0 || nx >= width) continue;

                int idx = ny * width + nx;
                currentGrid[idx] = CellModel.setAlive(currentGrid[idx], false);
            }
        }
    }

    public void triggerRadiationSurge(int cx, int cy, int radius) {
        int rSq = radius * radius;

        for (int dy = -radius; dy <= radius; dy++) {
            int ny = cy + dy;
            if (ny < 0 || ny >= height) continue;
            for (int dx = -radius; dx <= radius; dx++) {
                if (dx * dx + dy * dy > rSq) continue;
                int nx = cx + dx;
                if (nx < 0 || nx >= width) continue;

                int idx = ny * width + nx;
                int cell = currentGrid[idx];
                if (CellModel.isAlive(cell)) {
                    for (int bit = 1; bit <= 18; bit++) {
                        if (MathUtils.randomBoolean(0.30f)) {
                            cell ^= (1 << bit);
                        }
                    }
                    currentGrid[idx] = cell;
                }
            }
        }
    }

    public void triggerAgingWave(int cx, int cy, int radius, int agePenalty) {
        int rSq = radius * radius;

        for (int dy = -radius; dy <= radius; dy++) {
            int ny = cy + dy;
            if (ny < 0 || ny >= height) continue;
            for (int dx = -radius; dx <= radius; dx++) {
                if (dx * dx + dy * dy > rSq) continue;
                int nx = cx + dx;
                if (nx < 0 || nx >= width) continue;

                int idx = ny * width + nx;
                int cell = currentGrid[idx];
                if (CellModel.isAlive(cell)) {
                    for (int i = 0; i < agePenalty; i++) {
                        cell = CellModel.incrementAge(cell);
                    }
                    currentGrid[idx] = cell;
                }
            }
        }
    }

    private int[] findRandomLiveArea() {
        for (int attempt = 0; attempt < 40; attempt++) {
            int rx = MathUtils.random(0, width - 1);
            int ry = MathUtils.random(0, height - 1);
            if (CellModel.isAlive(currentGrid[ry * width + rx])) {
                return new int[]{rx, ry};
            }
        }
        return new int[]{width / 2, height / 2};
    }

    public void update() {
        float outbreakChance = config.getVirusOutbreakChance();
        float spreadChance = config.getVirusSpreadChance();
        int virusDuration = config.getVirusDuration();
        int aliveTotal = 0;

        for (int y = 0; y < height; y++) {
            int rowOffset = y * width;

            for (int x = 0; x < width; x++) {
                int index = rowOffset + x;
                int currentCell = currentGrid[index];
                int aliveCount = collectAliveNeighbours(x, y);
                int localPop = countLocalNeighbours(x, y);

                if (CellModel.isAlive(currentCell)) {
                    if (CellModel.isInfected(currentCell)) {
                        int nextCell = CellModel.tickVirus(currentCell);
                        nextGrid[index] = nextCell;
                        if (CellModel.isAlive(nextCell)) {
                            aliveTotal++;
                        }
                    } else {
                        boolean survives = !CellModel.isTooOld(currentCell, config)
                            && CellModel.canSurvive(currentCell, aliveCount, config);

                        if (survives) {
                            int agedCell = CellModel.incrementAge(currentCell);
                            float resistance = CellModel.getInfectionResistance(agedCell);

                            if (hasInfectedNeighbour) {
                                float baseSpread = (localPop >= 7) ? 0.85f : spreadChance;
                                float effectiveSpread = baseSpread * resistance;
                                nextGrid[index] = MathUtils.randomBoolean(effectiveSpread)
                                    ? CellModel.infect(agedCell, virusDuration)
                                    : agedCell;
                            } else {
                                float effectiveOutbreak = (localPop >= 9)
                                    ? outbreakChance * 250f * resistance
                                    : 0f;
                                nextGrid[index] = (effectiveOutbreak > 0f && MathUtils.randomBoolean(effectiveOutbreak))
                                    ? CellModel.infect(agedCell, virusDuration)
                                    : agedCell;
                            }
                            aliveTotal++;
                        } else {
                            nextGrid[index] = CellModel.setAlive(currentCell, false);
                        }
                    }
                } else {
                    if (healthyNeighboursCount >= 2
                        && localPop <= config.getMaxLocalPopulation()
                        && canBeBornFromNeighbours(healthyNeighboursCount)) {
                        int child = CellModel.evolveFromNeighbours(aliveNeighboursBuffer, healthyNeighboursCount, config);
                        nextGrid[index] = child;
                        if (CellModel.isAlive(child)) {
                            aliveTotal++;
                        }
                    } else {
                        nextGrid[index] = CellModel.setAlive(currentCell, false);
                    }
                }
            }
        }

        int[] temp = currentGrid;
        currentGrid = nextGrid;
        nextGrid = temp;

        int minPopulation = Math.max(20, (int) (width * height * 0.003f));
        if (config.isAutoSporesEnabled() && !suppressSporesAfterClear && aliveTotal < minPopulation) {
            seedSpores(4);
        }
    }

    private void seedSpores(int clusters) {
        int radius = 3;
        for (int c = 0; c < clusters; c++) {
            int cx = MathUtils.random(radius, Math.max(radius, width - 1 - radius));
            int cy = MathUtils.random(radius, Math.max(radius, height - 1 - radius));
            for (int dy = -radius; dy <= radius; dy++) {
                for (int dx = -radius; dx <= radius; dx++) {
                    if (dx * dx + dy * dy <= radius * radius && MathUtils.randomBoolean(0.45f)) {
                        int idx = (cy + dy) * width + (cx + dx);
                        currentGrid[idx] = CellModel.createMutatedDefault(true, MathUtils.random(1, 4));
                    }
                }
            }
        }
    }

    public int getCurrentAt(int x, int y) {
        return currentGrid[indexOf(x, y)];
    }

    public boolean isAliveAt(int x, int y) {
        return CellModel.isAlive(currentGrid[indexOf(x, y)]);
    }

    public void setAliveAt(int x, int y, boolean alive) {
        int idx = indexOf(x, y);
        currentGrid[idx] = CellModel.setAlive(currentGrid[idx], alive);
        if (alive) {
            suppressSporesAfterClear = false;
        }
    }

    public int getWidth() {
        return this.width;
    }

    public int getHeight() {
        return this.height;
    }

    public EvolutionConfig getConfig() {
        return config;
    }

    public int[] getCurrentGridCopy() {
        int[] copy = new int[currentGrid.length];
        System.arraycopy(currentGrid, 0, copy, 0, currentGrid.length);
        return copy;
    }

    public boolean isSuppressSporesAfterClear() {
        return suppressSporesAfterClear;
    }

    public void loadState(int newWidth, int newHeight, int[] loadedCells, boolean suppressSpores) {
        if (newWidth <= 0 || newHeight <= 0 || loadedCells == null || loadedCells.length != newWidth * newHeight) {
            throw new IllegalArgumentException("Invalid grid state");
        }
        this.width = newWidth;
        this.height = newHeight;
        this.currentGrid = loadedCells;
        this.nextGrid = new int[newWidth * newHeight];
        for (int i = 0; i < nextGrid.length; i++) {
            nextGrid[i] = CellModel.createDefault(false);
        }
        this.suppressSporesAfterClear = suppressSpores;
    }
}
