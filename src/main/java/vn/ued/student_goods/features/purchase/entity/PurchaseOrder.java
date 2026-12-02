package vn.ued.student_goods.features.purchase.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.*;
import vn.ued.student_goods.features.contracts.entity.RentalContract;
import vn.ued.student_goods.features.rental.entity.RentalDetail;
import vn.ued.student_goods.features.users.entity.AppUser;

@Entity
@Table(name = "orders")
public class PurchaseOrder {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) @Column(name = "order_id")
    private Long orderId;
    @Column(name = "order_code", nullable = false, unique = true, length = 30)
    private String orderCode;
    @ManyToOne(optional = false) @JoinColumn(name = "buyer_id")
    private AppUser buyer;
    @ManyToOne(optional = false) @JoinColumn(name = "seller_id")
    private AppUser seller;
    @Column(name = "order_type", nullable = false, length = 10)
    private String orderType;
    @Column(name = "order_status", nullable = false, length = 25)
    private String orderStatus = "PENDING";
    @Column(name = "total_amount", nullable = false, columnDefinition = "NUMERIC(14,2)")
    private long totalAmount;
    @Column(columnDefinition = "TEXT")
    private String note;
    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt = Instant.now();
    @OneToMany(mappedBy = "purchaseOrder", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrderItem> items = new ArrayList<>();
    @Transient
    private RentalDetail rental;
    @Transient
    private RentalContract contract;

    public OrderItem getItem() { return items.isEmpty() ? null : items.get(0); }
    public boolean isRentOrder() { return "RENT".equals(orderType); }
    public String getProductName() { return getItem() == null ? "" : getItem().getProduct().getProductName(); }
    public int getQuantity() { return getItem() == null ? 0 : getItem().getQuantity(); }

    public Long getOrderId() { return orderId; }
    public void setOrderId(Long orderId) { this.orderId = orderId; }

    public String getOrderCode() { return orderCode; }
    public void setOrderCode(String orderCode) { this.orderCode = orderCode; }

    public AppUser getBuyer() { return buyer; }
    public void setBuyer(AppUser buyer) { this.buyer = buyer; }

    public AppUser getSeller() { return seller; }
    public void setSeller(AppUser seller) { this.seller = seller; }

    public String getOrderType() { return orderType; }
    public void setOrderType(String orderType) { this.orderType = orderType; }

    public String getOrderStatus() { return orderStatus; }
    public void setOrderStatus(String orderStatus) { this.orderStatus = orderStatus; }

    public long getTotalAmount() { return totalAmount; }
    public void setTotalAmount(long totalAmount) { this.totalAmount = totalAmount; }

    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }

    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }

    public List<OrderItem> getItems() { return items; }
    public void setItems(List<OrderItem> items) { this.items = items; }

    public RentalDetail getRental() { return rental; }
    public void setRental(RentalDetail rental) { this.rental = rental; }

    public RentalContract getContract() { return contract; }
    public void setContract(RentalContract contract) { this.contract = contract; }
}
