package vn.ued.student_goods.config;

import java.time.LocalDate;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import vn.ued.student_goods.features.contracts.entity.RentalContract;
import vn.ued.student_goods.features.contracts.service.ContractService;
import vn.ued.student_goods.features.moderation.service.ModerationService;
import vn.ued.student_goods.features.products.entity.Category;
import vn.ued.student_goods.features.products.entity.Product;
import vn.ued.student_goods.features.products.entity.ProductImage;
import vn.ued.student_goods.features.products.repository.CategoryRepository;
import vn.ued.student_goods.features.products.repository.ProductRepository;
import vn.ued.student_goods.features.purchase.entity.PurchaseOrder;
import vn.ued.student_goods.features.purchase.service.PurchaseService;
import vn.ued.student_goods.features.rental.service.RentalService;
import vn.ued.student_goods.features.support.service.SupportService;
import vn.ued.student_goods.features.users.entity.AppUser;
import vn.ued.student_goods.features.users.entity.Role;
import vn.ued.student_goods.features.users.repository.RoleRepository;
import vn.ued.student_goods.features.users.repository.UserRepository;
import vn.ued.student_goods.features.users.service.UserService;

/** Nạp vai trò, danh mục và (khi CSDL còn trống) dữ liệu mẫu giống bản prototype HTML. */
@Component
public class DataSeeder implements CommandLineRunner {
    private final RoleRepository roles;
    private final CategoryRepository categories;
    private final UserRepository users;
    private final UserService userService;
    private final ProductRepository products;
    private final ModerationService moderation;
    private final PurchaseService purchases;
    private final RentalService rentals;
    private final ContractService contracts;
    private final SupportService supports;

    public DataSeeder(RoleRepository roles, CategoryRepository categories, UserRepository users, UserService userService,
                      ProductRepository products, ModerationService moderation, PurchaseService purchases,
                      RentalService rentals, ContractService contracts, SupportService supports) {
        this.roles = roles;
        this.categories = categories;
        this.users = users;
        this.userService = userService;
        this.products = products;
        this.moderation = moderation;
        this.purchases = purchases;
        this.rentals = rentals;
        this.contracts = contracts;
        this.supports = supports;
    }

    @Override
    @Transactional
    public void run(String... args) {
        seedRoles();
        seedCategories();
        if (users.count() > 0) return;

    }

    private void seedRoles() {
        role("STUDENT", "Sinh viên", "Tài khoản sinh viên sử dụng hệ thống mua, bán và thuê đồ dùng");
        role("STAFF", "Nhân viên quản lý", "Kiểm duyệt tin đăng và xử lý hỗ trợ, báo cáo");
        role("ADMIN", "Quản trị viên", "Quản lý tài khoản và giám sát toàn bộ hệ thống");
    }

    private void role(String code, String name, String desc) {
        if (roles.findByRoleCode(code).isPresent()) return;
        Role r = new Role();
        r.setRoleCode(code);
        r.setRoleName(name);
        r.setDescription(desc);
        roles.save(r);
    }

    private void seedCategories() {
        cat("Sách & tài liệu", "Giáo trình, sách tham khảo và tài liệu học tập");
        cat("Dụng cụ học tập", "Máy tính cầm tay, dụng cụ học tập và đồ dùng học tập");
        cat("Điện tử", "Laptop, máy tính bảng, tai nghe và thiết bị điện tử");
        cat("Đồ dùng cá nhân", "Balo, túi xách và các đồ dùng cá nhân khác");
        cat("Đồ thể thao", "Dụng cụ và thiết bị thể thao");
    }

    private void cat(String name, String desc) {
        if (categories.findByCategoryName(name).isPresent()) return;
        Category c = new Category();
        c.setCategoryName(name);
        c.setDescription(desc);
        categories.save(c);
    }

    private Product product(AppUser owner, String category, String type, String name, long price, long deposit,
                            int qty, String condition, String desc, String image) {
        Product p = new Product();
        p.setOwner(owner);
        p.setCategory(categories.findByCategoryName(category).orElseThrow());
        p.setTransactionType(type);
        p.setProductName(name);
        p.setPrice(price);
        p.setDepositDefault(deposit);
        p.setQuantity(qty);
        p.setItemCondition(condition);
        p.setDescription(desc);
        p.setProductStatus("PENDING");
        ProductImage im = new ProductImage();
        im.setProduct(p);
        im.setImageUrl("/images/seed/" + image + ".svg");
        im.setCover(true);
        p.getImages().add(im);
        return products.save(p);
    }
}
