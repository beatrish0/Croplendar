package util;

import exception.*;
import model.*;
import data.*;
import service.*;

/** Bundles the shared objects the menus need. */
public class AppContext {
    public final Database db;
    public final Input in;
    public final DataManager dm;
    public final TimeSimulator clock;

    public AppContext(Database db, Input in, DataManager dm) {
        this.db = db;
        this.in = in;
        this.dm = dm;
        this.clock = new TimeSimulator(db);
    }
}
