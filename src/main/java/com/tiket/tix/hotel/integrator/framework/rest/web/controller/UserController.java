package com.tiket.tix.hotel.integrator.framework.rest.web.controller;

import com.tiket.tix.hotel.integrator.framework.rest.web.dto.UserDto;
import com.tiket.tix.hotel.integrator.framework.rest.web.service.UserService;
import com.tiket.tix.hotel.integrator.framework.rest.web.util.ApiPaths;
import io.micrometer.core.annotation.Timed;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequiredArgsConstructor
@RequestMapping(ApiPaths.USERS)
public class UserController {

}
