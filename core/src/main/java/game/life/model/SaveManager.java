package game.life.model;

import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Color;
import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

public final class SaveManager {
    private static final int MAGIC = 0x474F4C53; // "GOLS"
    private static final int FORMAT_VERSION = 1;

    public static final class SaveResult {
        public final boolean success;
        public final String message;

        private SaveResult(boolean success, String message) {
            this.success = success;
            this.message = message;
        }

        public static SaveResult ok(String message) {
            return new SaveResult(true, message);
        }

        public static SaveResult error(String message) {
            return new SaveResult(false, message);
        }
    }

    private SaveManager() {}

    public static SaveResult save(GridModel gridModel, FileHandle file) {
        if (gridModel == null || file == null) {
            return SaveResult.error("Не удалось определить файл для сохранения.");
        }

        EvolutionConfig config = gridModel.getConfig();
        int width = gridModel.getWidth();
        int height = gridModel.getHeight();
        int[] cells = gridModel.getCurrentGridCopy();

        try (DataOutputStream out = new DataOutputStream(
            new BufferedOutputStream(new GZIPOutputStream(file.write(false))))) {

            out.writeInt(MAGIC);
            out.writeInt(FORMAT_VERSION);

            // Настройки симуляции
            out.writeInt(width);
            out.writeInt(height);
            out.writeInt(config.getSimulationSpeed());
            out.writeInt(config.getMaxLifespan());
            out.writeInt(config.getMaxLocalPopulation());
            out.writeFloat(config.getTwoNeighbourBirthChance());
            out.writeFloat(config.getCrowdSurvivalFactor());
            out.writeInt(config.getMetabolicCost());
            out.writeBoolean(config.isAutoSporesEnabled());
            out.writeBoolean(gridModel.isSuppressSporesAfterClear());

            // Вирус и генетика
            out.writeFloat(config.getVirusOutbreakChance());
            out.writeFloat(config.getVirusSpreadChance());
            out.writeInt(config.getVirusDuration());
            out.writeFloat(config.getBaseMutationChance());
            out.writeFloat(config.getStressMutationChance());
            out.writeInt(config.getMinGeneticDistance());
            out.writeInt(config.getMaxGeneticDistance());
            out.writeBoolean(config.isStrictBarrier());

            // Начальный посев клеток
            out.writeFloat(config.getInitialDensity());
            out.writeInt(config.getClusterRadius());
            out.writeFloat(config.getClusterLocalDensity());
            out.writeFloat(config.getInitialMutantRatio());

            // Цвета
            out.writeFloat(config.getAgeDarkening());
            writeColor(out, config.getFertilityColor());
            writeColor(out, config.getImmunityColor());
            writeColor(out, config.getResilienceColor());
            writeColor(out, config.getInfectedColor());

            // Все клетки поля. Жизнь, 18-битный геном, возраст, таймер вируса)
            for (int cell : cells) {
                out.writeInt(cell);
            }

            return SaveResult.ok("Поле сохранено в файл:\n" + file.name());
        } catch (Exception e) {
            return SaveResult.error("Не удалось сохранить файл.");
        }
    }

