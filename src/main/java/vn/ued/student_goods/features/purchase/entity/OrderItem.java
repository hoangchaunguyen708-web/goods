package vn.ued.student_goods.features.purchase.entity;

import jakarta.persistence.*;
import vn.ued.student_goods.features.products.entity.Product;

@Entity
@Table(name = "order_items")
public class OrderItem {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) @Column(name = "order_item_id")
    private Long orderItemId;
    @ManyToOne(optional = false) @JoinColumn(name = "order_id")
    private PurchaseOrder purchaseOrder;
    @ManyToOne(optional = false) @JoinColumn(name = "product_id")
    private Product product;
    @Column(nullable = false)
    private int quantity = 1;
    @Column(name = "unit_price", nullable = false, columnDefinition = "NUMERIC(14,2)")
    private long unitPrice;
    @Column(nullable = false, columnDefinition = "NUMERIC(14,2)")
    private long subtotal;
    @Column(name = "item_status", nullable = false, length = 25)
    private String itemStatus = "PENDING";

    public Long getOrderItemId() { return orderItemId; }
    public void setOrderItemId(Long orderItemId) { this.orderItemId = orderItemId; }

    public PurchaseOrder getPurchaseOrder() { return purchaseOrder; }
    public void setPurchaseOrder(PurchaseOrder purchaseOrder) { this.purchaseOrder = purchaseOrder; }

    public Product getProduct() { return product; }
    public void setProduct(Product product) { this.product = product; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public long getUnitPrice() { return unitPrice; }
    public void setUnitPrice(long unitPrice) { this.unitPrice = unitPrice; }

    public long getSubtotal() { return subtotal; }
    public void setSubtotal(long subtotal) { this.subtotal = subtotal; }

    public String getItemStatus() { return itemStatus; }
    public void setItemStatus(String itemStatus) { this.itemStatus = itemStatus; }
}
