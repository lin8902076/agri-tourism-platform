package com.example.agritourism.entity;

import java.time.LocalDateTime;

/**
 * 农技问答实体类
 */
public class Question {
    private Long id;
    private Long userId;
    private String title;
    private String content;
    private String category;      // PLANTING / BREEDING / PEST_CONTROL / OTHER
    private String answer;
    private String status;        // OPEN / CLOSED
    private LocalDateTime createTime;

    // 关联查询字段
    private String userName;

    public Question() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getAnswer() { return answer; }
    public void setAnswer(String answer) { this.answer = answer; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }

    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }

    public String getStatusName() {
        return switch (status) {
            case "OPEN" -> "待回复";
            case "CLOSED" -> "已回复";
            default -> "未知";
        };
    }

    public String getCategoryName() {
        if (category == null) return "其他";
        return switch (category) {
            case "PLANTING" -> "种植技术";
            case "BREEDING" -> "养殖技术";
            case "PEST_CONTROL" -> "病虫害";
            case "WATER_FERTILIZER" -> "水肥管理";
            case "OTHER" -> "其他";
            default -> "其他";
        };
    }
}
