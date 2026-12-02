package vn.ued.student_goods.features.products.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.*;
import vn.ued.student_goods.features.users.entity.AppUser;

@Entity
@Table(name = "products")
public class Product {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) @Column(name = "product_id")
    private Long productId;
    @ManyToOne(optional = false) @JoinColumn(name = "owner_id")
    private AppUser owner;
    @ManyToOne(optional = false) @JoinColumn(name = "category_id")
    private Category category;
    @Column(name = "product_name", nullable = false, length = 200)
    private String productName;
    @Column(columnDefinition = "TEXT")
    private String description;
    @Column(name = "transaction_type", nullable = false, length = 10)
    private String transactionType;
    @Column(nullable = false, columnDefinition = "NUMERIC(14,2)")
    private long price;
    @Column(name = "deposit_default", nullable = false, columnDefinition = "NUMERIC(14,2)")
    private long depositDefault;
    @Column(nullable = false)
    private int quantity = 1;
    @Column(name = "item_condition", length = 50)
    private String itemCondition;
    @Column(name = "product_status", nullable = false, length = 20)
    private String productStatus = "PENDING";
    @Column(name = "rejection_reason", columnDefinition = "TEXT")
    private String rejectionReason;
    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt = Instant.now();
    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ProductImage> images = new ArrayList<>();

    public boolean isSell() { return "SELL".equals(transactionType); }
    public boolean isRent() { return "RENT".equals(transactionType); }
    public boolean isSoldOut() { return quantity <= 0; }
    public boolean isBuyable() { return "APPROVED".equals(productStatus) && quantity > 0; }
    public List<ProductImage> getGallery() {
        List<ProductImage> list = new ArrayList<>(images);
        list.sort(Comparator.comparing(ProductImage::isCover).reversed().thenComparingInt(ProductImage::getDisplayOrder));
        return list;
    }
    public String getCoverUrl() {
        List<ProductImage> g = getGallery();
        return g.isEmpty() ? "/images/placeholder.svg" : g.get(0).getImageUrl();
    }

    public Long getProductId() { return productId; }
    public void setProductId(Long productId) { this.productId = productId; }

    public AppUser getOwner() { return owner; }
    public void setOwner(AppUser owner) { this.owner = owner; }

    public Category getCategory() { return category; }
    public void setCategory(Category category) { this.category = category; }

    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getTransactionType() { return transactionType; }
    public void setTransactionType(String transactionType) { this.transactionType = transactionType; }

    public long getPrice() { return price; }
    public void setPrice(long price) { this.price = price; }

    public long getDepositDefault() { return depositDefault; }
    public void setDepositDefault(long depositDefault) { this.depositDefault = depositDefault; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public String getItemCondition() { return itemCondition; }
    public void setItemCondition(String itemCondition) { this.itemCondition = itemCondition; }

    public String getProductStatus() { return productStatus; }
    public void setProductStatus(String productStatus) { this.productStatus = productStatus; }

    public String getRejectionReason() { return rejectionReason; }
    public void setRejectionReason(String rejectionReason) { this.rejectionReason = rejectionReason; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }

    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }

    public List<ProductImage> getImages() { return images; }
    public void setImages(List<ProductImage> images) { this.images = images; }
}
