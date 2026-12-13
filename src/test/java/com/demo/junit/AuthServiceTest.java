package com.demo.junit;

import com.demo.model.User;
import com.demo.repository.DataStore;
import com.demo.service.AuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AuthServiceTest {
    private final DataStore dataStore = DataStore.getInstance();
    private AuthService service;

    @BeforeEach
    void resetData() {
        dataStore.reset();
        service = new AuthService(dataStore);
    }

    @Test
    void tcJu02_loginReturnsActiveSeedAccounts() {
        User admin = service.login("admin", "Admin@123");
        User student = service.login("sinhvien", "Sv@12345");

        assertAll(
                () -> assertEquals("ADMIN", admin.getRole()),
                () -> assertTrue(admin.isActive()),
                () -> assertEquals("sinhvien", student.getUsername()),
                () -> assertTrue(student.isActive())
        );
    }

    @Test
    void tcJu03_loginRejectsBlankUnknownWrongPasswordAndLockedUser() {
        assertAll(
                () -> assertThrows(IllegalArgumentException.class, () -> service.login("", "x")),
                () -> assertThrows(IllegalArgumentException.class, () -> service.login("missing", "x")),
                () -> assertThrows(IllegalArgumentException.class, () -> service.login("admin", "admin@123")),
                () -> assertThrows(IllegalStateException.class, () -> service.login("lockeduser", "Lock@123"))
        );
    }

    @Test
    void tcJu04_registerAcceptsUsernameAndPasswordBoundaryLengths() {
        User min = service.register("Ab_1", "min@example.vn", "Abc123", "Abc123");
        String maxUsername = "abcdefghijklmnopqrst";
        String maxPassword = "Abcdefghijklmnopqrs1";
        User max = service.register(maxUsername, "max@example.vn", maxPassword, maxPassword);

        assertAll(
                () -> assertEquals("USER", min.getRole()),
                () -> assertTrue(min.isActive()),
                () -> assertEquals(20, max.getUsername().length()),
                () -> assertTrue(max.isActive())
        );
    }

    @Test
    void tcJu05_registerRejectsInvalidBoundariesAndDuplicatesWithoutAddingUsers() {
        int initialCount = dataStore.getUsers().size();

        assertAll(
                () -> assertThrows(IllegalArgumentException.class,
                        () -> service.register("abc", "short@example.vn", "Abc123", "Abc123")),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> service.register("valid_user", "bad-email", "Abc123", "Abc123")),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> service.register("valid_user", "weak@example.vn", "abc123", "abc123")),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> service.register("valid_user", "mismatch@example.vn", "Abc123", "Abc124")),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> service.register("ADMIN", "new@example.vn", "Abc123", "Abc123")),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> service.register("valid_user", "admin@minishop.vn", "Abc123", "Abc123"))
        );

        assertEquals(initialCount, dataStore.getUsers().size());
    }
}
