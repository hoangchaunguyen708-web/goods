package vn.ued.student_goods.features.products.repository;

import jakarta.persistence.LockModeType;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import vn.ued.student_goods.features.products.entity.Product;

public interface ProductRepository extends JpaRepository<Product, Long> {
    List<Product> findByProductStatusInOrderByCreatedAtDesc(Collection<String> statuses);

    List<Product> findByOwnerUserIdOrderByCreatedAtDesc(Long ownerId);

    List<Product> findAllByOrderByCreatedAtDesc();

    List<Product> findByProductStatusOrderByCreatedAtAsc(String status);

    List<Product> findTop6ByProductStatusAndQuantityGreaterThanOrderByCreatedAtDesc(String status, int quantity);

    long countByProductStatus(String status);

    /** Khóa dòng sản phẩm khi trừ/cộng tồn kho để tránh bán vượt số lượng. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Product p where p.productId = :id")
    Optional<Product> findByIdForUpdate(@Param("id") Long id);
}
