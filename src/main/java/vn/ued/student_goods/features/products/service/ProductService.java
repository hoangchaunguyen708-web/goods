package vn.ued.student_goods.features.products.service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import vn.ued.student_goods.common.BusinessException;
import vn.ued.student_goods.common.TextUtil;
import vn.ued.student_goods.features.products.dto.ProductForm;
import vn.ued.student_goods.features.products.entity.Category;
import vn.ued.student_goods.features.products.entity.Product;
import vn.ued.student_goods.features.products.entity.ProductImage;
import vn.ued.student_goods.features.products.repository.CategoryRepository;
import vn.ued.student_goods.features.products.repository.ProductRepository;
import vn.ued.student_goods.features.purchase.repository.OrderItemRepository;
import vn.ued.student_goods.features.users.entity.AppUser;

/** M09–M16 và M23: danh sách, chi tiết, tìm kiếm, lọc, đăng/sửa/ẩn/xóa sản phẩm, ảnh và tồn kho. */
@Service
@Transactional
public class ProductService {
    public static final int MAX_IMAGES = 6;
    public static final List<String> CONDITIONS = List.of("Mới 100%", "Mới 95%", "Còn tốt", "Đã qua sử dụng");
    private static final Set<String> PUBLIC_STATUSES = Set.of("APPROVED", "SOLD_OUT");

    private final ProductRepository products;
    private final CategoryRepository categories;
    private final OrderItemRepository orderItems;
    private final ImageStorageService storage;

    public ProductService(ProductRepository products, CategoryRepository categories,
                          OrderItemRepository orderItems, ImageStorageService storage) {
        this.products = products;
        this.categories = categories;
        this.orderItems = orderItems;
        this.storage = storage;
    }

    @Transactional(readOnly = true)
    public List<Category> categories() {
        return categories.findByActiveTrueOrderByCategoryIdAsc();
    }

    @Transactional(readOnly = true)
    public List<Product> featured(int limit) {
        List<Product> list = products.findTop6ByProductStatusAndQuantityGreaterThanOrderByCreatedAtDesc("APPROVED", 0);
        return list.size() > limit ? list.subList(0, limit) : list;
    }

