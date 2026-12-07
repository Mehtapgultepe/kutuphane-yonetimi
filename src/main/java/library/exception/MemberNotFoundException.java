package library.exception;

public class MemberNotFoundException extends EntityNotFoundException {

    private static final long serialVersionUID = 1L;

    public MemberNotFoundException(String memberId) {
        super("Üye bulunamadı: " + memberId);
    }
}
