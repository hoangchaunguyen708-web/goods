package vn.ued.student_goods.features.auth.service;

import org.springframework.stereotype.Service;
import vn.ued.student_goods.common.BusinessException;
import vn.ued.student_goods.common.PasswordHasher;
import vn.ued.student_goods.common.TextUtil;
import vn.ued.student_goods.features.users.entity.AppUser;
import vn.ued.student_goods.features.users.repository.UserRepository;

/** M02: xác thực email + mật khẩu. */
@Service
public class AuthService {
    private final UserRepository users;

    public AuthService(UserRepository users) {
        this.users = users;
    }

    public AppUser login(String email, String password) {
        AppUser u = users.findByEmailIgnoreCase(TextUtil.trim(email)).orElse(null);
        if (u == null || !PasswordHasher.matches(password, u.getPasswordHash())) {
            throw new BusinessException("Email hoặc mật khẩu chưa đúng.");
        }
        if (!u.isActive()) throw new BusinessException("Tài khoản đang bị khóa hoặc chưa kích hoạt.");
        return u;
    }

    public AppUser loginDemo(String email) {
        AppUser u = users.findByEmailIgnoreCase(TextUtil.trim(email)).orElseThrow(() -> new BusinessException("Không tìm thấy tài khoản."));
        if (!u.isActive()) throw new BusinessException("Tài khoản đang bị khóa.");
        return u;
    }
}
