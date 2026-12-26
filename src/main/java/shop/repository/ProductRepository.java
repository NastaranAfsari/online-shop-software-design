package shop.repository;

import shop.model.Product;

import java.util.List;
import java.util.Optional;

/**
 * Access to products. A product is stored together with its reviews and stock history.
 *
 * <p>Rules for every method: a search that finds nothing returns an empty result, never null.
 * If the data cannot be read or written, a {@link DataAccessException} is thrown.
 */
public interface ProductRepository {
    /**
     * Stores a new product or the changes of an existing one.
     * Used by: add/edit/enable/disable product, change stock, pay order, cancel paid order.
     *
     * @param product the product to store (not null)
     * @return the stored product; after this call every search sees the new state
     * @throws DataAccessException if the product could not be stored
     */
    Product save(Product product);

    /**
     * Finds the product with this id, active or inactive.
     * Used by: product details, add to cart, review product, pay order, all admin product and stock operations.
     *
     * @param id the product id
     * @return the product, or an empty Optional if the search completed and no product has this id
     * @throws DataAccessException if the search could not be completed
     */
    Optional<Product> findById(String id);

    /**
     * Returns all products, active and inactive, in the order they were created.
     * Used by: view all products (admin).
     *
     * @return a new list; empty if there are no products
     * @throws DataAccessException if the products could not be read
     */
    List<Product> findAll();

    /**
     * Returns the products of one category, active and inactive, in the order they were created.
     * Used by: browse by category.
     *
     * @param categoryId the id of the category
     * @return a new list; empty if the search completed and the category has no products
     * @throws DataAccessException if the search could not be completed
     */
    List<Product> findByCategoryId(String categoryId);
}
