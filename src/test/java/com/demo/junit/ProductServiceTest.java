package com.demo.junit;

import com.demo.model.Product;
import com.demo.repository.DataStore;
import com.demo.service.ProductService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ProductServiceTest {
    private final DataStore dataStore = DataStore.getInstance();
    private ProductService service;

    @BeforeEach
    void resetData() {
        dataStore.reset();
        service = new ProductService(dataStore);
    }

    @Test
    void tcJu06_createAcceptsDocumentedBoundaryValuesAndNormalizesCode() {
        Product min = service.create("qa-min", "abc", 1, 0, "Test");
        Product max = service.create("qa-max", "N".repeat(100), 1_000_000_000, 10_000, "Test");

        assertAll(
                () -> assertEquals("QA-MIN", min.getCode()),
                () -> assertEquals(3, min.getName().length()),
                () -> assertEquals(0, min.getQuantity()),
                () -> assertEquals(100, max.getName().length()),
                () -> assertEquals(1_000_000_000, max.getPrice()),
                () -> assertEquals(10_000, max.getQuantity())
        );
    }

    @Test
    void tcJu07_createRejectsInvalidProductFieldsAndDuplicateCode() {
        int initialCount = service.findAll().size();

        assertAll(
                () -> assertThrows(IllegalArgumentException.class, () -> service.create("X", "ab", 1, 0, "Test")),
                () -> assertThrows(IllegalArgumentException.class, () -> service.create("X", "Valid", 0, 0, "Test")),
                () -> assertThrows(IllegalArgumentException.class, () -> service.create("X", "Valid", 1, -1, "Test")),
                () -> assertThrows(IllegalArgumentException.class, () -> service.create("", "Valid", 1, 0, "Test")),
                () -> assertThrows(IllegalArgumentException.class, () -> service.create("X", "Valid", 1, 0, "")),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> service.create("sp001", "Duplicate", 1, 0, "Test"))
        );

        assertEquals(initialCount, service.findAll().size());
    }

    @Test
    void tcJu08_updateExistingProductWithItsOwnCodeOrNewCode() {
        Product existing = service.findById(1).orElseThrow();
        int initialCount = service.findAll().size();

        Product keptCode = service.update(existing.getId(), "SP001", "Updated Keyboard", 2_000_000, 10, "Test");
        assertEquals("SP001", keptCode.getCode());
        Product changedCode = service.update(existing.getId(), "qa-new", "Updated Keyboard 2", 2_100_000, 9, "Test");

        assertAll(
                () -> assertEquals("QA-NEW", changedCode.getCode()),
                () -> assertEquals("Updated Keyboard 2", changedCode.getName()),
                () -> assertEquals(initialCount, service.findAll().size())
        );
    }

    @Test
    void tcJu09_updateRejectsAnotherProductsCodeAndUnknownId() {
        Product existing = service.findById(1).orElseThrow();
        String originalName = existing.getName();

        assertAll(
                () -> assertThrows(IllegalArgumentException.class,
                        () -> service.update(1, "SP002", "Conflict Name", 1000, 1, "Test")),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> service.update(9999, "NEW", "Missing Product", 1000, 1, "Test"))
        );
        assertEquals(originalName, existing.getName());
    }

    @Test
    void tcJu10_searchMatchesCodeNameAndCategoryWithoutCaseSensitivity() {
        List<Product> codeMatch = service.search("sp001");
        List<Product> nameMatch = service.search("KEYCHRON");
        List<Product> categoryMatch = service.search("mAn hInH");

        assertAll(
                () -> assertEquals(1, codeMatch.size()),
                () -> assertEquals("SP001", codeMatch.get(0).getCode()),
                () -> assertEquals(1, nameMatch.size()),
                () -> assertEquals(1, categoryMatch.size()),
                () -> assertEquals(service.findAll().size(), service.search(null).size()),
                () -> assertEquals(service.findAll().size(), service.search("  ").size())
        );
    }

    @Test
    void tcJu11_deleteRemovesExistingIdAndReturnsFalseForUnknownId() {
        int initialCount = service.findAll().size();

        assertTrue(service.delete(1));
        assertFalse(service.delete(9999));
        assertEquals(initialCount - 1, service.findAll().size());
        assertTrue(service.findById(1).isEmpty());
    }
}
