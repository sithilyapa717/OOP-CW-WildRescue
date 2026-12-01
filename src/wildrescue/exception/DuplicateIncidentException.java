package wildrescue.exception;

/**
 * Duplicate incident ID.
 *
 * @author Y A Sithil Nethsuka Yapa (RGU 2609816)
 */
public class DuplicateIncidentException extends RescueException {
    public DuplicateIncidentException(String message) {
        super(message);
    }
}
