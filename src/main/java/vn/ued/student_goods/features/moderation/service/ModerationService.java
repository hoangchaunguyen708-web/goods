package vn.ued.student_goods.features.moderation.service;

import java.time.Instant;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.ued.student_goods.common.BusinessException;
import vn.ued.student_goods.common.TextUtil;
import vn.ued.student_goods.features.moderation.entity.ProductModerationLog;
import vn.ued.student_goods.features.moderation.repository.ModerationLogRepository;
import vn.ued.student_goods.features.products.entity.Product;
import vn.ued.student_goods.features.products.repository.ProductRepository;
import vn.ued.student_goods.features.users.entity.AppUser;

/** M37, M38: kiểm duyệt tin đăng, xử lý tin vi phạm và lưu nhật ký kiểm duyệt. */
@Service
@Transactional
public class ModerationService {
    private final ProductRepository products;
    private final ModerationLogRepository logs;

    public ModerationService(ProductRepository products, ModerationLogRepository logs) {
        this.products = products;
        this.logs = logs;
    }

    @Transactional(readOnly = true)
    public List<Product> pending() {
        return products.findByProductStatusOrderByCreatedAtAsc("PENDING");
    }

    @Transactional(readOnly = true)
    public List<Product> all(String status) {
        List<Product> all = products.findAllByOrderByCreatedAtDesc();
        if (TextUtil.blank(status)) return all;
        return all.stream().filter(p -> p.getProductStatus().equals(status)).toList();
    }

    @Transactional(readOnly = true)
    public List<ProductModerationLog> recentLogs() {
        return logs.findTop30ByOrderByCreatedAtDesc();
    }

    public Product approve(AppUser staff, Long productId) {
        Product p = find(productId);
        if ("APPROVED".equals(p.getProductStatus()) || "SOLD_OUT".equals(p.getProductStatus())) {
            throw new BusinessException("Tin đăng này đã được hiển thị.");
        }
        String action = "HIDDEN".equals(p.getProductStatus()) ? "RESTORE" : "APPROVE";
        p.setProductStatus(p.getQuantity() > 0 ? "APPROVED" : "SOLD_OUT");
        p.setRejectionReason(null);
        return finish(p, staff, action, null);
    }

    public Product reject(AppUser staff, Long productId, String reason) {
        reason = TextUtil.trim(reason);
        if (reason.length() < 5) throw new BusinessException("Vui lòng nhập lý do từ chối (ít nhất 5 ký tự).");
        Product p = find(productId);
        if ("REJECTED".equals(p.getProductStatus())) throw new BusinessException("Tin đăng này đã bị từ chối trước đó.");
        p.setProductStatus("REJECTED");
        p.setRejectionReason(reason);
        return finish(p, staff, "REJECT", reason);
    }

    /** M38: ẩn/gỡ tin vi phạm đang hiển thị và lưu lý do. */
    public Product hide(AppUser staff, Long productId, String reason) {
        reason = TextUtil.trim(reason);
        if (reason.length() < 5) throw new BusinessException("Vui lòng nhập lý do gỡ tin (ít nhất 5 ký tự).");
        Product p = find(productId);
        if (!"APPROVED".equals(p.getProductStatus()) && !"SOLD_OUT".equals(p.getProductStatus())) {
            throw new BusinessException("Chỉ có thể gỡ tin đang hiển thị.");
        }
        p.setProductStatus("HIDDEN");
        p.setRejectionReason(reason);
        return finish(p, staff, "HIDE", reason);
    }

    public Product restore(AppUser staff, Long productId) {
        Product p = find(productId);
        if (!"HIDDEN".equals(p.getProductStatus())) throw new BusinessException("Tin đăng này không ở trạng thái đã ẩn.");
        p.setProductStatus(p.getQuantity() > 0 ? "APPROVED" : "SOLD_OUT");
        p.setRejectionReason(null);
        return finish(p, staff, "RESTORE", null);
    }

    private Product find(Long id) {
        return products.findById(id).orElseThrow(() -> new BusinessException("Không tìm thấy tin đăng."));
    }

    private Product finish(Product p, AppUser staff, String action, String reason) {
        p.setUpdatedAt(Instant.now());
        products.save(p);
        ProductModerationLog log = new ProductModerationLog();
        log.setProduct(p);
        log.setStaff(staff);
        log.setAction(action);
        log.setReason(reason);
        logs.save(log);
        return p;
    }
}
