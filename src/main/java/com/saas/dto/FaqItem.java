package com.saas.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * FAQ 项 DTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FaqItem {
    
    /**
     * FAQ ID
     */
    private Integer id;
    
    /**
     * 问题
     */
    private String question;
    
    /**
     * 答案
     */
    private String answer;
}

