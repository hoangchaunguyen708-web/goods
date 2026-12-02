package vn.ued.student_goods.common;

/** Lỗi nghiệp vụ có thông điệp tiếng Việt, được hiển thị lại cho người dùng. */
public class BusinessException extends RuntimeException {
    public BusinessException(String message) {
        super(message);
    }
}
