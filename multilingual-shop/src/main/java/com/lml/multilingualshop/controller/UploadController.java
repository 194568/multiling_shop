package com.lml.multilingualshop.controller;

import com.lml.multilingualshop.pojo.exception.BusException;
import com.lml.multilingualshop.pojo.res.Code;
import com.lml.multilingualshop.pojo.res.Result;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.UUID;

@RestController
@RequestMapping("/common")
public class UploadController {
    @Value("${file.upload-path}")
    private String uploadPath;

    @PostMapping("/upload")
    public Result upload(MultipartFile file) {

        if (file.isEmpty()) {
            throw new BusException(Code.UPLOAD_FAIL);
        }

        try {
            String originalFilename = file.getOriginalFilename();
            String extension = "";
            if (originalFilename != null && originalFilename.contains(".")) {
                extension = originalFilename.substring(originalFilename.lastIndexOf("."));
            }

            String newFileName = UUID.randomUUID() + extension;
            File dir = new File(uploadPath);
            if (!dir.exists()) {
                dir.mkdirs();
            }

            file.transferTo(new File(dir, newFileName));
            String imageUrl = "http://localhost:8080/uploads/" + newFileName;

            return Result.success(imageUrl);

        } catch (IOException e) {
            e.printStackTrace();

            throw new BusException(Code.ERROR.code, "文件上传失败: " + e.getMessage());
        }
    }
}