    public static SaveResult load(GridModel gridModel, FileHandle file) {
        if (gridModel == null || file == null || !file.exists() || file.isDirectory()) {
            return SaveResult.error("Выбранный файл не найден.");
        }

        try (DataInputStream in = new DataInputStream(
            new BufferedInputStream(new GZIPInputStream(file.read())))) {

            int magic = in.readInt();
            int version = in.readInt();
            if (magic != MAGIC || version != FORMAT_VERSION) {
                return SaveResult.error("Данные в файле некорректны или формат не поддерживается.");
            }

            int width = in.readInt();
            int height = in.readInt();
            if (width < EvolutionConfig.MIN_GRID_SIZE || width > EvolutionConfig.MAX_GRID_SIZE
                || height < EvolutionConfig.MIN_GRID_SIZE || height > EvolutionConfig.MAX_GRID_SIZE) {
                return SaveResult.error("Некорректный размер поля в файле сохранения.");
            }

            int simSpeed = in.readInt();
            int maxLifespan = in.readInt();
            int maxLocalPop = in.readInt();
            float twoNeighbourBirth = in.readFloat();
            float crowdSurvival = in.readFloat();
            int metabolicCost = in.readInt();
            boolean autoSpores = in.readBoolean();
            boolean suppressSpores = in.readBoolean();

            float virusOutbreak = in.readFloat();
            float virusSpread = in.readFloat();
            int virusDuration = in.readInt();
            float baseMutation = in.readFloat();
            float stressMutation = in.readFloat();
            int minDist = in.readInt();
            int maxDist = in.readInt();
            boolean strictBarrier = in.readBoolean();

            float initialDensity = in.readFloat();
            int clusterRadius = in.readInt();
            float clusterLocalDensity = in.readFloat();
            float initialMutantRatio = in.readFloat();

            float ageDarkening = in.readFloat();
            float[] cFert = readColor(in);
            float[] cImm = readColor(in);
            float[] cRes = readColor(in);
            float[] cInf = readColor(in);

            if (!isFinite(twoNeighbourBirth) || !isFinite(crowdSurvival)
                || !isFinite(virusOutbreak) || !isFinite(virusSpread)
                || !isFinite(baseMutation) || !isFinite(stressMutation)
                || !isFinite(initialDensity) || !isFinite(clusterLocalDensity)
                || !isFinite(initialMutantRatio) || !isFinite(ageDarkening)
                || !isValidColor(cFert) || !isValidColor(cImm)
                || !isValidColor(cRes) || !isValidColor(cInf)) {
                return SaveResult.error("Данные в файле сохранения повреждены.");
            }

            int totalCells = width * height;
            int[] loadedCells = new int[totalCells];
            for (int i = 0; i < totalCells; i++) {
                loadedCells[i] = in.readInt();
            }

            if (in.read() != -1) {
                return SaveResult.error("Данные в файле сохранения некорректны.");
            }

            EvolutionConfig config = gridModel.getConfig();
            config.setGridWidth(width);
            config.setGridHeight(height);
            config.setSimulationSpeed(simSpeed);
            config.setMaxLifespan(maxLifespan);
            config.setMaxLocalPopulation(maxLocalPop);
            config.setTwoNeighbourBirthChance(twoNeighbourBirth);
            config.setCrowdSurvivalFactor(crowdSurvival);
            config.setMetabolicCost(metabolicCost);
            config.setAutoSporesEnabled(autoSpores);

            config.setVirusOutbreakChance(virusOutbreak);
            config.setVirusSpreadChance(virusSpread);
            config.setVirusDuration(virusDuration);
            config.setBaseMutationChance(baseMutation);
            config.setStressMutationChance(stressMutation);
            config.setMaxGeneticDistance(maxDist);
            config.setMinGeneticDistance(minDist);
            config.setStrictBarrier(strictBarrier);

            config.setInitialDensity(initialDensity);
            config.setClusterRadius(clusterRadius);
            config.setClusterLocalDensity(clusterLocalDensity);
            config.setInitialMutantRatio(initialMutantRatio);

            config.setAgeDarkening(ageDarkening);
            config.getFertilityColor().set(cFert[0], cFert[1], cFert[2], 1f);
            config.getImmunityColor().set(cImm[0], cImm[1], cImm[2], 1f);
            config.getResilienceColor().set(cRes[0], cRes[1], cRes[2], 1f);
            config.getInfectedColor().set(cInf[0], cInf[1], cInf[2], 1f);

            gridModel.loadState(width, height, loadedCells, suppressSpores);
            return SaveResult.ok("Сохранение успешно загружено.");
        } catch (Exception e) {
            return SaveResult.error("Данные в файле некорректны или файл повреждён.");
        }
    }

    private static void writeColor(DataOutputStream out, Color c) throws Exception {
        out.writeFloat(c.r);
        out.writeFloat(c.g);
        out.writeFloat(c.b);
    }

    private static float[] readColor(DataInputStream in) throws Exception {
        return new float[]{in.readFloat(), in.readFloat(), in.readFloat()};
    }

    private static boolean isFinite(float v) {
        return !Float.isNaN(v) && !Float.isInfinite(v);
    }

    private static boolean isValidColor(float[] rgb) {
        for (float v : rgb) {
            if (!isFinite(v) || v < 0f || v > 1f) {
                return false;
            }
        }
        return true;
    }
}
