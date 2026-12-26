package shop.repository;

import shop.model.Role;
import shop.model.User;
import shop.model.Validators;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

/** Keeps the data in a map in memory. Reads and writes always complete, so DataAccessException never occurs here. */
public class InMemoryUserRepository implements UserRepository {
    private final Map<String, User> users = new LinkedHashMap<>();

    @Override
    public User save(User user) {
        users.put(user.getId(), user);
        return user;
    }

    /** Case-insensitive lookup (emails are stored normalized). */
    @Override
    public Optional<User> findByEmail(String email) {
        String normalized = Validators.normalizeEmail(email);
        if (normalized == null) {
            return Optional.empty();
        }
        return users.values().stream().filter(u -> normalized.equals(u.getEmail())).findFirst();
    }

    @Override
    public Optional<User> findByPhone(String phone) {
        String normalized = Validators.normalizePhone(phone);
        if (normalized == null) {
            return Optional.empty();
        }
        return users.values().stream().filter(u -> normalized.equals(u.getPhone())).findFirst();
    }

    @Override
    public boolean existsByRole(Role role) {
        return users.values().stream().anyMatch(u -> u.getRole() == role);
    }
}
