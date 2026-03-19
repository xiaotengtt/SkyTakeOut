package com.sky.controller.user;

import com.sky.result.Result;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/user/shop")
@Slf4j
public class ShopController {
    @Autowired
    private RedisTemplate redisTemplate;

    /*
     * 获取店铺营业状态
     */
    @GetMapping("/status")
    @ApiOperation("获取店铺状态信息")
    public Result<Integer> getStatus(){
        Integer status= (Integer) redisTemplate.opsForValue().get("SHOP_STATUS");
        log.info("获取店铺营业信息：{}",status==1?"营业中":"打烊了");
        return Result.success(status);
    }



}
