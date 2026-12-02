package vn.ued.student_goods.features.dashboard.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import vn.ued.student_goods.features.dashboard.service.DashboardService;
import vn.ued.student_goods.features.products.service.ProductService;
import vn.ued.student_goods.features.users.entity.AppUser;

@Controller
public class DashboardController {
    private final DashboardService dashboard;
    private final ProductService products;

    public DashboardController(DashboardService dashboard, ProductService products) {
        this.dashboard = dashboard;
        this.products = products;
    }

    @GetMapping("/dashboard")
    public String home(@RequestAttribute("me") AppUser me, Model model) {
        if (me.isAdmin()) {
            model.addAttribute("s", dashboard.admin());
            return "dashboard/admin";
        }
        if (me.isStaff()) {
            model.addAttribute("s", dashboard.staff());
            return "dashboard/staff";
        }
        model.addAttribute("s", dashboard.student(me));
        model.addAttribute("featured", products.featured(4));
        return "dashboard/student";
    }

    @GetMapping("/admin/stats")
    public String stats(Model model) {
        model.addAttribute("s", dashboard.admin());
        return "dashboard/stats";
    }
}
