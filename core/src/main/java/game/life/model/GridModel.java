package game.life.model;

import com.badlogic.gdx.math.MathUtils;

public class GridModel {
    private final int width;
    private final int height;
    private CellModel[] currentGrid;
    private CellModel[] nextGrid;

    private final CellModel[] aliveNeighboursBuffer = new CellModel[8];

    public GridModel(int width, int height) {
        this.width = width;
        this.height = height;
        currentGrid = new CellModel[width * height];
        nextGrid = new CellModel[width * height];

        for (int y = 0; y < height; y++){
            for (int x = 0; x < width; x++){
                currentGrid[y * width + x] =  new CellModel(MathUtils.randomBoolean(0.13f));
                nextGrid[y * width + x] = new CellModel(false);

            }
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
                CellModel neighbour = getCurrentAt(nx, ny);
                if (neighbour.isAlive()) {
                    aliveNeighboursBuffer[count++] = neighbour;
                }
            }
        }
        return count;
    }

    public CellModel getCurrentAt(int x, int y){
        return currentGrid[y * width + x];
    }

    public CellModel getNextAt(int x, int y){
        return nextGrid[y * width + x];
    }

    public int getWidth(){
        return this.width;
    }

    public int getHeight() {
        return  this.height;
    }

    public void update(){
        for (int y = 0; y < height; y++){
            for (int x = 0; x < width; x++){
                CellModel currentCell = getCurrentAt(x, y);
                CellModel nextCell = getNextAt(x, y);
                int aliveNeighboursCount = collectAliveNeighboursAt(x, y);

                if (currentCell.isAlive()) {
                    boolean willSurvive = currentCell.canSurvive(aliveNeighboursCount);
                    if (willSurvive){
                        nextCell.copyFrom(currentCell);
                    } else {
                        nextCell.setAlive(false);
                    }

                } else {
                    if (currentCell.canBeBirth(aliveNeighboursCount) && aliveNeighboursCount > 0) {
                        CellModel parentA = aliveNeighboursBuffer[MathUtils.random(aliveNeighboursCount - 1)];
                        CellModel parentB = aliveNeighboursBuffer[MathUtils.random(aliveNeighboursCount - 1)];
                        nextCell.inheritFrom(parentA, parentB);
                    } else {
                        nextCell.setAlive(false);
                    }
                }
            }
        }
        CellModel[] temp = currentGrid;
        currentGrid = nextGrid;
        nextGrid = temp;
    }




}
