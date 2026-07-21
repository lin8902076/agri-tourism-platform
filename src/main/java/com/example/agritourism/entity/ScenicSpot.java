package com.example.agritourism.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 文旅资源实体类（景点/农产品/研学活动）
 */
public class ScenicSpot {
    private Long id;
    private String name;
    private String type;          // SCENIC / PRODUCT / ACTIVITY
    private String description;
    private String detail;
    private BigDecimal price;
    private String priceUnit;
    private String imageUrl;
    private String address;
    private BigDecimal rating;
    private Integer reviewCount;
    private LocalDateTime createTime;

    public ScenicSpot() {}

    // ========== Getter & Setter ==========

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getDetail() { return detail; }
    public void setDetail(String detail) { this.detail = detail; }

    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }

    public String getPriceUnit() { return priceUnit; }
    public void setPriceUnit(String priceUnit) { this.priceUnit = priceUnit; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public BigDecimal getRating() { return rating != null ? rating : BigDecimal.ZERO; }
    public void setRating(BigDecimal rating) { this.rating = rating; }

    public Integer getReviewCount() { return reviewCount != null ? reviewCount : 0; }
    public void setReviewCount(Integer reviewCount) { this.reviewCount = reviewCount; }

    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }

    /**
     * 获取类型的中文名称
     */
    public String getTypeName() {
        return switch (type) {
            case "SCENIC" -> "景点";
            case "PRODUCT" -> "农产品";
            case "ACTIVITY" -> "研学活动";
            default -> "其他";
        };
    }

    /**
     * 获取显示价格（含单位）
     */
    public String getPriceDisplay() {
        if (price == null) return null;
        String unit = (priceUnit != null && !priceUnit.isEmpty()) ? "/" + priceUnit : "";
        // 去掉不必要的小数位
        if (price.stripTrailingZeros().scale() <= 0) {
            return "¥" + price.intValue() + unit;
        }
        return "¥" + price.stripTrailingZeros().toPlainString() + unit;
    }

    /**
     * 获取星级显示（★）
     */
    public String getStarDisplay() {
        if (rating == null || rating.compareTo(BigDecimal.ZERO) == 0) return null;
        int stars = Math.max(1, Math.min(5, (int) Math.round(rating.doubleValue())));
        return "★★★★★".substring(0, stars) + "☆☆☆☆☆".substring(stars);
    }
}
