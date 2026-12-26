package shop.repository;

import shop.model.PasswordResetToken;

import java.util.Optional;

/**
 * Access to the one-time password recovery codes. A user has at most one code at a time.
 *
 * <p>Rules for every method: a search that finds nothing returns an empty result, never null.
 * If the data cannot be read or written, a {@link DataAccessException} is thrown.
 */
public interface PasswordResetTokenRepository {
    /**
     * Stores the recovery code of a user and replaces the previous one.
     * Used by: request password recovery.
     *
     * @param userId the id of the user the code belongs to
     * @param token  the code with its expiry time (not null)
     * @throws DataAccessException if the code could not be stored
     */
    void save(String userId, PasswordResetToken token);

    /**
     * Finds the last recovery code of a user. The code may be expired; the service checks that.
     * Used by: reset password.
     *
     * @param userId the id of the user
     * @return the code, or an empty Optional if the search completed and the user has no code
     * @throws DataAccessException if the search could not be completed
     */
    Optional<PasswordResetToken> findByUserId(String userId);

    /**
     * Deletes the recovery code of a user, so it cannot be used again. Does nothing if there is no code.
     * Used by: reset password.
     *
     * @param userId the id of the user
     * @throws DataAccessException if the code could not be deleted
     */
    void deleteByUserId(String userId);
}
