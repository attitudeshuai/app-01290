package com.notebook.service.impl;

import com.notebook.exception.BusinessException;
import com.notebook.mapper.NoteMapper;
import com.notebook.service.BackupService;
import com.notebook.service.CommonService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.io.*;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * 数据备份服务实现类
 */
@Service
public class BackupServiceImpl implements BackupService {

    private static final Logger log = LoggerFactory.getLogger(BackupServiceImpl.class);

    @Value("${file.backup-path:/app/backup/}")
    private String backupPath;

    @Value("${spring.datasource.url}")
    private String dbUrl;

    @Value("${spring.datasource.username}")
    private String dbUsername;

    @Value("${spring.datasource.password}")
    private String dbPassword;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private NoteMapper noteMapper;

    @Autowired
    private CommonService commonService;

    @Override
    public String backup() {
        // 确保备份目录存在
        File backupDir = new File(backupPath);
        if (!backupDir.exists()) {
            backupDir.mkdirs();
        }

        String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
        String filename = "backup_" + timestamp + ".sql";
        String filepath = backupPath + filename;

        try {
            // 从URL中提取数据库名和主机信息
            String dbName = extractDbName(dbUrl);
            String host = extractHost(dbUrl);
            String port = extractPort(dbUrl);

            // 构建mysqldump命令
            ProcessBuilder pb = new ProcessBuilder(
                "mysqldump",
                "-h" + host,
                "-P" + port,
                "-u" + dbUsername,
                "-p" + dbPassword,
                "--single-transaction",
                "--routines",
                "--triggers",
                dbName
            );
            pb.redirectOutput(new File(filepath));
            pb.redirectErrorStream(true);

            Process process = pb.start();
            int exitCode = process.waitFor();

            if (exitCode != 0) {
                // 如果mysqldump失败，使用简化的SQL导出
                exportToSql(filepath);
            }

            log.info("数据备份成功: {}", filename);
            return filename;
        } catch (Exception e) {
            log.error("数据备份失败", e);
            // 尝试简化的SQL导出
            try {
                exportToSql(filepath);
                log.info("使用简化方式备份成功: {}", filename);
                return filename;
            } catch (Exception ex) {
                throw new BusinessException("数据备份失败: " + e.getMessage());
            }
        }
    }

    /**
     * 简化的SQL导出（当mysqldump不可用时）
     */
    private void exportToSql(String filepath) throws IOException {
        try (PrintWriter writer = new PrintWriter(new FileWriter(filepath))) {
            writer.println("-- Note System Backup");
            writer.println("-- Generated at: " + new Date());
            writer.println();

            // 导出主要表的数据
            String[] tables = {"sys_role", "sys_department", "sys_class", "sys_user", 
                              "course", "chapter", "note", "comment", "task", "task_submit",
                              "note_like", "note_collection", "sys_config", "supervisor_feedback"};

            for (String table : tables) {
                try {
                    List<Map<String, Object>> rows = jdbcTemplate.queryForList("SELECT * FROM " + table);
                    if (!rows.isEmpty()) {
                        writer.println("-- Table: " + table);
                        for (Map<String, Object> row : rows) {
                            StringBuilder sb = new StringBuilder();
                            sb.append("INSERT INTO ").append(table).append(" (");
                            sb.append(String.join(", ", row.keySet()));
                            sb.append(") VALUES (");
                            List<String> values = new ArrayList<>();
                            for (Object val : row.values()) {
                                if (val == null) {
                                    values.add("NULL");
                                } else if (val instanceof Number) {
                                    values.add(val.toString());
                                } else {
                                    values.add("'" + val.toString().replace("'", "''") + "'");
                                }
                            }
                            sb.append(String.join(", ", values));
                            sb.append(");");
                            writer.println(sb.toString());
                        }
                        writer.println();
                    }
                } catch (Exception e) {
                    log.warn("导出表 {} 失败: {}", table, e.getMessage());
                }
            }
        }
    }

