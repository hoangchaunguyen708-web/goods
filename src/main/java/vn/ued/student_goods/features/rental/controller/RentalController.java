package vn.ued.student_goods.features.rental.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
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
import vn.ued.student_goods.features.rental.service.RentalService;
import vn.ued.student_goods.features.users.entity.AppUser;

@Controller
public class RentalController {
    private final RentalService rentals;
    private final OrderSupport support;

    public RentalController(RentalService rentals, OrderSupport support) {
        this.rentals = rentals;
        this.support = support;
    }

    @PostMapping("/products/{id}/rent")
    public String rent(@RequestAttribute("me") AppUser me, @PathVariable Long id,
                       @RequestParam String from, @RequestParam String to,
                       @RequestParam(defaultValue = "1") int quantity, @RequestParam long deposit,
                       @RequestParam String place, @RequestParam(defaultValue = "") String note, HttpSession session) {
        LocalDate start;
        LocalDate end;
        try {
            start = LocalDate.parse(from);
            end = LocalDate.parse(to);
        } catch (DateTimeParseException e) {
            throw new BusinessException("Ngày nhận hoặc ngày trả không hợp lệ.");
        }
        PurchaseOrder o = rentals.createRent(me, id, quantity, start, end, deposit, place, note);
        Flash.ok(session, "Đã gửi yêu cầu thuê tới " + o.getSeller().getFullName() + ". Mã đơn: " + o.getOrderCode());
        return "redirect:/orders/rent/" + o.getOrderCode();
    }

    @GetMapping("/orders/rent")
    public String list(@RequestAttribute("me") AppUser me, Model model) {
        model.addAttribute("orders", rentals.listFor(me));
        model.addAttribute("type", "RENT");
        return "orders/list";
    }

    @GetMapping("/orders/rent/{code}")
    public String detail(@RequestAttribute("me") AppUser me, @PathVariable String code, Model model) {
        PurchaseOrder o = rentals.getForViewer(code, me);
        model.addAttribute("order", o);
        model.addAttribute("history", support.history(o));
        model.addAttribute("type", "RENT");
        model.addAttribute("isBuyer", o.getBuyer().getUserId().equals(me.getUserId()));
        model.addAttribute("isSeller", o.getSeller().getUserId().equals(me.getUserId()));
        return "orders/detail";
    }

    @PostMapping("/orders/rent/{code}/{action}")
    public String act(@RequestAttribute("me") AppUser me, @PathVariable String code, @PathVariable String action,
                      @RequestParam(defaultValue = "") String reason, HttpServletRequest req, HttpSession session) {
        String msg;
        String redirect = null;
        switch (action) {
            case "confirm" -> {
                var c = rentals.confirm(code, me);
                msg = "Đã xác nhận đơn " + code + " và khởi tạo hợp đồng " + c.getContractCode() + ".";
                redirect = "/contracts/" + c.getContractCode();
            }
            case "reject" -> {
                rentals.reject(code, me, reason);
                msg = "Đã từ chối đơn " + code + " và hoàn lại số lượng cho sản phẩm.";
            }
            case "cancel" -> {
                rentals.cancel(code, me);
                msg = "Đã hủy yêu cầu thuê " + code + ".";
            }
            case "handover" -> {
                rentals.handover(code, me, reason);
                msg = "Đã ghi nhận bàn giao và tiền cọc cho đơn " + code + ".";
            }
            case "return" -> {
                rentals.markReturned(code, me, reason);
                msg = "Đã xác nhận hoàn trả đồ, hoàn cọc và thanh lý hợp đồng.";
            }
            default -> throw new BusinessException("Thao tác không hợp lệ.");
        }
        Flash.ok(session, msg);
        return "redirect:" + (redirect != null ? redirect : WebUtil.back(req, "/orders/rent"));
    }
}
