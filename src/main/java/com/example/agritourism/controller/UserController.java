package com.example.agritourism.controller;

import com.example.agritourism.entity.User;
import com.example.agritourism.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * 用户控制器——登录、注册、个人中心
 */
@Controller
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    /** 登录页面 */
    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    /** 处理登录 */
    @PostMapping("/login")
    public String login(@RequestParam String username,
                        @RequestParam String password,
                        HttpSession session,
                        RedirectAttributes redirect) {
        User user = userService.login(username, password);
        if (user == null) {
            redirect.addFlashAttribute("error", "用户名或密码错误");
            return "redirect:/login";
        }
        session.setAttribute("loginUser", user);
        // 管理员跳转到后台首页
        if ("ADMIN".equals(user.getRole())) {
            return "redirect:/admin";
        }
        return "redirect:/";
    }

    /** 退出登录 */
    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.removeAttribute("loginUser");
        return "redirect:/";
    }

    /** 注册页面 */
    @GetMapping("/register")
    public String registerPage() {
        return "register";
    }

    /** 处理注册 */
    @PostMapping("/register")
    public String register(@RequestParam String username,
                           @RequestParam String password,
                           @RequestParam String confirmPassword,
                           @RequestParam(required = false) String realName,
                           @RequestParam(required = false) String phone,
                           @RequestParam(required = false) String email,
                           RedirectAttributes redirect) {
        // 校验
        if (username == null || username.trim().isEmpty()) {
            redirect.addFlashAttribute("error", "用户名不能为空");
            return "redirect:/register";
        }
        if (password.length() < 6) {
            redirect.addFlashAttribute("error", "密码长度不能少于6位");
            return "redirect:/register";
        }
        if (!password.equals(confirmPassword)) {
            redirect.addFlashAttribute("error", "两次密码不一致");
            return "redirect:/register";
        }

        User user = new User();
        user.setUsername(username.trim());
        user.setPassword(password);
        user.setRealName(realName);
        user.setPhone(phone);
        user.setEmail(email);

        String result = userService.register(user);
        if (result != null) {
            redirect.addFlashAttribute("error", result);
            return "redirect:/register";
        }
        redirect.addFlashAttribute("success", "注册成功，请登录");
        return "redirect:/login";
    }

    /** 个人中心 */
    @GetMapping("/user-center")
    public String userCenter(HttpSession session, Model model) {
        User loginUser = (User) session.getAttribute("loginUser");
        model.addAttribute("user", userService.findById(loginUser.getId()));
        return "user-center";
    }

    /** 修改个人信息 */
    @PostMapping("/user-center/update")
    public String updateProfile(@RequestParam String realName,
                                @RequestParam String phone,
                                @RequestParam(required = false) String email,
                                HttpSession session,
                                RedirectAttributes redirect) {
        User loginUser = (User) session.getAttribute("loginUser");
        loginUser.setRealName(realName);
        loginUser.setPhone(phone);
        loginUser.setEmail(email);
        userService.updateProfile(loginUser);
        session.setAttribute("loginUser", loginUser);
        redirect.addFlashAttribute("success", "个人信息更新成功");
        return "redirect:/user-center";
    }

    /** 修改密码 */
    @PostMapping("/user-center/change-password")
    public String changePassword(@RequestParam String oldPassword,
                                 @RequestParam String newPassword,
                                 @RequestParam String confirmPassword,
                                 HttpSession session,
                                 RedirectAttributes redirect) {
        User loginUser = (User) session.getAttribute("loginUser");
        if (!newPassword.equals(confirmPassword)) {
            redirect.addFlashAttribute("error", "两次新密码不一致");
            return "redirect:/user-center";
        }
        if (newPassword.length() < 6) {
            redirect.addFlashAttribute("error", "新密码长度不能少于6位");
            return "redirect:/user-center";
        }
        if (userService.changePassword(loginUser.getId(), oldPassword, newPassword)) {
            redirect.addFlashAttribute("success", "密码修改成功，请重新登录");
            session.removeAttribute("loginUser");
            return "redirect:/login";
        } else {
            redirect.addFlashAttribute("error", "原密码错误");
            return "redirect:/user-center";
        }
    }
}
