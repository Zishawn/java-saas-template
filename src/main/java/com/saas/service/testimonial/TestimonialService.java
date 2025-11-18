package com.saas.service.testimonial;

import com.saas.dto.TestimonialItem;

import java.util.List;

/**
 * 客户评价服务接口
 */
public interface TestimonialService {
    
    /**
     * 获取所有客户评价
     * 
     * @return 客户评价列表
     */
    List<TestimonialItem> getAllTestimonials();
    
    /**
     * 根据 ID 获取客户评价
     * 
     * @param id 评价 ID
     * @return 客户评价，如果不存在返回 null
     */
    TestimonialItem getTestimonialById(Integer id);
}

