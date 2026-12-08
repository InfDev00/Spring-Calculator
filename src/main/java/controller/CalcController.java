package controller;

import model.dto.CalcDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import service.CalcService;

@Controller
public class CalcController {
    private final CalcService service;

    @Autowired
    public CalcController(CalcService service) {
        this.service = service;
    }

    @RequestMapping("list.do")
    public String list(Model model) {
        model.addAttribute("list", service.findAll());
        return "list";
    }

    @RequestMapping("detail.do")
    public String detail(Model model, @RequestParam("id") int id) {
        model.addAttribute("dto", service.find(id));
        return "detail";
    }

    @RequestMapping("insertForm.do")
    public String insertForm() {
        return "insert";
    }

    @RequestMapping("insert.do")
    public String insert(@RequestParam("expression") String expression) {
        service.add(new CalcDto(expression));
        return "redirect:list.do";
    }

    @RequestMapping("delete.do")
    public String delete(@RequestParam("id") int id) {
        service.delete(id);
        return "redirect:list.do";
    }
}
