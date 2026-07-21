package com.example.agritourism.controller;

import com.example.agritourism.service.AgriArticleService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * 农技知识控制器
 */
@Controller
public class AgriController {

    private final AgriArticleService service;

    public AgriController(AgriArticleService service) {
        this.service = service;
    }

    /** 农技知识列表（支持按类型筛选和关键词搜索） */
    @GetMapping("/agri")
    public String list(@RequestParam(required = false) String type,
                       @RequestParam(required = false) String keyword,
                       Model model) {
        if (keyword != null && !keyword.trim().isEmpty()) {
            model.addAttribute("articles", service.search(keyword.trim()));
            model.addAttribute("keyword", keyword.trim());
        } else if (type != null && !type.isEmpty()) {
            model.addAttribute("articles", service.findByType(type));
            model.addAttribute("currentType", type);
        } else {
            model.addAttribute("articles", service.findAll());
            model.addAttribute("currentType", "");
        }
        return "agri-list";
    }

    /** 农技知识详情 */
    @GetMapping("/agri/{id}")
    public String detail(@PathVariable Long id, Model model) {
        model.addAttribute("article", service.findById(id));
        return "agri-detail";
    }
}
