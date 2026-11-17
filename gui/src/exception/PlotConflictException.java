package exception;

import model.*;
import data.*;
import service.*;
import util.*;

/** Planting on a plot that is already in use. */
public class PlotConflictException extends InvalidPlotException {
    public PlotConflictException(String message) {
        super(message);
    }
}
