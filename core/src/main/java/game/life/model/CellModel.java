package game.life.model;

public class CellModel {
    boolean isAlive, canReproduce;
    boolean[] survivalGenome;
    boolean[] birthGenome;

    public CellModel(boolean isAlive, boolean canReproduce, boolean[] survivalGenome, boolean[] birthGenome){
        this.isAlive = isAlive;
        this.canReproduce = canReproduce;
        this.survivalGenome = survivalGenome;
        this.birthGenome = birthGenome;
    }

    public void copyFrom(CellModel other){
        this.isAlive = other.isAlive;
        this.canReproduce = other.canReproduce;
        System.arraycopy(other.survivalGenome, 0, survivalGenome, 0, this.survivalGenome.length);
        System.arraycopy(other.birthGenome, 0, birthGenome, 0, this.birthGenome.length);
    }

    public CellModel(boolean isAlive){
        this(isAlive, true, defaultSurvivalGenome, defaultBirthGenome);
    }
    public void setAlive(boolean isAlive){
        this.isAlive = isAlive;
    }


    public boolean isAlive() {
        return isAlive;
    }

    public static boolean[] defaultSurvivalGenome = {false, false, true, true, false, false, false, false, false};
    public static boolean[] defaultBirthGenome = {false, false, false, true, false, false, false, false, false};

}
