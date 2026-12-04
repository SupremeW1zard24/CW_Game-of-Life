package game.life.model;
// ShapeRender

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
                currentGrid[y * width + x] =  new CellModel(MathUtils.randomBoolean());
                nextGrid[y * width + x] = new CellModel(false);
//               setNextAt(new CellModel(MathUtils.randomBoolean()), x, y); // убр
//               setNextAt(new CellModel(false), y, x); // убр один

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


//    public void setCurrentAt(CellModel cellModel, int x, int y){
//        currentGrid[y * width + x] = cellModel;
//    }

//    public void setNextAt(CellModel cellModel, int x, int y){
//        nextGrid[y * width + x] = cellModel;
//    }

    public CellModel getCurrentAt(int x, int y){
        return currentGrid[y * width + x];
    }

    public CellModel getNextAt(int x, int y){
        return nextGrid[y * width + x];
    }



//    private CellModel
//    public void setNextAt() {}
//    public void setCurrentAt(){}
//    public void update(){}
//    public int getAliveNeighboursCountAt(int x, int y){}
//    private CellModel[] int getAliveNeighboursAt(){} // ?

    public int getWidth(){return this.width;}

    public int getHeight() {return  this.height;}


    public void update(){
        for (int x = 0; x < width; x++){
            for (int y = 0; y < height; y++){
                CellModel currentCell = getCurrentAt(x, y);
                CellModel nextCell = getNextAt(x, y);
                int aliveNeighboursCount = getAliveNeighboursAt(x, y).size();
                if (currentCell.isAlive() == true) {
                    boolean willSurvive = currentCell.survivalGenome[aliveNeighboursCount];
                    if (willSurvive == true){
                        nextCell.copyFrom(currentCell);
                    } else {
                        nextCell.setAlive(false);
                    }
                } else {
                    boolean willBeBorn = currentCell.birthGenome[aliveNeighboursCount];
                    if (willBeBorn == true) {
                        nextCell.setAlive(true);
                    } else {
                        nextCell.setAlive(false);
                    }
                }
//                ArrayList<CellModel> aliveNeighbours = getAliveNeighboursAt(x, y);
//                int aliveNeighboursCount = aliveNeighbours.size();
            }
        }
        CellModel[] temp = currentGrid;
        currentGrid = nextGrid;
        nextGrid = temp;
    }




}
