package vn.ued.student_goods.features.users.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestParam;
import vn.ued.student_goods.common.Flash;
import vn.ued.student_goods.features.users.entity.AppUser;
import vn.ued.student_goods.features.users.service.UserService;

/** M05, M06: hồ sơ cá nhân và đổi mật khẩu. */
@Controller
public class ProfileController {
    private final UserService users;

    public ProfileController(UserService users) {
        this.users = users;
    }

    @GetMapping("/profile")
    public String profile() {
        return "users/profile";
    }

    @PostMapping("/profile")
    public String save(@RequestAttribute("me") AppUser me, @RequestParam String fullName,
                       @RequestParam String studentCode, @RequestParam String email,
                       @RequestParam(defaultValue = "") String phone, @RequestParam String faculty,
                       HttpSession session) {
        users.updateProfile(me, fullName, studentCode, email, phone, faculty);
        Flash.ok(session, "Đã lưu thông tin cá nhân.");
        return "redirect:/profile";
    }

    @PostMapping("/profile/password")
    public String password(@RequestAttribute("me") AppUser me, @RequestParam String oldPassword,
                           @RequestParam String newPassword, @RequestParam String confirm, HttpSession session) {
        users.changePassword(me, oldPassword, newPassword, confirm);
        Flash.ok(session, "Đã đổi mật khẩu thành công.");
        return "redirect:/profile";
    }
}
