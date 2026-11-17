package exception;

import model.*;
import data.*;
import service.*;
import util.*;

/** Base class of all Croplendar custom exceptions. */
public class CroplendarException extends AppException {
    public CroplendarException(String message) {
        super(message);
    }
}
