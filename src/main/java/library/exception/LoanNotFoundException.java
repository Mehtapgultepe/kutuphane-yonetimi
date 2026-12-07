package library.exception;

public class LoanNotFoundException extends EntityNotFoundException {

    private static final long serialVersionUID = 1L;

    public LoanNotFoundException(String loanId) {
        super("Ödünç kaydı bulunamadı: " + loanId);
    }
}
