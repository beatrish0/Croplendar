/** Adding a crop, plot or user that already exists. */
public class DuplicateEntryException extends CroplendarException {
    public DuplicateEntryException(String message) {
        super(message);
    }
}
