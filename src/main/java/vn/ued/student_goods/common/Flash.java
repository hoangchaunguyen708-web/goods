package vn.ued.student_goods.common;

import jakarta.servlet.http.HttpSession;

/** Thông báo một lần, lưu tạm trong session và hiển thị ở lần tải trang kế tiếp. */
public final class Flash {
    public static final String OK = "flashOk";
    public static final String ERROR = "flashError";

    private Flash() {
    }

    public static void ok(HttpSession session, String message) {
        session.setAttribute(OK, message);
    }

    public static void error(HttpSession session, String message) {
        session.setAttribute(ERROR, message);
    }
}
