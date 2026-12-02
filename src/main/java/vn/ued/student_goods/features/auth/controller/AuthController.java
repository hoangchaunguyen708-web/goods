package vn.ued.student_goods.features.auth.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestParam;
import vn.ued.student_goods.common.BusinessException;
import vn.ued.student_goods.common.Flash;
import vn.ued.student_goods.common.WebUtil;
import vn.ued.student_goods.config.AuthInterceptor;
import vn.ued.student_goods.features.auth.service.AuthService;
import vn.ued.student_goods.features.users.entity.AppUser;
import vn.ued.student_goods.features.users.service.UserService;

/** M01–M03: đăng ký, đăng nhập, đăng xuất. */
@Controller
public class AuthController {
    private final AuthService auth;
    private final UserService users;
    private final boolean demo;

    public AuthController(AuthService auth, UserService users, @Value("${app.demo-login:true}") boolean demo) {
        this.auth = auth;
        this.users = users;
        this.demo = demo;
    }

    @GetMapping("/login")
    public String loginPage(@RequestAttribute(value = "me", required = false) AppUser me,
                            @RequestParam(required = false) String next, Model model) {
        if (me != null) return "redirect:/dashboard";
        model.addAttribute("next", WebUtil.safeNext(next));
        model.addAttribute("demoEnabled", demo);
        model.addAttribute("demoAccounts", demo ? users.demoAccounts() : List.of());
        return "auth/login";
    }

    @PostMapping("/login")
    public String login(@RequestParam String email, @RequestParam String password,
                        @RequestParam(required = false) String next, HttpServletRequest req) {
        return startSession(req, auth.login(email, password), next);
    }

    @PostMapping("/login/quick")
    public String quick(@RequestParam String email, @RequestParam(required = false) String next, HttpServletRequest req) {
        if (!demo) throw new BusinessException("Đăng nhập nhanh đã bị tắt.");
        return startSession(req, auth.loginDemo(email), next);
    }

    @GetMapping("/register")
    public String registerPage(@RequestAttribute(value = "me", required = false) AppUser me) {
        if (me != null) return "redirect:/dashboard";
        return "auth/register";
    }

    @PostMapping("/register")
    public String register(@RequestParam String fullName, @RequestParam String studentCode,
                           @RequestParam String faculty, @RequestParam String email,
                           @RequestParam String password, HttpServletRequest req) {
        AppUser u = users.register(fullName, studentCode, faculty, email, password);
        return startSession(req, u, null);
    }

    @PostMapping("/logout")
    public String logout(HttpSession session) {
        session.removeAttribute(AuthInterceptor.SESSION_UID);
        Flash.ok(session, "Bạn đã đăng xuất. Hẹn gặp lại!");
        return "redirect:/login";
    }

    private String startSession(HttpServletRequest req, AppUser u, String next) {
        req.changeSessionId();
        HttpSession session = req.getSession();
        session.setAttribute(AuthInterceptor.SESSION_UID, u.getUserId());
        Flash.ok(session, "Xin chào " + u.getFullName() + "!");
        String target = WebUtil.safeNext(next);
        return "redirect:" + (target.isEmpty() ? "/dashboard" : target);
    }
}
