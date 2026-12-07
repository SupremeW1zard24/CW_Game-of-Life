package game.life.model;

import com.badlogic.gdx.math.MathUtils;
import java.util.ArrayList;

public class GridModel {
    int width, height;
    CellModel[] currentGrid, nextGrid;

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

    private ArrayList<CellModel> getAliveNeighboursAt(int x, int y){
        ArrayList<CellModel> aliveNeighbours = new ArrayList<>();
        for (int dx = -1; dx <= 1; dx++){
            for (int dy = -1; dy <= 1; dy++){
                if (dx == 0 && dy == 0) continue;
                int nx = (x + dx + width) % width;
                int ny = (y + dy + height) % height;
                CellModel neighbours = getCurrentAt(nx, ny);
                if (neighbours.isAlive()) aliveNeighbours.add(neighbours);
            }
        }
        return aliveNeighbours;
    }

    public CellModel getCurrentAt(int x, int y){
        return currentGrid[y * width + x];
    }

    public CellModel getNextAt(int x, int y){
        return nextGrid[y * width + x];
    }



    public int getWidth(){return this.width;}

    public int getHeight() {return  this.height;}


    public void update(){
        for (int x = 0; x < width; x++){
            for (int y = 0; y < height; y++){
                CellModel currentCell = getCurrentAt(x, y);
                CellModel nextCell = getNextAt(x, y);
                int aliveNeighboursCount = getAliveNeighboursAt(x, y).size();
                if (currentCell.isAlive()) {
                    boolean willSurvive = currentCell.survivalGenome[aliveNeighboursCount];
                    if (willSurvive){
                        nextCell.copyFrom(currentCell);
                    } else {
                        nextCell.setAlive(false);
                    }
                } else {
                    boolean willBeBorn = currentCell.birthGenome[aliveNeighboursCount];
                    if (willBeBorn) {
                        nextCell.setAlive(true);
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
