package com.example.agritourism.dao;

import com.example.agritourism.entity.Booking;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

/**
 * 预约订单数据访问层
 */
@Repository
public class BookingDao {

    private final JdbcTemplate jdbc;

    public BookingDao(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private final RowMapper<Booking> rowMapper = (rs, rowNum) -> {
        Booking b = new Booking();
        b.setId(rs.getLong("id"));
        b.setUserId(rs.getLong("user_id"));
        b.setType(rs.getString("type"));
        b.setItemName(rs.getString("item_name"));
        // booking_date 可能是 DATE 或 VARCHAR，兼容处理
        try {
            java.sql.Date date = rs.getDate("booking_date");
            if (date != null) b.setBookingDate(date.toLocalDate());
        } catch (Exception e) {
            String dateStr = rs.getString("booking_date");
            if (dateStr != null) b.setBookingDate(java.time.LocalDate.parse(dateStr));
        }
        b.setPersonCount(rs.getInt("person_count"));
        b.setPhone(rs.getString("phone"));
        // 价格字段可能为新列，兼容旧表
        try {
            BigDecimal price = rs.getBigDecimal("price");
            if (price != null) b.setPrice(price);
        } catch (Exception ignored) {}
        try {
            BigDecimal totalAmount = rs.getBigDecimal("total_amount");
            if (totalAmount != null) b.setTotalAmount(totalAmount);
        } catch (Exception ignored) {}
        try {
            b.setRemark(rs.getString("remark"));
        } catch (Exception ignored) {}
        b.setStatus(rs.getString("status"));
        b.setCreateTime(rs.getTimestamp("create_time").toLocalDateTime());
        return b;
    };

    /** 按用户ID查询订单 */
    public List<Booking> findByUserId(Long userId) {
        String sql = "SELECT * FROM booking WHERE user_id=? ORDER BY create_time DESC";
        return jdbc.query(sql, rowMapper, userId);
    }

    /** 查询所有订单（带用户名） */
    public List<Booking> findAllWithUser() {
        String sql = """
            SELECT b.*, u.real_name AS user_name
            FROM booking b LEFT JOIN user u ON b.user_id = u.id
            ORDER BY b.create_time DESC
            """;
        return jdbc.query(sql, (rs, rowNum) -> {
            Booking b = rowMapper.mapRow(rs, rowNum);
            b.setUserName(rs.getString("user_name"));
            return b;
        });
    }

    /** 按状态筛选 */
    public List<Booking> findByStatus(String status) {
        String sql = """
            SELECT b.*, u.real_name AS user_name
            FROM booking b LEFT JOIN user u ON b.user_id = u.id
            WHERE b.status = ? ORDER BY b.create_time DESC
            """;
        return jdbc.query(sql, (rs, rowNum) -> {
            Booking b = rowMapper.mapRow(rs, rowNum);
            b.setUserName(rs.getString("user_name"));
            return b;
        }, status);
    }

    /** 按ID查询 */
    public Booking findById(Long id) {
        String sql = """
            SELECT b.*, u.real_name AS user_name
            FROM booking b LEFT JOIN user u ON b.user_id = u.id
            WHERE b.id = ?
            """;
        List<Booking> list = jdbc.query(sql, (rs, rowNum) -> {
            Booking b = rowMapper.mapRow(rs, rowNum);
            b.setUserName(rs.getString("user_name"));
            return b;
        }, id);
        return list.isEmpty() ? null : list.get(0);
    }

    /** 新增订单 —— 兼容旧数据库 */
    public int insert(Booking booking) {
        try {
            String sql = "INSERT INTO booking (user_id, type, item_name, booking_date, person_count, phone, price, total_amount, remark, status) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, 'PENDING')";
            return jdbc.update(sql, booking.getUserId(), booking.getType(), booking.getItemName(),
                    booking.getBookingDate(), booking.getPersonCount(), booking.getPhone(),
                    booking.getPrice(), booking.getTotalAmount(), booking.getRemark());
        } catch (Exception e) {
            // 旧表没有新字段，降级插入
            String sql = "INSERT INTO booking (user_id, type, item_name, booking_date, person_count, phone, status) VALUES (?, ?, ?, ?, ?, ?, 'PENDING')";
            return jdbc.update(sql, booking.getUserId(), booking.getType(), booking.getItemName(),
                    booking.getBookingDate(), booking.getPersonCount(), booking.getPhone());
        }
    }

    /** 修改订单状态 */
    public int updateStatus(Long id, String status) {
        return jdbc.update("UPDATE booking SET status=? WHERE id=?", status, id);
    }

    /** 用户取消订单 */
    public int cancel(Long id, Long userId) {
        return jdbc.update("UPDATE booking SET status='CANCELLED' WHERE id=? AND user_id=?", id, userId);
    }

    /** 统计订单总数 */
    public int count() {
        Integer result = jdbc.queryForObject("SELECT COUNT(*) FROM booking", Integer.class);
        return result != null ? result : 0;
    }

    /** 统计待确认订单数 */
    public int countPending() {
        Integer result = jdbc.queryForObject("SELECT COUNT(*) FROM booking WHERE status='PENDING'", Integer.class);
        return result != null ? result : 0;
    }

    /** 统计总收入 —— 兼容旧数据库 */
    public BigDecimal sumRevenue() {
        try {
            BigDecimal result = jdbc.queryForObject(
                "SELECT COALESCE(SUM(total_amount), 0) FROM booking WHERE status='CONFIRMED'", BigDecimal.class);
            return result != null ? result : BigDecimal.ZERO;
        } catch (Exception e) {
            return BigDecimal.ZERO;
        }
    }

    /** 统计热门预约类型 */
    public List<java.util.Map<String, Object>> countByType() {
        return jdbc.queryForList("SELECT type, COUNT(*) AS cnt FROM booking GROUP BY type ORDER BY cnt DESC");
    }
}
