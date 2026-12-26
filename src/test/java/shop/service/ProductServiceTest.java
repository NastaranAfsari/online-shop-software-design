package shop.service;

import org.junit.jupiter.api.Test;
import shop.model.Product;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ProductServiceTest extends ServiceTestBase {
    @Test
    void emptyFieldsKeepTheOldValues() {
        Product updated = productService.updateProduct(admin, mouse.getId(), "", "", new BigDecimal("30"), null, "");

        assertEquals("Mouse", updated.getTitle());
        assertEquals("Silent", updated.getDescription());
        assertEquals("Logitech", updated.getBrand());
        assertEquals(5, updated.getStock());
        assertEquals(new BigDecimal("30.00"), updated.getPrice());
    }

    @Test
    void aDisabledProductIsHiddenFromCustomers() {
        assertFalse(productService.toggleProductActive(admin, mouse.getId()).isActive());

        assertTrue(productService.getActiveProducts().isEmpty());
        assertEquals(1, productService.getAllProductsForAdmin(admin).size());
    }

    @Test
    void onlyAnAdminCanChangeTheCatalog() {
        assertThrows(SecurityException.class, () -> productService.toggleProductActive(sara, mouse.getId()));
    }

    @Test
    void aSearchPhraseCannotBeTooLong() {
        assertThrows(IllegalArgumentException.class, () -> productService.searchProducts("a".repeat(101)));
        assertEquals(1, productService.searchProducts("logi").size());
    }
}
