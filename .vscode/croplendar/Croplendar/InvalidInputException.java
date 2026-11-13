/** Empty fields, negative size, wrong menu choice, invalid date, etc. */
public class InvalidInputException extends CroplendarException {
    public InvalidInputException(String message) {
        super(message);
    }
}
