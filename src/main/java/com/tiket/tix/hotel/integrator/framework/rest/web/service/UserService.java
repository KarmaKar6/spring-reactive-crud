package com.tiket.tix.hotel.integrator.framework.rest.web.service;

import com.tiket.tix.hotel.integrator.framework.rest.web.dto.Mappers;
import com.tiket.tix.hotel.integrator.framework.rest.web.dto.UserDto;
import com.tiket.tix.hotel.integrator.framework.rest.web.model.User; // explicit correct User
import com.tiket.tix.hotel.integrator.framework.rest.web.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.ReactiveRedisTemplate;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {

}
