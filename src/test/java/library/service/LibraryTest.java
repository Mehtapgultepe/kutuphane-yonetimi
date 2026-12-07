package library.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import library.exception.BorrowLimitExceededException;
import library.exception.DuplicateEntityException;
import library.exception.InvalidDateException;
import library.exception.InvalidInputException;
import library.exception.InvalidPaymentException;
import library.exception.LibraryException;
import library.exception.LoanNotFoundException;
import library.exception.MaterialNotAvailableException;
import library.exception.MaterialNotBorrowedException;
import library.exception.MaterialNotFoundException;
import library.exception.MemberNotFoundException;
import library.exception.UnpaidFineException;
import library.factory.MaterialFactory;
import library.factory.MemberFactory;
import library.model.Loan;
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

    private void addBooks(int count) {
        for (int i = 1; i <= count; i++) {
            library.addMaterial(materialFactory.create(MaterialType.BOOK, "X" + i, "Kitap " + i));
        }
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

    // ---------- isAvailable ----------

    @Test
    void isAvailable_notBorrowed_returnsTrue() {
        assertTrue(library.isAvailable("B1"));
    }

    @Test
    void isAvailable_borrowed_returnsFalse() {
        library.borrow("U1", "B1", NOV_1);
        assertFalse(library.isAvailable("B1"));
    }

    @Test
    void isAvailable_unknownMaterial_throwsMaterialNotFoundException() {
        assertThrows(MaterialNotFoundException.class, () -> library.isAvailable("YOK"));
    }

    // ---------- borrow ----------

    @Test
    void borrow_validRequest_createsActiveLoanWithDueDate() {
        Loan loan = library.borrow("U1", "D1", NOV_1);
        assertEquals("L1", loan.getId());
        assertTrue(loan.isActive());
        assertEquals(NOV_1.plusDays(7), loan.getDueDate());
    }

    @Test
    void borrow_unknownMember_throwsMemberNotFoundException() {
        assertThrows(MemberNotFoundException.class, () -> library.borrow("YOK", "B1", NOV_1));
    }

    @Test
    void borrow_unknownMaterial_throwsMaterialNotFoundException() {
        assertThrows(MaterialNotFoundException.class, () -> library.borrow("U1", "YOK", NOV_1));
    }

    @Test
    void borrow_nullDate_throwsInvalidInputException() {
        assertThrows(InvalidInputException.class, () -> library.borrow("U1", "B1", null));
    }

    @Test
    void borrow_materialAlreadyBorrowed_throwsMaterialNotAvailableException() {
        library.borrow("U1", "B1", NOV_1);
        assertThrows(MaterialNotAvailableException.class, () -> library.borrow("U2", "B1", NOV_1));
    }

    @Test
    void borrow_studentOverLimit_throwsBorrowLimitExceededException() {
        addBooks(4);
        library.borrow("U1", "X1", NOV_1);
        library.borrow("U1", "X2", NOV_1);
        library.borrow("U1", "X3", NOV_1);
        assertThrows(BorrowLimitExceededException.class, () -> library.borrow("U1", "X4", NOV_1));
    }

    @Test
    void borrow_facultyCanBorrowMoreThanStudentLimit() {
        addBooks(4);
        for (int i = 1; i <= 4; i++) {
            library.borrow("U2", "X" + i, NOV_1);
        }
        assertEquals(4, library.getActiveLoans("U2").size());
    }

    @Test
    void borrow_afterReturning_limitSlotIsFreed() {
        addBooks(4);
        library.borrow("U1", "X1", NOV_1);
        library.borrow("U1", "X2", NOV_1);
        library.borrow("U1", "X3", NOV_1);
        library.returnMaterial("X1", NOV_1.plusDays(2));
        Loan loan = library.borrow("U1", "X4", NOV_1.plusDays(2));
        assertTrue(loan.isActive());
    }

    @Test
    void borrow_memberWithUnpaidFine_throwsUnpaidFineException() {
        library.borrow("U1", "D1", NOV_1);
        library.returnMaterial("D1", NOV_1.plusDays(10)); // 3 gün gecikme -> 6 TL
        assertThrows(UnpaidFineException.class, () -> library.borrow("U1", "B1", NOV_1.plusDays(10)));
    }

    @Test
    void borrow_afterPayingFine_isAllowedAgain() {
        library.borrow("U1", "D1", NOV_1);
        library.returnMaterial("D1", NOV_1.plusDays(10));
        library.payFine("U1", new BigDecimal("6.00"));
        Loan loan = library.borrow("U1", "B1", NOV_1.plusDays(10));
        assertTrue(loan.isActive());
    }

    // ---------- returnMaterial ----------

    @Test
    void returnMaterial_onTime_returnsZeroFineAndMakesMaterialAvailable() {
        library.borrow("U1", "D1", NOV_1);
        BigDecimal fine = library.returnMaterial("D1", NOV_1.plusDays(7));
        assertEquals(new BigDecimal("0.00"), fine);
        assertTrue(library.isAvailable("D1"));
        assertFalse(student.hasUnpaidFine());
    }

    @Test
    void returnMaterial_late_addsFineToMemberBalance() {
        library.borrow("U1", "D1", NOV_1);
        BigDecimal fine = library.returnMaterial("D1", NOV_1.plusDays(10));
        assertEquals(new BigDecimal("6.00"), fine);
        assertEquals(new BigDecimal("6.00"), library.getMember("U1").getFineBalance());
    }

    @Test
    void returnMaterial_lateFaculty_usesFacultyDailyFine() {
        library.borrow("U2", "D1", NOV_1);
        assertEquals(new BigDecimal("3.00"), library.returnMaterial("D1", NOV_1.plusDays(10)));
    }

    @Test
    void returnMaterial_notBorrowed_throwsMaterialNotBorrowedException() {
        assertThrows(MaterialNotBorrowedException.class, () -> library.returnMaterial("B1", NOV_1));
    }

    @Test
    void returnMaterial_unknownMaterial_throwsMaterialNotFoundException() {
        assertThrows(MaterialNotFoundException.class, () -> library.returnMaterial("YOK", NOV_1));
    }

    @Test
    void returnMaterial_dateBeforeBorrowDate_throwsInvalidDateException() {
        library.borrow("U1", "B1", NOV_1);
        assertThrows(InvalidDateException.class, () -> library.returnMaterial("B1", NOV_1.minusDays(1)));
        assertFalse(library.isAvailable("B1"));
    }

    // ---------- getActiveLoans / getLoanHistory ----------

    @Test
    void getActiveLoans_returnsOnlyNotReturnedLoans() {
        Loan bookLoan = library.borrow("U1", "B1", NOV_1);
        library.borrow("U1", "D1", NOV_1);
        library.returnMaterial("D1", NOV_1.plusDays(1));
        assertEquals(List.of(bookLoan), library.getActiveLoans("U1"));
    }

    @Test
    void getActiveLoans_unknownMember_throwsMemberNotFoundException() {
        assertThrows(MemberNotFoundException.class, () -> library.getActiveLoans("YOK"));
    }

    @Test
    void getLoanHistory_includesReturnedLoans() {
        library.borrow("U1", "B1", NOV_1);
        library.borrow("U1", "D1", NOV_1);
        library.returnMaterial("D1", NOV_1.plusDays(1));
        assertEquals(2, library.getLoanHistory("U1").size());
    }

    @Test
    void getLoanHistory_unknownMember_throwsMemberNotFoundException() {
        assertThrows(MemberNotFoundException.class, () -> library.getLoanHistory("YOK"));
    }

    // ---------- getLoan / calculateFine ----------

    @Test
    void getLoan_existingId_returnsLoan() {
        Loan loan = library.borrow("U1", "B1", NOV_1);
        assertSame(loan, library.getLoan(loan.getId()));
    }

    @Test
    void getLoan_unknownId_throwsLoanNotFoundException() {
        assertThrows(LoanNotFoundException.class, () -> library.getLoan("L999"));
    }

    @Test
    void calculateFine_activeOverdueLoan_returnsFineWithoutChargingMember() {
        Loan loan = library.borrow("U1", "D1", NOV_1);
        assertEquals(new BigDecimal("10.00"), library.calculateFine(loan.getId(), NOV_1.plusDays(12)));
        assertFalse(student.hasUnpaidFine());
    }

    @Test
    void calculateFine_unknownLoan_throwsLoanNotFoundException() {
        assertThrows(LoanNotFoundException.class, () -> library.calculateFine("L999", NOV_1));
    }

    @Test
    void calculateFine_dateBeforeBorrowDate_throwsInvalidDateException() {
        Loan loan = library.borrow("U1", "D1", NOV_1);
        assertThrows(InvalidDateException.class, () -> library.calculateFine(loan.getId(), NOV_1.minusDays(1)));
    }

    // ---------- payFine ----------

    @Test
    void payFine_validAmount_reducesBalance() {
        library.borrow("U1", "D1", NOV_1);
        library.returnMaterial("D1", NOV_1.plusDays(10)); // 6 TL
        library.payFine("U1", new BigDecimal("2.00"));
        assertEquals(new BigDecimal("4.00"), library.getMember("U1").getFineBalance());
    }

    @Test
    void payFine_memberWithoutDebt_throwsInvalidPaymentException() {
        assertThrows(InvalidPaymentException.class, () -> library.payFine("U1", new BigDecimal("1.00")));
    }

    @Test
    void payFine_unknownMember_throwsMemberNotFoundException() {
        assertThrows(MemberNotFoundException.class, () -> library.payFine("YOK", BigDecimal.ONE));
    }

    // ---------- hiyerarşi ----------

    @Test
    void allLibraryErrors_canBeCaughtAsLibraryException() {
        assertThrows(LibraryException.class, () -> library.getMember("YOK"));
    }
}
