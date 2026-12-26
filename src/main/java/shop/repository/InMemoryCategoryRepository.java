package shop.repository;

import shop.model.Category;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/** Keeps the data in a map in memory. Reads and writes always complete, so DataAccessException never occurs here. */
public class InMemoryCategoryRepository implements CategoryRepository {
    private final Map<String, Category> categories = new LinkedHashMap<>();

    @Override
    public Category save(Category category) {
        categories.put(category.getId(), category);
        return category;
    }

    @Override
    public Optional<Category> findById(String id) {
        return Optional.ofNullable(categories.get(id));
    }

    @Override
    public List<Category> findAll() {
        return new ArrayList<>(categories.values());
    }

    @Override
    public List<Category> findActive() {
        return categories.values().stream().filter(Category::isActive).collect(Collectors.toList());
    }

    @Override
    public Optional<Category> findByName(String name) {
        if (name == null) {
            return Optional.empty();
        }
        return categories.values().stream().filter(c -> c.getName().equalsIgnoreCase(name.trim())).findFirst();
    }
}
