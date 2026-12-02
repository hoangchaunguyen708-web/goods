package vn.ued.student_goods.features.users.repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import vn.ued.student_goods.features.users.entity.AppUser;

public interface UserRepository extends JpaRepository<AppUser, Long> {
    Optional<AppUser> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByStudentCode(String studentCode);

    List<AppUser> findAllByOrderByUserIdAsc();

    List<AppUser> findByEmailIn(Collection<String> emails);

    List<AppUser> findByRoleRoleCodeOrderByUserIdAsc(String roleCode);

    long countByAccountStatus(String accountStatus);
}
