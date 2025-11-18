package com.saas.service.faq;

import com.saas.dto.FaqItem;

import java.util.List;

/**
 * @author wangzhixuan
 * @version 1.0
 * @project java-saas-template
 * @description
 * @date 2025/11/18 09:02:45
 */
public interface FaqService {


    /**
     * 获取所有 FAQ 项
     *
     * @return FAQ 列表
     */
    List<FaqItem> getAllFaqs();


    /**
     * 根据 ID 获取 FAQ 项
     *
     * @param id FAQ ID
     * @return FAQ 项，如果不存在返回 null
     */
    FaqItem getFaqById(Integer id);
}
