package shop.repository;

import shop.model.Product;
import shop.model.ProductFilter;
import shop.model.ProductSortOption;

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
     * Used by: add/edit/enable/disable product, change stock, pay order, cancel paid order,
     * rate product, comment on product.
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
     * Returns all products, active and inactive, lowest stock first (equal stock: by title).
     * Used by: view inventory (admin).
     *
     * @return a new list; empty if there are no products
     * @throws DataAccessException if the products could not be read
     */
    List<Product> findAllOrderedByStock();

    /**
     * Returns the active products in the order they were created.
     * Used by: browse products, search with an empty phrase.
     *
     * @return a new list; empty if the search completed and no product is active
     * @throws DataAccessException if the search could not be completed
     */
    List<Product> findActive();

    /**
     * Returns the active products of one category in the order they were created.
     * Used by: browse by category.
     *
     * @param categoryId the id of the category
     * @return a new list; empty if the search completed and the category has no active products
     * @throws DataAccessException if the search could not be completed
     */
    List<Product> findActiveByCategoryId(String categoryId);

    /**
     * Returns the active products whose title, brand or description contains the keyword.
     * Upper and lower case are treated as equal.
     * Used by: search products.
     *
     * @param keyword the text to search for (not null)
     * @return a new list; empty if the search completed and nothing matches
     * @throws DataAccessException if the search could not be completed
     */
    List<Product> findActiveByKeyword(String keyword);

    /**
     * Returns the active products that match the filter, in the requested order.
     * Used by: filter and sort products.
     *
     * @param filter     the criteria (not null)
     * @param sortOption the order of the result; null keeps the order of creation
     * @return a new list; empty if the search completed and nothing matches
     * @throws DataAccessException if the search could not be completed
     */
    List<Product> findActiveByFilter(ProductFilter filter, ProductSortOption sortOption);
}
