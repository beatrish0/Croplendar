import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Moves the simulated date forward and applies scheduled calamities. */
public class TimeSimulator {
    private final Database db;

    public TimeSimulator(Database db) {
        this.db = db;
    }

    /** Advances n days and returns messages about calamities that struck. */
    public List<String> advanceDays(int n) throws InvalidInputException {
        if (n < 1 || n > 365) {
            throw new InvalidInputException("You can advance from 1 to 365 days at a time.");
        }
        List<String> events = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            db.setToday(db.getToday().plusDays(1));
            LocalDate day = db.getToday();
            for (Calamity c : db.getCalamities()) {
                if (c.isApplied() || c.getStartDate().isAfter(day)) {
                    continue;
                }
                for (Planting p : db.getPlantings()) {
                    if (p.isActive() && !p.getStartDate().isAfter(day)) {
                        double lost = c.applyEffect(p, day);
                        events.add(String.format("%s (%s) hit %s - %s lost %,.0f kg of expected yield.",
                                c.getName(), Fmt.shortDate(day), p.getPlotName(), p.getCropName(), lost));
                    }
                }
                c.markApplied();
            }
        }
        return events;
    }
}
