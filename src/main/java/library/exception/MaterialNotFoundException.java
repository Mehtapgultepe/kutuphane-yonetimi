package library.exception;

public class MaterialNotFoundException extends EntityNotFoundException {

    private static final long serialVersionUID = 1L;

    public MaterialNotFoundException(String materialId) {
        super("Materyal bulunamadı: " + materialId);
    }
}
