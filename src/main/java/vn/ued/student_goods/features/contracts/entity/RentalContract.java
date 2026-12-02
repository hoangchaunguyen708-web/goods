package vn.ued.student_goods.features.contracts.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.*;
import vn.ued.student_goods.features.purchase.entity.OrderItem;
import vn.ued.student_goods.features.purchase.entity.PurchaseOrder;
import vn.ued.student_goods.features.users.entity.AppUser;

@Entity
@Table(name = "rental_contracts")
public class RentalContract {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) @Column(name = "contract_id")
    private Long contractId;
    @Column(name = "contract_code", nullable = false, unique = true, length = 40)
    private String contractCode;
    @OneToOne(optional = false) @JoinColumn(name = "order_item_id", nullable = false, unique = true)
    private OrderItem orderItem;
    @Column(name = "contract_content", nullable = false, columnDefinition = "TEXT")
    private String contractContent;
    @Column(name = "contract_status", nullable = false, length = 25)
    private String contractStatus = "WAITING_SIGNATURE";
    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();
    @Column(name = "effective_at")
    private Instant effectiveAt;
    @Column(name = "liquidated_at")
    private Instant liquidatedAt;
    @OneToMany(mappedBy = "contract", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ContractSignature> signatures = new ArrayList<>();

    public PurchaseOrder getOrder() { return orderItem.getPurchaseOrder(); }
    public AppUser getLessor() { return getOrder().getSeller(); }
    public AppUser getLessee() { return getOrder().getBuyer(); }
    public ContractSignature signatureOf(AppUser u) {
        if (u == null) return null;
        for (ContractSignature s : signatures) if (s.getSigner().getUserId().equals(u.getUserId())) return s;
        return null;
    }
    public ContractSignature getLessorSignature() { return signatureOf(getLessor()); }
    public ContractSignature getLesseeSignature() { return signatureOf(getLessee()); }
    public boolean isFullySigned() {
        if (signatures.isEmpty()) return false;
        for (ContractSignature s : signatures) if (!s.isSigned()) return false;
        return true;
    }

    public Long getContractId() { return contractId; }
    public void setContractId(Long contractId) { this.contractId = contractId; }

    public String getContractCode() { return contractCode; }
    public void setContractCode(String contractCode) { this.contractCode = contractCode; }

    public OrderItem getOrderItem() { return orderItem; }
    public void setOrderItem(OrderItem orderItem) { this.orderItem = orderItem; }

    public String getContractContent() { return contractContent; }
    public void setContractContent(String contractContent) { this.contractContent = contractContent; }

    public String getContractStatus() { return contractStatus; }
    public void setContractStatus(String contractStatus) { this.contractStatus = contractStatus; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }

    public Instant getEffectiveAt() { return effectiveAt; }
    public void setEffectiveAt(Instant effectiveAt) { this.effectiveAt = effectiveAt; }

    public Instant getLiquidatedAt() { return liquidatedAt; }
    public void setLiquidatedAt(Instant liquidatedAt) { this.liquidatedAt = liquidatedAt; }

    public List<ContractSignature> getSignatures() { return signatures; }
    public void setSignatures(List<ContractSignature> signatures) { this.signatures = signatures; }
}
