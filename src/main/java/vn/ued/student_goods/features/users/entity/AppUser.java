package vn.ued.student_goods.features.users.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "users")
public class AppUser {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) @Column(name = "user_id")
    private Long userId;
    @ManyToOne(optional = false) @JoinColumn(name = "role_id")
    private Role role;
    @Column(name = "full_name", nullable = false, length = 150)
    private String fullName;
    @Column(name = "student_code", length = 30, unique = true)
    private String studentCode;
    @Column(nullable = false, length = 150, unique = true)
    private String email;
    @Column(name = "password_hash", nullable = false, columnDefinition = "TEXT")
    private String passwordHash;
    @Column(length = 150)
    private String faculty;
    @Column(length = 20)
    private String phone;
    @Column(name = "avatar_url", columnDefinition = "TEXT")
    private String avatarUrl;
    @Column(name = "account_status", nullable = false, length = 20)
    private String accountStatus = "ACTIVE";
    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt = Instant.now();

    public String getRoleCode() { return role == null ? "" : role.getRoleCode(); }
    public String getRoleName() { return role == null ? "" : role.getRoleName(); }
    public boolean isAdmin() { return "ADMIN".equals(getRoleCode()); }
    public boolean isStaff() { return "STAFF".equals(getRoleCode()); }
    public boolean isStudent() { return "STUDENT".equals(getRoleCode()); }
    public boolean isActive() { return "ACTIVE".equals(accountStatus); }
    public String getInitials() {
        if (fullName == null || fullName.isBlank()) return "?";
        String[] parts = fullName.trim().split("\\s+");
        String a = parts[parts.length - 1].substring(0, 1);
        String b = parts.length > 1 ? parts[parts.length - 2].substring(0, 1) : "";
        return (b + a).toUpperCase();
    }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getStudentCode() { return studentCode; }
    public void setStudentCode(String studentCode) { this.studentCode = studentCode; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

    public String getFaculty() { return faculty; }
    public void setFaculty(String faculty) { this.faculty = faculty; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getAvatarUrl() { return avatarUrl; }
    public void setAvatarUrl(String avatarUrl) { this.avatarUrl = avatarUrl; }

    public String getAccountStatus() { return accountStatus; }
    public void setAccountStatus(String accountStatus) { this.accountStatus = accountStatus; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }

    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}
