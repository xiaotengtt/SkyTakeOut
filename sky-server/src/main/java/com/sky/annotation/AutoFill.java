package com.sky.annotation;


import com.sky.enumeration.OperationType;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 自定义注解，用于公共字段的填充处理
 */
//元注解标识本注解是用来标识方法的，ElementType是系统内置的枚举类
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface AutoFill {

    //自定义的枚举类型，如何理解：在自定义注解里声明一个抽象方法，名为value，该方法的返回值为注解类型OperationType
    //该方法的作用是：利用特性：注解的方法就是其属性
    //利用特性二：当注解只有一个名为value的属性时，允许你在给注解的属性赋值时省略 value=
    OperationType value();

}
