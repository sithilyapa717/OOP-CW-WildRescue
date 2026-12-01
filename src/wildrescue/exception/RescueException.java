package wildrescue.exception;

/**
 * Base rescue exception.
 *
 * @author Y A Sithil Nethsuka Yapa (RGU 2609816)
 */
public class RescueException extends Exception {
    public RescueException(String message) {
        super(message);
    }

    public RescueException(String message, Throwable cause) {
        super(message, cause);
    }
}
