package exception;

import model.*;
import data.*;
import service.*;
import util.*;

/** Wrong username or password, or a farmer using an admin function. */
public class AuthenticationException extends AuthException {
    public AuthenticationException(String message) {
        super(message);
    }
}
