package vn.ued.student_goods.features.contracts.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import vn.ued.student_goods.features.contracts.entity.RentalContract;

public interface ContractRepository extends JpaRepository<RentalContract, Long> {
    Optional<RentalContract> findByContractCode(String contractCode);

    boolean existsByContractCode(String contractCode);

    Optional<RentalContract> findByOrderItemOrderItemId(Long orderItemId);

    @Query("select c from RentalContract c where c.orderItem.purchaseOrder.buyer.userId = :uid or c.orderItem.purchaseOrder.seller.userId = :uid order by c.createdAt desc")
    List<RentalContract> findForUser(@Param("uid") Long uid);

    List<RentalContract> findAllByOrderByCreatedAtDesc();
}
