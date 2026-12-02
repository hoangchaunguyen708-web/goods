package vn.ued.student_goods.features.products.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import vn.ued.student_goods.features.products.entity.Category;

public interface CategoryRepository extends JpaRepository<Category, Long> {
    List<Category> findByActiveTrueOrderByCategoryIdAsc();

    Optional<Category> findByCategoryName(String categoryName);
}
