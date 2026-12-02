package vn.ued.student_goods.features.contracts.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestParam;
import vn.ued.student_goods.common.Flash;
import vn.ued.student_goods.features.contracts.entity.RentalContract;
import vn.ued.student_goods.features.contracts.service.ContractService;
import vn.ued.student_goods.features.users.entity.AppUser;

@Controller
public class ContractController {
    private final ContractService contracts;

    public ContractController(ContractService contracts) {
        this.contracts = contracts;
    }

    @GetMapping("/contracts")
    public String list(@RequestAttribute("me") AppUser me, Model model) {
        model.addAttribute("contracts", contracts.listFor(me));
        return "contracts/list";
    }

    @GetMapping("/contracts/{code}")
    public String detail(@RequestAttribute("me") AppUser me, @PathVariable String code, Model model) {
        RentalContract c = contracts.getForViewer(code, me);
        model.addAttribute("contract", c);
        model.addAttribute("rental", contracts.detailOf(c));
        model.addAttribute("isLessor", c.getLessor().getUserId().equals(me.getUserId()));
        model.addAttribute("isLessee", c.getLessee().getUserId().equals(me.getUserId()));
        var mySignature = c.signatureOf(me);
        model.addAttribute("canSign", mySignature != null && !mySignature.isSigned()
                && !"LIQUIDATED".equals(c.getContractStatus()) && !"CANCELLED".equals(c.getContractStatus()));
        return "contracts/detail";
    }

    @PostMapping("/contracts/{code}/sign")
    public String sign(@RequestAttribute("me") AppUser me, @PathVariable String code,
                       @RequestParam(defaultValue = "") String signature, HttpSession session) {
        RentalContract c = contracts.sign(code, me, signature);
        Flash.ok(session, "EFFECTIVE".equals(c.getContractStatus())
                ? "Cả hai bên đã ký. Hợp đồng chính thức có hiệu lực!" : "Đã ghi nhận chữ ký của bạn.");
        return "redirect:/contracts/" + code;
    }
}
