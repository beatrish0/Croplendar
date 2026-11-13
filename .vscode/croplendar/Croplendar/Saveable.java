/** Anything that can be written to and read from files. */
public interface Saveable {
    void save() throws DataFileException;

    void load() throws DataFileException;
}
