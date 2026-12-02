package vn.ued.student_goods.features.purchase.service;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.ued.student_goods.common.BusinessException;
import vn.ued.student_goods.common.TextUtil;
import vn.ued.student_goods.features.products.entity.Product;
import vn.ued.student_goods.features.products.service.ProductService;
import vn.ued.student_goods.features.purchase.entity.OrderItem;
import vn.ued.student_goods.features.purchase.entity.PurchaseOrder;
import vn.ued.student_goods.features.purchase.repository.PurchaseOrderRepository;
import vn.ued.student_goods.features.users.entity.AppUser;

/** M17–M24: yêu cầu mua, xác nhận/từ chối, cập nhật trạng thái, quản lý số lượng và lịch sử mua. */
@Service
@Transactional
public class PurchaseService {
    private final PurchaseOrderRepository orders;
    private final ProductService products;
    private final OrderSupport support;

    public PurchaseService(PurchaseOrderRepository orders, ProductService products, OrderSupport support) {
        this.orders = orders;
        this.products = products;
        this.support = support;
    }

    /** M17 + M23: tạo yêu cầu mua và trừ số lượng khả dụng ngay (giữ chỗ cho người mua). */
    public PurchaseOrder createBuy(AppUser buyer, Long productId, int qty, String note) {
        if (qty < 1) throw new BusinessException("Số lượng mua phải từ 1 trở lên.");
        Product p = products.lockForOrder(productId);
        if (!p.isSell()) throw new BusinessException("Sản phẩm này chỉ cho thuê, không bán.");
        if (p.getOwner().getUserId().equals(buyer.getUserId())) throw new BusinessException("Bạn không thể mua sản phẩm của chính mình.");
        if (!p.isBuyable()) throw new BusinessException("Sản phẩm đã hết hàng hoặc không còn được hiển thị.");
        if (p.getQuantity() < qty) throw new BusinessException("Chỉ còn " + p.getQuantity() + " sản phẩm, không đủ số lượng bạn yêu cầu.");
        products.adjustStock(p, -qty);

        PurchaseOrder o = new PurchaseOrder();
        o.setOrderCode(support.nextCode("MH"));
        o.setBuyer(buyer);
        o.setSeller(p.getOwner());
        o.setOrderType("BUY");
        o.setOrderStatus("PENDING");
        o.setTotalAmount(p.getPrice() * qty);
        o.setNote(TextUtil.trim(note).isEmpty() ? null : TextUtil.trim(note));
        OrderItem item = new OrderItem();
        item.setPurchaseOrder(o);
        item.setProduct(p);
        item.setQuantity(qty);
        item.setUnitPrice(p.getPrice());
        item.setSubtotal(p.getPrice() * qty);
        o.getItems().add(item);
        orders.save(o);
        support.log(o, buyer, null, "PENDING", "Người mua gửi yêu cầu mua " + qty + " sản phẩm");
        return o;
    }

    /** M18, M24: đơn mua/bán liên quan tới người dùng (đồng thời là lịch sử mua bán). */
    @Transactional(readOnly = true)
    public List<PurchaseOrder> listFor(AppUser user) {
        return orders.findForUser("BUY", user.getUserId());
    }

    /** M19: chi tiết đơn, chỉ người mua, người bán hoặc quản trị viên xem được. */
    @Transactional(readOnly = true)
    public PurchaseOrder getForViewer(String code, AppUser viewer) {
        PurchaseOrder o = support.find(code, "BUY");
        if (!isParty(o, viewer)) throw new BusinessException("Bạn không có quyền xem đơn hàng này.");
        return o;
    }

    public PurchaseOrder confirm(String code, AppUser seller) {
        PurchaseOrder o = support.find(code, "BUY");
        requireSeller(o, seller);
        requireStatus(o, "PENDING");
        support.setStatus(o, seller, "CONFIRMED", "Người bán xác nhận đơn");
        return o;
    }

    public PurchaseOrder reject(String code, AppUser seller, String reason) {
        PurchaseOrder o = support.find(code, "BUY");
        requireSeller(o, seller);
        requireStatus(o, "PENDING");
        releaseStock(o);
        String r = TextUtil.trim(reason);
        support.setStatus(o, seller, "REJECTED", r.isEmpty() ? "Người bán từ chối đơn" : "Người bán từ chối: " + r);
        return o;
    }

    public PurchaseOrder cancel(String code, AppUser buyer) {
        PurchaseOrder o = support.find(code, "BUY");
        if (!o.getBuyer().getUserId().equals(buyer.getUserId())) throw new BusinessException("Chỉ người mua mới được hủy yêu cầu.");
        requireStatus(o, "PENDING");
        releaseStock(o);
        support.setStatus(o, buyer, "CANCELLED", "Người mua hủy yêu cầu");
        return o;
    }

    public PurchaseOrder complete(String code, AppUser seller) {
        PurchaseOrder o = support.find(code, "BUY");
        requireSeller(o, seller);
        requireStatus(o, "CONFIRMED");
        support.setStatus(o, seller, "COMPLETED", "Đã giao hàng và hoàn tất giao dịch");
        return o;
    }

    private void releaseStock(PurchaseOrder o) {
        for (OrderItem i : o.getItems()) products.restock(i.getProduct().getProductId(), i.getQuantity());
    }

    static boolean isParty(PurchaseOrder o, AppUser u) {
        return u.isAdmin() || o.getBuyer().getUserId().equals(u.getUserId()) || o.getSeller().getUserId().equals(u.getUserId());
    }

    private void requireSeller(PurchaseOrder o, AppUser u) {
        if (!o.getSeller().getUserId().equals(u.getUserId())) throw new BusinessException("Chỉ người bán mới thực hiện được thao tác này.");
    }

    private void requireStatus(PurchaseOrder o, String status) {
        if (!o.getOrderStatus().equals(status)) throw new BusinessException("Đơn hàng không còn ở trạng thái phù hợp để thực hiện thao tác này.");
    }
}
