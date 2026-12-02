package vn.ued.student_goods.features.purchase.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import vn.ued.student_goods.features.purchase.entity.OrderItem;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {
    boolean existsByProductProductId(Long productId);
}
