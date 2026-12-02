package vn.ued.student_goods.features.users.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "roles")
public class Role {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) @Column(name = "role_id")
    private Long roleId;
    @Column(name = "role_code", nullable = false, unique = true, length = 30)
    private String roleCode;
    @Column(name = "role_name", nullable = false, unique = true, length = 100)
    private String roleName;
    @Column(columnDefinition = "TEXT")
    private String description;
    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    public Long getRoleId() { return roleId; }
    public void setRoleId(Long roleId) { this.roleId = roleId; }

    public String getRoleCode() { return roleCode; }
    public void setRoleCode(String roleCode) { this.roleCode = roleCode; }

    public String getRoleName() { return roleName; }
    public void setRoleName(String roleName) { this.roleName = roleName; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
