package com.saas.controller;

import com.saas.service.supabase.SupabaseService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

/**
 * 文件上传测试控制器
 */
@Slf4j
@Controller
@RequiredArgsConstructor
public class FileUploadController {

    private final SupabaseService supabaseService;

    /**
     * 显示文件上传测试页面
     */
    @GetMapping("/test/upload")
    public String uploadPage(Model model) {
        model.addAttribute("pageTitle", "文件上传测试 - Supabase Storage");
        return "test/upload";
    }

    /**
     * 处理文件上传
     */
    @PostMapping("/test/upload")
    public String handleUpload(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "bucket", defaultValue = "user-uploads") String bucket,
            RedirectAttributes redirectAttributes) {
        
        log.debug("收到文件上传请求: bucket={}, fileName={}, size={}", 
                bucket, file.getOriginalFilename(), file.getSize());
        
        if (file == null || file.isEmpty()) {
            log.warn("文件上传失败: 文件为空");
            redirectAttributes.addFlashAttribute("error", "请选择要上传的文件");
            return "redirect:/test/upload";
        }
        
        // 验证文件大小（10MB）
        long maxSize = 10 * 1024 * 1024; // 10MB
        if (file.getSize() > maxSize) {
            log.warn("文件上传失败: 文件大小超过限制, size={}", file.getSize());
            redirectAttributes.addFlashAttribute("error", "文件大小超过 10MB 限制");
            return "redirect:/test/upload";
        }

        try {
            // 生成唯一文件名（避免文件名冲突）
            String originalFilename = file.getOriginalFilename();
            String extension = "";
            if (originalFilename != null && originalFilename.contains(".")) {
                extension = originalFilename.substring(originalFilename.lastIndexOf("."));
            }
            
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
            String uniqueFileName = timestamp + "_" + UUID.randomUUID().toString().substring(0, 8) + extension;
            
            // 读取文件数据
            byte[] fileData = file.getBytes();
            
            // 获取文件的 Content-Type
            String contentType = file.getContentType();
            // 如果 MultipartFile 没有提供 Content-Type，则使用 null（让服务层根据扩展名推断）
            if (contentType == null || contentType.isEmpty() || contentType.equals("application/octet-stream")) {
                contentType = null;
            }
            
            log.debug("文件 Content-Type: {}", contentType);
            
            // 上传到 Supabase Storage
            String fileUrl = supabaseService.uploadFile(bucket, uniqueFileName, fileData, contentType);
            
            log.info("文件上传成功: {} -> {}", originalFilename, fileUrl);
            
            redirectAttributes.addFlashAttribute("success", "文件上传成功！");
            redirectAttributes.addFlashAttribute("fileUrl", fileUrl);
            redirectAttributes.addFlashAttribute("fileName", originalFilename);
            redirectAttributes.addFlashAttribute("fileSize", formatFileSize(file.getSize()));
            
        } catch (IOException e) {
            log.error("读取文件失败", e);
            redirectAttributes.addFlashAttribute("error", "读取文件失败: " + e.getMessage());
        } catch (Exception e) {
            log.error("文件上传失败", e);
            redirectAttributes.addFlashAttribute("error", "文件上传失败: " + e.getMessage());
        }
        
        return "redirect:/test/upload";
    }

    /**
     * 删除文件
     */
    @PostMapping("/test/upload/delete")
    public String deleteFile(
            @RequestParam("bucket") String bucket,
            @RequestParam("fileName") String fileName,
            RedirectAttributes redirectAttributes) {
        
        try {
            supabaseService.deleteFile(bucket, fileName);
            log.info("文件删除成功: {}/{}", bucket, fileName);
            redirectAttributes.addFlashAttribute("success", "文件删除成功！");
        } catch (Exception e) {
            log.error("文件删除失败", e);
            redirectAttributes.addFlashAttribute("error", "文件删除失败: " + e.getMessage());
        }
        
        return "redirect:/test/upload";
    }

    /**
     * 格式化文件大小
     */
    private String formatFileSize(long bytes) {
        if (bytes < 1024) {
            return bytes + " B";
        } else if (bytes < 1024 * 1024) {
            return String.format("%.2f KB", bytes / 1024.0);
        } else if (bytes < 1024 * 1024 * 1024) {
            return String.format("%.2f MB", bytes / (1024.0 * 1024.0));
        } else {
            return String.format("%.2f GB", bytes / (1024.0 * 1024.0 * 1024.0));
        }
    }
}

