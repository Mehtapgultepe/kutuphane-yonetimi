package library.factory;

import library.model.Member;
import library.model.MemberType;
import library.policy.FacultyPolicy;
import library.policy.MembershipPolicy;
import library.policy.StudentPolicy;
import library.util.Require;

/** Factory kalıbı: üye türüne uygun policy'yi seçip üyeyi oluşturur. */
public class MemberFactory {

    public Member create(MemberType type, String id, String name) {
        return new Member(id, name, policyFor(type));
    }

    private MembershipPolicy policyFor(MemberType type) {
        Require.nonNull(type, "Üye türü");
        return switch (type) {
            case STUDENT -> new StudentPolicy();
            case FACULTY -> new FacultyPolicy();
        };
    }
}
