package com.sky.controller.admin;

import com.sky.result.Result;
import com.sky.utils.AliOssUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.UUID;

@RequestMapping("/admin/common")
@Slf4j
@RestController
@Api(tags="通用接口")
public class CommonController {



    //此处为注入阿里云工具类
    @Autowired
    private AliOssUtil aliOssUtil;

    @ApiOperation("文件上传接口")
    @PostMapping("/upload")
    //TODO 注意此处封装文件对象的类，不是很了解
    public Result<String> upload(MultipartFile file) throws IOException {
        log.info("文件上传：{}",file.getOriginalFilename());

        try {
            //截取原始文件名的后缀  原始文件名xxxx.png
            //TODO 记住以下三步是干嘛的,要明确文件名在计算机中是何种存储方式
            //TODO 和人看到的是不一样的，是永远带扩展名的
            String originFileName = file.getOriginalFilename();
            String extension=originFileName.substring(originFileName.lastIndexOf("."));
            //构造新文件名称
            String objectName = UUID.randomUUID().toString()+extension;

            //TODO 注意以下方法的参数是什么？
            String uploadFilePath = aliOssUtil.upload(file.getBytes(), objectName);
            return Result.success(uploadFilePath);
        } catch (IOException e) {
            log.info("文件上传失败");
        }
        return Result.error("上传失败");
    }
}
