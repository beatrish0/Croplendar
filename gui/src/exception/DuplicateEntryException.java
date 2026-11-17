package exception;

import model.*;
import data.*;
import service.*;
import util.*;

/** Adding a crop, plot or user that already exists. */
public class DuplicateEntryException extends CroplendarException {
    public DuplicateEntryException(String message) {
        super(message);
    }
}
