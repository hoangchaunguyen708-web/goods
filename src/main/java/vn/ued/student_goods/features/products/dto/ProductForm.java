package vn.ued.student_goods.features.products.dto;

/** Dữ liệu biểu mẫu đăng/sửa sản phẩm. deposit < 0 nghĩa là dùng mức cọc gợi ý. */
public record ProductForm(String name, Long categoryId, String type, long price, int quantity,
                          String condition, long deposit, String description) {
}
