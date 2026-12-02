package vn.ued.student_goods.features.rental.service;

import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.ued.student_goods.common.BusinessException;
import vn.ued.student_goods.common.Fmt;
import vn.ued.student_goods.common.TextUtil;
import vn.ued.student_goods.features.contracts.entity.RentalContract;
import vn.ued.student_goods.features.contracts.service.ContractService;
import vn.ued.student_goods.features.products.entity.Product;
import vn.ued.student_goods.features.products.service.ProductService;
import vn.ued.student_goods.features.purchase.entity.OrderItem;
import vn.ued.student_goods.features.purchase.entity.PurchaseOrder;
import vn.ued.student_goods.features.purchase.repository.PurchaseOrderRepository;
import vn.ued.student_goods.features.purchase.service.OrderSupport;
import vn.ued.student_goods.features.rental.entity.RentalDetail;
import vn.ued.student_goods.features.rental.repository.RentalDetailRepository;
import vn.ued.student_goods.features.users.entity.AppUser;

/** M25–M29: yêu cầu thuê, xác nhận/từ chối, thời hạn thuê, phí thuê và đặt cọc, bàn giao, hoàn trả. */
@Service
@Transactional
public class RentalService {
    private static final int MAX_DAYS = 180;

    private final PurchaseOrderRepository orders;
    private final RentalDetailRepository details;
    private final ProductService products;
    private final OrderSupport support;
    private final ContractService contracts;
    private final Fmt fmt;

    public RentalService(PurchaseOrderRepository orders, RentalDetailRepository details, ProductService products,
                         OrderSupport support, ContractService contracts, Fmt fmt) {
        this.orders = orders;
        this.details = details;
        this.products = products;
        this.support = support;
        this.contracts = contracts;
        this.fmt = fmt;
    }

    /** M25, M28, M29: tạo yêu cầu thuê. Phí thuê = số ngày × đơn giá × số lượng; cọc không thấp hơn mức quy định. */
    public PurchaseOrder createRent(AppUser renter, Long productId, int qty, LocalDate start, LocalDate end,
                                    long deposit, String place, String note) {
        if (qty < 1) throw new BusinessException("Số lượng thuê phải từ 1 trở lên.");
        if (start == null || end == null) throw new BusinessException("Vui lòng chọn ngày nhận và ngày trả.");
        if (start.isBefore(LocalDate.now())) throw new BusinessException("Ngày nhận đồ không được ở trong quá khứ.");
        if (end.isBefore(start)) throw new BusinessException("Ngày hoàn trả phải sau hoặc trùng ngày nhận đồ.");
        long days = ChronoUnit.DAYS.between(start, end) + 1;
        if (days > MAX_DAYS) throw new BusinessException("Thời hạn thuê tối đa là " + MAX_DAYS + " ngày.");
        if (TextUtil.blank(place)) throw new BusinessException("Vui lòng nhập địa điểm bàn giao.");

        Product p = products.lockForOrder(productId);
        if (!p.isRent()) throw new BusinessException("Sản phẩm này chỉ để bán, không cho thuê.");
        if (p.getOwner().getUserId().equals(renter.getUserId())) throw new BusinessException("Bạn không thể thuê sản phẩm của chính mình.");
        if (!p.isBuyable()) throw new BusinessException("Sản phẩm hiện đã được thuê hết hoặc không còn hiển thị.");
        if (p.getQuantity() < qty) throw new BusinessException("Chỉ còn " + p.getQuantity() + " sản phẩm có thể thuê.");
        if (deposit < p.getDepositDefault()) throw new BusinessException("Tiền đặt cọc tối thiểu là " + fmt.money(p.getDepositDefault()) + ".");
        products.adjustStock(p, -qty);

        long fee = days * p.getPrice() * qty;
        PurchaseOrder o = new PurchaseOrder();
        o.setOrderCode(support.nextCode("TH"));
        o.setBuyer(renter);
        o.setSeller(p.getOwner());
        o.setOrderType("RENT");
        o.setOrderStatus("PENDING");
        o.setTotalAmount(fee);
        o.setNote(TextUtil.trim(note).isEmpty() ? null : TextUtil.trim(note));
        OrderItem item = new OrderItem();
        item.setPurchaseOrder(o);
        item.setProduct(p);
        item.setQuantity(qty);
        item.setUnitPrice(p.getPrice());
        item.setSubtotal(fee);
        o.getItems().add(item);
        orders.save(o);

        RentalDetail d = new RentalDetail();
        d.setOrderItem(item);
        d.setStartDate(start);
        d.setEndDate(end);
        d.setDailyPrice(p.getPrice());
        d.setDepositAmount(deposit);
        d.setHandoverPlace(place.trim());
        details.save(d);
        support.log(o, renter, null, "PENDING", "Người thuê gửi yêu cầu thuê " + days + " ngày");
        return o;
    }

    @Transactional(readOnly = true)
    public List<PurchaseOrder> listFor(AppUser user) {
        List<PurchaseOrder> list = orders.findForUser("RENT", user.getUserId());
        list.forEach(this::attach);
        return list;
    }

