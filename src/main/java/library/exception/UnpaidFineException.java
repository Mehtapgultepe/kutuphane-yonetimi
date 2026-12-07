package library.exception;

import java.math.BigDecimal;

/** Ödenmemiş cezası olan üye yeni materyal ödünç almak istediğinde fırlatılır. */
public class UnpaidFineException extends LibraryException {

    private static final long serialVersionUID = 1L;

    public UnpaidFineException(String memberId, BigDecimal balance) {
        super("Üyenin ödenmemiş cezası var (" + balance + " TL): " + memberId);
    }
}
