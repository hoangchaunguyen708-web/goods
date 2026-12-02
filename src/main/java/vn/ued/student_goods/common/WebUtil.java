package vn.ued.student_goods.common;

import jakarta.servlet.http.HttpServletRequest;
import java.net.URI;

public final class WebUtil {
    private WebUtil() {
    }

    /** Trả về đường dẫn (cùng máy chủ) của trang trước đó, hoặc fallback nếu không có. */
    public static String back(HttpServletRequest req, String fallback) {
        String ref = req.getHeader("Referer");
        if (ref == null || ref.isBlank()) return fallback;
        try {
            URI u = URI.create(ref);
            String path = u.getRawPath();
            if (path == null || path.isEmpty()) return fallback;
            String q = u.getRawQuery();
            return q == null ? path : path + "?" + q;
        } catch (Exception e) {
            return fallback;
        }
    }

    public static String safeNext(String next) {
        if (next == null) return "";
        return next.startsWith("/") && !next.startsWith("//") ? next : "";
    }
}
