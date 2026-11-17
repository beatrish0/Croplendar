package exception;

import model.*;
import data.*;
import service.*;
import util.*;

/** Missing or corrupted save file. */
public class DataFileException extends CroplendarException {
    public DataFileException(String message) {
        super(message);
    }
}
