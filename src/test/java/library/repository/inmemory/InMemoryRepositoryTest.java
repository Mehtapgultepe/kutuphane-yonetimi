package library.repository.inmemory;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import library.exception.InvalidInputException;
import library.model.Book;
import library.model.Material;

class InMemoryRepositoryTest {

    private InMemoryMaterialRepository repository;
    private Material book;

    @BeforeEach
    void setUp() {
        repository = new InMemoryMaterialRepository();
        book = new Book("B1", "Nutuk");
    }

    @Test
    void save_thenFindById_returnsSameEntity() {
        repository.save(book);
        assertSame(book, repository.findById("B1").orElseThrow());
    }

    @Test
    void findById_unknownId_returnsEmpty() {
        assertTrue(repository.findById("YOK").isEmpty());
    }

    @Test
    void existsById_reflectsSavedEntities() {
        assertFalse(repository.existsById("B1"));
        repository.save(book);
        assertTrue(repository.existsById("B1"));
    }

    @Test
    void findAll_returnsEntitiesInInsertionOrder() {
        Material second = new Book("B2", "Simyacı");
        repository.save(book);
        repository.save(second);
        assertEquals(List.of(book, second), repository.findAll());
    }

    @Test
    void findAll_returnedListCannotBeModified() {
        repository.save(book);
        List<Material> all = repository.findAll();
        assertThrows(UnsupportedOperationException.class, () -> all.add(new Book("B9", "X")));
    }

    @Test
    void save_null_throwsInvalidInputException() {
        assertThrows(InvalidInputException.class, () -> repository.save(null));
    }
}
