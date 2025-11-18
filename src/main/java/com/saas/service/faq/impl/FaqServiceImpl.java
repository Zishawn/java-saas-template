package com.saas.service.faq.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.saas.dto.FaqItem;
import com.saas.service.faq.FaqService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.util.Collections;
import java.util.List;

/**
 * FAQ 服务
 *  从 JSON 文件读取常见问题数据
 * @author wangzhixuan
 * @version 1.0
 * @project java-saas-template
 * @description
 * @date 2025/11/18 09:04:25
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FaqServiceImpl implements FaqService {

    private static final String FAQ_JSON_PATH = "data/FAQ.json";

    private final ObjectMapper objectMapper;

    @Override
    public List<FaqItem> getAllFaqs() {
        try {
            ClassPathResource resource = new ClassPathResource(FAQ_JSON_PATH);
            if (!resource.exists()) {
                log.warn("FAQ JSON 文件不存在: {}", FAQ_JSON_PATH);
                return Collections.emptyList();
            }

            try (InputStream inputStream = resource.getInputStream()) {
                List<FaqItem> faqs = objectMapper.readValue(
                        inputStream,
                        new TypeReference<List<FaqItem>>() {}
                );

                // 将答案中的换行符转换为 HTML 换行标签
                faqs.forEach(faq -> {
                    if (faq.getAnswer() != null) {
                        faq.setAnswer(faq.getAnswer().replace("\n", "<br>"));
                    }
                });

                log.info("成功加载 {} 条 FAQ 数据", faqs.size());
                if (faqs.isEmpty()) {
                    log.warn("FAQ JSON 文件为空或格式不正确");
                }
                return faqs;
            }
        } catch (IOException e) {
            log.error("读取 FAQ JSON 文件失败: {}", FAQ_JSON_PATH, e);
            return Collections.emptyList();
        } catch (Exception e) {
            log.error("解析 FAQ JSON 文件失败", e);
            return Collections.emptyList();
        }
    }

    @Override
    public FaqItem getFaqById(Integer id) {
        return getAllFaqs().stream()
                .filter(faq -> faq.getId().equals(id))
                .findFirst()
                .orElse(null);
    }
}
