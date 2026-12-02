package vn.ued.student_goods.features.support.service;

import java.time.Instant;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.ued.student_goods.common.BusinessException;
import vn.ued.student_goods.common.TextUtil;
import vn.ued.student_goods.features.products.repository.ProductRepository;
import vn.ued.student_goods.features.purchase.repository.PurchaseOrderRepository;
import vn.ued.student_goods.features.support.entity.SupportReply;
import vn.ued.student_goods.features.support.entity.SupportRequest;
import vn.ued.student_goods.features.support.repository.SupportRepository;
import vn.ued.student_goods.features.users.entity.AppUser;
import vn.ued.student_goods.features.users.repository.UserRepository;

/** M33–M36, M39: gửi, tiếp nhận, phân công, xử lý và theo dõi tiến độ yêu cầu hỗ trợ / phản ánh. */
@Service
@Transactional
public class SupportService {
    public static final List<String> TOPICS = List.of(
            "Đồ bị hư hỏng", "Không đúng mô tả", "Vấn đề sản phẩm đăng bán", "Tranh chấp bàn giao / hoàn cọc",
            "Hỗ trợ hợp đồng thuê", "Báo cáo tin đăng hoặc người dùng vi phạm", "Hỗ trợ tài khoản sinh viên");
    private static final List<String> STATUSES = List.of("WAITING", "PROCESSING", "RESOLVED", "CLOSED");
    private static final Pattern ORDER_CODE = Pattern.compile("\\b((?:MH|TH)\\d{6,})\\b", Pattern.CASE_INSENSITIVE);
    private static final Pattern PRODUCT_REF = Pattern.compile("#(\\d+)");

    private final SupportRepository supports;
    private final PurchaseOrderRepository orders;
    private final ProductRepository products;
    private final UserRepository users;

    public SupportService(SupportRepository supports, PurchaseOrderRepository orders,
                          ProductRepository products, UserRepository users) {
        this.supports = supports;
        this.orders = orders;
        this.products = products;
        this.users = users;
    }

    /** M33: gửi yêu cầu; nếu đối tượng liên quan chứa mã đơn hoặc #mã tin đăng thì liên kết tự động. */
    public SupportRequest create(AppUser requester, String topic, String target, String content) {
        if (!TOPICS.contains(topic)) throw new BusinessException("Vui lòng chọn chủ đề hợp lệ.");
        String text = TextUtil.trim(content);
        if (text.length() < 10) throw new BusinessException("Vui lòng mô tả chi tiết sự việc (ít nhất 10 ký tự).");
        SupportRequest s = new SupportRequest();
        s.setSupportCode(nextCode());
        s.setRequester(requester);
        s.setTopic(topic);
        s.setContent(text);
        String t = TextUtil.trim(target);
        if (t.length() > 250) t = t.substring(0, 250);
        s.setTargetNote(t.isEmpty() ? null : t);
        Matcher m = ORDER_CODE.matcher(t);
        if (m.find()) orders.findByOrderCode(m.group(1).toUpperCase()).ifPresent(s::setRelatedOrder);
        Matcher pm = PRODUCT_REF.matcher(t);
        if (pm.find()) products.findById(Long.valueOf(pm.group(1))).ifPresent(s::setRelatedProduct);
        return supports.save(s);
    }

    @Transactional(readOnly = true)
    public List<SupportRequest> mine(AppUser user) {
        return supports.findByRequesterUserIdOrderByCreatedAtDesc(user.getUserId());
    }

    /** M34: hàng đợi tiếp nhận cho nhân viên / quản trị viên, có thể lọc theo trạng thái. */
    @Transactional(readOnly = true)
    public List<SupportRequest> queue(String status) {
        return TextUtil.blank(status) ? supports.findAllByOrderByUpdatedAtDesc()
                : supports.findBySupportStatusOrderByUpdatedAtDesc(status);
    }

