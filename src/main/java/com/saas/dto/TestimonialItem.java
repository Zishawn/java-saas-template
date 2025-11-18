package com.saas.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 客户评价项 DTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TestimonialItem {
    
    /**
     * 评价 ID
     */
    private Integer id;
    
    /**
     * 客户姓名
     */
    private String name;
    
    /**
     * 客户职位
     */
    private String title;
    
    /**
     * 评价内容
     */
    private String content;
    
    /**
     * 头像 URL（可选）
     */
    private String avatar;
}

