package library.exception;

/** Ceza ödemesi geçersiz olduğunda (sıfır, negatif veya borçtan fazla) fırlatılır. */
public class InvalidPaymentException extends LibraryException {

    private static final long serialVersionUID = 1L;

    public InvalidPaymentException(String message) {
        super(message);
    }
}
