package shop.service;

import org.junit.jupiter.api.Test;
import shop.model.User;
import shop.repository.InMemoryUserRepository;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CartServiceTest extends ServiceTestBase {
    @Test
    void addingAProductAgainIncreasesItsQuantity() {
        cartService.addToCart(sara, mouse.getId(), 1);
        cartService.addToCart(sara, mouse.getId(), 2);

        assertEquals(3, cartService.getCart(sara).getTotalQuantity());
    }

    @Test
    void quantityCannotExceedTheStock() {
        assertThrows(IllegalArgumentException.class, () -> cartService.addToCart(sara, mouse.getId(), 6));
        assertTrue(cartService.getCart(sara).isEmpty());
    }

    @Test
    void onlyCustomersHaveACart() {
        assertThrows(SecurityException.class, () -> cartService.addToCart(admin, mouse.getId(), 1));
        assertThrows(SecurityException.class, () -> cartService.getCart(null));
    }

    @Test
    void everySuccessfulChangeIsSavedThroughTheRepository() {
        List<User> saved = new ArrayList<>();
        CartService service = new CartService(productService, new InMemoryUserRepository() {
            @Override
            public User save(User user) {
                saved.add(user);
                return super.save(user);
            }
        });

        service.addToCart(sara, mouse.getId(), 2);
        service.updateQuantity(sara, mouse.getId(), 3);
        assertThrows(IllegalArgumentException.class, () -> service.updateQuantity(sara, mouse.getId(), 99));

        assertEquals(List.of(sara, sara), saved);
    }
}
