package com.example.agritourism.entity;

import java.time.LocalDateTime;

/**
 * 用户反馈实体类
 */
public class Feedback {
    private Long id;
    private Long userId;
    private String content;
    private String contact;
    private String category;      // SUGGESTION / COMPLAINT / PRAISE
    private String reply;
    private String status;        // PENDING / PROCESSED
    private LocalDateTime createTime;

    // 关联查询字段
    private String userName;

    public Feedback() {}

    // ========== Getter & Setter ==========

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public String getContact() { return contact; }
    public void setContact(String contact) { this.contact = contact; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getReply() { return reply; }
    public void setReply(String reply) { this.reply = reply; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }

    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }

    /**
     * 获取状态的中文名称
     */
    public String getStatusName() {
        return "PROCESSED".equals(status) ? "已处理" : "待处理";
    }

    /**
     * 获取分类的中文名称
     */
    public String getCategoryName() {
        if (category == null) return "建议";
        return switch (category) {
            case "SUGGESTION" -> "建议";
            case "COMPLAINT" -> "投诉";
            case "PRAISE" -> "表扬";
            default -> "建议";
        };
    }
}
