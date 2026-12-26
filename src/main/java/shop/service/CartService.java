package shop.service;

import shop.model.Cart;
import shop.model.Product;
import shop.model.User;
import shop.repository.UserRepository;

/**
 * Shopping-cart use cases (stories 15-19). The cart used is always the one of the acting user.
 * A cart is part of its user, so every change is stored through the UserRepository.
 */
public class CartService {
    private final ProductLookup productLookup;
    private final UserRepository userRepository;

    public CartService(ProductLookup productLookup, UserRepository userRepository) {
        this.productLookup = productLookup;
        this.userRepository = userRepository;
    }

    public void addToCart(User user, String productId, int quantity) {
        Authorization.requireCustomer(user);
        Product product = productLookup.getProductById(productId);
        user.getCart().addItem(product, quantity);
        userRepository.save(user);
    }

    public void updateQuantity(User user, String productId, int newQuantity) {
        Authorization.requireCustomer(user);
        user.getCart().updateQuantity(productId, newQuantity);
        userRepository.save(user);
    }

    public void decreaseQuantity(User user, String productId, int amount) {
        Authorization.requireCustomer(user);
        user.getCart().decreaseItem(productId, amount);
        userRepository.save(user);
    }

    public void removeFromCart(User user, String productId) {
        Authorization.requireCustomer(user);
        user.getCart().removeItem(productId);
        userRepository.save(user);
    }

    public void clearCart(User user) {
        Authorization.requireCustomer(user);
        user.getCart().clear();
        userRepository.save(user);
    }

    public Cart getCart(User user) {
        Authorization.requireCustomer(user);
        return user.getCart();
    }
}
