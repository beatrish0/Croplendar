package data;

import exception.*;
import model.*;
import service.*;
import util.*;

/** Anything that can be written to and read from files. */
public interface Saveable {
    void save() throws DataFileException;

    void load() throws DataFileException;
}
