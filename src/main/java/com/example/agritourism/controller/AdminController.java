package com.example.agritourism.controller;

import com.example.agritourism.entity.AgriArticle;
import com.example.agritourism.entity.ScenicSpot;
import com.example.agritourism.service.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;

/**
 * 管理员后台控制器
 * 所有路径以 /admin 开头
 */
@Controller
@RequestMapping("/admin")
public class AdminController {

    private final UserService userService;
    private final AgriArticleService agriService;
    private final ScenicSpotService spotService;
    private final BookingService bookingService;
    private final QuestionService questionService;
    private final FeedbackService feedbackService;

    public AdminController(UserService userService, AgriArticleService agriService,
                           ScenicSpotService spotService, BookingService bookingService,
                           QuestionService questionService, FeedbackService feedbackService) {
        this.userService = userService;
        this.agriService = agriService;
        this.spotService = spotService;
        this.bookingService = bookingService;
        this.questionService = questionService;
        this.feedbackService = feedbackService;
    }

    // ==================== 后台首页（数据统计） ====================
    @GetMapping
    public String dashboard(Model model) {
        model.addAttribute("userCount", userService.countUsers());
        model.addAttribute("bookingCount", bookingService.countBookings());
        model.addAttribute("pendingBookingCount", bookingService.countPending());
        model.addAttribute("pendingFeedbackCount", feedbackService.countPending());
        model.addAttribute("pendingQuestionCount", questionService.countPending());
        model.addAttribute("articleCount", agriService.count());
        model.addAttribute("typeStats", bookingService.countByType());
        return "admin/admin-dashboard";
    }

    // ==================== 用户管理 ====================
    @GetMapping("/users")
    public String users(Model model) {
        model.addAttribute("users", userService.findAll());
        return "admin/admin-users";
    }

    @GetMapping("/users/toggle/{id}")
    public String toggleUser(@PathVariable Long id, @RequestParam String role,
                             RedirectAttributes redirect) {
        userService.updateRole(id, role);
        redirect.addFlashAttribute("success", "操作成功");
        return "redirect:/admin/users";
    }

    // ==================== 农技知识管理 ====================
    @GetMapping("/agri")
    public String agriList(Model model) {
        model.addAttribute("articles", agriService.findAll());
        return "admin/admin-agri";
    }

    @GetMapping("/agri/create")
    public String agriCreateForm() {
        return "admin/admin-agri-form";
    }

    @PostMapping("/agri/save")
    public String agriSave(@RequestParam String title,
                           @RequestParam String content,
                           @RequestParam String type,
                           @RequestParam(required = false) String imageUrl,
                           @RequestParam(required = false) Long id,
                           RedirectAttributes redirect) {
        AgriArticle article = new AgriArticle();
        article.setTitle(title);
        article.setContent(content);
        article.setType(type);
        article.setImageUrl(imageUrl);

        if (id != null) {
            article.setId(id);
            agriService.update(article);
            redirect.addFlashAttribute("success", "修改成功");
        } else {
            agriService.add(article);
            redirect.addFlashAttribute("success", "添加成功");
        }
        return "redirect:/admin/agri";
    }

    @GetMapping("/agri/edit/{id}")
    public String agriEdit(@PathVariable Long id, Model model) {
        model.addAttribute("article", agriService.findById(id));
        return "admin/admin-agri-form";
    }

    @GetMapping("/agri/delete/{id}")
    public String agriDelete(@PathVariable Long id, RedirectAttributes redirect) {
        agriService.delete(id);
        redirect.addFlashAttribute("success", "删除成功");
        return "redirect:/admin/agri";
    }

    // ==================== 文旅资源管理 ====================
    @GetMapping("/spots")
    public String spotList(Model model) {
        model.addAttribute("spots", spotService.findAll());
        return "admin/admin-spots";
    }

    @GetMapping("/spots/create")
    public String spotCreateForm() {
        return "admin/admin-spot-form";
    }

