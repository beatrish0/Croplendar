package exception;

import model.*;
import data.*;
import service.*;
import util.*;

/** A plot ID or number does not exist. */
public class PlotNotFoundException extends InvalidPlotException {
    public PlotNotFoundException(String message) {
        super(message);
    }
}