    /** M09, M11, M12: danh sách công khai, tìm kiếm không phân biệt dấu, lọc và sắp xếp. */
    @Transactional(readOnly = true)
    public List<Product> publicList(String q, Long categoryId, String type, Long maxPrice, boolean inStockOnly, String sort) {
        String kw = TextUtil.fold(TextUtil.trim(q));
        Comparator<Product> base;
        if ("price_asc".equals(sort)) base = Comparator.comparingLong(Product::getPrice);
        else if ("price_desc".equals(sort)) base = Comparator.comparingLong(Product::getPrice).reversed();
        else base = Comparator.comparing(Product::getCreatedAt).reversed();
        Comparator<Product> order = Comparator.comparing(Product::isSoldOut).thenComparing(base);

        return products.findByProductStatusInOrderByCreatedAtDesc(PUBLIC_STATUSES).stream()
                .filter(p -> kw.isEmpty() || TextUtil.fold(p.getProductName() + " " + TextUtil.trim(p.getDescription())).contains(kw))
                .filter(p -> categoryId == null || p.getCategory().getCategoryId().equals(categoryId))
                .filter(p -> TextUtil.blank(type) || p.getTransactionType().equals(type))
                .filter(p -> maxPrice == null || p.getPrice() < maxPrice)
                .filter(p -> !inStockOnly || !p.isSoldOut())
                .sorted(order)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<Product> mine(AppUser owner) {
        return products.findByOwnerUserIdOrderByCreatedAtDesc(owner.getUserId());
    }

    /** M10: chi tiết sản phẩm. Tin chưa duyệt/bị ẩn chỉ chủ tin và nhân sự quản lý xem được. */
    @Transactional(readOnly = true)
    public Product getForView(Long id, AppUser viewer) {
        Product p = products.findById(id).orElseThrow(() -> new BusinessException("Không tìm thấy sản phẩm."));
        boolean privileged = viewer != null && (viewer.isAdmin() || viewer.isStaff()
                || p.getOwner().getUserId().equals(viewer.getUserId()));
        if (!PUBLIC_STATUSES.contains(p.getProductStatus()) && !privileged) {
            throw new BusinessException("Sản phẩm này hiện không được hiển thị.");
        }
        return p;
    }

    @Transactional(readOnly = true)
    public Product getOwned(Long id, AppUser owner) {
        Product p = products.findById(id).orElseThrow(() -> new BusinessException("Không tìm thấy sản phẩm."));
        if (!p.getOwner().getUserId().equals(owner.getUserId())) throw new BusinessException("Bạn không phải chủ của tin đăng này.");
        return p;
    }

    /** M13: đăng sản phẩm mới (kèm 1–6 ảnh). Tin mới ở trạng thái chờ duyệt. */
    public Product create(AppUser owner, ProductForm f, List<MultipartFile> files) {
        List<MultipartFile> imgs = realFiles(files);
        if (imgs.isEmpty()) throw new BusinessException("Vui lòng tải lên ít nhất 1 ảnh thật của sản phẩm.");
        if (imgs.size() > MAX_IMAGES) throw new BusinessException("Chỉ được tải tối đa " + MAX_IMAGES + " ảnh cho mỗi sản phẩm.");
        imgs.forEach(storage::validate);

        Product p = new Product();
        p.setOwner(owner);
        apply(p, f);
        p.setProductStatus("PENDING");
        int order = 0;
        for (MultipartFile mf : imgs) {
            addImage(p, storage.save(mf), order == 0, order);
            order++;
        }
        return products.save(p);
    }

    /** M14, M16: cập nhật thông tin, gỡ ảnh cũ, thêm ảnh mới, chọn ảnh bìa. */
    public Product update(AppUser owner, Long id, ProductForm f, List<Long> removeIds, Long coverId, List<MultipartFile> files) {
        Product p = getOwned(id, owner);
        List<MultipartFile> imgs = realFiles(files);
        imgs.forEach(storage::validate);
        Set<Long> remove = removeIds == null ? Set.of() : Set.copyOf(removeIds);

        int keep = (int) p.getImages().stream().filter(i -> !remove.contains(i.getImageId())).count();
        if (keep + imgs.size() < 1) throw new BusinessException("Sản phẩm cần có ít nhất 1 ảnh.");
        if (keep + imgs.size() > MAX_IMAGES) throw new BusinessException("Chỉ được có tối đa " + MAX_IMAGES + " ảnh cho mỗi sản phẩm.");

        apply(p, f);
        for (ProductImage im : new ArrayList<>(p.getImages())) {
            if (remove.contains(im.getImageId())) {
                storage.deleteQuietly(im.getImageUrl());
                p.getImages().remove(im);
            }
        }
        int next = p.getImages().stream().mapToInt(ProductImage::getDisplayOrder).max().orElse(-1) + 1;
        for (MultipartFile mf : imgs) {
            addImage(p, storage.save(mf), false, next++);
        }
        boolean coverSet = false;
        for (ProductImage im : p.getImages()) {
            boolean isCover = !coverSet && coverId != null && coverId.equals(im.getImageId());
            im.setCover(isCover);
            coverSet = coverSet || isCover;
        }
        if (!coverSet) p.getGallery().get(0).setCover(true);

        if ("REJECTED".equals(p.getProductStatus())) {
            p.setProductStatus("PENDING");
            p.setRejectionReason(null);
        }
        syncSoldOut(p);
        p.setUpdatedAt(Instant.now());
        return products.save(p);
    }

    /** M15: chủ tin ẩn/hiện lại tin đăng đã được duyệt (tin bị kiểm duyệt ẩn thì không tự hiện lại được). */
    public Product toggleHide(AppUser owner, Long id) {
        Product p = getOwned(id, owner);
        if ("HIDDEN".equals(p.getProductStatus())) {
            if (!TextUtil.blank(p.getRejectionReason())) throw new BusinessException("Tin này bị nhân viên kiểm duyệt gỡ, bạn không thể tự hiển thị lại.");
            p.setProductStatus(p.getQuantity() > 0 ? "APPROVED" : "SOLD_OUT");
        } else if ("APPROVED".equals(p.getProductStatus()) || "SOLD_OUT".equals(p.getProductStatus())) {
            p.setProductStatus("HIDDEN");
        } else {
            throw new BusinessException("Chỉ có thể ẩn/hiện tin đã được duyệt.");
        }
        p.setUpdatedAt(Instant.now());
        return products.save(p);
    }

    /** M15: xóa hẳn nếu chưa có giao dịch; nếu đã có giao dịch thì chuyển sang ẩn để giữ lịch sử. Trả về true nếu xóa hẳn. */
    public boolean delete(AppUser owner, Long id) {
        Product p = getOwned(id, owner);
        if (orderItems.existsByProductProductId(p.getProductId())) {
            p.setProductStatus("HIDDEN");
            p.setUpdatedAt(Instant.now());
            products.save(p);
            return false;
        }
        p.getImages().forEach(i -> storage.deleteQuietly(i.getImageUrl()));
        products.delete(p);
        return true;
    }

    /** Khóa dòng sản phẩm để thao tác tồn kho an toàn. */
    public Product lockForOrder(Long id) {
        return products.findByIdForUpdate(id).orElseThrow(() -> new BusinessException("Không tìm thấy sản phẩm."));
    }

    /** M23: trừ (delta < 0) hoặc cộng (delta > 0) tồn kho; tự chuyển trạng thái Hết hàng / Đang hiển thị. */
    public void adjustStock(Product p, int delta) {
        int q = p.getQuantity() + delta;
        if (q < 0) throw new BusinessException("Không đủ số lượng tồn kho.");
        p.setQuantity(q);
        syncSoldOut(p);
        p.setUpdatedAt(Instant.now());
        products.save(p);
    }

    public void restock(Long productId, int qty) {
        adjustStock(lockForOrder(productId), qty);
    }

    private void syncSoldOut(Product p) {
        if (p.getQuantity() <= 0 && "APPROVED".equals(p.getProductStatus())) p.setProductStatus("SOLD_OUT");
        if (p.getQuantity() > 0 && "SOLD_OUT".equals(p.getProductStatus())) p.setProductStatus("APPROVED");
    }

    private void apply(Product p, ProductForm f) {
        String name = TextUtil.trim(f.name());
        if (name.isEmpty() || name.length() > 200) throw new BusinessException("Tên sản phẩm không được để trống và tối đa 200 ký tự.");
        Category cat = f.categoryId() == null ? null : categories.findById(f.categoryId()).orElse(null);
        if (cat == null) throw new BusinessException("Vui lòng chọn danh mục hợp lệ.");
        if (!"SELL".equals(f.type()) && !"RENT".equals(f.type())) throw new BusinessException("Hình thức giao dịch không hợp lệ.");
        if (f.price() < 1000) throw new BusinessException("Giá tối thiểu là 1.000đ.");
        if (f.quantity() < 1 || f.quantity() > 999) throw new BusinessException("Số lượng phải từ 1 đến 999.");
        if (!CONDITIONS.contains(f.condition())) throw new BusinessException("Vui lòng chọn tình trạng sản phẩm.");
        String desc = TextUtil.trim(f.description());
        if (desc.length() < 10) throw new BusinessException("Vui lòng mô tả sản phẩm ít nhất 10 ký tự.");
        p.setProductName(name);
        p.setCategory(cat);
        p.setTransactionType(f.type());
        p.setPrice(f.price());
        p.setQuantity(f.quantity());
        p.setItemCondition(f.condition());
        p.setDescription(desc);
        if ("RENT".equals(f.type())) {
            p.setDepositDefault(f.deposit() >= 0 ? f.deposit() : Math.max(100_000, f.price() * 10));
        } else {
            p.setDepositDefault(0);
        }
    }

    private void addImage(Product p, String url, boolean cover, int order) {
        ProductImage im = new ProductImage();
        im.setProduct(p);
        im.setImageUrl(url);
        im.setCover(cover);
        im.setDisplayOrder(order);
        p.getImages().add(im);
    }

    private List<MultipartFile> realFiles(List<MultipartFile> files) {
        if (files == null) return List.of();
        return files.stream().filter(f -> f != null && !f.isEmpty()).toList();
    }
}
