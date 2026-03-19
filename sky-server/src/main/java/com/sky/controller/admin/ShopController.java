package com.sky.controller.admin;


import com.sky.result.Result;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.*;

@RestController("userShopController")
@RequestMapping("/admin/shop")
@Slf4j
public class ShopController {

    @Autowired
    private RedisTemplate redisTemplate;


    /**
     * 设置营业状态
     * @param status
     * @return
     */
    @PutMapping("/{status}")
    public Result setStatus(@PathVariable Integer status)
    {
        log.info("设置营业状态为：{}",status==1?"营业中":"打烊了");
        //TODO 这一句什么意思？
        redisTemplate.opsForValue().set("SHOP_STATUS",status);
        return Result.success();
    }


    /**
     * 获取店铺营业状态
     */
    @GetMapping("/status")
    @ApiOperation("获取店铺状态信息")
    //TODO 为什么这个地方要是Integer？ 因为要返回值？？
    public Result<Integer> getStatus(){
        Integer status= (Integer) redisTemplate.opsForValue().get("SHOP_STATUS");
        log.info("获取店铺营业信息：{}",status==1?"营业中":"打烊了");
        return Result.success(status);
    }



}
