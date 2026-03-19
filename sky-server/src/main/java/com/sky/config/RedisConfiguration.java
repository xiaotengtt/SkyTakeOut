package com.sky.config;


import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.StringRedisSerializer;

@Configuration
@Slf4j
public class RedisConfiguration {
    @Bean
    public RedisTemplate redisTemplate(LettuceConnectionFactory redisConnectionFactory)
    {
        log.info("开始创建Redis模版对象......");
        RedisTemplate redisTemplate=new RedisTemplate<>();

        //设置redis连接工厂对象
        redisTemplate.setConnectionFactory(redisConnectionFactory);

        //设置redis序列化容器
        redisTemplate.setKeySerializer(new StringRedisSerializer());

        return redisTemplate;
    }

}
