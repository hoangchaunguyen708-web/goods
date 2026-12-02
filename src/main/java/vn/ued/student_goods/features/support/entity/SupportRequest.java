package vn.ued.student_goods.features.support.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.*;
import vn.ued.student_goods.features.products.entity.Product;
import vn.ued.student_goods.features.purchase.entity.PurchaseOrder;
import vn.ued.student_goods.features.users.entity.AppUser;

@Entity
@Table(name = "support_requests")
public class SupportRequest {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) @Column(name = "support_id")
    private Long supportId;
    @Column(name = "support_code", nullable = false, unique = true, length = 30)
    private String supportCode;
    @ManyToOne(optional = false) @JoinColumn(name = "requester_id")
    private AppUser requester;
    @ManyToOne @JoinColumn(name = "assigned_staff_id")
    private AppUser assignedStaff;
    @Column(nullable = false, length = 150)
    private String topic;
    @ManyToOne @JoinColumn(name = "related_order_id")
    private PurchaseOrder relatedOrder;
    @ManyToOne @JoinColumn(name = "related_product_id")
    private Product relatedProduct;
    @Column(name = "target_note", length = 250)
    private String targetNote;
    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;
    @Column(name = "support_status", nullable = false, length = 20)
    private String supportStatus = "WAITING";
    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt = Instant.now();
    @OneToMany(mappedBy = "support", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<SupportReply> replies = new ArrayList<>();

    public List<SupportReply> getSortedReplies() {
        List<SupportReply> l = new ArrayList<>(replies);
        l.sort(Comparator.comparing(SupportReply::getCreatedAt));
        return l;
    }
    public SupportReply getLastStaffReply() {
        SupportReply last = null;
        for (SupportReply r : getSortedReplies()) if (!r.getSender().getUserId().equals(requester.getUserId())) last = r;
        return last;
    }

    public Long getSupportId() { return supportId; }
    public void setSupportId(Long supportId) { this.supportId = supportId; }

    public String getSupportCode() { return supportCode; }
    public void setSupportCode(String supportCode) { this.supportCode = supportCode; }

    public AppUser getRequester() { return requester; }
    public void setRequester(AppUser requester) { this.requester = requester; }

    public AppUser getAssignedStaff() { return assignedStaff; }
    public void setAssignedStaff(AppUser assignedStaff) { this.assignedStaff = assignedStaff; }

    public String getTopic() { return topic; }
    public void setTopic(String topic) { this.topic = topic; }

    public PurchaseOrder getRelatedOrder() { return relatedOrder; }
    public void setRelatedOrder(PurchaseOrder relatedOrder) { this.relatedOrder = relatedOrder; }

    public Product getRelatedProduct() { return relatedProduct; }
    public void setRelatedProduct(Product relatedProduct) { this.relatedProduct = relatedProduct; }

    public String getTargetNote() { return targetNote; }
    public void setTargetNote(String targetNote) { this.targetNote = targetNote; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public String getSupportStatus() { return supportStatus; }
    public void setSupportStatus(String supportStatus) { this.supportStatus = supportStatus; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }

    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }

    public List<SupportReply> getReplies() { return replies; }
    public void setReplies(List<SupportReply> replies) { this.replies = replies; }
}
