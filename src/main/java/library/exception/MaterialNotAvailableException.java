package library.exception;

/** Materyal başka bir üyede ödünçteyken tekrar ödünç alınmak istendiğinde fırlatılır. */
public class MaterialNotAvailableException extends LibraryException {

    private static final long serialVersionUID = 1L;

    public MaterialNotAvailableException(String materialId) {
        super("Materyal şu anda başka bir üyede ödünçte: " + materialId);
    }
}
