package library.factory;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import library.exception.InvalidInputException;
import library.model.Book;
import library.model.Dvd;
import library.model.Magazine;
import library.model.Material;
import library.model.MaterialType;

class MaterialFactoryTest {

    private MaterialFactory factory;

    @BeforeEach
    void setUp() {
        factory = new MaterialFactory();
    }

    @Test
    void create_book_returnsBookWithGivenFields() {
        Material material = factory.create(MaterialType.BOOK, "B1", "Nutuk");
        assertInstanceOf(Book.class, material);
        assertEquals("B1", material.getId());
        assertEquals("Nutuk", material.getTitle());
    }

    @Test
    void create_dvd_returnsDvd() {
        assertInstanceOf(Dvd.class, factory.create(MaterialType.DVD, "D1", "Matrix"));
    }

    @Test
    void create_magazine_returnsMagazine() {
        assertInstanceOf(Magazine.class, factory.create(MaterialType.MAGAZINE, "M1", "Bilim Teknik"));
    }

    @Test
    void create_nullType_throwsInvalidInputException() {
        assertThrows(InvalidInputException.class, () -> factory.create(null, "X1", "Bir şey"));
    }
}
