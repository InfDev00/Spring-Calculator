package controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import service.CalcService;

@Controller
public class CalcController {
    private final CalcService service;

    @Autowired
    public CalcController(CalcService service) {
        this.service = service;
    }

    @RequestMapping("list.do")
    public String list(Model model,
                       @RequestParam(value = "page", defaultValue = "1") int page,
                       @RequestParam(value = "size", defaultValue = "10") int size) {
        size = Math.clamp(size, 1, 100);
        int totalPage = Math.max(1, Math.ceilDiv(service.count(), size));
        page = Math.clamp(page, 1, totalPage);

        model.addAttribute("list", service.findAll(page, size));
        model.addAttribute("totalPage", totalPage);
        model.addAttribute("size", size);
        model.addAttribute("page", page);
        return "list";
    }

    @RequestMapping("detail.do")
    public String detail(Model model, @RequestParam("id") int id) {
        model.addAttribute("dto", service.find(id));
        return "detail";
    }

    @RequestMapping("insert.do")
    public String insert(@RequestParam("expression") String expression,
                         RedirectAttributes ra) {
        try {
            service.add(expression);
        } catch (IllegalArgumentException | ArithmeticException e) {
            ra.addFlashAttribute("error", "오류");
            ra.addFlashAttribute("expression", expression);
        }
        return "redirect:list.do";
    }

    @RequestMapping("delete.do")
    public String delete(@RequestParam("id") int id,
                         @RequestParam(value = "page", defaultValue = "1") int page,
                         @RequestParam(value = "size", defaultValue = "10") int size) {
        service.delete(id);
        return "redirect:list.do?page=" + page + "&size=" + size;
    }
}
