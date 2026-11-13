import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

/** Saves and loads all data as CSV text files inside a folder. */
public class DataManager implements Saveable {
    private static final String[] FILES = {"users.csv", "crops.csv", "plots.csv", "plantings.csv",
            "tasks.csv", "harvests.csv", "calamities.csv", "meta.csv"};

    private final Database db;
    private final Path dir;

    public DataManager(Database db, String folder) {
        this.db = db;
        this.dir = Paths.get(folder);
    }

    // ================= SAVE =================
    @Override
    public void save() throws DataFileException {
        try {
            Files.createDirectories(dir);

            List<String> lines = new ArrayList<>();
            for (User u : db.getUsers().values()) {
                lines.add(String.join(",", u instanceof Admin ? "ADMIN" : "FARMER",
                        u.getUsername(), u.getName(), u.getPasswordHash()));
            }
            write("users.csv", lines);

            lines = new ArrayList<>();
            for (Crop c : db.getCrops().values()) {
                lines.add(String.join(",", c.getId(), c.getName(), String.valueOf(c.getGrowingDays()),
                        join(c.getSeasons()), join(c.getSoils()), String.valueOf(c.needsIrrigation()),
                        String.valueOf(c.getYieldPerHa()), String.valueOf(c.getPricePerKg()),
                        String.valueOf(c.getCostPerHa())));
            }
            write("crops.csv", lines);

            lines = new ArrayList<>();
            for (Plot p : db.getPlots()) {
                lines.add(String.join(",", p.getId(), p.getOwner(), p.getName(), String.valueOf(p.getSizeHa()),
                        p.getSoil().name(), p.getWater().name(), p.getStatus().name(),
                        p.getActivePlantingId() == null ? "-" : p.getActivePlantingId()));
            }
            write("plots.csv", lines);

            lines = new ArrayList<>();
            for (Planting p : db.getPlantings()) {
                lines.add(String.join(",", p.getId(), p.getOwner(), p.getPlotId(), p.getPlotName(), p.getCropId(),
                        p.getCropName(), p.getStartDate().toString(), String.valueOf(p.getGrowingDays()),
                        String.valueOf(p.getExpectedYieldKg()), String.valueOf(p.getLostYieldKg()),
                        String.valueOf(p.getPricePerKg()), String.valueOf(p.getCostEstimate()),
                        p.getStatus().name()));
            }
            write("plantings.csv", lines);

            lines = new ArrayList<>();
            for (Task t : db.getTasks()) {
                lines.add(String.join(",", t.getType(), t.getId(), t.getPlantingId(), t.getPlotId(), t.getOwner(),
                        t.getDueDate().toString(), String.valueOf(t.isDone())));
            }
            write("tasks.csv", lines);

            lines = new ArrayList<>();
            for (Harvest h : db.getHarvests()) {
                lines.add(String.join(",", h.getId(), h.getPlantingId(), h.getOwner(), h.getCropId(), h.getCropName(),
                        h.getPlotId(), h.getPlotName(), h.getDate().toString(), String.valueOf(h.getYieldKg()),
                        String.valueOf(h.getPricePerKg()), String.valueOf(h.getCost()),
                        String.valueOf(h.getCalamityLoss())));
            }
            write("harvests.csv", lines);

            lines = new ArrayList<>();
            for (Calamity c : db.getCalamities()) {
                lines.add(String.join(",", c.getTypeCode(), c.getId(), c.getStartDate().toString(),
                        String.valueOf(c.getDurationDays()), String.valueOf(c.isApplied())));
            }
            write("calamities.csv", lines);

            int[] n = db.getCounters();
            lines = new ArrayList<>();
            lines.add("today," + db.getToday());
            lines.add("counters," + n[0] + "," + n[1] + "," + n[2] + "," + n[3] + "," + n[4] + "," + n[5]);
            write("meta.csv", lines);
        } catch (IOException e) {
            throw new DataFileException("Could not save data: " + e.getMessage());
        }
    }

    private void write(String file, List<String> lines) throws IOException {
        try (BufferedWriter w = Files.newBufferedWriter(dir.resolve(file), StandardCharsets.UTF_8)) {
            for (String line : lines) {
                w.write(line);
                w.newLine();
            }
        }
    }

    private static String join(Set<? extends Enum<?>> set) {
        List<String> names = new ArrayList<>();
        for (Enum<?> e : set) {
            names.add(e.name());
        }
        return String.join(";", names);
    }

