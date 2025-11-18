package com.saas.service.testimonial.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.saas.dto.TestimonialItem;
import com.saas.service.testimonial.TestimonialService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.util.Collections;
import java.util.List;

/**
 * 客户评价服务实现
 * 从 JSON 文件读取客户评价数据
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TestimonialServiceImpl implements TestimonialService {

    private static final String TESTIMONIAL_JSON_PATH = "data/testimonials.json";

    private final ObjectMapper objectMapper;

    @Override
    public List<TestimonialItem> getAllTestimonials() {
        try {
            ClassPathResource resource = new ClassPathResource(TESTIMONIAL_JSON_PATH);
            if (!resource.exists()) {
                log.warn("客户评价 JSON 文件不存在: {}", TESTIMONIAL_JSON_PATH);
                return Collections.emptyList();
            }

            try (InputStream inputStream = resource.getInputStream()) {
                List<TestimonialItem> testimonials = objectMapper.readValue(
                        inputStream,
                        new TypeReference<List<TestimonialItem>>() {}
                );

                log.info("成功加载 {} 条客户评价数据", testimonials.size());
                if (testimonials.isEmpty()) {
                    log.warn("客户评价 JSON 文件为空或格式不正确");
                }
                return testimonials;
            }
        } catch (IOException e) {
            log.error("读取客户评价 JSON 文件失败: {}", TESTIMONIAL_JSON_PATH, e);
            return Collections.emptyList();
        } catch (Exception e) {
            log.error("解析客户评价 JSON 文件失败", e);
            return Collections.emptyList();
        }
    }

    @Override
    public TestimonialItem getTestimonialById(Integer id) {
        return getAllTestimonials().stream()
                .filter(testimonial -> testimonial.getId().equals(id))
                .findFirst()
                .orElse(null);
    }
}

