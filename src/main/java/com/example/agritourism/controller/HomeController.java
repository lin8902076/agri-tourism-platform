package com.example.agritourism.controller;

import com.example.agritourism.service.AgriArticleService;
import com.example.agritourism.service.ScenicSpotService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * 首页控制器
 */
@Controller
public class HomeController {

    private final ScenicSpotService spotService;
    private final AgriArticleService agriService;

    public HomeController(ScenicSpotService spotService, AgriArticleService agriService) {
        this.spotService = spotService;
        this.agriService = agriService;
    }

    @GetMapping("/")
    public String index(Model model) {
        // 首页展示热门资源和热门文章（兼容旧数据库，查询失败则展示空列表）
        try {
            model.addAttribute("hotSpots", spotService.findTopRated(6));
        } catch (Exception e) {
            model.addAttribute("hotSpots", java.util.Collections.emptyList());
        }
        try {
            model.addAttribute("hotArticles", agriService.findPopular(3));
        } catch (Exception e) {
            model.addAttribute("hotArticles", java.util.Collections.emptyList());
        }
        return "index";
    }
}
