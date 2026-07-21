package com.example.agritourism.controller;

import com.example.agritourism.entity.Question;
import com.example.agritourism.entity.User;
import com.example.agritourism.service.QuestionService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * 农技问答控制器
 */
@Controller
public class QuestionController {

    private final QuestionService questionService;

    public QuestionController(QuestionService questionService) {
        this.questionService = questionService;
    }

    /** 我的问答 */
    @GetMapping("/questions")
    public String myQuestions(HttpSession session, Model model) {
        User user = (User) session.getAttribute("loginUser");
        model.addAttribute("questions", questionService.findByUserId(user.getId()));
        return "question-list";
    }

    /** 提问页面 */
    @GetMapping("/question/ask")
    public String askForm() {
        return "question-ask";
    }

    /** 提交提问 */
    @PostMapping("/question/ask")
    public String ask(@RequestParam String title,
                      @RequestParam String content,
                      @RequestParam(defaultValue = "OTHER") String category,
                      HttpSession session,
                      RedirectAttributes redirect) {
        User user = (User) session.getAttribute("loginUser");

        Question question = new Question();
        question.setUserId(user.getId());
        question.setTitle(title);
        question.setContent(content);
        question.setCategory(category);

        questionService.ask(question);
        redirect.addFlashAttribute("success", "问题已提交，管理员会尽快回复！");
        return "redirect:/questions";
    }
}
