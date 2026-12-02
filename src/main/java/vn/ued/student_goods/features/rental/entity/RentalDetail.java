package vn.ued.student_goods.features.rental.entity;

import jakarta.persistence.*;
import java.time.*;
import java.time.temporal.ChronoUnit;
import vn.ued.student_goods.features.purchase.entity.OrderItem;

@Entity
@Table(name = "rental_details")
public class RentalDetail {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) @Column(name = "rental_detail_id")
    private Long rentalDetailId;
    @OneToOne(optional = false) @JoinColumn(name = "order_item_id", nullable = false, unique = true)
    private OrderItem orderItem;
    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;
    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;
    @Column(name = "daily_price", nullable = false, columnDefinition = "NUMERIC(14,2)")
    private long dailyPrice;
    @Column(name = "deposit_amount", nullable = false, columnDefinition = "NUMERIC(14,2)")
    private long depositAmount;
    @Column(name = "handover_place", length = 250)
    private String handoverPlace;
    @Column(name = "handover_at")
    private Instant handoverAt;
    @Column(name = "returned_at")
    private Instant returnedAt;
    @Column(name = "deposit_status", nullable = false, length = 20)
    private String depositStatus = "NOT_PAID";
    @Column(name = "handover_note", columnDefinition = "TEXT")
    private String handoverNote;
    @Column(name = "return_note", columnDefinition = "TEXT")
    private String returnNote;

    public long getDays() { return ChronoUnit.DAYS.between(startDate, endDate) + 1; }
    public boolean isOverdue() { return returnedAt == null && handoverAt != null && endDate.isBefore(LocalDate.now()); }

    public Long getRentalDetailId() { return rentalDetailId; }
    public void setRentalDetailId(Long rentalDetailId) { this.rentalDetailId = rentalDetailId; }

    public OrderItem getOrderItem() { return orderItem; }
    public void setOrderItem(OrderItem orderItem) { this.orderItem = orderItem; }

    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }

    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }

    public long getDailyPrice() { return dailyPrice; }
    public void setDailyPrice(long dailyPrice) { this.dailyPrice = dailyPrice; }

    public long getDepositAmount() { return depositAmount; }
    public void setDepositAmount(long depositAmount) { this.depositAmount = depositAmount; }

    public String getHandoverPlace() { return handoverPlace; }
    public void setHandoverPlace(String handoverPlace) { this.handoverPlace = handoverPlace; }

    public Instant getHandoverAt() { return handoverAt; }
    public void setHandoverAt(Instant handoverAt) { this.handoverAt = handoverAt; }

    public Instant getReturnedAt() { return returnedAt; }
    public void setReturnedAt(Instant returnedAt) { this.returnedAt = returnedAt; }

    public String getDepositStatus() { return depositStatus; }
    public void setDepositStatus(String depositStatus) { this.depositStatus = depositStatus; }

    public String getHandoverNote() { return handoverNote; }
    public void setHandoverNote(String handoverNote) { this.handoverNote = handoverNote; }

    public String getReturnNote() { return returnNote; }
    public void setReturnNote(String returnNote) { this.returnNote = returnNote; }
}
