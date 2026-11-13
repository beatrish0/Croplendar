/** Planting on a plot that is already in use. */
public class PlotConflictException extends CroplendarException {
    public PlotConflictException(String message) {
        super(message);
    }
}
