package shop.service;

import org.junit.jupiter.api.Test;
import shop.repository.InMemoryPasswordResetTokenRepository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AccountServicesTest extends ServiceTestBase {
    @Test
    void anEmailBelongsToOneUserOnly() {
        assertThrows(IllegalArgumentException.class,
                () -> authService.register("Other", "SARA@shop.com", null, "123456"));
    }

    @Test
    void onlyOneFirstAdminCanBeCreated() {
        assertThrows(SecurityException.class,
                () -> authService.registerFirstAdmin("Other", "other@shop.com", null, "123456"));
    }

    @Test
    void aUserCanKeepTheirOwnEmailWhenEditingTheProfile() {
        UserSession session = new UserSession();
        session.start(sara);

        new ProfileService(users, session).updateProfile("Sara New", "sara@shop.com", "");

        assertEquals("Sara New", users.findByEmail("sara@shop.com").orElseThrow().getFullName());
    }

    @Test
    void aRecoveryCodeWorksOnlyOnce() {
        PasswordRecoveryService recovery = new PasswordRecoveryService(users,
                new InMemoryPasswordResetTokenRepository(), new Pbkdf2PasswordHasher());
        String code = recovery.requestPasswordReset("sara@shop.com");

        recovery.resetPassword("sara@shop.com", code, "newpass1");

        assertSame(sara, authService.login("sara@shop.com", "newpass1"));
        assertThrows(IllegalArgumentException.class,
                () -> recovery.resetPassword("sara@shop.com", code, "newpass2"));
    }
}
