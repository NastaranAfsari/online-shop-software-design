package shop.repository;

/**
 * Thrown when a repository could not complete a read or a write.
 * It is never used for "nothing was found": that is a normal result (empty Optional or empty list).
 * It is an IllegalStateException, so the presentation layer shows it like every other error
 * message and does not need to know the repository package.
 */
public class DataAccessException extends IllegalStateException {
    public DataAccessException(String message, Throwable cause) {
        super(message, cause);
    }
}
