package vn.ued.student_goods.features.purchase.controller;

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
import vn.ued.student_goods.features.purchase.entity.PurchaseOrder;
import vn.ued.student_goods.features.purchase.service.OrderSupport;
import vn.ued.student_goods.features.purchase.service.PurchaseService;
import vn.ued.student_goods.features.users.entity.AppUser;

@Controller
public class PurchaseController {
    private final PurchaseService purchases;
    private final OrderSupport support;

    public PurchaseController(PurchaseService purchases, OrderSupport support) {
        this.purchases = purchases;
        this.support = support;
    }

    @PostMapping("/products/{id}/buy")
    public String buy(@RequestAttribute("me") AppUser me, @PathVariable Long id,
                      @RequestParam(defaultValue = "1") int quantity, @RequestParam(defaultValue = "") String note,
                      HttpSession session) {
        PurchaseOrder o = purchases.createBuy(me, id, quantity, note);
        Flash.ok(session, "Đã gửi yêu cầu mua tới " + o.getSeller().getFullName() + ". Mã đơn: " + o.getOrderCode());
        return "redirect:/orders/buy/" + o.getOrderCode();
    }

    @GetMapping("/orders/buy")
    public String list(@RequestAttribute("me") AppUser me, Model model) {
        model.addAttribute("orders", purchases.listFor(me));
        model.addAttribute("type", "BUY");
        return "orders/list";
    }

    @GetMapping("/orders/buy/{code}")
    public String detail(@RequestAttribute("me") AppUser me, @PathVariable String code, Model model) {
        PurchaseOrder o = purchases.getForViewer(code, me);
        model.addAttribute("order", o);
        model.addAttribute("history", support.history(o));
        model.addAttribute("type", "BUY");
        model.addAttribute("isBuyer", o.getBuyer().getUserId().equals(me.getUserId()));
        model.addAttribute("isSeller", o.getSeller().getUserId().equals(me.getUserId()));
        return "orders/detail";
    }

    @PostMapping("/orders/buy/{code}/{action}")
    public String act(@RequestAttribute("me") AppUser me, @PathVariable String code, @PathVariable String action,
                      @RequestParam(defaultValue = "") String reason, HttpServletRequest req, HttpSession session) {
        String msg;
        switch (action) {
            case "confirm" -> {
                purchases.confirm(code, me);
                msg = "Đã xác nhận đơn " + code + ". Hãy liên hệ người mua để bàn giao hàng.";
            }
            case "reject" -> {
                purchases.reject(code, me, reason);
                msg = "Đã từ chối đơn " + code + " và hoàn lại số lượng cho sản phẩm.";
            }
            case "cancel" -> {
                purchases.cancel(code, me);
                msg = "Đã hủy yêu cầu mua " + code + ".";
            }
            case "complete" -> {
                purchases.complete(code, me);
                msg = "Đơn " + code + " đã hoàn tất.";
            }
            default -> throw new BusinessException("Thao tác không hợp lệ.");
        }
        Flash.ok(session, msg);
        return "redirect:" + WebUtil.back(req, "/orders/buy");
    }
}
