package exception;

import model.*;
import data.*;
import service.*;
import util.*;

/** A crop ID or name does not exist. */
public class CropNotFoundException extends InvalidCropException {
    public CropNotFoundException(String message) {
        super(message);
    }
}
