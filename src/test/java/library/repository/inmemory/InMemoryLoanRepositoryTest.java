package library.repository.inmemory;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import library.model.Book;
import library.model.Dvd;
import library.model.Loan;
import library.model.Member;
import library.policy.StudentPolicy;

class InMemoryLoanRepositoryTest {

    private static final LocalDate DATE = LocalDate.of(2026, 11, 1);

    private InMemoryLoanRepository repository;
    private Member ayse;
    private Member mehmet;
    private Loan activeLoan;
    private Loan closedLoan;
    private Loan otherMemberLoan;

    @BeforeEach
    void setUp() {
        repository = new InMemoryLoanRepository();
        ayse = new Member("U1", "Ayşe", new StudentPolicy());
        mehmet = new Member("U2", "Mehmet", new StudentPolicy());

        activeLoan = new Loan("L1", ayse, new Book("B1", "Nutuk"), DATE);
        closedLoan = new Loan("L2", ayse, new Dvd("D1", "Matrix"), DATE);
        closedLoan.close(DATE.plusDays(2));
        otherMemberLoan = new Loan("L3", mehmet, new Book("B2", "Simyacı"), DATE);

        repository.save(activeLoan);
        repository.save(closedLoan);
        repository.save(otherMemberLoan);
    }

    @Test
    void findByMemberId_returnsAllLoansOfThatMember() {
        assertEquals(List.of(activeLoan, closedLoan), repository.findByMemberId("U1"));
    }

    @Test
    void findByMemberId_unknownMember_returnsEmptyList() {
        assertTrue(repository.findByMemberId("YOK").isEmpty());
    }

    @Test
    void findActiveByMemberId_excludesReturnedLoans() {
        assertEquals(List.of(activeLoan), repository.findActiveByMemberId("U1"));
    }

    @Test
    void findActiveByMaterialId_borrowedMaterial_returnsLoan() {
        assertSame(activeLoan, repository.findActiveByMaterialId("B1").orElseThrow());
    }

    @Test
    void findActiveByMaterialId_returnedMaterial_returnsEmpty() {
        assertTrue(repository.findActiveByMaterialId("D1").isEmpty());
    }
}
