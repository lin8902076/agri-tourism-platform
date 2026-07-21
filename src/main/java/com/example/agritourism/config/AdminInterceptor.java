package com.example.agritourism.config;

import com.example.agritourism.entity.User;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 管理员拦截器——非管理员访问后台时跳转到首页
 */
public class AdminInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response,
                             Object handler) throws Exception {
        HttpSession session = request.getSession();
        User user = (User) session.getAttribute("loginUser");

        if (user == null) {
            response.sendRedirect("/login");
            return false;
        }
        if (!"ADMIN".equals(user.getRole())) {
            response.sendRedirect("/");
            return false;
        }
        return true;
    }
}