    @PostMapping("/spots/save")
    public String spotSave(@RequestParam String name,
                           @RequestParam String type,
                           @RequestParam String description,
                           @RequestParam String detail,
                           @RequestParam(required = false) String priceStr,
                           @RequestParam(required = false) String priceUnit,
                           @RequestParam(required = false) String imageUrl,
                           @RequestParam(required = false) String address,
                           @RequestParam(required = false) Long id,
                           RedirectAttributes redirect) {
        ScenicSpot spot = new ScenicSpot();
        spot.setName(name);
        spot.setType(type);
        spot.setDescription(description);
        spot.setDetail(detail);
        spot.setPriceUnit(priceUnit);
        spot.setImageUrl(imageUrl);
        spot.setAddress(address);

        if (priceStr != null && !priceStr.trim().isEmpty()) {
            try {
                spot.setPrice(new BigDecimal(priceStr.trim()));
            } catch (NumberFormatException ignored) {
            }
        }

        if (id != null) {
            spot.setId(id);
            spotService.update(spot);
            redirect.addFlashAttribute("success", "修改成功");
        } else {
            spotService.add(spot);
            redirect.addFlashAttribute("success", "添加成功");
        }
        return "redirect:/admin/spots";
    }

    @GetMapping("/spots/edit/{id}")
    public String spotEdit(@PathVariable Long id, Model model) {
        model.addAttribute("spot", spotService.findById(id));
        return "admin/admin-spot-form";
    }

    @GetMapping("/spots/delete/{id}")
    public String spotDelete(@PathVariable Long id, RedirectAttributes redirect) {
        spotService.delete(id);
        redirect.addFlashAttribute("success", "删除成功");
        return "redirect:/admin/spots";
    }

    // ==================== 订单管理 ====================
    @GetMapping("/bookings")
    public String bookings(@RequestParam(required = false) String status, Model model) {
        if (status != null && !status.isEmpty()) {
            model.addAttribute("bookings", bookingService.findByStatus(status));
            model.addAttribute("currentStatus", status);
        } else {
            model.addAttribute("bookings", bookingService.findAll());
            model.addAttribute("currentStatus", "");
        }
        return "admin/admin-bookings";
    }

    @GetMapping("/bookings/confirm/{id}")
    public String confirmBooking(@PathVariable Long id, RedirectAttributes redirect) {
        bookingService.confirm(id);
        redirect.addFlashAttribute("success", "订单已确认");
        return "redirect:/admin/bookings";
    }

    // ==================== 问答管理 ====================
    @GetMapping("/questions")
    public String questions(@RequestParam(required = false) String status, Model model) {
        if (status != null && !status.isEmpty()) {
            model.addAttribute("questions", questionService.findByStatus(status));
        } else {
            model.addAttribute("questions", questionService.findAll());
        }
        return "admin/admin-questions";
    }

    @PostMapping("/questions/answer")
    public String answerQuestion(@RequestParam Long id,
                                 @RequestParam String answer,
                                 RedirectAttributes redirect) {
        questionService.answer(id, answer);
        redirect.addFlashAttribute("success", "回复成功");
        return "redirect:/admin/questions";
    }

    // ==================== 反馈管理 ====================
    @GetMapping("/feedbacks")
    public String feedbacks(@RequestParam(required = false) String category, Model model) {
        if (category != null && !category.isEmpty()) {
            model.addAttribute("feedbacks", feedbackService.findByCategory(category));
        } else {
            model.addAttribute("feedbacks", feedbackService.findAll());
        }
        return "admin/admin-feedbacks";
    }

    @PostMapping("/feedbacks/reply")
    public String replyFeedback(@RequestParam Long id,
                                @RequestParam String reply,
                                RedirectAttributes redirect) {
        feedbackService.reply(id, reply);
        redirect.addFlashAttribute("success", "回复成功");
        return "redirect:/admin/feedbacks";
    }
}
