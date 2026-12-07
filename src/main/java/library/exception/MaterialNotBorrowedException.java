package library.exception;

/** Ödünçte olmayan bir materyal iade edilmek istendiğinde fırlatılır. */
public class MaterialNotBorrowedException extends LibraryException {

    private static final long serialVersionUID = 1L;

    public MaterialNotBorrowedException(String message) {
        super(message);
    }
}
