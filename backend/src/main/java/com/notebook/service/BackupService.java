package com.notebook.service;

import java.util.List;
import java.util.Map;

/**
 * 数据备份服务接口
 */
public interface BackupService {

    /**
     * 执行数据备份
     * @return 备份文件名
     */
    String backup();

    /**
     * 执行自动备份（定时任务调用）
     */
    void autoBackup();

    /**
     * 恢复数据
     * @param filename 备份文件名
     */
    void restore(String filename);

    /**
     * 获取备份文件列表
     * @return 备份文件信息列表
     */
    List<Map<String, Object>> getBackupList();

    /**
     * 删除备份文件
     * @param filename 备份文件名
     */
    void deleteBackup(String filename);

    /**
     * 清理过期数据（超过指定天数的废弃笔记）
     * @param days 天数
     * @return 清理的记录数
     */
    int cleanExpiredData(int days);
}
