/** Wrong username or password, or a farmer using an admin function. */
public class AuthenticationException extends CroplendarException {
    public AuthenticationException(String message) {
        super(message);
    }
}
