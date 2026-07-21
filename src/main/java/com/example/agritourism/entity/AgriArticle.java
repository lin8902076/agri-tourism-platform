package com.example.agritourism.entity;

import java.time.LocalDateTime;

/**
 * 农技知识文章实体类
 */
public class AgriArticle {
    private Long id;
    private String title;
    private String content;
    private String type;          // PLANTING / BREEDING / PEST_CONTROL / WATER_FERTILIZER / CALENDAR / WEATHER
    private String imageUrl;
    private Integer viewCount;
    private LocalDateTime createTime;

    public AgriArticle() {}

    // ========== Getter & Setter ==========

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public Integer getViewCount() { return viewCount != null ? viewCount : 0; }
    public void setViewCount(Integer viewCount) { this.viewCount = viewCount; }

    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }

    /**
     * 获取类型的中文名称
     */
    public String getTypeName() {
        return switch (type) {
            case "PLANTING" -> "种植技术";
            case "BREEDING" -> "养殖技术";
            case "PEST_CONTROL" -> "病虫害防治";
            case "WATER_FERTILIZER" -> "水肥管理";
            case "CALENDAR" -> "农事日历";
            case "WEATHER" -> "气象预警";
            default -> "其他";
        };
    }
}
