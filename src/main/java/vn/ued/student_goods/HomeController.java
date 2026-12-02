package vn.ued.student_goods;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import vn.ued.student_goods.features.products.service.ProductService;
import vn.ued.student_goods.features.users.entity.AppUser;

@Controller
public class HomeController {
    private final ProductService products;

    public HomeController(ProductService products) {
        this.products = products;
    }

    @GetMapping("/")
    public String home(@RequestAttribute(value = "me", required = false) AppUser me, Model model) {
        model.addAttribute("featured", products.featured(6));
        return "index";
    }
}
