package shop.repository;

import shop.model.Product;
import shop.model.ProductFilter;
import shop.model.ProductSortOption;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/** Keeps the data in a map in memory. Reads and writes always complete, so DataAccessException never occurs here. */
public class InMemoryProductRepository implements ProductRepository {
    private final Map<String, Product> products = new LinkedHashMap<>();

    @Override
    public Product save(Product product) {
        products.put(product.getId(), product);
        return product;
    }

    @Override
    public Optional<Product> findById(String id) {
        return Optional.ofNullable(products.get(id));
    }

    @Override
    public List<Product> findAll() {
        return new ArrayList<>(products.values());
    }

    @Override
    public List<Product> findAllOrderedByStock() {
        List<Product> result = findAll();
        result.sort(Comparator.comparingInt(Product::getStock).thenComparing(Product::getTitle));
        return result;
    }

    @Override
    public List<Product> findActive() {
        return findActiveWhere(p -> true);
    }

    @Override
    public List<Product> findActiveByCategoryId(String categoryId) {
        return findActiveWhere(p -> p.getCategory().getId().equals(categoryId));
    }

    @Override
    public List<Product> findActiveByKeyword(String keyword) {
        String lower = keyword.trim().toLowerCase();
        return findActiveWhere(p -> p.getTitle().toLowerCase().contains(lower)
                || p.getBrand().toLowerCase().contains(lower)
                || p.getDescription().toLowerCase().contains(lower));
    }

    @Override
    public List<Product> findActiveByFilter(ProductFilter filter, ProductSortOption sortOption) {
        List<Product> result = findActiveWhere(filter::matches);
        if (sortOption != null) {
            result.sort(sortOption.getComparator());
        }
        return result;
    }

    private List<Product> findActiveWhere(Predicate<Product> condition) {
        return products.values().stream()
                .filter(Product::isActive)
                .filter(condition)
                .collect(Collectors.toCollection(ArrayList::new));
    }
}
