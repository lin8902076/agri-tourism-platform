package com.example.agritourism.controller;

import com.example.agritourism.entity.Review;
import com.example.agritourism.entity.User;
import com.example.agritourism.service.ReviewService;
import com.example.agritourism.service.ScenicSpotService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * 文旅资源控制器（景点/农产品/活动）
 */
@Controller
public class SpotController {

    private final ScenicSpotService service;
    private final ReviewService reviewService;

    public SpotController(ScenicSpotService service, ReviewService reviewService) {
        this.service = service;
        this.reviewService = reviewService;
    }

    /** 文旅资源列表（支持搜索） */
    @GetMapping("/spots")
    public String list(@RequestParam(required = false) String type,
                       @RequestParam(required = false) String keyword,
                       Model model) {
        if (keyword != null && !keyword.trim().isEmpty()) {
            model.addAttribute("spots", service.search(keyword.trim()));
            model.addAttribute("keyword", keyword.trim());
        } else if (type != null && !type.isEmpty()) {
            model.addAttribute("spots", service.findByType(type));
            model.addAttribute("currentType", type);
        } else {
            model.addAttribute("spots", service.findAll());
            model.addAttribute("currentType", "");
        }
        return "spot-list";
    }

    /** 文旅资源详情 */
    @GetMapping("/spots/{id}")
    public String detail(@PathVariable Long id, Model model) {
        model.addAttribute("spot", service.findById(id));
        model.addAttribute("reviews", reviewService.findBySpotId(id));
        return "spot-detail";
    }

    /** 提交评价 */
    @PostMapping("/spots/{id}/review")
    public String submitReview(@PathVariable Long id,
                               @RequestParam int rating,
                               @RequestParam(required = false) String content,
                               HttpSession session,
                               RedirectAttributes redirect) {
        User user = (User) session.getAttribute("loginUser");
        if (user == null) {
            redirect.addFlashAttribute("error", "请先登录");
            return "redirect:/login";
        }
        if (rating < 1 || rating > 5) {
            redirect.addFlashAttribute("error", "评分必须在1-5之间");
            return "redirect:/spots/" + id;
        }
        Review review = new Review();
        review.setUserId(user.getId());
        review.setSpotId(id);
        review.setRating(rating);
        review.setContent(content);
        reviewService.submit(review);
        redirect.addFlashAttribute("success", "评价提交成功！");
        return "redirect:/spots/" + id;
    }
}