    // ================= LOAD =================
    /** First run (no users.csv): loads sample data. Otherwise every file must be present and valid. */
    @Override
    public void load() throws DataFileException {
        File users = dir.resolve("users.csv").toFile();
        if (!users.exists()) {
            db.clear();
            SampleData.populate(db);
            return;
        }
        for (String f : FILES) {
            if (!dir.resolve(f).toFile().exists()) {
                throw new DataFileException("Save file '" + f + "' is missing.");
            }
        }
        String current = "";
        try {
            db.clear();

            current = "users.csv";
            for (String[] r : read(current)) {
                User u = r[0].equals("ADMIN") ? new Admin(r[1], r[2], r[3]) : new Farmer(r[1], r[2], r[3]);
                db.addUser(u);
            }

            current = "crops.csv";
            for (String[] r : read(current)) {
                Crop c = new Crop(r[0], r[1], Integer.parseInt(r[2]), enums(Season.class, r[3]),
                        enums(SoilType.class, r[4]), Boolean.parseBoolean(r[5]), Double.parseDouble(r[6]),
                        Double.parseDouble(r[7]), Double.parseDouble(r[8]));
                db.getCrops().put(c.getId(), c);
            }

            current = "plots.csv";
            for (String[] r : read(current)) {
                db.getPlots().add(new Plot(r[0], r[1], r[2], Double.parseDouble(r[3]), SoilType.valueOf(r[4]),
                        WaterSource.valueOf(r[5]), PlotStatus.valueOf(r[6]), r[7].equals("-") ? null : r[7]));
            }

            current = "plantings.csv";
            for (String[] r : read(current)) {
                db.getPlantings().add(new Planting(r[0], r[1], r[2], r[3], r[4], r[5], LocalDate.parse(r[6]),
                        Integer.parseInt(r[7]), Double.parseDouble(r[8]), Double.parseDouble(r[9]),
                        Double.parseDouble(r[10]), Double.parseDouble(r[11]), PlantingStatus.valueOf(r[12])));
            }

            current = "tasks.csv";
            for (String[] r : read(current)) {
                LocalDate due = LocalDate.parse(r[5]);
                Task t;
                switch (r[0]) {
                    case "WATER": t = new WateringTask(r[1], r[2], r[3], r[4], due); break;
                    case "FERTILIZE": t = new FertilizingTask(r[1], r[2], r[3], r[4], due); break;
                    case "PEST": t = new PestInspectionTask(r[1], r[2], r[3], r[4], due); break;
                    case "HARVEST": t = new HarvestTask(r[1], r[2], r[3], r[4], due); break;
                    default: throw new DataFileException("Unknown task type '" + r[0] + "'.");
                }
                t.restoreDone(Boolean.parseBoolean(r[6]));
                db.getTasks().add(t);
            }

            current = "harvests.csv";
            for (String[] r : read(current)) {
                db.getHarvests().add(new Harvest(r[0], r[1], r[2], r[3], r[4], r[5], r[6], LocalDate.parse(r[7]),
                        Double.parseDouble(r[8]), Double.parseDouble(r[9]), Double.parseDouble(r[10]),
                        Double.parseDouble(r[11])));
            }

            current = "calamities.csv";
            for (String[] r : read(current)) {
                LocalDate start = LocalDate.parse(r[2]);
                int days = Integer.parseInt(r[3]);
                boolean applied = Boolean.parseBoolean(r[4]);
                Calamity c;
                switch (r[0]) {
                    case "TYPHOON": c = new Typhoon(r[1], start, days, applied); break;
                    case "DROUGHT": c = new Drought(r[1], start, days, applied); break;
                    case "HEAVYRAIN": c = new HeavyRain(r[1], start, days, applied); break;
                    default: throw new DataFileException("Unknown calamity type '" + r[0] + "'.");
                }
                db.getCalamities().add(c);
            }

            current = "meta.csv";
            for (String[] r : read(current)) {
                if (r[0].equals("today")) {
                    db.setToday(LocalDate.parse(r[1]));
                } else if (r[0].equals("counters")) {
                    int[] n = new int[6];
                    for (int i = 0; i < 6; i++) {
                        n[i] = Integer.parseInt(r[i + 1]);
                    }
                    db.setCounters(n);
                }
            }
        } catch (DataFileException e) {
            throw e;
        } catch (Exception e) {
            throw new DataFileException("Save file '" + current + "' is corrupted (" + e.getClass().getSimpleName()
                    + ": " + e.getMessage() + ").");
        }
    }

    private List<String[]> read(String file) throws IOException {
        List<String[]> rows = new ArrayList<>();
        try (BufferedReader r = Files.newBufferedReader(dir.resolve(file), StandardCharsets.UTF_8)) {
            String line;
            while ((line = r.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    rows.add(line.split(",", -1));
                }
            }
        }
        return rows;
    }

    private static <E extends Enum<E>> EnumSet<E> enums(Class<E> type, String text) {
        EnumSet<E> set = EnumSet.noneOf(type);
        for (String s : text.split(";")) {
            if (!s.isEmpty()) {
                set.add(Enum.valueOf(type, s));
            }
        }
        return set;
    }
}
