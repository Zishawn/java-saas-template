package com.saas.service.supabase;

import java.util.List;

/**
 * @author wangzhixuan
 * @version 1.0
 * @project java-saas-template
 * @description
 * @date 2025/11/17 22:41:10
 */
public interface SupabaseService {

    /**
     * 查询数据表
     *
     * @param table 表名
     * @param clazz 返回类型
     * @return 数据列表
     */
    <T> List<T> query(String table, Class<T> clazz);

    /**
     * 查询数据表（支持查询参数）
     *
     * @param table 表名
     * @param queryParams 查询参数（例如："email=eq.user@example.com"）
     * @param clazz 返回类型
     * @return 数据列表
     */
    <T> List<T> query(String table, String queryParams, Class<T> clazz);


    /**
     * 根据ID查询数据
     *
     * @param table 表名
     * @param id 数据ID
     * @param clazz 返回类型
     * @return 数据对象
     */
    <T> T findById(String table, String id, Class<T> clazz);

    /**
     * 插入数据
     *
     * @param table 表名
     * @param data 数据对象
     * @return 插入后的数据对象
     */
    <T> T insert(String table, T data);

    /**
     * 更新数据
     *
     * @param table 表名
     * @param id 数据ID
     * @param data 数据对象
     * @return 更新后的数据对象
     */
    <T> T update(String table, String id, T data);

    /**
     * 删除数据
     *
     * @param table 表名
     * @param id 数据ID
     */
    void delete(String table, String id);

    /**
     * 上传文件
     *
     * @param bucket 存储桶名
     * @param fileName 文件名
     * @param fileData 文件数据
     * @return 文件URL
     */
    String uploadFile(String bucket, String fileName, byte[] fileData);

    /**
     * 上传文件（指定 Content-Type）
     *
     * @param bucket 存储桶名
     * @param fileName 文件名
     * @param fileData 文件数据
     * @param contentType 文件 Content-Type（MIME 类型）
     * @return 文件URL
     */
    String uploadFile(String bucket, String fileName, byte[] fileData, String contentType);

    /**
     * 删除文件
     *
     * @param bucket 存储桶名
     * @param fileName 文件名
     */
    void deleteFile(String bucket, String fileName);
}
