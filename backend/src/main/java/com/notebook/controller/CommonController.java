package com.notebook.controller;

import com.notebook.common.Result;
import com.notebook.entity.SysClass;
import com.notebook.entity.SysDepartment;
import com.notebook.entity.SysRole;
import com.notebook.service.CommonService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.net.URLEncoder;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 公共控制器
 */
@RestController
@RequestMapping("/common")
public class CommonController {

    @Autowired
    private CommonService commonService;

    @Value("${file.upload-path}")
    private String uploadPath;

    /**
     * 获取所有角色(用于注册时选择)
     */
    @GetMapping("/roles")
    public Result<List<SysRole>> getRoles() {
        List<SysRole> roles = commonService.getAllRoles();
        return Result.success(roles);
    }

    /**
     * 获取所有院系
     */
    @GetMapping("/departments")
    public Result<List<SysDepartment>> getDepartments() {
        List<SysDepartment> departments = commonService.getAllDepartments();
        return Result.success(departments);
    }

    /**
     * 获取院系下的班级
     */
    @GetMapping("/department/{deptId}/classes")
    public Result<List<SysClass>> getClassesByDept(@PathVariable Long deptId) {
        List<SysClass> classes = commonService.getClassesByDept(deptId);
        return Result.success(classes);
    }

    /**
     * 获取所有班级
     */
    @GetMapping("/classes")
    public Result<List<SysClass>> getAllClasses() {
        List<SysClass> classes = commonService.getAllClasses();
        return Result.success(classes);
    }

    /**
     * 获取所有专业
     */
    @GetMapping("/majors")
    public Result<List<com.notebook.entity.SysMajor>> getAllMajors() {
        List<com.notebook.entity.SysMajor> majors = commonService.getAllMajors();
        return Result.success(majors);
    }

    /**
     * 根据院系获取专业
     */
    @GetMapping("/department/{deptId}/majors")
    public Result<List<com.notebook.entity.SysMajor>> getMajorsByDept(@PathVariable Long deptId) {
        List<com.notebook.entity.SysMajor> majors = commonService.getMajorsByDept(deptId);
        return Result.success(majors);
    }

    /**
     * 文件上传
     */
    @PostMapping("/upload")
    public Result<Map<String, String>> upload(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return Result.error("请选择文件");
        }

        // 生成文件名
        String originalFilename = file.getOriginalFilename();
        String suffix = originalFilename != null ? 
                originalFilename.substring(originalFilename.lastIndexOf(".")) : "";
        String newFilename = UUID.randomUUID().toString().replace("-", "") + suffix;

        // 获取绝对路径
        String absolutePath = uploadPath;
        if (!uploadPath.startsWith("/") && !uploadPath.contains(":")) {
            absolutePath = System.getProperty("user.dir") + "/" + uploadPath;
        }
        if (!absolutePath.endsWith("/") && !absolutePath.endsWith("\\")) {
            absolutePath = absolutePath + "/";
        }

        // 创建目录
        File dir = new File(absolutePath);
        if (!dir.exists()) {
            boolean created = dir.mkdirs();
            if (!created) {
                return Result.error("无法创建上传目录");
            }
        }

        // 保存文件
        try {
            File dest = new File(absolutePath + newFilename);
            file.transferTo(dest);
        } catch (IOException e) {
            return Result.error("文件上传失败: " + e.getMessage());
        }

        Map<String, String> result = new HashMap<>();
        result.put("url", "/api/common/download/" + newFilename);
        result.put("filename", originalFilename);
        return Result.success(result);
    }

    /**
     * 检查功能是否启用
     */
    @GetMapping("/feature/{key}")
    public Result<Boolean> isFeatureEnabled(@PathVariable String key) {
        boolean enabled = commonService.isFeatureEnabled(key);
        return Result.success(enabled);
    }

    /**
     * 获取多个功能开关状态
     */
    @GetMapping("/features")
    public Result<Map<String, Boolean>> getFeatures(@RequestParam(required = false) String keys,
                                                     @RequestParam(value = "keys[]", required = false) String[] keysArray) {
        Map<String, Boolean> features = new HashMap<>();
        
        // 支持两种参数格式: keys=a,b,c 或 keys[]=a&keys[]=b
        String[] keyArray;
        if (keysArray != null && keysArray.length > 0) {
            keyArray = keysArray;
        } else if (keys != null && !keys.isEmpty()) {
            keyArray = keys.split(",");
        } else {
            return Result.success(features);
        }
        
        for (String key : keyArray) {
            features.put(key.trim(), commonService.isFeatureEnabled(key.trim()));
        }
        return Result.success(features);
    }

    /**
     * 文件下载
     */
    @GetMapping("/download/{filename}")
    public ResponseEntity<Resource> download(@PathVariable String filename) {
        // 获取绝对路径
        String absolutePath = getAbsoluteUploadPath();
        
        File file = new File(absolutePath + filename);
        if (!file.exists()) {
            return ResponseEntity.notFound().build();
        }

        Resource resource = new FileSystemResource(file);
        String encodedFilename;
        try {
            encodedFilename = URLEncoder.encode(filename, "UTF-8").replace("+", "%20");
        } catch (Exception e) {
            encodedFilename = filename;
        }
        
        // 强制下载，不在浏览器中预览
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"; filename*=UTF-8''" + encodedFilename)
                .header(HttpHeaders.CONTENT_TYPE, "application/octet-stream")
                .header(HttpHeaders.CACHE_CONTROL, "no-cache, no-store, must-revalidate")
                .body(resource);
    }

    /**
     * 获取绝对上传路径
     */
    private String getAbsoluteUploadPath() {
        String absolutePath = uploadPath;
        if (!uploadPath.startsWith("/") && !uploadPath.contains(":")) {
            absolutePath = System.getProperty("user.dir") + "/" + uploadPath;
        }
        if (!absolutePath.endsWith("/") && !absolutePath.endsWith("\\")) {
            absolutePath = absolutePath + "/";
        }
        return absolutePath;
    }
}
