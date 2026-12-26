package shop.service;

import shop.model.Product;
import shop.model.Review;
import shop.model.User;
import shop.repository.ProductRepository;

import java.util.List;

/**
 * Ratings and comments (stories 30-32). Only customers who bought the product may review it.
 * A review is part of its product, so every change is stored through the ProductRepository.
 */
public class ReviewService {
    private final ProductLookup productLookup;
    private final PurchaseHistory purchaseHistory;
    private final ProductRepository productRepository;

    public ReviewService(ProductLookup productLookup, PurchaseHistory purchaseHistory,
                         ProductRepository productRepository) {
        this.productLookup = productLookup;
        this.purchaseHistory = purchaseHistory;
        this.productRepository = productRepository;
    }

    /** Creates or updates the user's rating (1-5) of the product. */
    public Review rateProduct(User user, String productId, int score) {
        Product product = requirePurchasedProduct(user, productId);
        Review review = product.findReviewByUser(user.getId())
                .map(existing -> existing.withScore(score))
                .orElseGet(() -> Review.rating(user.getId(), user.getFullName(), score));
        product.putReview(review);
        productRepository.save(product);
        return review;
    }

    /** Creates or updates the user's comment text of the product. */
    public Review commentOnProduct(User user, String productId, String comment) {
        Product product = requirePurchasedProduct(user, productId);
        Review review = product.findReviewByUser(user.getId())
                .map(existing -> existing.withComment(comment))
                .orElseGet(() -> Review.comment(user.getId(), user.getFullName(), comment));
        product.putReview(review);
        productRepository.save(product);
        return review;
    }

    /** Comments visible to everyone: valid, with masked reviewer names. */
    public List<Review> getComments(String productId) {
        return productLookup.getProductById(productId).getComments();
    }

    private Product requirePurchasedProduct(User user, String productId) {
        Authorization.requireCustomer(user);
        Product product = productLookup.getProductById(productId);
        if (!purchaseHistory.hasUserPurchased(user.getId(), productId)) {
            throw new IllegalStateException("Only customers who bought this product can review it.");
        }
        return product;
    }
}
