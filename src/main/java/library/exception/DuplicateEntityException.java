package library.exception;

/** Aynı id ile ikinci bir kayıt eklenmeye çalışıldığında fırlatılır. */
public class DuplicateEntityException extends LibraryException {

    private static final long serialVersionUID = 1L;

    public DuplicateEntityException(String message) {
        super(message);
    }
}
