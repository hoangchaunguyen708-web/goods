package vn.ued.student_goods.features.support.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestParam;
import vn.ued.student_goods.common.Flash;
import vn.ued.student_goods.features.support.entity.SupportRequest;
import vn.ued.student_goods.features.support.service.SupportService;
import vn.ued.student_goods.features.users.entity.AppUser;
import vn.ued.student_goods.features.users.service.UserService;

@Controller
public class SupportController {
    private final SupportService supports;
    private final UserService users;

    public SupportController(SupportService supports, UserService users) {
        this.supports = supports;
        this.users = users;
    }

    @GetMapping("/support")
    public String mine(@RequestAttribute("me") AppUser me, Model model) {
        model.addAttribute("requests", supports.mine(me));
        model.addAttribute("topics", SupportService.TOPICS);
        return "support/mine";
    }

    @PostMapping("/support")
    public String create(@RequestAttribute("me") AppUser me, @RequestParam String topic,
                         @RequestParam(defaultValue = "") String target, @RequestParam String content, HttpSession session) {
        SupportRequest s = supports.create(me, topic, target, content);
        Flash.ok(session, "Đã gửi phản ánh " + s.getSupportCode() + " tới bộ phận nhân viên quản lý.");
        return "redirect:/support/" + s.getSupportCode();
    }

    /** M39: chi tiết và tiến độ xử lý; nhân viên/quản trị viên thấy thêm biểu mẫu xử lý. */
    @GetMapping("/support/{code}")
    public String detail(@RequestAttribute("me") AppUser me, @PathVariable String code, Model model) {
        SupportRequest s = supports.getForViewer(code, me);
        model.addAttribute("req", s);
        model.addAttribute("canHandle", me.isStaff() || me.isAdmin());
        model.addAttribute("isRequester", s.getRequester().getUserId().equals(me.getUserId()));
        model.addAttribute("staffList", users.staffMembers());
        return "support/detail";
    }

    @PostMapping("/support/{code}/reply")
    public String reply(@RequestAttribute("me") AppUser me, @PathVariable String code,
                        @RequestParam String text, HttpSession session) {
        supports.reply(me, code, text);
        Flash.ok(session, "Đã gửi phản hồi.");
        return "redirect:/support/" + code;
    }

    @PostMapping("/support/{code}/handle")
    public String handle(@RequestAttribute("me") AppUser me, @PathVariable String code, @RequestParam String status,
                         @RequestParam String note, @RequestParam(required = false) Long assigneeId, HttpSession session) {
        supports.handle(me, code, status, note, assigneeId);
        Flash.ok(session, "Đã cập nhật yêu cầu " + code + ".");
        return "redirect:/support/" + code;
    }

    @GetMapping("/staff/reports")
    public String staffQueue(@RequestParam(defaultValue = "") String status, Model model) {
        model.addAttribute("requests", supports.queue(status));
        model.addAttribute("status", status);
        model.addAttribute("mode", "staff");
        return "support/queue";
    }

    @GetMapping("/admin/monitor")
    public String adminMonitor(@RequestParam(defaultValue = "") String status, Model model) {
        model.addAttribute("requests", supports.queue(status));
        model.addAttribute("status", status);
        model.addAttribute("mode", "admin");
        return "support/queue";
    }

    @PostMapping("/admin/monitor/{code}/remind")
    public String remind(@RequestAttribute("me") AppUser me, @PathVariable String code, HttpSession session) {
        SupportRequest s = supports.remind(me, code);
        Flash.ok(session, "Đã gửi nhắc xử lý " + code + (s.getAssignedStaff() == null ? "." : " tới " + s.getAssignedStaff().getFullName() + "."));
        return "redirect:/admin/monitor";
    }
}
