package vn.ued.student_goods.features.moderation.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestParam;
import vn.ued.student_goods.common.BusinessException;
import vn.ued.student_goods.common.Flash;
import vn.ued.student_goods.common.WebUtil;
import vn.ued.student_goods.features.moderation.service.ModerationService;
import vn.ued.student_goods.features.products.entity.Product;
import vn.ued.student_goods.features.users.entity.AppUser;

@Controller
public class ModerationController {
    private final ModerationService moderation;

    public ModerationController(ModerationService moderation) {
        this.moderation = moderation;
    }

    /** Nhân viên quản lý: hàng đợi tin chờ duyệt và lịch sử kiểm duyệt. */
    @GetMapping("/staff/moderation")
    public String staffPage(Model model) {
        model.addAttribute("pending", moderation.pending());
        model.addAttribute("logs", moderation.recentLogs());
        return "moderation/staff";
    }

    /** Quản trị viên: rà soát toàn bộ tin đăng. */
    @GetMapping("/admin/moderation")
    public String adminPage(@RequestParam(defaultValue = "") String status, Model model) {
        model.addAttribute("products", moderation.all(status));
        model.addAttribute("status", status);
        return "moderation/admin";
    }

    /** Dùng chung cho nhân viên và quản trị viên (cả hai đều qua được tiền tố /staff). */
    @PostMapping("/staff/moderation/{id}/{action}")
    public String act(@RequestAttribute("me") AppUser me, @PathVariable Long id, @PathVariable String action,
                      @RequestParam(defaultValue = "") String reason, HttpServletRequest req, HttpSession session) {
        Product p;
        String msg;
        switch (action) {
            case "approve" -> {
                p = moderation.approve(me, id);
                msg = "Đã duyệt và hiển thị \"" + p.getProductName() + "\".";
            }
            case "reject" -> {
                p = moderation.reject(me, id, reason);
                msg = "Đã từ chối tin đăng \"" + p.getProductName() + "\".";
            }
            case "hide" -> {
                p = moderation.hide(me, id, reason);
                msg = "Đã gỡ tin \"" + p.getProductName() + "\" khỏi chợ.";
            }
            case "restore" -> {
                p = moderation.restore(me, id);
                msg = "Đã khôi phục tin \"" + p.getProductName() + "\".";
            }
            default -> throw new BusinessException("Thao tác không hợp lệ.");
        }
        Flash.ok(session, msg);
        return "redirect:" + WebUtil.back(req, "/staff/moderation");
    }
}
