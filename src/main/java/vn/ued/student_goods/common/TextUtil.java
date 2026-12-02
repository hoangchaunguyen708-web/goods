package vn.ued.student_goods.common;

import java.text.Normalizer;
import java.util.Locale;

public final class TextUtil {
    private TextUtil() {
    }

    /** Bỏ dấu tiếng Việt và chuyển về chữ thường để tìm kiếm không phân biệt dấu. */
    public static String fold(String s) {
        if (s == null) return "";
        String n = Normalizer.normalize(s, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        return n.replace('đ', 'd').replace('Đ', 'D').toLowerCase(Locale.ROOT);
    }

    public static boolean blank(String s) {
        return s == null || s.isBlank();
    }

    public static String trim(String s) {
        return s == null ? "" : s.trim();
    }
}
