package library.factory;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import library.exception.InvalidInputException;
import library.model.Member;
import library.model.MemberType;
import library.policy.FacultyPolicy;
import library.policy.StudentPolicy;

class MemberFactoryTest {

    private MemberFactory factory;

    @BeforeEach
    void setUp() {
        factory = new MemberFactory();
    }

    @Test
    void create_student_usesStudentPolicy() {
        Member member = factory.create(MemberType.STUDENT, "U1", "Ayşe");
        assertInstanceOf(StudentPolicy.class, member.getPolicy());
        assertEquals("Ayşe", member.getName());
    }

    @Test
    void create_faculty_usesFacultyPolicy() {
        Member member = factory.create(MemberType.FACULTY, "U2", "Ahmet Hoca");
        assertInstanceOf(FacultyPolicy.class, member.getPolicy());
    }

    @Test
    void create_nullType_throwsInvalidInputException() {
        assertThrows(InvalidInputException.class, () -> factory.create(null, "U1", "Ayşe"));
    }
}
