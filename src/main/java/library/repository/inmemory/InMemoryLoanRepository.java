package library.repository.inmemory;

import java.util.List;
import java.util.Optional;

import library.model.Loan;
import library.repository.LoanRepository;

public class InMemoryLoanRepository extends InMemoryRepository<Loan> implements LoanRepository {

    @Override
    public List<Loan> findByMemberId(String memberId) {
        return findAll().stream()
                .filter(loan -> loan.getMember().getId().equals(memberId))
                .toList();
    }

    @Override
    public List<Loan> findActiveByMemberId(String memberId) {
        return findByMemberId(memberId).stream()
                .filter(Loan::isActive)
                .toList();
    }

    @Override
    public Optional<Loan> findActiveByMaterialId(String materialId) {
        return findAll().stream()
                .filter(Loan::isActive)
                .filter(loan -> loan.getMaterial().getId().equals(materialId))
                .findFirst();
    }
}
