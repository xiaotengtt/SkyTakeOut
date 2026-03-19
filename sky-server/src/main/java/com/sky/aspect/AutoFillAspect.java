package com.sky.aspect;

import com.sky.annotation.AutoFill;
import com.sky.constant.AutoFillConstant;
import com.sky.context.BaseContext;
import com.sky.enumeration.OperationType;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.time.LocalDateTime;

/**
 *
 * 自定义切面类，实现公共字段自动填充
 */
@Aspect
@Component
@Slf4j
public class AutoFillAspect {

    /**
     * 切入点
     */
    //TODO 切点表达式......
    @Pointcut("execution(* com.sky.mapper.*.*(..)) && @annotation(com.sky.annotation.AutoFill)")
    public void autoFillpointcut() {
    }

    //我们需要在SQL执行之前就执行通知，所以使用前置通知
    //TODO 通知内传入的是方法！！
    @Before("autoFillpointcut()")
    public void autofill(JoinPoint joinPoint) throws InvocationTargetException, IllegalAccessException {
        log.info("开始公共字段自动填充.....");
        //TODO 需要实现通知内的逻辑，步骤如下
        //1,获取到当前拦截到的数据库的操作类型
        //获取注解处的方法签名
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        //获得方法上的注解对象,为什么要获取方法上的注解对象？因为只有获取到mapper层方法的注解，我们才能知道它是什么SQL操作
        AutoFill annotation = signature.getMethod().getAnnotation(AutoFill.class);
        //通过注解对象获获取到数据库的操作类型
        OperationType operationType = annotation.value();

        //2，获取到当前需要操作的属性
        Object[] args = joinPoint.getArgs();
        if(args == null || args.length == 0){
            log.info("当前参数为空或为零...");
            return;
        }

        Object entity = args[0]; //获取当前的参数对象，之所以是0索引，是因为我们约定俗成参数对象放在第一位
        //3，准备要赋值的数据,分别给当前时间、当前操作ID附好值
        LocalDateTime now = LocalDateTime.now();
        Long currentId = BaseContext.getCurrentId();

        //4，根据不同的操作类型，来通过反射赋值
        if(operationType == OperationType.INSERT)
        {
            try {
                //如果是插入操作
                Method setCreateTime = entity.getClass().getDeclaredMethod(AutoFillConstant.SET_CREATE_TIME, LocalDateTime.class);
                Method setUpdateTime = entity.getClass().getDeclaredMethod(AutoFillConstant.SET_UPDATE_TIME,LocalDateTime.class);
                Method setCreateUser = entity.getClass().getDeclaredMethod(AutoFillConstant.SET_CREATE_USER, Long.class);
                Method setUpdateUser = entity.getClass().getDeclaredMethod(AutoFillConstant.SET_UPDATE_USER, Long.class);
                //赋值
                setCreateUser.invoke(entity,currentId);
                setCreateTime.invoke(entity,now);
                setUpdateTime.invoke(entity,now);
                setUpdateUser.invoke(entity,currentId);

            } catch (NoSuchMethodException e) {
                throw new RuntimeException(e);
            }

        }else  if(operationType == OperationType.UPDATE)
        {
            try {
                //如果是更新操作
                Method setUpdateTime = entity.getClass().getDeclaredMethod(AutoFillConstant.SET_UPDATE_TIME,LocalDateTime.class);
                Method setUpdateUser = entity.getClass().getDeclaredMethod(AutoFillConstant.SET_UPDATE_USER, Long.class);
                //赋值
                setUpdateTime.invoke(entity,now);
                setUpdateUser.invoke(entity,currentId);

            } catch (NoSuchMethodException e) {
                throw new RuntimeException(e);
            }
        }
    }

}
