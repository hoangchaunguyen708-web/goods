package vn.ued.student_goods.features.purchase.service;

import java.time.Instant;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import vn.ued.student_goods.common.BusinessException;
import vn.ued.student_goods.features.purchase.entity.OrderItem;
import vn.ued.student_goods.features.purchase.entity.OrderStatusHistory;
import vn.ued.student_goods.features.purchase.entity.PurchaseOrder;
import vn.ued.student_goods.features.purchase.repository.OrderHistoryRepository;
import vn.ued.student_goods.features.purchase.repository.PurchaseOrderRepository;
import vn.ued.student_goods.features.users.entity.AppUser;

/** Tiện ích dùng chung cho đơn mua và đơn thuê: mã đơn, đổi trạng thái, lịch sử trạng thái. */
@Component
@Transactional
public class OrderSupport {
    private final PurchaseOrderRepository orders;
    private final OrderHistoryRepository histories;

    public OrderSupport(PurchaseOrderRepository orders, OrderHistoryRepository histories) {
        this.orders = orders;
        this.histories = histories;
    }

    public String nextCode(String prefix) {
        String day = LocalDate.now().format(DateTimeFormatter.ofPattern("yyMMdd"));
        String code;
        do {
            code = prefix + day + String.format("%03d", ThreadLocalRandom.current().nextInt(1000));
        } while (orders.existsByOrderCode(code));
        return code;
    }

    @Transactional(readOnly = true)
    public PurchaseOrder find(String code, String type) {
        PurchaseOrder o = orders.findByOrderCode(code).orElseThrow(() -> new BusinessException("Không tìm thấy đơn hàng."));
        if (!o.getOrderType().equals(type)) throw new BusinessException("Không tìm thấy đơn hàng.");
        return o;
    }

    public void log(PurchaseOrder o, AppUser actor, String oldStatus, String newStatus, String note) {
        OrderStatusHistory h = new OrderStatusHistory();
        h.setPurchaseOrder(o);
        h.setChangedBy(actor);
        h.setOldStatus(oldStatus);
        h.setNewStatus(newStatus);
        h.setNote(note);
        histories.save(h);
    }

    /** M22: đổi trạng thái đơn, đồng bộ trạng thái từng dòng hàng và ghi lịch sử. */
    public void setStatus(PurchaseOrder o, AppUser actor, String newStatus, String note) {
        String old = o.getOrderStatus();
        o.setOrderStatus(newStatus);
        o.setUpdatedAt(Instant.now());
        String itemStatus = switch (newStatus) {
            case "IN_PROGRESS" -> "HANDED_OVER";
            case "REJECTED", "CANCELLED" -> "CANCELLED";
            default -> newStatus;
        };
        for (OrderItem i : o.getItems()) i.setItemStatus(itemStatus);
        orders.save(o);
        log(o, actor, old, newStatus, note);
    }

    @Transactional(readOnly = true)
    public List<OrderStatusHistoryView> history(PurchaseOrder o) {
        return histories.findByPurchaseOrderOrderIdOrderByChangedAtAsc(o.getOrderId()).stream()
                .map(h -> new OrderStatusHistoryView(h.getChangedAt(), h.getChangedBy() == null ? "Hệ thống" : h.getChangedBy().getFullName(),
                        h.getNewStatus(), h.getNote()))
                .toList();
    }

    public static class OrderStatusHistoryView {
        private final Instant at;
        private final String actor;
        private final String status;
        private final String note;

        public OrderStatusHistoryView(Instant at, String actor, String status, String note) {
            this.at = at;
            this.actor = actor;
            this.status = status;
            this.note = note;
        }

        public Instant getAt() { return at; }
        public String getActor() { return actor; }
        public String getStatus() { return status; }
        public String getNote() { return note; }
    }
}
