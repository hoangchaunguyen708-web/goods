package vn.ued.student_goods.features.users.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import vn.ued.student_goods.features.users.entity.Role;

public interface RoleRepository extends JpaRepository<Role, Long> {
    Optional<Role> findByRoleCode(String roleCode);
}
