package com.rental.common.utils;

import com.rental.common.exception.BusinessException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;
import java.io.File;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

@Component
public class FileUploadUtil {

    @Value("${rental.upload.path:./upload}")
    private String uploadPath;

    @Value("${rental.upload.url-prefix:/upload}")
    private String urlPrefix;

    public String upload(MultipartFile file) {
        if (file == null || file.isEmpty()) throw new BusinessException("上传文件不能为空");
        String dateDir = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
        File dir = new File(uploadPath, dateDir);
        if (!dir.exists() && !dir.mkdirs()) throw new BusinessException("创建上传目录失败");
        String ext = "";
        String name = file.getOriginalFilename();
        if (name != null && name.contains(".")) ext = name.substring(name.lastIndexOf("."));
        String filename = UUID.randomUUID().toString().replace("-", "") + ext;
        try { file.transferTo(new File(dir, filename)); }
        catch (Exception e) { throw new BusinessException("上传失败: " + e.getMessage()); }
        return urlPrefix + "/" + dateDir + "/" + filename;
    }
}
