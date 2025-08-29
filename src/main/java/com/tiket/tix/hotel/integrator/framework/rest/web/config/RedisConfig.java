package main.java.com.tiket.tix.hotel.integrator.framework.rest.web.config;

import main.java.com.tiket.tix.hotel.integrator.framework.rest.web.model.Order;
import main.java.com.tiket.tix.hotel.integrator.framework.rest.web.dto.UserDto;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.ReactiveRedisConnectionFactory;
import org.springframework.data.redis.core.ReactiveRedisTemplate;
import org.springframework.data.redis.serializer.Jackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.data.redis.serializer.StringRedisSerializer;

@Configuration
public class RedisConfig {

    @Bean
    public ReactiveRedisTemplate<String, Order> reactiveOrderRedisTemplate(ReactiveRedisConnectionFactory factory) {
        Jackson2JsonRedisSerializer<Order> valueSerializer = new Jackson2JsonRedisSerializer<>(Order.class);

        RedisSerializationContext<String, Order> context = RedisSerializationContext
                .<String, Order>newSerializationContext(new StringRedisSerializer())
                .value(valueSerializer)
                .build();

        return new ReactiveRedisTemplate<>(factory, context);
    }

    @Bean
    public ReactiveRedisTemplate<String, UserDto> reactiveUserDtoRedisTemplate(ReactiveRedisConnectionFactory factory) {
        Jackson2JsonRedisSerializer<UserDto> valueSerializer = new Jackson2JsonRedisSerializer<>(UserDto.class);

        RedisSerializationContext<String, UserDto> context = RedisSerializationContext
                .<String, UserDto>newSerializationContext(new StringRedisSerializer())
                .value(valueSerializer)
                .build();

        return new ReactiveRedisTemplate<>(factory, context);
    }
}
