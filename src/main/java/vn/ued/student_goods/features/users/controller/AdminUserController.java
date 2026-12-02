package vn.ued.student_goods.features.users.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestParam;
import vn.ued.student_goods.common.Flash;
import vn.ued.student_goods.common.TextUtil;
import vn.ued.student_goods.features.users.entity.AppUser;
import vn.ued.student_goods.features.users.service.UserService;

/** M07, M08: quản lý danh sách tài khoản, vai trò, khóa/mở khóa (chỉ Quản trị viên). */
@Controller
public class AdminUserController {
    private final UserService users;

    public AdminUserController(UserService users) {
        this.users = users;
    }

    @GetMapping("/admin/users")
    public String list(@RequestParam(defaultValue = "") String q, Model model) {
        String kw = TextUtil.fold(q.trim());
        model.addAttribute("users", users.listAll().stream()
                .filter(u -> kw.isEmpty() || TextUtil.fold(u.getFullName() + " " + u.getEmail() + " " + u.getStudentCode()).contains(kw))
                .toList());
        model.addAttribute("q", q);
        return "users/list";
    }

    @PostMapping("/admin/users")
    public String create(@RequestParam String fullName, @RequestParam String studentCode, @RequestParam String email,
                         @RequestParam String faculty, @RequestParam String role, HttpSession session) {
        users.create(fullName, studentCode, faculty, email, UserService.DEFAULT_PASSWORD, role);
        Flash.ok(session, "Đã tạo tài khoản " + fullName + ". Mật khẩu mặc định: " + UserService.DEFAULT_PASSWORD);
        return "redirect:/admin/users";
    }

    @PostMapping("/admin/users/{id}/role")
    public String role(@RequestAttribute("me") AppUser me, @PathVariable Long id, @RequestParam String role, HttpSession session) {
        users.changeRole(me, id, role);
        Flash.ok(session, "Đã cập nhật vai trò tài khoản.");
        return "redirect:/admin/users";
    }

    @PostMapping("/admin/users/{id}/toggle")
    public String toggle(@RequestAttribute("me") AppUser me, @PathVariable Long id, HttpSession session) {
        AppUser u = users.toggleLock(me, id);
        Flash.ok(session, (u.isActive() ? "Đã mở khóa tài khoản " : "Đã khóa tài khoản ") + u.getFullName() + ".");
        return "redirect:/admin/users";
    }
}
