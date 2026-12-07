package library.exception;

/** Tarih mantıksız olduğunda (ör. iade tarihi ödünç tarihinden önce) fırlatılır. */
public class InvalidDateException extends LibraryException {

    private static final long serialVersionUID = 1L;

    public InvalidDateException(String message) {
        super(message);
    }
}
