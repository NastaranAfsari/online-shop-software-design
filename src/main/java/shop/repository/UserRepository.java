package shop.repository;

import shop.model.Role;
import shop.model.User;

import java.util.Optional;

/**
 * Access to user accounts. A user is stored together with their addresses and shopping cart.
 *
 * <p>Rules for every method: a search that finds nothing returns an empty result, never null.
 * If the data cannot be read or written, a {@link DataAccessException} is thrown.
 */
public interface UserRepository {
    /**
     * Stores a new user or the changes of an existing one.
     * Used by: register, edit profile, manage addresses, change cart, place order, reset password.
     *
     * @param user the user to store (not null)
     * @return the stored user; after this call every search sees the new state
     * @throws DataAccessException if the user could not be stored
     */
    User save(User user);

    /**
     * Finds the user with this email. Upper and lower case are treated as equal.
     * Used by: register and edit profile (an email belongs to one user), log in, recover password.
     *
     * @param email the email to search for; null or blank finds nothing
     * @return the user, or an empty Optional if the search completed and no user has this email
     * @throws DataAccessException if the search could not be completed
     */
    Optional<User> findByEmail(String email);

    /**
     * Finds the user with this phone number.
     * Used by: register and edit profile (a phone number belongs to one user), log in, recover password.
     *
     * @param phone the phone number to search for; null or blank finds nothing
     * @return the user, or an empty Optional if the search completed and no user has this number
     * @throws DataAccessException if the search could not be completed
     */
    Optional<User> findByPhone(String phone);

    /**
     * Finds a user by an identifier that is either an email (contains '@') or a phone number.
     * Used by: log in, recover password.
     *
     * @param identifier an email or a phone number; null or blank finds nothing
     * @return the user, or an empty Optional if the search completed and nobody matches
     * @throws DataAccessException if the search could not be completed
     */
    default Optional<User> findByIdentifier(String identifier) {
        if (identifier == null) {
            return Optional.empty();
        }
        String trimmed = identifier.trim();
        return trimmed.contains("@") ? findByEmail(trimmed) : findByPhone(trimmed);
    }

    /**
     * Tells whether at least one user has this role.
     * Used by: create the first admin at start-up.
     *
     * @param role the role to search for
     * @return true if such a user exists, false if the search completed and there is none
     * @throws DataAccessException if the search could not be completed
     */
    boolean existsByRole(Role role);
}
