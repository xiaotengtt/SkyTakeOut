package com.sky.service.impl;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.sky.constant.MessageConstant;
import com.sky.constant.PasswordConstant;
import com.sky.constant.StatusConstant;
import com.sky.dto.EmployeeDTO;
import com.sky.dto.EmployeeLoginDTO;
import com.sky.dto.EmployeePageQueryDTO;
import com.sky.entity.Employee;
import com.sky.exception.AccountLockedException;
import com.sky.exception.AccountNotFoundException;
import com.sky.exception.PasswordErrorException;
import com.sky.mapper.EmployeeMapper;
import com.sky.result.PageResult;
import com.sky.service.EmployeeService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;
import java.util.List;

@Service
public class EmployeeServiceImpl implements EmployeeService {

    @Autowired
    private EmployeeMapper employeeMapper;
    @Autowired
    private EmployeeService employeeService;


    //启用or禁用员工
    @Override
    public void startOrStop(Integer status, Long id) {

        Employee employee=new Employee();
        employee.setId(id);
        employee.setStatus(status);
        employeeMapper.startOrStop(employee);
    }

    /**
     * 员工登录
     */
    public Employee login(EmployeeLoginDTO employeeLoginDTO) {
        String username = employeeLoginDTO.getUsername();
        //此处密码为明文密码，需要修改为MD5加密后的密码
        String password = employeeLoginDTO.getPassword();

        //1、根据用户名查询数据库中的数据
        Employee employee = employeeMapper.getByUsername(username);

        //2、处理各种异常情况（用户名不存在、密码不对、账号被锁定）
        if (employee == null) {
            //账号不存在
            throw new AccountNotFoundException(MessageConstant.ACCOUNT_NOT_FOUND);
        }

        //密码比对：进行md5加密，然后再进行比对
        password = DigestUtils.md5DigestAsHex(password.getBytes());
        if (!password.equals(employee.getPassword())) {
            //密码错误
            throw new PasswordErrorException(MessageConstant.PASSWORD_ERROR);
        }

        if (employee.getStatus() == StatusConstant.DISABLE) {
            //账号被锁定
            throw new AccountLockedException(MessageConstant.ACCOUNT_LOCKED);
        }

        //3、返回实体对象
        return employee;
    }

    //新增员工的方法
    @Override
    public void save(EmployeeDTO employeeDTO) {
        Employee employee1 = new Employee();
        //使用对象属性拷贝来拷贝属性
        BeanUtils.copyProperties(employeeDTO, employee1);  //待学习

        //设置其他属性
        employee1.setStatus(StatusConstant.DISABLE);  //常量类来处理，防止硬编码
        //设置密码，MD5加密
        employee1.setPassword(DigestUtils.md5DigestAsHex(PasswordConstant.DEFAULT_PASSWORD.getBytes()));
//        //设置创建时间和修改时间
//        employee1.setCreateTime(LocalDateTime.now());
//        employee1.setUpdateTime(LocalDateTime.now());
//
//        //设置当前记录的创建人的ID和修改人的ID
//        //(已做） 后期需要修改为用户的ID
//        employee1.setCreateUser(BaseContext.getCurrentId());  //何意味？
//        employee1.setUpdateUser(BaseContext.getCurrentId());  //L貌似代表Long
        employeeMapper.insert(employee1);
    }


    /**
     *
     * 分页查询实现方法,使用pageHelper
     * @param employeePageQueryDTO
     */
    @Override
    public PageResult page(EmployeePageQueryDTO employeePageQueryDTO) {

        //第一个参数为起始页码，第二个参数为每页大小，后边要跟一个查询的SQL语句
        //原理是拦截器+动态SQL拼接
        PageHelper.startPage(employeePageQueryDTO.getPage(),employeePageQueryDTO.getPageSize());

        //TODO 第一个注意点，此处返回的对象类型要求是固定的！！必须是Page
        Page<Employee> pageList =employeeMapper.pageQuery(employeePageQueryDTO);

        List<Employee> result = pageList.getResult();
        long total = pageList.getTotal();
        PageResult pageResult = new PageResult(total, result);
        return pageResult;
    }

    @Override
    public Employee selectById(Long id) {
        //此处需要注意，返回显示时，密码不能显示出来
        Employee employee = employeeMapper.selectById(id);
        employee.setPassword("****"); //TODO 此处需注意
        return employee;
    }

    @Override
    public void updataById(EmployeeDTO employeeDTO) {

        Employee employee = new Employee();
        BeanUtils.copyProperties(employeeDTO, employee);
//        employee.setUpdateTime(LocalDateTime.now());
//        employee.setUpdateUser(BaseContext.getCurrentId());
        employeeMapper.update(employee);
    }

}
