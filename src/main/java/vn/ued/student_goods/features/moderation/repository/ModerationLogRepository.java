package vn.ued.student_goods.features.moderation.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import vn.ued.student_goods.features.moderation.entity.ProductModerationLog;

public interface ModerationLogRepository extends JpaRepository<ProductModerationLog, Long> {
    List<ProductModerationLog> findTop30ByOrderByCreatedAtDesc();
}
