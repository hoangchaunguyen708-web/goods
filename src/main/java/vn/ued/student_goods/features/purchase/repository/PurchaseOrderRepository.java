package vn.ued.student_goods.features.purchase.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import vn.ued.student_goods.features.purchase.entity.PurchaseOrder;

public interface PurchaseOrderRepository extends JpaRepository<PurchaseOrder, Long> {
    Optional<PurchaseOrder> findByOrderCode(String orderCode);

    boolean existsByOrderCode(String orderCode);

    @Query("select o from PurchaseOrder o where o.orderType = :type and (o.buyer.userId = :uid or o.seller.userId = :uid) order by o.createdAt desc")
    List<PurchaseOrder> findForUser(@Param("type") String type, @Param("uid") Long uid);

    long countByOrderType(String orderType);

    long countBySellerUserIdAndOrderTypeAndOrderStatus(Long sellerId, String orderType, String orderStatus);
}
