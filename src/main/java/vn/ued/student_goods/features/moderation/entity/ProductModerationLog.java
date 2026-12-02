package vn.ued.student_goods.features.moderation.entity;

import jakarta.persistence.*;
import java.time.Instant;
import vn.ued.student_goods.features.products.entity.Product;
import vn.ued.student_goods.features.users.entity.AppUser;

@Entity
@Table(name = "product_moderation_logs")
public class ProductModerationLog {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) @Column(name = "moderation_id")
    private Long moderationId;
    @ManyToOne(optional = false) @JoinColumn(name = "product_id")
    private Product product;
    @ManyToOne(optional = false) @JoinColumn(name = "staff_id")
    private AppUser staff;
    @Column(nullable = false, length = 20)
    private String action;
    @Column(columnDefinition = "TEXT")
    private String reason;
    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    public Long getModerationId() { return moderationId; }
    public void setModerationId(Long moderationId) { this.moderationId = moderationId; }

    public Product getProduct() { return product; }
    public void setProduct(Product product) { this.product = product; }

    public AppUser getStaff() { return staff; }
    public void setStaff(AppUser staff) { this.staff = staff; }

    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }

    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
