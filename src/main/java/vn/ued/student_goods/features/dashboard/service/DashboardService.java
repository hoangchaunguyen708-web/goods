package vn.ued.student_goods.features.dashboard.service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.ued.student_goods.features.contracts.entity.RentalContract;
import vn.ued.student_goods.features.contracts.entity.ContractSignature;
import vn.ued.student_goods.features.contracts.service.ContractService;
import vn.ued.student_goods.features.products.entity.Product;
import vn.ued.student_goods.features.products.repository.ProductRepository;
import vn.ued.student_goods.features.purchase.repository.PurchaseOrderRepository;
import vn.ued.student_goods.features.support.repository.SupportRepository;
import vn.ued.student_goods.features.users.entity.AppUser;
import vn.ued.student_goods.features.users.repository.UserRepository;

/** M40: tổng hợp số liệu cho các bảng điều khiển theo vai trò. */
@Service
@Transactional(readOnly = true)
public class DashboardService {
    private final ProductRepository products;
    private final PurchaseOrderRepository orders;
    private final SupportRepository supports;
    private final UserRepository users;
    private final ContractService contracts;

    public DashboardService(ProductRepository products, PurchaseOrderRepository orders, SupportRepository supports,
                            UserRepository users, ContractService contracts) {
        this.products = products;
        this.orders = orders;
        this.supports = supports;
        this.users = users;
        this.contracts = contracts;
    }

    public Map<String, Object> student(AppUser me) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("incomingBuy", orders.countBySellerUserIdAndOrderTypeAndOrderStatus(me.getUserId(), "BUY", "PENDING"));
        m.put("incomingRent", orders.countBySellerUserIdAndOrderTypeAndOrderStatus(me.getUserId(), "RENT", "PENDING"));
        m.put("buyCount", orders.findForUser("BUY", me.getUserId()).size());
        m.put("rentCount", orders.findForUser("RENT", me.getUserId()).size());
        List<RentalContract> mine = contracts.listFor(me);
        long needSign = mine.stream().filter(c -> "WAITING_SIGNATURE".equals(c.getContractStatus()))
                .filter(c -> {
                    ContractSignature s = c.signatureOf(me);
                    return s != null && !s.isSigned();
                }).count();
        m.put("contractCount", mine.size());
        m.put("needSign", needSign);
        m.put("myProducts", products.findByOwnerUserIdOrderByCreatedAtDesc(me.getUserId()).size());
        m.put("live", products.countByProductStatus("APPROVED") + products.countByProductStatus("SOLD_OUT"));
        return m;
    }

    public Map<String, Object> staff() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("pendingProducts", products.countByProductStatus("PENDING"));
        m.put("waiting", supports.countBySupportStatus("WAITING"));
        m.put("processing", supports.countBySupportStatus("PROCESSING"));
        m.put("resolved", supports.countBySupportStatus("RESOLVED"));
        return m;
    }

    public Map<String, Object> admin() {
        Map<String, Object> m = new LinkedHashMap<>();
        long total = supports.count();
        long resolved = supports.countBySupportStatus("RESOLVED") + supports.countBySupportStatus("CLOSED");
        m.put("userCount", users.count());
        m.put("activeUsers", users.countByAccountStatus("ACTIVE"));
        m.put("productCount", products.count());
        m.put("shown", products.countByProductStatus("APPROVED") + products.countByProductStatus("SOLD_OUT"));
        m.put("pendingProducts", products.countByProductStatus("PENDING"));
        m.put("buyOrders", orders.countByOrderType("BUY"));
        m.put("rentOrders", orders.countByOrderType("RENT"));
        m.put("contractCount", contracts.countAll());
        m.put("ticketTotal", total);
        m.put("resolved", resolved);
        m.put("rate", total == 0 ? 100 : Math.round(resolved * 100.0 / total));
        Map<String, Long> byCat = new LinkedHashMap<>();
        for (Product p : products.findAll()) byCat.merge(p.getCategory().getCategoryName(), 1L, Long::sum);
        long max = byCat.values().stream().mapToLong(Long::longValue).max().orElse(1);
        m.put("byCategory", byCat);
        m.put("maxCategory", max);
        return m;
    }

}