    @Override
    public void restore(String filename) {
        String filepath = backupPath + filename;
        File file = new File(filepath);
        if (!file.exists()) {
            throw new BusinessException("备份文件不存在");
        }

        try {
            String dbName = extractDbName(dbUrl);
            String host = extractHost(dbUrl);
            String port = extractPort(dbUrl);

            ProcessBuilder pb = new ProcessBuilder(
                "mysql",
                "-h" + host,
                "-P" + port,
                "-u" + dbUsername,
                "-p" + dbPassword,
                dbName
            );
            pb.redirectInput(file);
            pb.redirectErrorStream(true);

            Process process = pb.start();
            int exitCode = process.waitFor();

            if (exitCode != 0) {
                throw new BusinessException("数据恢复失败，请检查备份文件格式");
            }

            log.info("数据恢复成功: {}", filename);
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("数据恢复失败", e);
            throw new BusinessException("数据恢复失败: " + e.getMessage());
        }
    }

    @Override
    public List<Map<String, Object>> getBackupList() {
        List<Map<String, Object>> list = new ArrayList<>();
        File backupDir = new File(backupPath);
        
        if (backupDir.exists() && backupDir.isDirectory()) {
            File[] files = backupDir.listFiles((dir, name) -> name.endsWith(".sql"));
            if (files != null) {
                Arrays.sort(files, (a, b) -> Long.compare(b.lastModified(), a.lastModified()));
                for (File file : files) {
                    Map<String, Object> info = new HashMap<>();
                    info.put("filename", file.getName());
                    info.put("size", formatFileSize(file.length()));
                    info.put("createTime", new SimpleDateFormat("yyyy-MM-dd HH:mm:ss")
                            .format(new Date(file.lastModified())));
                    list.add(info);
                }
            }
        }
        return list;
    }

    @Override
    public void deleteBackup(String filename) {
        String filepath = backupPath + filename;
        File file = new File(filepath);
        if (!file.exists()) {
            throw new BusinessException("备份文件不存在");
        }
        if (!file.delete()) {
            throw new BusinessException("删除备份文件失败");
        }
        log.info("删除备份文件: {}", filename);
    }

    @Override
    public int cleanExpiredData(int days) {
        // 清理超过指定天数的已下架笔记（status=2表示已下架）
        String sql = "DELETE FROM note WHERE status = 2 AND update_time < DATE_SUB(NOW(), INTERVAL ? DAY)";
        int count = jdbcTemplate.update(sql, days);
        log.info("清理过期数据: {} 条", count);
        return count;
    }

    /**
     * 自动备份任务（每天凌晨2点执行）
     * 可通过系统配置 auto_backup_enabled 控制是否启用
     */
    @Override
    @Scheduled(cron = "0 0 2 * * ?")
    public void autoBackup() {
        try {
            // 检查是否启用自动备份
            boolean enabled = commonService.isFeatureEnabled("auto_backup_enabled");
            if (!enabled) {
                log.debug("自动备份功能未启用，跳过本次备份");
                return;
            }
            
            log.info("开始执行自动备份任务...");
            String filename = backup();
            log.info("自动备份完成，备份文件: {}", filename);
            
            // 清理超过30天的旧备份文件
            cleanOldBackups(30);
        } catch (Exception e) {
            log.error("自动备份失败", e);
        }
    }

    /**
     * 清理超过指定天数的旧备份文件
     */
    private void cleanOldBackups(int days) {
        File backupDir = new File(backupPath);
        if (backupDir.exists() && backupDir.isDirectory()) {
            File[] files = backupDir.listFiles((dir, name) -> name.endsWith(".sql"));
            if (files != null) {
                long expireTime = System.currentTimeMillis() - days * 24L * 60 * 60 * 1000;
                int count = 0;
                for (File file : files) {
                    if (file.lastModified() < expireTime) {
                        if (file.delete()) {
                            count++;
                        }
                    }
                }
                if (count > 0) {
                    log.info("清理旧备份文件: {} 个", count);
                }
            }
        }
    }

    private String extractDbName(String url) {
        int start = url.lastIndexOf("/") + 1;
        int end = url.indexOf("?");
        return end > 0 ? url.substring(start, end) : url.substring(start);
    }

    private String extractHost(String url) {
        int start = url.indexOf("//") + 2;
        int end = url.indexOf(":", start);
        return url.substring(start, end);
    }

    private String extractPort(String url) {
        int start = url.indexOf(":", url.indexOf("//") + 2) + 1;
        int end = url.indexOf("/", start);
        return url.substring(start, end);
    }

    private String formatFileSize(long size) {
        if (size < 1024) return size + " B";
        if (size < 1024 * 1024) return String.format("%.2f KB", size / 1024.0);
        return String.format("%.2f MB", size / (1024.0 * 1024));
    }
}
