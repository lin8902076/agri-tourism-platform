package com.example.agritourism.entity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 预约订单实体类
 */
public class Booking {
    private Long id;
    private Long userId;
    private String type;          // TICKET / PICKING / HOMESTAY / STUDY
    private String itemName;
    private LocalDate bookingDate;
    private Integer personCount;
    private String phone;
    private BigDecimal price;
    private BigDecimal totalAmount;
    private String remark;
    private String status;        // PENDING / CONFIRMED / CANCELLED
    private LocalDateTime createTime;

    // 关联查询字段（用于显示用户名）
    private String userName;

    public Booking() {}

    // ========== Getter & Setter ==========

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getItemName() { return itemName; }
    public void setItemName(String itemName) { this.itemName = itemName; }

    public LocalDate getBookingDate() { return bookingDate; }
    public void setBookingDate(LocalDate bookingDate) { this.bookingDate = bookingDate; }

    public Integer getPersonCount() { return personCount; }
    public void setPersonCount(Integer personCount) { this.personCount = personCount; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }

    public BigDecimal getTotalAmount() { return totalAmount; }
    public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }

    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }

    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }

    /**
     * 获取类型的中文名称
     */
    public String getTypeName() {
        return switch (type) {
            case "TICKET" -> "门票预订";
            case "PICKING" -> "采摘预约";
            case "HOMESTAY" -> "民宿预订";
            case "STUDY" -> "研学预约";
            default -> "其他";
        };
    }

    /**
     * 获取状态的中文名称
     */
    public String getStatusName() {
        return switch (status) {
            case "PENDING" -> "待确认";
            case "CONFIRMED" -> "已确认";
            case "CANCELLED" -> "已取消";
            default -> "未知";
        };
    }
}
