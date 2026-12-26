package shop.repository;

import shop.model.PasswordResetToken;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/** Keeps the data in a map in memory. Reads and writes always complete, so DataAccessException never occurs here. */
public class InMemoryPasswordResetTokenRepository implements PasswordResetTokenRepository {
    private final Map<String, PasswordResetToken> tokensByUserId = new HashMap<>();

    @Override
    public void save(String userId, PasswordResetToken token) {
        tokensByUserId.put(userId, token);
    }

    @Override
    public Optional<PasswordResetToken> findByUserId(String userId) {
        return Optional.ofNullable(tokensByUserId.get(userId));
    }

    @Override
    public void deleteByUserId(String userId) {
        tokensByUserId.remove(userId);
    }
}
