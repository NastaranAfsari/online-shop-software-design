package shop.repository;

import shop.model.Category;

import java.util.List;
import java.util.Optional;

/**
 * Access to product categories.
 *
 * <p>Rules for every method: a search that finds nothing returns an empty result, never null.
 * If the data cannot be read or written, a {@link DataAccessException} is thrown.
 */
public interface CategoryRepository {
    /**
     * Stores a new category or the changes of an existing one.
     * Used by: add category, enable/disable category.
     *
     * @param category the category to store (not null)
     * @return the stored category; after this call every search sees the new state
     * @throws DataAccessException if the category could not be stored
     */
    Category save(Category category);

    /**
     * Finds the category with this id.
     * Used by: browse by category, filter products, add product, enable/disable category.
     *
     * @param id the category id
     * @return the category, or an empty Optional if the search completed and no category has this id
     * @throws DataAccessException if the search could not be completed
     */
    Optional<Category> findById(String id);

    /**
     * Finds the category with this name. Upper and lower case are treated as equal.
     * Used by: add category (names are unique).
     *
     * @param name the name to search for; null finds nothing
     * @return the category, or an empty Optional if the search completed and no category has this name
     * @throws DataAccessException if the search could not be completed
     */
    Optional<Category> findByName(String name);

    /**
     * Returns all categories, active and inactive, in the order they were created.
     * Used by: add product, enable/disable category (admin).
     *
     * @return a new list; empty if there are no categories
     * @throws DataAccessException if the categories could not be read
     */
    List<Category> findAll();

    /**
     * Returns the active categories in the order they were created.
     * Used by: browse by category, filter products.
     *
     * @return a new list; empty if the search completed and no category is active
     * @throws DataAccessException if the search could not be completed
     */
    List<Category> findActive();
}
