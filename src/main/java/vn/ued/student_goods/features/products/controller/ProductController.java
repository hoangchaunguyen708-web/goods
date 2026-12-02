package vn.ued.student_goods.features.products.controller;

import jakarta.servlet.http.HttpSession;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import vn.ued.student_goods.common.Flash;
import vn.ued.student_goods.features.products.dto.ProductForm;
import vn.ued.student_goods.features.products.entity.Product;
import vn.ued.student_goods.features.products.service.ProductService;
import vn.ued.student_goods.features.users.entity.AppUser;

@Controller
public class ProductController {
    private final ProductService products;

    public ProductController(ProductService products) {
        this.products = products;
    }

    /** M09, M11, M12: danh sách công khai kèm tìm kiếm, lọc, sắp xếp. */
    @GetMapping("/products")
    public String list(@RequestParam(defaultValue = "") String q, @RequestParam(required = false) Long cat,
                       @RequestParam(defaultValue = "") String type, @RequestParam(required = false) Long price,
                       @RequestParam(defaultValue = "") String sort, @RequestParam(defaultValue = "false") boolean stock,
                       Model model) {
        model.addAttribute("products", products.publicList(q, cat, type, price, stock, sort));
        model.addAttribute("categories", products.categories());
        model.addAttribute("q", q);
        model.addAttribute("cat", cat);
        model.addAttribute("type", type);
        model.addAttribute("price", price);
        model.addAttribute("sort", sort);
        model.addAttribute("stock", stock);
        return "products/list";
    }

    /** M10: trang chi tiết sản phẩm. */
    @GetMapping("/products/{id}")
    public String detail(@PathVariable Long id, @RequestAttribute(value = "me", required = false) AppUser me, Model model) {
        Product p = products.getForView(id, me);
        boolean owner = me != null && p.getOwner().getUserId().equals(me.getUserId());
        model.addAttribute("product", p);
        model.addAttribute("isOwner", owner);
        model.addAttribute("canTrade", me != null && me.isStudent() && !owner && p.isBuyable());
        model.addAttribute("today", LocalDate.now().toString());
        model.addAttribute("tomorrow", LocalDate.now().plusDays(1).toString());
        return "products/detail";
    }

    @GetMapping("/my/products")
    public String mine(@RequestAttribute("me") AppUser me, Model model) {
        model.addAttribute("products", products.mine(me));
        return "products/mine";
    }

    @GetMapping("/my/products/new")
    public String newForm(Model model) {
        model.addAttribute("product", null);
        model.addAttribute("categories", products.categories());
        model.addAttribute("conditions", ProductService.CONDITIONS);
        model.addAttribute("maxImages", ProductService.MAX_IMAGES);
        return "products/form";
    }

    @PostMapping("/my/products")
    public String create(@RequestAttribute("me") AppUser me, @RequestParam String name, @RequestParam Long categoryId,
                         @RequestParam String type, @RequestParam long price, @RequestParam(defaultValue = "1") int quantity,
                         @RequestParam String condition, @RequestParam(defaultValue = "-1") long deposit,
                         @RequestParam(defaultValue = "") String description,
                         @RequestParam(value = "images", required = false) List<MultipartFile> images,
                         HttpSession session) {
        products.create(me, new ProductForm(name, categoryId, type, price, quantity, condition, deposit, description), images);
        Flash.ok(session, "Đã gửi tin đăng! Tin sẽ hiển thị trên chợ sau khi nhân viên kiểm duyệt phê duyệt.");
        return "redirect:/my/products";
    }

    @GetMapping("/my/products/{id}/edit")
    public String editForm(@RequestAttribute("me") AppUser me, @PathVariable Long id, Model model) {
        model.addAttribute("product", products.getOwned(id, me));
        model.addAttribute("categories", products.categories());
        model.addAttribute("conditions", ProductService.CONDITIONS);
        model.addAttribute("maxImages", ProductService.MAX_IMAGES);
        return "products/form";
    }

    @PostMapping("/my/products/{id}")
    public String update(@RequestAttribute("me") AppUser me, @PathVariable Long id, @RequestParam String name,
                         @RequestParam Long categoryId, @RequestParam String type, @RequestParam long price,
                         @RequestParam(defaultValue = "1") int quantity, @RequestParam String condition,
                         @RequestParam(defaultValue = "-1") long deposit, @RequestParam(defaultValue = "") String description,
                         @RequestParam(value = "removeImageIds", required = false) List<Long> removeIds,
                         @RequestParam(value = "coverId", required = false) Long coverId,
                         @RequestParam(value = "images", required = false) List<MultipartFile> images,
                         HttpSession session) {
        products.update(me, id, new ProductForm(name, categoryId, type, price, quantity, condition, deposit, description),
                removeIds, coverId, images);
        Flash.ok(session, "Đã cập nhật tin đăng.");
        return "redirect:/my/products";
    }

    @PostMapping("/my/products/{id}/hide")
    public String hide(@RequestAttribute("me") AppUser me, @PathVariable Long id, HttpSession session) {
        Product p = products.toggleHide(me, id);
        Flash.ok(session, "HIDDEN".equals(p.getProductStatus()) ? "Đã ẩn tin đăng khỏi chợ." : "Tin đăng đã hiển thị trở lại.");
        return "redirect:/my/products";
    }

    @PostMapping("/my/products/{id}/delete")
    public String delete(@RequestAttribute("me") AppUser me, @PathVariable Long id, HttpSession session) {
        boolean removed = products.delete(me, id);
        Flash.ok(session, removed ? "Đã xóa tin đăng." : "Sản phẩm đã có giao dịch nên được chuyển sang trạng thái ẩn để lưu lịch sử.");
        return "redirect:/my/products";
    }
}
