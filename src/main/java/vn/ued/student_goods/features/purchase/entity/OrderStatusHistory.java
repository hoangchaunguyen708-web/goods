package vn.ued.student_goods.features.purchase.entity;

import jakarta.persistence.*;
import java.time.Instant;
import vn.ued.student_goods.features.users.entity.AppUser;

@Entity
@Table(name = "order_status_history")
public class OrderStatusHistory {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) @Column(name = "history_id")
    private Long historyId;
    @ManyToOne(optional = false) @JoinColumn(name = "order_id")
    private PurchaseOrder purchaseOrder;
    @ManyToOne @JoinColumn(name = "changed_by")
    private AppUser changedBy;
    @Column(name = "old_status", length = 25)
    private String oldStatus;
    @Column(name = "new_status", nullable = false, length = 25)
    private String newStatus;
    @Column(columnDefinition = "TEXT")
    private String note;
    @Column(name = "changed_at", nullable = false)
    private Instant changedAt = Instant.now();

    public Long getHistoryId() { return historyId; }
    public void setHistoryId(Long historyId) { this.historyId = historyId; }

    public PurchaseOrder getPurchaseOrder() { return purchaseOrder; }
    public void setPurchaseOrder(PurchaseOrder purchaseOrder) { this.purchaseOrder = purchaseOrder; }

    public AppUser getChangedBy() { return changedBy; }
    public void setChangedBy(AppUser changedBy) { this.changedBy = changedBy; }

    public String getOldStatus() { return oldStatus; }
    public void setOldStatus(String oldStatus) { this.oldStatus = oldStatus; }

    public String getNewStatus() { return newStatus; }
    public void setNewStatus(String newStatus) { this.newStatus = newStatus; }

    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }

    public Instant getChangedAt() { return changedAt; }
    public void setChangedAt(Instant changedAt) { this.changedAt = changedAt; }
}
