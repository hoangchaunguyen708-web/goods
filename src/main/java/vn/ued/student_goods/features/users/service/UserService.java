package vn.ued.student_goods.features.users.service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.ued.student_goods.common.BusinessException;
import vn.ued.student_goods.common.PasswordHasher;
import vn.ued.student_goods.common.TextUtil;
import vn.ued.student_goods.features.users.entity.AppUser;
import vn.ued.student_goods.features.users.entity.Role;
import vn.ued.student_goods.features.users.repository.RoleRepository;
import vn.ued.student_goods.features.users.repository.UserRepository;

/** M01, M05, M06, M07, M08: đăng ký, hồ sơ, đổi mật khẩu, danh sách tài khoản, vai trò/trạng thái. */
@Service
@Transactional
public class UserService {
    public static final String DEFAULT_PASSWORD = "123456";
    private static final List<String> DEMO_EMAILS = List.of(
            "minhanh@ued.udn.vn", "hoang@ued.udn.vn", "staff@ued.udn.vn", "admin@ued.udn.vn");
    private static final Pattern EMAIL = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");

    private final UserRepository users;
    private final RoleRepository roles;

    public UserService(UserRepository users, RoleRepository roles) {
        this.users = users;
        this.roles = roles;
    }

    @Transactional(readOnly = true)
    public List<AppUser> demoAccounts() {
        List<AppUser> found = users.findByEmailIn(DEMO_EMAILS);
        List<AppUser> sorted = new ArrayList<>();
        for (String e : DEMO_EMAILS) {
            for (AppUser u : found) if (u.getEmail().equalsIgnoreCase(e) && u.isActive()) sorted.add(u);
        }
        return sorted;
    }

    @Transactional(readOnly = true)
    public List<AppUser> listAll() {
        return users.findAllByOrderByUserIdAsc();
    }

    @Transactional(readOnly = true)
    public List<AppUser> staffMembers() {
        return users.findByRoleRoleCodeOrderByUserIdAsc("STAFF");
    }

    public AppUser register(String fullName, String studentCode, String faculty, String email, String password) {
        return create(fullName, studentCode, faculty, email, password, "STUDENT");
    }

    public AppUser create(String fullName, String studentCode, String faculty, String email, String password, String roleCode) {
        fullName = TextUtil.trim(fullName);
        studentCode = TextUtil.trim(studentCode);
        faculty = TextUtil.trim(faculty);
        email = TextUtil.trim(email).toLowerCase();
        if (fullName.isEmpty()) throw new BusinessException("Vui lòng nhập họ và tên.");
        if (studentCode.isEmpty()) throw new BusinessException("Vui lòng nhập mã số sinh viên / mã cán bộ.");
        if (faculty.isEmpty()) throw new BusinessException("Vui lòng nhập khoa / đơn vị.");
        if (!EMAIL.matcher(email).matches()) throw new BusinessException("Email chưa đúng định dạng.");
        if (password == null || password.length() < 6) throw new BusinessException("Mật khẩu phải có ít nhất 6 ký tự.");
        if (users.existsByEmailIgnoreCase(email)) throw new BusinessException("Email này đã tồn tại trên hệ thống.");
        if (users.existsByStudentCode(studentCode)) throw new BusinessException("Mã số này đã được đăng ký.");
        Role role = roles.findByRoleCode(roleCode).orElseThrow(() -> new BusinessException("Vai trò không hợp lệ."));
        AppUser u = new AppUser();
        u.setRole(role);
        u.setFullName(fullName);
        u.setStudentCode(studentCode);
        u.setFaculty(faculty);
        u.setEmail(email);
        u.setPasswordHash(PasswordHasher.hash(password));
        return users.save(u);
    }

    public void updateProfile(AppUser me, String fullName, String studentCode, String email, String phone, String faculty) {
        fullName = TextUtil.trim(fullName);
        studentCode = TextUtil.trim(studentCode);
        email = TextUtil.trim(email).toLowerCase();
        phone = TextUtil.trim(phone);
        faculty = TextUtil.trim(faculty);
        if (fullName.isEmpty() || studentCode.isEmpty() || faculty.isEmpty()) {
            throw new BusinessException("Vui lòng điền đầy đủ họ tên, mã số và khoa / đơn vị.");
        }
        if (!EMAIL.matcher(email).matches()) throw new BusinessException("Email chưa đúng định dạng.");
        if (!phone.isEmpty() && !phone.matches("[0-9 +.\\-]{8,20}")) throw new BusinessException("Số điện thoại chưa hợp lệ.");
        if (!email.equalsIgnoreCase(me.getEmail()) && users.existsByEmailIgnoreCase(email)) {
            throw new BusinessException("Email này đã được sử dụng bởi tài khoản khác.");
        }
        if (!studentCode.equals(me.getStudentCode()) && users.existsByStudentCode(studentCode)) {
            throw new BusinessException("Mã số này đã được sử dụng bởi tài khoản khác.");
        }
        me.setFullName(fullName);
        me.setStudentCode(studentCode);
        me.setEmail(email);
        me.setPhone(phone.isEmpty() ? null : phone);
        me.setFaculty(faculty);
        me.setUpdatedAt(Instant.now());
        users.save(me);
    }

    public void changePassword(AppUser me, String oldPassword, String newPassword, String confirm) {
        if (!PasswordHasher.matches(oldPassword, me.getPasswordHash())) throw new BusinessException("Mật khẩu hiện tại chưa đúng.");
        if (newPassword == null || newPassword.length() < 6) throw new BusinessException("Mật khẩu mới phải có ít nhất 6 ký tự.");
        if (!newPassword.equals(confirm)) throw new BusinessException("Mật khẩu xác nhận không khớp.");
        me.setPasswordHash(PasswordHasher.hash(newPassword));
        me.setUpdatedAt(Instant.now());
        users.save(me);
    }

    public void changeRole(AppUser admin, Long userId, String roleCode) {
        AppUser u = users.findById(userId).orElseThrow(() -> new BusinessException("Không tìm thấy tài khoản."));
        if (u.getUserId().equals(admin.getUserId())) throw new BusinessException("Bạn không thể tự đổi vai trò của chính mình.");
        Role role = roles.findByRoleCode(roleCode).orElseThrow(() -> new BusinessException("Vai trò không hợp lệ."));
        u.setRole(role);
        u.setUpdatedAt(Instant.now());
        users.save(u);
    }

    public AppUser toggleLock(AppUser admin, Long userId) {
        AppUser u = users.findById(userId).orElseThrow(() -> new BusinessException("Không tìm thấy tài khoản."));
        if (u.getUserId().equals(admin.getUserId())) throw new BusinessException("Bạn không thể tự khóa tài khoản của mình.");
        u.setAccountStatus(u.isActive() ? "LOCKED" : "ACTIVE");
        u.setUpdatedAt(Instant.now());
        return users.save(u);
    }
}
