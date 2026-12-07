package library.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import library.exception.BorrowLimitExceededException;
import library.exception.DuplicateEntityException;
import library.exception.LoanNotFoundException;
import library.exception.MaterialNotAvailableException;
import library.exception.MaterialNotBorrowedException;
import library.exception.MaterialNotFoundException;
import library.exception.MemberNotFoundException;
import library.exception.UnpaidFineException;
import library.model.Loan;
import library.model.Material;
import library.model.Member;
import library.repository.LoanRepository;
import library.repository.MaterialRepository;
import library.repository.MemberRepository;
import library.util.Require;

/**
 * Facade kalıbı: kütüphane işlemlerinin tek giriş noktası.
 * Bağımlılıklar (repository'ler, id üretici) constructor ile dışarıdan verilir (DIP).
 */
public class Library {

    private final MaterialRepository materials;
    private final MemberRepository members;
    private final LoanRepository loans;
    private final IdGenerator loanIdGenerator;

    public Library(MaterialRepository materials, MemberRepository members,
                   LoanRepository loans, IdGenerator loanIdGenerator) {
        this.materials = Require.nonNull(materials, "Materyal repository");
        this.members = Require.nonNull(members, "Üye repository");
        this.loans = Require.nonNull(loans, "Ödünç repository");
        this.loanIdGenerator = Require.nonNull(loanIdGenerator, "Id üretici");
    }

    // ---------- Materyal ----------

    public void addMaterial(Material material) {
        Require.nonNull(material, "Materyal");
        if (materials.existsById(material.getId())) {
            throw new DuplicateEntityException("Bu id ile kayıtlı bir materyal zaten var: " + material.getId());
        }
        materials.save(material);
    }

    public Material getMaterial(String materialId) {
        Require.text(materialId, "Materyal id");
        return materials.findById(materialId)
                .orElseThrow(() -> new MaterialNotFoundException(materialId));
    }

    public List<Material> getAllMaterials() {
        return materials.findAll();
    }

    public boolean isAvailable(String materialId) {
        getMaterial(materialId);
        return loans.findActiveByMaterialId(materialId).isEmpty();
    }

    // ---------- Üye ----------

    public void registerMember(Member member) {
        Require.nonNull(member, "Üye");
        if (members.existsById(member.getId())) {
            throw new DuplicateEntityException("Bu id ile kayıtlı bir üye zaten var: " + member.getId());
        }
        members.save(member);
    }

    public Member getMember(String memberId) {
        Require.text(memberId, "Üye id");
        return members.findById(memberId)
                .orElseThrow(() -> new MemberNotFoundException(memberId));
    }

    public List<Loan> getActiveLoans(String memberId) {
        getMember(memberId);
        return loans.findActiveByMemberId(memberId);
    }

    public List<Loan> getLoanHistory(String memberId) {
        getMember(memberId);
        return loans.findByMemberId(memberId);
    }

    // ---------- Ödünç / iade ----------

    public Loan borrow(String memberId, String materialId, LocalDate borrowDate) {
        Require.nonNull(borrowDate, "Ödünç tarihi");
        Member member = getMember(memberId);
        Material material = getMaterial(materialId);

        if (member.hasUnpaidFine()) {
            throw new UnpaidFineException(memberId, member.getFineBalance());
        }
        int activeLoanCount = loans.findActiveByMemberId(memberId).size();
        if (!member.canBorrowMore(activeLoanCount)) {
            throw new BorrowLimitExceededException(memberId, member.getPolicy().getBorrowLimit());
        }
        if (!isAvailable(materialId)) {
            throw new MaterialNotAvailableException(materialId);
        }

        Loan loan = new Loan(loanIdGenerator.nextId(), member, material, borrowDate);
        loans.save(loan);
        return loan;
    }

    /** Materyali iade eder; gecikme varsa cezayı üyenin borcuna ekler ve ceza tutarını döndürür. */
    public BigDecimal returnMaterial(String materialId, LocalDate returnDate) {
        getMaterial(materialId);
        Loan loan = loans.findActiveByMaterialId(materialId)
                .orElseThrow(() -> new MaterialNotBorrowedException("Materyal şu anda ödünçte değil: " + materialId));

        loan.close(returnDate);
        loans.save(loan);

        BigDecimal fine = loan.calculateFine(returnDate);
        if (fine.signum() > 0) {
            Member member = loan.getMember();
            member.addFine(fine);
            members.save(member);
        }
        return fine;
    }

    // ---------- Ceza ----------

    public Loan getLoan(String loanId) {
        Require.text(loanId, "Ödünç id");
        return loans.findById(loanId)
                .orElseThrow(() -> new LoanNotFoundException(loanId));
    }

    /** Bir ödünç kaydının verilen tarihteki gecikme cezasını hesaplar (borca eklemez). */
    public BigDecimal calculateFine(String loanId, LocalDate asOf) {
        return getLoan(loanId).calculateFine(asOf);
    }

    public void payFine(String memberId, BigDecimal amount) {
        Member member = getMember(memberId);
        member.payFine(amount);
        members.save(member);
    }
}
