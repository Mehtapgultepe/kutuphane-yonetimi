package library.exception;

/** Aranan bir kayıt (materyal, üye, ödünç kaydı) bulunamadığında fırlatılır. */
public abstract class EntityNotFoundException extends LibraryException {

    private static final long serialVersionUID = 1L;

    protected EntityNotFoundException(String message) {
        super(message);
    }
}
