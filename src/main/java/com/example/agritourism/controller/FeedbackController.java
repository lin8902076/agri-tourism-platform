package com.example.agritourism.controller;

import com.example.agritourism.entity.Feedback;
import com.example.agritourism.entity.User;
import com.example.agritourism.service.FeedbackService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * 用户反馈控制器
 */
@Controller
public class FeedbackController {

    private final FeedbackService feedbackService;

    public FeedbackController(FeedbackService feedbackService) {
        this.feedbackService = feedbackService;
    }

    /** 我的反馈 */
    @GetMapping("/feedbacks")
    public String myFeedbacks(HttpSession session, Model model) {
        User user = (User) session.getAttribute("loginUser");
        model.addAttribute("feedbacks", feedbackService.findByUserId(user.getId()));
        return "feedback-list";
    }

    /** 提交反馈页面 */
    @GetMapping("/feedback/submit")
    public String submitForm() {
        return "feedback-submit";
    }

    /** 提交反馈 */
    @PostMapping("/feedback/submit")
    public String submit(@RequestParam String content,
                         @RequestParam(required = false) String contact,
                         @RequestParam(defaultValue = "SUGGESTION") String category,
                         HttpSession session,
                         RedirectAttributes redirect) {
        User user = (User) session.getAttribute("loginUser");

        Feedback feedback = new Feedback();
        feedback.setUserId(user.getId());
        feedback.setContent(content);
        feedback.setContact(contact);
        feedback.setCategory(category);

        feedbackService.submit(feedback);
        redirect.addFlashAttribute("success", "反馈已提交，感谢您的宝贵意见！");
        return "redirect:/feedbacks";
    }
}
