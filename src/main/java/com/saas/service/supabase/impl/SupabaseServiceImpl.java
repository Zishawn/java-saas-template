package com.saas.service.supabase.impl;

import com.saas.config.SupabaseConfig;
import com.saas.service.supabase.SupabaseService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.List;

/**
 * @author wangzhixuan
 * @version 1.0
 * @project java-saas-template
 * @description
 * @date 2025/11/17 22:45:00
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SupabaseServiceImpl implements SupabaseService {

    private final SupabaseConfig config;
    private final WebClient.Builder webClientBuilder;

    /**
     * 获取 WebClient 实例
     */
    private WebClient getWebClient() {
        return webClientBuilder
                .baseUrl(config.getUrl())
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .defaultHeader("apikey", config.getAnonKey())
                .defaultHeader("Authorization", "Bearer " + config.getAnonKey())
                .build();
    }


    @Override
    public <T> List<T> query(String table, Class<T> clazz) {
        return query(table, null, clazz);
    }

    @Override
    public <T> List<T> query(String table, String queryParams, Class<T> clazz) {
        try {
            String uri = "/rest/v1/" + table;
            if (queryParams != null && !queryParams.isEmpty()) {
                uri += "?" + queryParams;
            }

            return getWebClient()
                    .get()
                    .uri(uri)
                    .retrieve()
                    .onStatus(status -> status.is4xxClientError() || status.is5xxServerError(),
                            clientResponse -> {
                                if (clientResponse.statusCode().value() == 404) {
                                    log.error("Supabase 表 {} 不存在（404），请先在 Supabase 控制台创建该表", table);
                                    return clientResponse.bodyToMono(String.class)
                                            .flatMap(errorBody -> {
                                                return Mono.error(new RuntimeException(
                                                        "表 " + table + " 不存在。请先在 Supabase 控制台创建该表。"));
                                            });
                                }
                                log.error("Supabase API 返回错误状态: {}", clientResponse.statusCode());
                                return clientResponse.bodyToMono(String.class)
                                        .flatMap(errorBody -> {
                                            log.error("错误响应体: {}", errorBody);
                                            return Mono.error(new RuntimeException("查询失败: " + errorBody));
                                        });
                            })
                    .bodyToFlux(clazz)
                    .collectList()
                    .block();
        } catch (org.springframework.web.reactive.function.client.WebClientResponseException e) {
            if (e.getStatusCode().value() == 404) {
                log.error("查询 Supabase 表 {} 失败：表不存在（404）", table, e);
                throw new RuntimeException("表 " + table + " 不存在。请先在 Supabase 控制台创建该表。详情请查看 SUPABASE_DATABASE_SETUP.md", e);
            }
            log.error("查询 Supabase 表 {} 失败，状态码: {}, 响应: {}",
                    table, e.getStatusCode(), e.getResponseBodyAsString(), e);
            throw new RuntimeException("查询失败: " + e.getResponseBodyAsString(), e);
        } catch (Exception e) {
            log.error("查询 Supabase 表 {} 失败", table, e);
            throw new RuntimeException("查询失败: " + e.getMessage(), e);
        }
    }

    @Override
    public <T> T findById(String table, String id, Class<T> clazz) {
        try {
            return getWebClient()
                    .get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/rest/v1/" + table)
                            .queryParam("id", "eq." + id)
                            .build())
                    .retrieve()
                    .onStatus(status -> status.is4xxClientError() || status.is5xxServerError(),
                            clientResponse -> {
                                if (clientResponse.statusCode().value() == 404) {
                                    log.error("Supabase 表 {} 不存在（404），请先在 Supabase 控制台创建该表", table);
                                    return clientResponse.bodyToMono(String.class)
                                            .flatMap(errorBody -> {
                                                return Mono.error(new RuntimeException(
                                                        "表 " + table + " 不存在。请先在 Supabase 控制台创建该表。"));
                                            });
                                }
                                return clientResponse.bodyToMono(String.class)
                                        .flatMap(errorBody -> {
                                            return Mono.error(new RuntimeException("查询失败: " + errorBody));
                                        });
                            })
                    .bodyToFlux(clazz)
                    .next()
                    .block();
        } catch (org.springframework.web.reactive.function.client.WebClientResponseException e) {
            if (e.getStatusCode().value() == 404) {
                log.error("查询 Supabase 表 {} ID {} 失败：表不存在（404）", table, id, e);
                throw new RuntimeException("表 " + table + " 不存在。请先在 Supabase 控制台创建该表。", e);
            }
            log.error("查询 Supabase 表 {} ID {} 失败，状态码: {}, 响应: {}",
                    table, id, e.getStatusCode(), e.getResponseBodyAsString(), e);
            throw new RuntimeException("查询失败: " + e.getResponseBodyAsString(), e);
        } catch (Exception e) {
            log.error("查询 Supabase 表 {} ID {} 失败", table, id, e);
            throw new RuntimeException("查询失败: " + e.getMessage(), e);
        }
    }

    @Override
    public <T> T insert(String table, T data) {
        try {
            log.debug("插入数据到表 {}: {}", table, data);

            // 使用 Prefer: return=representation 来返回插入后的数据
            List<T> result = getWebClient()
                    .post()
                    .uri("/rest/v1/" + table)
                    .header("Prefer", "return=representation")
                    .bodyValue(data)
                    .retrieve()
                    .bodyToFlux((Class<T>) data.getClass())
                    .collectList()
                    .block();

            if (result != null && !result.isEmpty()) {
                log.debug("插入成功，返回数据: {}", result.get(0));
                return result.get(0);
            } else {
                log.warn("插入成功但未返回数据");
                return data;
            }
        } catch (org.springframework.web.reactive.function.client.WebClientResponseException e) {
            log.error("插入 Supabase 表 {} 失败，状态码: {}, 响应: {}",
                    table, e.getStatusCode(), e.getResponseBodyAsString(), e);
            throw new RuntimeException("插入失败: " + e.getResponseBodyAsString(), e);
        } catch (Exception e) {
            log.error("插入 Supabase 表 {} 失败", table, e);
            throw new RuntimeException("插入失败: " + e.getMessage(), e);
        }
    }

    @Override
    public <T> T update(String table, String id, T data) {
        try {
            return getWebClient()
                    .patch()
                    .uri(uriBuilder -> uriBuilder
                            .path("/rest/v1/" + table)
                            .queryParam("id", "eq." + id)
                            .build())
                    .bodyValue(data)
                    .retrieve()
                    .bodyToMono((Class<T>) data.getClass())
                    .block();
        } catch (Exception e) {
            log.error("更新 Supabase 表 {} ID {} 失败", table, id, e);
            throw new RuntimeException("更新失败: " + e.getMessage(), e);
        }
    }

    @Override
    public void delete(String table, String id) {
        try {
            getWebClient()
                    .delete()
                    .uri(uriBuilder -> uriBuilder
                            .path("/rest/v1/" + table)
                            .queryParam("id", "eq." + id)
                            .build())
                    .retrieve()
                    .bodyToMono(Void.class)
                    .block();
        } catch (Exception e) {
            log.error("删除 Supabase 表 {} ID {} 失败", table, id, e);
            throw new RuntimeException("删除失败: " + e.getMessage(), e);
        }
    }

    @Override
    public String uploadFile(String bucket, String fileName, byte[] fileData) {
        // 根据文件扩展名推断 Content-Type
        String contentType = detectContentType(fileName);
        return uploadFile(bucket, fileName, fileData, contentType);
    }

    @Override
    public String uploadFile(String bucket, String fileName, byte[] fileData, String contentType) {
        try {
            // 如果未提供 Content-Type，根据文件扩展名推断
            if (contentType == null || contentType.isEmpty() || contentType.equals("application/octet-stream")) {
                contentType = detectContentType(fileName);
            }
            
            // 构建 Storage API base URL
            // 格式: https://{project}.supabase.co/storage/v1
            String baseUrl = config.getStorageUrl();
            if (baseUrl == null || baseUrl.isEmpty()) {
                // 如果 storageUrl 未配置，从主 URL 构建
                baseUrl = config.getUrl() + "/storage/v1";
            }
            // 确保 baseUrl 以 /storage/v1 结尾
            if (!baseUrl.endsWith("/storage/v1")) {
                if (baseUrl.endsWith("/storage/v1/")) {
                    baseUrl = baseUrl.substring(0, baseUrl.length() - 1); // 移除末尾的 /
                } else if (baseUrl.contains("/storage/v1/")) {
                    baseUrl = baseUrl.substring(0, baseUrl.indexOf("/storage/v1/") + "/storage/v1".length());
                } else {
                    baseUrl = config.getUrl() + "/storage/v1";
                }
            }

            WebClient storageClient = webClientBuilder
                    .baseUrl(baseUrl)
                    .defaultHeader("Authorization", "Bearer " + config.getServiceKey())
                    .defaultHeader("apikey", config.getServiceKey())
                    .build();

            log.debug("上传文件到 Supabase Storage: bucket={}, fileName={}, size={} bytes, contentType={}, baseUrl={}", 
                    bucket, fileName, fileData.length, contentType, baseUrl);

            // Supabase Storage API: POST /storage/v1/object/{bucket}/{path}
            String response = storageClient
                    .post()
                    .uri(uriBuilder -> uriBuilder
                            .path("/object/{bucket}/{fileName}")
                            .build(bucket, fileName))
                    .header("Content-Type", contentType)
                    .bodyValue(fileData)
                    .retrieve()
                    .onStatus(status -> status.is4xxClientError() || status.is5xxServerError(),
                            clientResponse -> {
                                log.error("Supabase Storage API 返回错误状态: {}", clientResponse.statusCode());
                                return clientResponse.bodyToMono(String.class)
                                        .flatMap(errorBody -> {
                                            log.error("错误响应体: {}", errorBody);
                                            return Mono.error(new RuntimeException("文件上传失败: " + errorBody));
                                        });
                            })
                    .bodyToMono(String.class)
                    .block();

            log.debug("文件上传响应: {}", response);

            // 返回公开访问的 URL
            // 格式: https://{project}.supabase.co/storage/v1/object/public/{bucket}/{fileName}
            String publicUrl = baseUrl + "/object/public/" + bucket + "/" + fileName;
            return publicUrl;
        } catch (org.springframework.web.reactive.function.client.WebClientResponseException e) {
            log.error("上传文件到 Supabase Storage 失败，状态码: {}, 响应: {}",
                    e.getStatusCode(), e.getResponseBodyAsString(), e);
            throw new RuntimeException("文件上传失败: " + e.getResponseBodyAsString(), e);
        } catch (Exception e) {
            log.error("上传文件到 Supabase Storage 失败", e);
            throw new RuntimeException("文件上传失败: " + e.getMessage(), e);
        }
    }

    /**
     * 根据文件扩展名检测 Content-Type
     */
    private String detectContentType(String fileName) {
        if (fileName == null || fileName.isEmpty()) {
            return "application/octet-stream";
        }
        
        String lowerFileName = fileName.toLowerCase();
        
        // 图片类型
        if (lowerFileName.endsWith(".jpg") || lowerFileName.endsWith(".jpeg")) {
            return "image/jpeg";
        } else if (lowerFileName.endsWith(".png")) {
            return "image/png";
        } else if (lowerFileName.endsWith(".gif")) {
            return "image/gif";
        } else if (lowerFileName.endsWith(".webp")) {
            return "image/webp";
        } else if (lowerFileName.endsWith(".svg")) {
            return "image/svg+xml";
        } else if (lowerFileName.endsWith(".bmp")) {
            return "image/bmp";
        } else if (lowerFileName.endsWith(".ico")) {
            return "image/x-icon";
        }
        // PDF
        else if (lowerFileName.endsWith(".pdf")) {
            return "application/pdf";
        }
        // 文档类型
        else if (lowerFileName.endsWith(".doc")) {
            return "application/msword";
        } else if (lowerFileName.endsWith(".docx")) {
            return "application/vnd.openxmlformats-officedocument.wordprocessingml.document";
        } else if (lowerFileName.endsWith(".xls")) {
            return "application/vnd.ms-excel";
        } else if (lowerFileName.endsWith(".xlsx")) {
            return "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
        } else if (lowerFileName.endsWith(".ppt")) {
            return "application/vnd.ms-powerpoint";
        } else if (lowerFileName.endsWith(".pptx")) {
            return "application/vnd.openxmlformats-officedocument.presentationml.presentation";
        }
        // 文本类型
        else if (lowerFileName.endsWith(".txt")) {
            return "text/plain";
        } else if (lowerFileName.endsWith(".html") || lowerFileName.endsWith(".htm")) {
            return "text/html";
        } else if (lowerFileName.endsWith(".css")) {
            return "text/css";
        } else if (lowerFileName.endsWith(".js")) {
            return "application/javascript";
        } else if (lowerFileName.endsWith(".json")) {
            return "application/json";
        } else if (lowerFileName.endsWith(".xml")) {
            return "application/xml";
        }
        // 压缩文件
        else if (lowerFileName.endsWith(".zip")) {
            return "application/zip";
        } else if (lowerFileName.endsWith(".rar")) {
            return "application/x-rar-compressed";
        } else if (lowerFileName.endsWith(".7z")) {
            return "application/x-7z-compressed";
        }
        // 视频类型
        else if (lowerFileName.endsWith(".mp4")) {
            return "video/mp4";
        } else if (lowerFileName.endsWith(".avi")) {
            return "video/x-msvideo";
        } else if (lowerFileName.endsWith(".mov")) {
            return "video/quicktime";
        } else if (lowerFileName.endsWith(".webm")) {
            return "video/webm";
        }
        // 音频类型
        else if (lowerFileName.endsWith(".mp3")) {
            return "audio/mpeg";
        } else if (lowerFileName.endsWith(".wav")) {
            return "audio/wav";
        } else if (lowerFileName.endsWith(".ogg")) {
            return "audio/ogg";
        }
        // 默认
        else {
            return "application/octet-stream";
        }
    }

    @Override
    public void deleteFile(String bucket, String fileName) {
        try {
            // 构建 Storage API base URL
            String baseUrl = config.getStorageUrl();
            if (baseUrl == null || baseUrl.isEmpty()) {
                baseUrl = config.getUrl() + "/storage/v1";
            }
            if (!baseUrl.endsWith("/storage/v1")) {
                if (baseUrl.endsWith("/storage/v1/")) {
                    baseUrl = baseUrl.substring(0, baseUrl.length() - 1);
                } else if (baseUrl.contains("/storage/v1/")) {
                    baseUrl = baseUrl.substring(0, baseUrl.indexOf("/storage/v1/") + "/storage/v1".length());
                } else {
                    baseUrl = config.getUrl() + "/storage/v1";
                }
            }

            WebClient storageClient = webClientBuilder
                    .baseUrl(baseUrl)
                    .defaultHeader("Authorization", "Bearer " + config.getServiceKey())
                    .defaultHeader("apikey", config.getServiceKey())
                    .build();

            log.debug("删除 Supabase Storage 文件: bucket={}, fileName={}, baseUrl={}", bucket, fileName, baseUrl);

            // Supabase Storage API: DELETE /storage/v1/object/{bucket}/{path}
            storageClient
                    .delete()
                    .uri(uriBuilder -> uriBuilder
                            .path("/object/{bucket}/{fileName}")
                            .build(bucket, fileName))
                    .retrieve()
                    .onStatus(status -> status.is4xxClientError() || status.is5xxServerError(),
                            clientResponse -> {
                                log.error("Supabase Storage API 返回错误状态: {}", clientResponse.statusCode());
                                return clientResponse.bodyToMono(String.class)
                                        .flatMap(errorBody -> {
                                            log.error("错误响应体: {}", errorBody);
                                            return Mono.error(new RuntimeException("文件删除失败: " + errorBody));
                                        });
                            })
                    .bodyToMono(Void.class)
                    .block();

            log.debug("文件删除成功: {}/{}", bucket, fileName);
        } catch (org.springframework.web.reactive.function.client.WebClientResponseException e) {
            log.error("删除 Supabase Storage 文件失败，状态码: {}, 响应: {}",
                    e.getStatusCode(), e.getResponseBodyAsString(), e);
            throw new RuntimeException("文件删除失败: " + e.getResponseBodyAsString(), e);
        } catch (Exception e) {
            log.error("删除 Supabase Storage 文件失败", e);
            throw new RuntimeException("文件删除失败: " + e.getMessage(), e);
        }
    }
}
