package vn.ued.student_goods.features.contracts.service;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.ued.student_goods.common.BusinessException;
import vn.ued.student_goods.common.Fmt;
import vn.ued.student_goods.features.contracts.entity.ContractSignature;
import vn.ued.student_goods.features.contracts.entity.RentalContract;
import vn.ued.student_goods.features.contracts.repository.ContractRepository;
import vn.ued.student_goods.features.purchase.entity.OrderItem;
import vn.ued.student_goods.features.purchase.entity.PurchaseOrder;
import vn.ued.student_goods.features.rental.entity.RentalDetail;
import vn.ued.student_goods.features.rental.repository.RentalDetailRepository;
import vn.ued.student_goods.features.users.entity.AppUser;

/** M30–M32: sinh nội dung hợp đồng từ đơn thuê, ghi nhận chữ ký các bên, tra cứu hợp đồng. */
@Service
@Transactional
public class ContractService {
    private static final int MAX_SIGNATURE_CHARS = 400_000;

    private final ContractRepository contracts;
    private final RentalDetailRepository details;
    private final Fmt fmt;

    public ContractService(ContractRepository contracts, RentalDetailRepository details, Fmt fmt) {
        this.contracts = contracts;
        this.details = details;
        this.fmt = fmt;
    }

    /** Tạo hợp đồng khi chủ đồ xác nhận đơn thuê; Bên A (chủ đồ) được ghi nhận ký xác nhận ngay. */
    public RentalContract generate(PurchaseOrder order) {
        OrderItem item = order.getItem();
        RentalDetail d = details.findByOrderItemOrderItemId(item.getOrderItemId())
                .orElseThrow(() -> new BusinessException("Đơn thuê thiếu thông tin thời hạn thuê."));
        RentalContract c = new RentalContract();
        c.setContractCode(nextCode());
        c.setOrderItem(item);
        c.setContractContent(buildContent(order, item, d));
        c.setContractStatus("WAITING_SIGNATURE");
        c.getSignatures().add(signature(c, order.getSeller(), false));
        c.getSignatures().add(signature(c, order.getBuyer(), false));
        return contracts.save(c);
    }

    @Transactional(readOnly = true)
    public List<RentalContract> listFor(AppUser user) {
        return user.isAdmin() ? contracts.findAllByOrderByCreatedAtDesc() : contracts.findForUser(user.getUserId());
    }

    @Transactional(readOnly = true)
    public long countAll() {
        return contracts.count();
    }

    @Transactional(readOnly = true)
    public Optional<RentalContract> findByOrder(PurchaseOrder order) {
        if (order.getItem() == null) return Optional.empty();
        return contracts.findByOrderItemOrderItemId(order.getItem().getOrderItemId());
    }

    @Transactional(readOnly = true)
    public RentalContract getForViewer(String code, AppUser viewer) {
        RentalContract c = contracts.findByContractCode(code).orElseThrow(() -> new BusinessException("Không tìm thấy hợp đồng."));
        boolean party = c.getLessor().getUserId().equals(viewer.getUserId()) || c.getLessee().getUserId().equals(viewer.getUserId());
        if (!party && !viewer.isAdmin()) throw new BusinessException("Bạn không phải một bên của hợp đồng này.");
        return c;
    }

    @Transactional(readOnly = true)
    public RentalDetail detailOf(RentalContract c) {
        return details.findByOrderItemOrderItemId(c.getOrderItem().getOrderItemId()).orElse(null);
    }

