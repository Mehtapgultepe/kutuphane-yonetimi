package library.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import library.exception.DuplicateEntityException;
import library.exception.InvalidInputException;
import library.exception.LibraryException;
import library.exception.MaterialNotFoundException;
import library.exception.MemberNotFoundException;
import library.factory.MaterialFactory;
import library.factory.MemberFactory;
import library.model.Material;
import library.model.MaterialType;
import library.model.Member;
import library.model.MemberType;
import library.repository.inmemory.InMemoryLoanRepository;
import library.repository.inmemory.InMemoryMaterialRepository;
import library.repository.inmemory.InMemoryMemberRepository;

class LibraryTest {

    private static final LocalDate NOV_1 = LocalDate.of(2026, 11, 1);

    private final MaterialFactory materialFactory = new MaterialFactory();
    private final MemberFactory memberFactory = new MemberFactory();

    private Library library;
    private Material book;   // 21 gün
    private Material dvd;    // 7 gün
    private Member student;  // limit 3, günlük 2 TL
    private Member faculty;  // limit 10, günlük 1 TL

    @BeforeEach
    void setUp() {
        library = new Library(new InMemoryMaterialRepository(), new InMemoryMemberRepository(),
                new InMemoryLoanRepository(), new SequentialIdGenerator("L"));

        book = materialFactory.create(MaterialType.BOOK, "B1", "Nutuk");
        dvd = materialFactory.create(MaterialType.DVD, "D1", "Matrix");
        student = memberFactory.create(MemberType.STUDENT, "U1", "Ayşe");
        faculty = memberFactory.create(MemberType.FACULTY, "U2", "Ahmet Hoca");

        library.addMaterial(book);
        library.addMaterial(dvd);
        library.registerMember(student);
        library.registerMember(faculty);
    }

    // ---------- constructor ----------

    @Test
    void constructor_nullRepository_throwsInvalidInputException() {
        assertThrows(InvalidInputException.class, () -> new Library(null, new InMemoryMemberRepository(),
                new InMemoryLoanRepository(), new SequentialIdGenerator("L")));
    }

    // ---------- addMaterial / getMaterial ----------

    @Test
    void addMaterial_newMaterial_canBeRetrieved() {
        Material magazine = materialFactory.create(MaterialType.MAGAZINE, "M1", "Bilim Teknik");
        library.addMaterial(magazine);
        assertSame(magazine, library.getMaterial("M1"));
    }

    @Test
    void addMaterial_duplicateId_throwsDuplicateEntityException() {
        Material sameId = materialFactory.create(MaterialType.MAGAZINE, "B1", "Başka");
        assertThrows(DuplicateEntityException.class, () -> library.addMaterial(sameId));
    }

    @Test
    void addMaterial_null_throwsInvalidInputException() {
        assertThrows(InvalidInputException.class, () -> library.addMaterial(null));
    }

    @Test
    void getMaterial_unknownId_throwsMaterialNotFoundException() {
        MaterialNotFoundException ex = assertThrows(MaterialNotFoundException.class,
                () -> library.getMaterial("YOK"));
        assertEquals("Materyal bulunamadı: YOK", ex.getMessage());
    }

    @Test
    void getMaterial_blankId_throwsInvalidInputException() {
        assertThrows(InvalidInputException.class, () -> library.getMaterial(" "));
    }

    @Test
    void getAllMaterials_returnsAddedMaterials() {
        assertEquals(List.of(book, dvd), library.getAllMaterials());
    }

    // ---------- registerMember / getMember ----------

    @Test
    void registerMember_newMember_canBeRetrieved() {
        Member newMember = memberFactory.create(MemberType.STUDENT, "U3", "Zeynep");
        library.registerMember(newMember);
        assertSame(newMember, library.getMember("U3"));
    }

    @Test
    void registerMember_duplicateId_throwsDuplicateEntityException() {
        Member sameId = memberFactory.create(MemberType.FACULTY, "U1", "Başka");
        assertThrows(DuplicateEntityException.class, () -> library.registerMember(sameId));
    }

    @Test
    void registerMember_null_throwsInvalidInputException() {
        assertThrows(InvalidInputException.class, () -> library.registerMember(null));
    }

    @Test
    void getMember_unknownId_throwsMemberNotFoundException() {
        assertThrows(MemberNotFoundException.class, () -> library.getMember("YOK"));
    }

    // ---------- hiyerarşi ----------

    @Test
    void allLibraryErrors_canBeCaughtAsLibraryException() {
        assertThrows(LibraryException.class, () -> library.getMember("YOK"));
    }
}
