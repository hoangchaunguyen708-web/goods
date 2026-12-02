package vn.ued.student_goods.common;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Map;
import org.springframework.stereotype.Component;

/** Bean "fmt" dùng trong Thymeleaf: định dạng tiền, ngày giờ và nhãn trạng thái tiếng Việt. */
@Component("fmt")
public class Fmt {
    private static final ZoneId ZONE = ZoneId.of("Asia/Ho_Chi_Minh");
    private static final DateTimeFormatter DT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final DateTimeFormatter D = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private static final Map<String, String> PRODUCT = Map.of(
            "PENDING", "Chờ duyệt", "APPROVED", "Đang hiển thị", "REJECTED", "Đã từ chối",
            "HIDDEN", "Đã ẩn", "SOLD_OUT", "Hết hàng");
    private static final Map<String, String> SUPPORT = Map.of(
            "WAITING", "Chờ xử lý", "PROCESSING", "Đang xử lý", "RESOLVED", "Đã xử lý", "CLOSED", "Đã đóng");
    private static final Map<String, String> CONTRACT = Map.of(
            "DRAFT", "Bản nháp", "WAITING_SIGNATURE", "Chờ ký", "EFFECTIVE", "Đang hiệu lực",
            "LIQUIDATED", "Đã thanh lý", "CANCELLED", "Đã hủy");
    private static final Map<String, String> DEPOSIT = Map.of(
            "NOT_PAID", "Chưa nhận cọc", "HELD", "Đang giữ cọc", "REFUNDED", "Đã hoàn cọc",
            "PARTIALLY_DEDUCTED", "Hoàn cọc một phần", "FORFEITED", "Mất cọc");
    private static final Map<String, String> TONE = Map.ofEntries(
            Map.entry("PENDING", "warn"), Map.entry("WAITING", "warn"), Map.entry("WAITING_SIGNATURE", "warn"),
            Map.entry("APPROVED", "ok"), Map.entry("CONFIRMED", "ok"), Map.entry("COMPLETED", "ok"),
            Map.entry("RESOLVED", "ok"), Map.entry("EFFECTIVE", "ok"), Map.entry("ACTIVE", "ok"),
            Map.entry("SIGNED", "ok"), Map.entry("REFUNDED", "ok"),
            Map.entry("REJECTED", "bad"), Map.entry("CANCELLED", "bad"), Map.entry("LOCKED", "bad"),
            Map.entry("DISPUTED", "bad"), Map.entry("FORFEITED", "bad"), Map.entry("DECLINED", "bad"),
            Map.entry("PROCESSING", "gold"), Map.entry("IN_PROGRESS", "gold"), Map.entry("HELD", "gold"));

    public String money(long v) {
        DecimalFormatSymbols s = new DecimalFormatSymbols(Locale.ROOT);
        s.setGroupingSeparator('.');
        return new DecimalFormat("#,##0", s).format(v) + "đ";
    }

    public String dt(Instant t) {
        return t == null ? "—" : DT.format(t.atZone(ZONE));
    }

    public String date(Instant t) {
        return t == null ? "—" : D.format(t.atZone(ZONE));
    }

    public String d(LocalDate d) {
        return d == null ? "—" : D.format(d);
    }

    public String tone(String code) {
        return TONE.getOrDefault(code, "ink");
    }

    public String productStatus(String c) {
        return PRODUCT.getOrDefault(c, c);
    }

    public String supportStatus(String c) {
        return SUPPORT.getOrDefault(c, c);
    }

    public String contractStatus(String c) {
        return CONTRACT.getOrDefault(c, c);
    }

    public String depositStatus(String c) {
        return DEPOSIT.getOrDefault(c, c);
    }

    public String signatureStatus(String c) {
        return switch (c) {
            case "SIGNED" -> "Đã ký";
            case "DECLINED" -> "Từ chối";
            default -> "Chờ ký";
        };
    }

    /** Nhãn trạng thái đơn hàng, phụ thuộc loại đơn (BUY/RENT). */
    public String orderStatus(String status, String type) {
        boolean rent = "RENT".equals(type);
        return switch (status) {
            case "PENDING" -> "Chờ xác nhận";
            case "CONFIRMED" -> rent ? "Chờ bàn giao" : "Đã xác nhận";
            case "IN_PROGRESS" -> rent ? "Đang thuê" : "Đang thực hiện";
            case "COMPLETED" -> rent ? "Đã hoàn trả" : "Hoàn thành";
            case "REJECTED" -> "Đã từ chối";
            case "CANCELLED" -> "Đã hủy";
            case "DISPUTED" -> "Tranh chấp";
            default -> status;
        };
    }

    public String roleLabel(String roleCode) {
        return switch (roleCode) {
            case "ADMIN" -> "Quản trị viên";
            case "STAFF" -> "Nhân viên quản lý";
            default -> "Sinh viên";
        };
    }
}
