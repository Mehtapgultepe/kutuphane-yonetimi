package library.repository;

import java.util.List;
import java.util.Optional;

import library.model.Loan;

public interface LoanRepository extends Repository<Loan> {

    List<Loan> findByMemberId(String memberId);

    List<Loan> findActiveByMemberId(String memberId);

    Optional<Loan> findActiveByMaterialId(String materialId);
}
