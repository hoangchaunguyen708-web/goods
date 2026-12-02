package vn.ued.student_goods.features.purchase.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import vn.ued.student_goods.features.purchase.entity.OrderStatusHistory;

public interface OrderHistoryRepository extends JpaRepository<OrderStatusHistory, Long> {
    List<OrderStatusHistory> findByPurchaseOrderOrderIdOrderByChangedAtAsc(Long orderId);
}
