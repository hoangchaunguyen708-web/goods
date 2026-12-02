package vn.ued.student_goods.features.rental.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import vn.ued.student_goods.features.rental.entity.RentalDetail;

public interface RentalDetailRepository extends JpaRepository<RentalDetail, Long> {
    Optional<RentalDetail> findByOrderItemOrderItemId(Long orderItemId);
}
