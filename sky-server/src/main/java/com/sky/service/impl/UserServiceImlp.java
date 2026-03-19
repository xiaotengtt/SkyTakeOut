package com.sky.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.sky.config.WebMvcConfiguration;
import com.sky.constant.MessageConstant;
import com.sky.dto.UserLoginDTO;
import com.sky.entity.User;
import com.sky.exception.LoginFailedException;
import com.sky.mapper.UserMapper;
import com.sky.properties.WeChatProperties;
import com.sky.service.UserService;
import com.sky.utils.HttpClientUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
@Slf4j
public class UserServiceImlp implements UserService {

    public static final String WX_LOGIN="https://api.weixin.qq.com/sns/jscode2session";

    //TODO 配置属性类，把配置文件中的信息封装，让我们可以在Java代码文件中获取到
    @Autowired
    private WeChatProperties weChatProperties;

    //TODO 判断是否当前用户已经存在
    @Autowired
    private UserMapper userMapper;
    /**
     * TODO 微信登录流程的实现，服务器端需要做什么？
     * 1，接受来自客户端的请求，向微信官方服务器发送请求获得OpenID
     * 1.1判断OpenID是否为空，为空则表示登录失败，抛出业务异常
     * 1.2判断当前用户是否为新用户，如果是新用户，需要完成注册操作
     * 1.3返回用户对象
     *
     *
     * 2，封装各类信息，生成JWT返回给用户
     * 2.1
     */
    @Override
    public User WeChatlogin(UserLoginDTO userLoginDTO) {
        //1获取OpenID，需要向微信官方服务器发送请求
        //TODO 需要注意该发送请求的方法传入的参数是什么
        Map<String,String> map=new HashMap<>();
        map.put("appid",weChatProperties.getAppid());
        map.put("secret",weChatProperties.getSecret());
        map.put("js_code",userLoginDTO.getCode());
        map.put("grant_type","authorization_code");
        //TODO 方法说返回的是JSON格式数据，如何判断JSON格式数据和普通字符串
        String httpJSON = HttpClientUtil.doGet(WX_LOGIN, map);
        JSONObject jsonObject= JSONObject.parseObject(httpJSON);
        String openid = jsonObject.getString("openid");

        //判断openid是否为空，为空则抛出异常，直接结束登录进程
        if(openid==null)
        {
            throw new LoginFailedException(MessageConstant.LOGIN_FAILED);
        }
        //判断当前用户是否为新用户，此判断操作需要查用户表，根据openid判断，需要数据库操作，则需要有mapper
        User userByOpenid = userMapper.getByOpenid(openid);
        if(userByOpenid==null)
        {
            //是新用户，需要注册新用户  TODO 注册新用户是什么意思，该完成何种操作？
            //答：向数据库中插入新的用户数据，即为注册
            userByOpenid = userByOpenid.builder()
                    .openid(openid)
                    .createTime(LocalDateTime.now())
                    .build();
            userMapper.insert(userByOpenid);
            return userByOpenid;
        }
        return userByOpenid;
    }
}
