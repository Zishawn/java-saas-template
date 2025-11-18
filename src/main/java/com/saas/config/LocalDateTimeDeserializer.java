package com.saas.config;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.deser.std.StdDeserializer;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.time.temporal.ChronoField;

/**
 * 自定义 LocalDateTime 反序列化器
 * 支持处理可变长度的小数部分（0-9位），兼容 Supabase PostgreSQL 返回的时间戳格式
 */
public class LocalDateTimeDeserializer extends StdDeserializer<LocalDateTime> {

    /**
     * 支持可变长度小数部分的 DateTimeFormatter
     * 可以解析类似 "2025-11-17T21:52:49.41092" 或 "2025-11-17T21:52:49.410920" 的格式
     */
    private static final DateTimeFormatter FORMATTER = new DateTimeFormatterBuilder()
            .appendPattern("yyyy-MM-dd'T'HH:mm:ss")
            .appendFraction(ChronoField.NANO_OF_SECOND, 0, 9, true)  // 0-9位小数，可选
            .toFormatter();

    public LocalDateTimeDeserializer() {
        super(LocalDateTime.class);
    }

    @Override
    public LocalDateTime deserialize(JsonParser parser, DeserializationContext context) throws IOException {
        String dateTimeString = parser.getText();
        if (dateTimeString == null || dateTimeString.isEmpty()) {
            return null;
        }
        
        try {
            // 使用自定义的 formatter 解析，支持可变长度小数部分
            return LocalDateTime.parse(dateTimeString, FORMATTER);
        } catch (Exception e) {
            // 如果解析失败，尝试使用标准的 ISO_LOCAL_DATE_TIME 格式
            try {
                return LocalDateTime.parse(dateTimeString);
            } catch (Exception e2) {
                throw new IOException("无法解析 LocalDateTime: " + dateTimeString, e);
            }
        }
    }
}