    @Transactional(readOnly = true)
    public PurchaseOrder getForViewer(String code, AppUser viewer) {
        PurchaseOrder o = support.find(code, "RENT");
        if (!isParty(o, viewer)) throw new BusinessException("Bạn không có quyền xem đơn thuê này.");
        attach(o);
        return o;
    }

    /** Gắn chi tiết thuê và hợp đồng (trường tạm) để giao diện hiển thị. */
    private void attach(PurchaseOrder o) {
        if (o.getItem() == null) return;
        o.setRental(details.findByOrderItemOrderItemId(o.getItem().getOrderItemId()).orElse(null));
        o.setContract(contracts.findByOrder(o).orElse(null));
    }

    /** M27: chủ đồ xác nhận, hệ thống tự sinh hợp đồng thuê điện tử (M30). */
    public RentalContract confirm(String code, AppUser owner) {
        PurchaseOrder o = support.find(code, "RENT");
        requireOwner(o, owner);
        requireStatus(o, "PENDING");
        support.setStatus(o, owner, "CONFIRMED", "Chủ đồ xác nhận cho thuê, hợp đồng điện tử được khởi tạo");
        return contracts.generate(o);
    }

    public PurchaseOrder reject(String code, AppUser owner, String reason) {
        PurchaseOrder o = support.find(code, "RENT");
        requireOwner(o, owner);
        requireStatus(o, "PENDING");
        release(o);
        String r = TextUtil.trim(reason);
        support.setStatus(o, owner, "REJECTED", r.isEmpty() ? "Chủ đồ từ chối yêu cầu thuê" : "Chủ đồ từ chối: " + r);
        return o;
    }

    public PurchaseOrder cancel(String code, AppUser renter) {
        PurchaseOrder o = support.find(code, "RENT");
        if (!o.getBuyer().getUserId().equals(renter.getUserId())) throw new BusinessException("Chỉ người thuê mới được hủy yêu cầu.");
        requireStatus(o, "PENDING");
        release(o);
        support.setStatus(o, renter, "CANCELLED", "Người thuê hủy yêu cầu");
        return o;
    }

    /** Bàn giao đồ và nhận cọc; yêu cầu cả hai bên đã ký hợp đồng. */
    public PurchaseOrder handover(String code, AppUser owner, String note) {
        PurchaseOrder o = support.find(code, "RENT");
        requireOwner(o, owner);
        requireStatus(o, "CONFIRMED");
        RentalContract c = contracts.findByOrder(o).orElseThrow(() -> new BusinessException("Đơn chưa có hợp đồng."));
        if (!c.isFullySigned()) throw new BusinessException("Cả hai bên cần ký hợp đồng " + c.getContractCode() + " trước khi bàn giao.");
        RentalDetail d = details.findByOrderItemOrderItemId(o.getItem().getOrderItemId()).orElseThrow();
        d.setHandoverAt(Instant.now());
        d.setDepositStatus("HELD");
        d.setHandoverNote(TextUtil.trim(note).isEmpty() ? null : TextUtil.trim(note));
        details.save(d);
        support.setStatus(o, owner, "IN_PROGRESS", "Đã bàn giao tài sản và nhận tiền cọc");
        return o;
    }

    /** Xác nhận hoàn trả: hoàn cọc, thanh lý hợp đồng và cộng lại số lượng cho sản phẩm. */
    public PurchaseOrder markReturned(String code, AppUser actor, String note) {
        PurchaseOrder o = support.find(code, "RENT");
        if (!isParty(o, actor) || actor.isAdmin()) throw new BusinessException("Chỉ chủ đồ hoặc người thuê mới xác nhận được việc trả đồ.");
        requireStatus(o, "IN_PROGRESS");
        RentalDetail d = details.findByOrderItemOrderItemId(o.getItem().getOrderItemId()).orElseThrow();
        d.setReturnedAt(Instant.now());
        d.setDepositStatus("REFUNDED");
        d.setReturnNote(TextUtil.trim(note).isEmpty() ? null : TextUtil.trim(note));
        details.save(d);
        release(o);
        contracts.liquidate(o);
        support.setStatus(o, actor, "COMPLETED", "Đã hoàn trả tài sản, hoàn cọc và thanh lý hợp đồng");
        return o;
    }

    private void release(PurchaseOrder o) {
        for (OrderItem i : o.getItems()) products.restock(i.getProduct().getProductId(), i.getQuantity());
    }

    private boolean isParty(PurchaseOrder o, AppUser u) {
        return u.isAdmin() || o.getBuyer().getUserId().equals(u.getUserId()) || o.getSeller().getUserId().equals(u.getUserId());
    }

    private void requireOwner(PurchaseOrder o, AppUser u) {
        if (!o.getSeller().getUserId().equals(u.getUserId())) throw new BusinessException("Chỉ chủ đồ mới thực hiện được thao tác này.");
    }

    private void requireStatus(PurchaseOrder o, String status) {
        if (!o.getOrderStatus().equals(status)) throw new BusinessException("Đơn thuê không còn ở trạng thái phù hợp để thực hiện thao tác này.");
    }
}
