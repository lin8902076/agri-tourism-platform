package com.example.agritourism.controller;

import com.example.agritourism.entity.Booking;
import com.example.agritourism.entity.User;
import com.example.agritourism.service.BookingService;
import com.example.agritourism.service.ScenicSpotService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 预约预订控制器
 */
@Controller
public class BookingController {

    private final BookingService bookingService;
    private final ScenicSpotService spotService;

    public BookingController(BookingService bookingService, ScenicSpotService spotService) {
        this.bookingService = bookingService;
        this.spotService = spotService;
    }

    /** 我的订单列表 */
    @GetMapping("/bookings")
    public String myBookings(HttpSession session, Model model) {
        User user = (User) session.getAttribute("loginUser");
        model.addAttribute("bookings", bookingService.findByUserId(user.getId()));
        return "booking-list";
    }

    /** 预约表单页面 */
    @GetMapping("/booking/create")
    public String createForm(Model model) {
        // 加载所有文旅资源供用户选择
        model.addAttribute("spots", spotService.findAll());
        return "booking-create";
    }

    /** 提交预约 */
    @PostMapping("/booking/create")
    public String create(@RequestParam String type,
                         @RequestParam String itemName,
                         @RequestParam String bookingDate,
                         @RequestParam(defaultValue = "1") int personCount,
                         @RequestParam String phone,
                         @RequestParam(required = false) String priceStr,
                         @RequestParam(required = false) String remark,
                         HttpSession session,
                         RedirectAttributes redirect) {
        User user = (User) session.getAttribute("loginUser");

        if (personCount <= 0) {
            redirect.addFlashAttribute("error", "预约人数必须大于0");
            return "redirect:/booking/create";
        }

        LocalDate parsedDate;
        try {
            parsedDate = LocalDate.parse(bookingDate);
        } catch (Exception e) {
            redirect.addFlashAttribute("error", "预约日期格式无效");
            return "redirect:/booking/create";
        }
        if (parsedDate.isBefore(LocalDate.now())) {
            redirect.addFlashAttribute("error", "预约日期不能早于今天");
            return "redirect:/booking/create";
        }

        Booking booking = new Booking();
        booking.setUserId(user.getId());
        booking.setType(type);
        booking.setItemName(itemName);
        booking.setBookingDate(parsedDate);
        booking.setPersonCount(personCount);
        booking.setPhone(phone);
        booking.setRemark(remark);

        if (priceStr != null && !priceStr.trim().isEmpty()) {
            try {
                BigDecimal price = new BigDecimal(priceStr.trim());
                booking.setPrice(price);
                booking.setTotalAmount(price.multiply(BigDecimal.valueOf(personCount)));
            } catch (NumberFormatException ignored) {}
        }

        bookingService.book(booking);
        redirect.addFlashAttribute("success", "预约提交成功，等待管理员确认！");
        return "redirect:/bookings";
    }

    /** 取消订单 */
    @GetMapping("/booking/cancel/{id}")
    public String cancel(@PathVariable Long id, HttpSession session, RedirectAttributes redirect) {
        User user = (User) session.getAttribute("loginUser");
        if (bookingService.cancel(id, user.getId())) {
            redirect.addFlashAttribute("success", "订单已取消");
        } else {
            redirect.addFlashAttribute("error", "取消失败");
        }
        return "redirect:/bookings";
    }
}
