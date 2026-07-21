package com.example.agritourism.entity;

import java.time.LocalDateTime;

/**
 * 用户评价实体类
 */
public class Review {
    private Long id;
    private Long userId;
    private Long spotId;
    private Integer rating;       // 1-5星
    private String content;
    private LocalDateTime createTime;

    // 关联查询字段
    private String userName;
    private String spotName;

    public Review() {}

    // ========== Getter & Setter ==========

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public Long getSpotId() { return spotId; }
    public void setSpotId(Long spotId) { this.spotId = spotId; }

    public Integer getRating() { return rating; }
    public void setRating(Integer rating) { this.rating = rating; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }

    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }

    public String getSpotName() { return spotName; }
    public void setSpotName(String spotName) { this.spotName = spotName; }

    /**
     * 获取星级显示
     */
    public String getStarDisplay() {
        if (rating == null || rating == 0) return "☆☆☆☆☆";
        int stars = Math.max(1, Math.min(5, rating));
        return "★★★★★".substring(0, stars) + "☆☆☆☆☆".substring(stars);
    }
}
