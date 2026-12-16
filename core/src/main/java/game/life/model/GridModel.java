package game.life.model;

import com.badlogic.gdx.math.MathUtils;

public final class GridModel {
    private int width;
    private int height;
    private int[] currentGrid;
    private int[] nextGrid;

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
        float density = config.getInitialDensity();
        float mutantRatio = config.getInitialMutantRatio();

        for (int i = 0; i < currentGrid.length; i++) {
            boolean alive = MathUtils.randomBoolean(density);
            if (alive && MathUtils.randomBoolean(mutantRatio)) {
                currentGrid[i] = CellModel.createMutatedDefault(true, MathUtils.random(1, 2));
            } else {
                currentGrid[i] = CellModel.createDefault(alive);
            }
            nextGrid[i] = CellModel.createDefault(false);
        }
    }

    public void clear() {
        for (int i = 0; i < currentGrid.length; i++) {
            currentGrid[i] = CellModel.createDefault(false);
            nextGrid[i] = CellModel.createDefault(false);
        }
    }

    private int collectAliveNeighbours(int x, int y) {
        int count = 0;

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
                    aliveNeighboursBuffer[count++] = neighbour;
                }
            }
        }
        return count;
    }

    private boolean canBeBornFromNeighbours(int aliveCount) {
        if (aliveCount < 2) {
            return false;
        }
        int votes = 0;
        for (int i = 0; i < aliveCount; i++) {
            if (CellModel.canBeBirth(aliveNeighboursBuffer[i], aliveCount)) {
                votes++;
            }
        }
        return votes * 2 >= aliveCount;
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

    public void update() {
        for (int y = 0; y < height; y++) {
            int rowOffset = y * width;

            for (int x = 0; x < width; x++) {
                int index = rowOffset + x;
                int currentCell = currentGrid[index];
                int aliveCount = collectAliveNeighbours(x, y);

                if (CellModel.isAlive(currentCell)) {
                    boolean survives = !CellModel.isTooOld(currentCell, config.getMaxLifespan())
                        && CellModel.canSurvive(currentCell, aliveCount);
                    nextGrid[index] = survives ? CellModel.incrementAge(currentCell)
                        : CellModel.setAlive(currentCell, false);
                } else {
                    if (aliveCount > 0 && canBeBornFromNeighbours(aliveCount)) {
                        nextGrid[index] = CellModel.evolveFromNeighbours(aliveNeighboursBuffer, aliveCount, config);
                    } else {
                        nextGrid[index] = CellModel.setAlive(currentCell, false);
                    }
                }
            }
        }

        int[] temp = currentGrid;
        currentGrid = nextGrid;
        nextGrid = temp;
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

}
