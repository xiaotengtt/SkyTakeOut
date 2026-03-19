package com.sky.controller.admin;
import com.sky.dto.DishDTO;
import com.sky.dto.DishPageQueryDTO;
import com.sky.entity.Dish;
import com.sky.result.PageResult;
import com.sky.result.Result;
import com.sky.service.DishService;
import com.sky.vo.DishVO;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Set;


@RequestMapping("/admin/dish")
@RestController("userDishController")
@Slf4j
public class DishController {

    @Autowired
    //注入dishService对象
    private DishService dishService;
    @Autowired
    private RedisTemplate<Object, Object> redisTemplate;


    /*
    * 新增菜品
     */
    @PostMapping("")
    @ApiOperation("新增菜品")
    //同样的，多参数以DTO作为数据传输的对象
    public Result save(@RequestBody DishDTO dishDTO)
    {
        log.info("新增菜品:{}",dishDTO);

        //清理缓存数据--清理受影响的那一份
        String key ="dish"+dishDTO.getCategoryId();
        redisTemplate.delete(key);
        //真正的新增功能
        dishService.save(dishDTO);
        return Result.success();
    }

    /**
     * 菜品分页查询
     */
    @GetMapping("/page")
    @ApiOperation("菜品分页查询接口")
    public Result pageQuery(DishPageQueryDTO dishPageQueryDTO)
    {
        log.info("菜品分页查询：{}",dishPageQueryDTO);
        PageResult pageResult= dishService.pageQuery(dishPageQueryDTO);
        return Result.success(pageResult);
    }

    /**
     * 删除菜品
     * 此处RequestParam 注解，表示参数为路径参数
     * 什么时候必须要用RequestParam 注解？
     * 1.参数为路径参数，如：/admin/dish/delete?ids=1,2,3
     * 2.参数为普通参数，如：/admin/dish/delete?id=1
     * 3.参数为路径参数，且参数为多个，如：/admin/dish/delete?id=1&id=2
     */
    @DeleteMapping
    //TODO 注意此RequestParam
    public Result delete(@RequestParam List<Long> ids)
    {
        log.info("删除菜品，id为：{}",ids);
        dishService.delete(ids);
        //清理Redis缓存--删除菜品的时候，需要考虑到删除的菜品可能属于不同分类
        //有两种思路：清理部分（已经删除的那部分），此方法需要再加一次查询
        //第二种：直接删除所有特定的数据,我们选择第二种，避免一次查询
        Set keys=redisTemplate.keys("dish_*");
        redisTemplate.delete(keys);

        return Result.success();
    }

    /**
     * 修改菜品接口-查询回显
     */
    @GetMapping("/{id}")
    public Result<DishVO> selectById(@PathVariable Long id)
    {
        log.info("根据ID查询菜品,要查询的ID为：{}",id);
        DishVO dishVO=dishService.selectByIdWithFlavor(id);
        return Result.success(dishVO);
    }

    /**
     * 修改菜品数据-修改操作
     */
    @PutMapping("")
    public Result updateById(@RequestBody DishDTO dishDTO)
    {
        log.info("修改菜品操作：{}",dishDTO);
        dishService.updateById(dishDTO);

        //修改操作--需要清理Redis缓存
        //此情况也比较复杂：如果你修改的是分类，那会影响多种分类！所以也选择清理全部
        Set keys=redisTemplate.keys("dish_*");
        redisTemplate.delete(keys);
        return Result.success();
    }


    @GetMapping("/list")
    public Result<List<Dish>> queryDishByCategoryId(String categoryId){
        log.info("菜品分类分页查询");
        List<Dish> dishes = dishService.queryDishByCategoryId(categoryId);
        return Result.success(dishes);
    }


}
