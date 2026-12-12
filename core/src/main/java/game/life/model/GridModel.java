package game.life.model;

import com.badlogic.gdx.math.MathUtils;

public final class GridModel {
    private final int width;
    private final int height;
    private int[] currentGrid;
    private int[] nextGrid;

    private final int[] aliveNeighboursBuffer = new int[8];

    public GridModel(int width, int height) {
        this.width = width;
        this.height = height;
        currentGrid = new int[width * height];
        nextGrid = new int[width * height];

        for (int i = 0; i < width * height; i++) {
            currentGrid[i] = CellModel.createDefault(MathUtils.randomBoolean(0.23f));
            nextGrid[i] = CellModel.createDefault(false);
        }
    }

    private int collectAliveNeighboursAt(int x, int y) {
        int count = 0;
        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = -1; dy <= 1; dy++) {
                if (dx == 0 && dy == 0) {
                    continue;
                }
                int nx = (x + dx + width) % width;
                int ny = (y + dy + height) % height;
                int neighbour = currentGrid[ny * width + nx];
                if (CellModel.isAlive(neighbour)) {
                    aliveNeighboursBuffer[count++] = neighbour;
                }
            }
        }
        return count;
    }

    public int getCurrentAt(int x, int y){
        return currentGrid[y * width + x];
    }

    public int getNextAt(int x, int y){
        return nextGrid[y * width + x];
    }

    public boolean isAliveAt(int x, int y) {
        return CellModel.isAlive(currentGrid[y * width + x]);
    }

    public void setAliveAt(int x, int y, boolean alive) {
        int idx = y * width + x;
        currentGrid[idx] = CellModel.setAlive(currentGrid[idx], alive);
    }

    public int getWidth(){
        return this.width;
    }

    public int getHeight() {
        return  this.height;
    }

    public void update(){
        for (int y = 0; y < height; y++){
            int row = y * width;
            for (int x = 0; x < width; x++){
                int idx = row + x;
                int currentCell = currentGrid[idx];
                int aliveNeighboursCount = collectAliveNeighboursAt(x, y);

                if (CellModel.isAlive(currentCell)) {
                    nextGrid[idx] = CellModel.canSurvive(currentCell, aliveNeighboursCount)
                        ? currentCell : CellModel.setAlive(currentCell, false);
                } else {
                    if (CellModel.canBeBirth(currentCell, aliveNeighboursCount) && aliveNeighboursCount > 0) {
                        int parentA = aliveNeighboursBuffer[MathUtils.random(aliveNeighboursCount - 1)];
                        int parentB = aliveNeighboursBuffer[MathUtils.random(aliveNeighboursCount - 1)];
                        nextGrid[idx] = CellModel.inheritFrom(parentA, parentB);
                    } else {
                        nextGrid[idx] = CellModel.setAlive(currentCell, false);
                    }
                }
            }
        }
        int[] temp = currentGrid;
        currentGrid = nextGrid;
        nextGrid = temp;
    }

}
