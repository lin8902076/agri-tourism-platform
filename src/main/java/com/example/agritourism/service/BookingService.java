package com.example.agritourism.service;

import com.example.agritourism.dao.BookingDao;
import com.example.agritourism.entity.Booking;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * 预约订单业务逻辑层
 */
@Service
public class BookingService {

    private final BookingDao dao;

    public BookingService(BookingDao dao) {
        this.dao = dao;
    }

    /** 用户查看自己的订单 */
    public List<Booking> findByUserId(Long userId) {
        return dao.findByUserId(userId);
    }

    /** 管理员查看所有订单 */
    public List<Booking> findAll() {
        return dao.findAllWithUser();
    }

    /** 按状态筛选 */
    public List<Booking> findByStatus(String status) {
        return dao.findByStatus(status);
    }

    /** 提交预约 */
    public void book(Booking booking) {
        dao.insert(booking);
    }

    /** 确认订单 */
    public void confirm(Long id) {
        dao.updateStatus(id, "CONFIRMED");
    }

    /** 取消订单 */
    public boolean cancel(Long id, Long userId) {
        return dao.cancel(id, userId) > 0;
    }

    /** 统计订单总数 */
    public int countBookings() {
        return dao.count();
    }

    /** 统计待确认订单 */
    public int countPending() {
        return dao.countPending();
    }

    /** 热门预约类型统计 */
    public List<Map<String, Object>> countByType() {
        return dao.countByType();
    }
}
