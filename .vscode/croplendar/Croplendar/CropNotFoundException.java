/** A crop ID or name does not exist. */
public class CropNotFoundException extends CroplendarException {
    public CropNotFoundException(String message) {
        super(message);
    }
}
