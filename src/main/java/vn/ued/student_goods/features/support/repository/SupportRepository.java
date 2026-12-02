package vn.ued.student_goods.features.support.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import vn.ued.student_goods.features.support.entity.SupportRequest;

public interface SupportRepository extends JpaRepository<SupportRequest, Long> {
    Optional<SupportRequest> findBySupportCode(String supportCode);

    boolean existsBySupportCode(String supportCode);

    List<SupportRequest> findByRequesterUserIdOrderByCreatedAtDesc(Long requesterId);

    List<SupportRequest> findAllByOrderByUpdatedAtDesc();

    List<SupportRequest> findBySupportStatusOrderByUpdatedAtDesc(String status);

    long countBySupportStatus(String status);

    long countByRequesterUserId(Long requesterId);
}