    /** M31: ghi nhận chữ ký. image là PNG dạng data URL (vẽ tay) hoặc rỗng để ký xác nhận bằng tài khoản. */
    public RentalContract sign(String code, AppUser signer, String image) {
        RentalContract c = getForViewer(code, signer);
        if ("LIQUIDATED".equals(c.getContractStatus()) || "CANCELLED".equals(c.getContractStatus())) {
            throw new BusinessException("Hợp đồng đã kết thúc, không thể ký thêm.");
        }
        ContractSignature s = c.signatureOf(signer);
        if (s == null) throw new BusinessException("Bạn không phải bên ký của hợp đồng này.");
        String img = image == null ? "" : image.trim();
        if (!img.isEmpty()) {
            if (!img.startsWith("data:image/png;base64,") || img.length() > MAX_SIGNATURE_CHARS) {
                throw new BusinessException("Chữ ký không hợp lệ hoặc quá lớn.");
            }
            s.setSignatureImage(img);
        } else if (s.isSigned()) {
            throw new BusinessException("Bạn đã ký hợp đồng này rồi.");
        }
        if (s.isSigned()) throw new BusinessException("Bạn đã ký hợp đồng này rồi.");
        s.setSignatureStatus("SIGNED");
        s.setSignedAt(Instant.now());
        if (c.isFullySigned() && "WAITING_SIGNATURE".equals(c.getContractStatus())) {
            c.setContractStatus("EFFECTIVE");
            c.setEffectiveAt(Instant.now());
        }
        return contracts.save(c);
    }

    public void liquidate(PurchaseOrder order) {
        findByOrder(order).ifPresent(c -> {
            c.setContractStatus("LIQUIDATED");
            c.setLiquidatedAt(Instant.now());
            contracts.save(c);
        });
    }

    private ContractSignature signature(RentalContract c, AppUser who, boolean signedNow) {
        ContractSignature s = new ContractSignature();
        s.setContract(c);
        s.setSigner(who);
        s.setSignatureStatus(signedNow ? "SIGNED" : "WAITING");
        s.setSignedAt(signedNow ? Instant.now() : null);
        return s;
    }

    private String nextCode() {
        String code;
        int n = (int) contracts.count();
        do {
            n++;
            code = String.format("HD-UED-%d-%03d", LocalDate.now().getYear(), n);
        } while (contracts.existsByContractCode(code));
        return code;
    }

    private String buildContent(PurchaseOrder o, OrderItem item, RentalDetail d) {
        String name = item.getProduct().getProductName();
        long total = d.getDays() * d.getDailyPrice() * item.getQuantity();
        return "Điều 1. Đối tượng và thời hạn thuê\n"
                + "Bên A đồng ý cho Bên B thuê tài sản: " + name + " (số lượng " + item.getQuantity() + "), tình trạng khi bàn giao: "
                + item.getProduct().getItemCondition() + ". Thời hạn thuê từ " + fmt.d(d.getStartDate()) + " đến " + fmt.d(d.getEndDate())
                + " (" + d.getDays() + " ngày), đơn giá " + fmt.money(d.getDailyPrice()) + "/ngày, tổng tiền thuê " + fmt.money(total) + ".\n\n"
                + "Điều 2. Tiền đặt cọc\n"
                + "Bên B đặt cọc " + fmt.money(d.getDepositAmount()) + " khi nhận tài sản. Bên A hoàn trả 100% tiền cọc ngay sau khi nghiệm thu tài sản nguyên vẹn; "
                + "trường hợp hư hỏng hoặc mất phụ kiện, hai bên thỏa thuận khấu trừ tương ứng thiệt hại thực tế.\n\n"
                + "Điều 3. Giao nhận tài sản\n"
                + "Địa điểm giao nhận: " + d.getHandoverPlace() + ". Hai bên cùng kiểm tra tình trạng tài sản tại thời điểm giao và thời điểm trả.\n\n"
                + "Điều 4. Quyền và nghĩa vụ\n"
                + "1. Bên A bàn giao đúng chủng loại, đúng thời hạn và bảo đảm tài sản hoạt động như mô tả.\n"
                + "2. Bên B sử dụng đúng mục đích học tập, không cho bên thứ ba thuê lại; bồi thường nếu làm hư hỏng, mất mát hoặc trả trễ quá 24 giờ mà không báo trước.\n\n"
                + "Điều 5. Hiệu lực và giải quyết tranh chấp\n"
                + "Hợp đồng điện tử được xác thực bằng tài khoản sinh viên UED của hai bên và có hiệu lực khi cả hai bên đã ký. "
                + "Tranh chấp được ưu tiên thương lượng; nếu không thành, hai bên gửi phản ánh tới Ban quản trị UED Market để được hỗ trợ.";
    }
}
