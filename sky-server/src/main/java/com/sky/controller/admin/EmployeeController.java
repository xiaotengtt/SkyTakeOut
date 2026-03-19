package com.sky.controller.admin;

import com.sky.constant.JwtClaimsConstant;
import com.sky.dto.EmployeeDTO;
import com.sky.dto.EmployeeLoginDTO;
import com.sky.dto.EmployeePageQueryDTO;
import com.sky.entity.Employee;
import com.sky.properties.JwtProperties;
import com.sky.result.PageResult;
import com.sky.result.Result;
import com.sky.service.EmployeeService;
import com.sky.utils.JwtUtil;
import com.sky.vo.EmployeeLoginVO;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 员工管理
 */
@RestController
@RequestMapping("/admin/employee")
@Slf4j
public class EmployeeController {

    @Autowired
    private EmployeeService employeeService;
    @Autowired
    private JwtProperties jwtProperties;

    /**
     * 登录功能实现
     */
    @PostMapping("/login")
    @ApiOperation(value = "员工登录信息")
    public Result<EmployeeLoginVO> login(@RequestBody EmployeeLoginDTO employeeLoginDTO) {
        log.info("员工登录：{}", employeeLoginDTO);

        Employee employee = employeeService.login(employeeLoginDTO);

        //登录成功后，生成jwt令牌
        Map<String, Object> claims = new HashMap<>();  //claim是我们自己定义的键值对集合对象
        claims.put(JwtClaimsConstant.EMP_ID, employee.getId());
        String token = JwtUtil.createJWT(
                jwtProperties.getAdminSecretKey(),
                jwtProperties.getAdminTtl(),
                claims);

        EmployeeLoginVO employeeLoginVO = EmployeeLoginVO.builder()
                .id(employee.getId())
                .userName(employee.getUsername())
                .name(employee.getName())
                .token(token)
                .build();

        return Result.success(employeeLoginVO);
    }

    /**
     * 退出
     */
    @PostMapping("/logout")
    public Result<String> logout() {
        return Result.success();
    }


    /**
     *
     * 新增员工功能
     */
    @PostMapping
    @ApiOperation("新增员工的功能")
    public Result save(@RequestBody EmployeeDTO employeeDTO)
    {
        employeeService.save(employeeDTO);
        log.info("新增员工：{}", employeeDTO);
        return Result.success();
    }


    /**
     * 员工分页查询实现
     */
    @GetMapping("/page")
    @ApiOperation("分页查询的功能！")
    public Result<PageResult> page(EmployeePageQueryDTO employeePageQueryDTO) {
        log.info("分页查询实现：{}", employeePageQueryDTO);
        PageResult pageResult=employeeService.page(employeePageQueryDTO);

        return Result.success(pageResult);
    }


    //员工状态修改
    //status=1时代表启用，status等于0时代表禁用
    @PostMapping("/status/{status}")
    @ApiOperation("修改员工状态的接口！")
    public Result startOrStop(@PathVariable Integer status,Long id){
        log.info("要操作的员工ID为：{},要修改其状态为：{}",id,status);
        employeeService.startOrStop(status,id);
        return Result.success();
    }


    //查询回显操作，用于员工信息修改

    @GetMapping("/{id}")
    @ApiOperation("查询回显接口")
    public Result<Employee> selectById(@PathVariable Long id){
        log.info("查询回显操作,要查询到id为:{}",id);
        Employee employee = employeeService.selectById(id);
        return Result.success(employee);
    }


    //修改操作,修改之后如何更新页面？
    //修改操作是不需要返回数据的
    @PutMapping   //为什么此处不需要添加新路径
    @ApiOperation("编辑员工信息接口")

    //为什么此处要用DTO
    public Result updateById(@RequestBody EmployeeDTO employeeDTO){
        log.info("要修改的员工信息为：{}",employeeDTO);
        employeeService.updataById(employeeDTO);
        return null;
    }




}