    @Transactional(readOnly = true)
    public SupportRequest getForViewer(String code, AppUser viewer) {
        SupportRequest s = supports.findBySupportCode(code).orElseThrow(() -> new BusinessException("Không tìm thấy yêu cầu hỗ trợ."));
        boolean owner = s.getRequester().getUserId().equals(viewer.getUserId());
        if (!owner && !viewer.isStaff() && !viewer.isAdmin()) throw new BusinessException("Bạn không có quyền xem yêu cầu này.");
        return s;
    }

    /** M35, M36: nhân viên cập nhật trạng thái, phân công người phụ trách và ghi phương án xử lý. */
    public SupportRequest handle(AppUser staff, String code, String status, String note, Long assigneeId) {
        SupportRequest s = getForViewer(code, staff);
        if (!staff.isStaff() && !staff.isAdmin()) throw new BusinessException("Chỉ nhân viên quản lý mới xử lý được yêu cầu.");
        if (!STATUSES.contains(status)) throw new BusinessException("Trạng thái xử lý không hợp lệ.");
        String text = TextUtil.trim(note);
        if (text.isEmpty()) throw new BusinessException("Vui lòng nhập ghi chú / phương án giải quyết.");
        if (assigneeId != null) {
            AppUser a = users.findById(assigneeId).orElseThrow(() -> new BusinessException("Không tìm thấy người phụ trách."));
            if (!a.isStaff() && !a.isAdmin()) throw new BusinessException("Người phụ trách phải là nhân viên quản lý.");
            s.setAssignedStaff(a);
        } else if (s.getAssignedStaff() == null) {
            s.setAssignedStaff(staff);
        }
        s.setSupportStatus(status);
        addReply(s, staff, text);
        return s;
    }

    /** Người gửi hoặc nhân viên bổ sung trao đổi trong yêu cầu. */
    public SupportRequest reply(AppUser sender, String code, String text) {
        SupportRequest s = getForViewer(code, sender);
        String t = TextUtil.trim(text);
        if (t.isEmpty()) throw new BusinessException("Vui lòng nhập nội dung phản hồi.");
        if ("CLOSED".equals(s.getSupportStatus())) throw new BusinessException("Yêu cầu đã đóng, không thể phản hồi thêm.");
        boolean requester = s.getRequester().getUserId().equals(sender.getUserId());
        if (requester && "RESOLVED".equals(s.getSupportStatus())) s.setSupportStatus("PROCESSING");
        if (!requester && s.getAssignedStaff() == null) s.setAssignedStaff(sender);
        if (!requester && "WAITING".equals(s.getSupportStatus())) s.setSupportStatus("PROCESSING");
        addReply(s, sender, t);
        return s;
    }

    /** M40 (giám sát): quản trị viên nhắc xử lý ưu tiên, tự phân công nếu chưa có người phụ trách. */
    public SupportRequest remind(AppUser admin, String code) {
        SupportRequest s = getForViewer(code, admin);
        if (!admin.isAdmin()) throw new BusinessException("Chỉ quản trị viên mới gửi được nhắc xử lý.");
        if ("RESOLVED".equals(s.getSupportStatus()) || "CLOSED".equals(s.getSupportStatus())) {
            throw new BusinessException("Yêu cầu này đã được xử lý xong.");
        }
        if (s.getAssignedStaff() == null) {
            List<AppUser> staff = users.findByRoleRoleCodeOrderByUserIdAsc("STAFF");
            if (!staff.isEmpty()) s.setAssignedStaff(staff.get(0));
        }
        addReply(s, admin, "[Nhắc xử lý ưu tiên] Quản trị viên đề nghị sớm xử lý yêu cầu này.");
        return s;
    }

    private void addReply(SupportRequest s, AppUser sender, String text) {
        SupportReply r = new SupportReply();
        r.setSupport(s);
        r.setSender(sender);
        r.setReplyContent(text);
        s.getReplies().add(r);
        s.setUpdatedAt(Instant.now());
        supports.save(s);
    }

    private String nextCode() {
        long n = supports.count();
        String code;
        do {
            n++;
            code = String.format("PH%03d", n);
        } while (supports.existsBySupportCode(code));
        return code;
    }
}
