package main.java.com.tiket.tix.hotel.integrator.framework.rest.web.controller;

import main.java.com.tiket.tix.hotel.integrator.framework.rest.web.dto.UserDto;
import main.java.com.tiket.tix.hotel.integrator.framework.rest.web.service.UserService;
import io.micrometer.core.annotation.Timed;
import lombok.RequiredArgsConstructor;
import main.java.com.tiket.tix.hotel.integrator.framework.rest.web.util.ApiPaths;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequiredArgsConstructor
@RequestMapping(ApiPaths.USERS)
public class UserController {

    private final UserService service;

    @GetMapping
    @Timed(value = "api.users.list")
    public Flux<UserDto> list() {
        return service.getAll();
    }

    @GetMapping("/{id}")
    @Timed(value = "api.users.get")
    public Mono<UserDto> get(@PathVariable String id) {
        return service.getById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Timed(value = "api.users.create")
    public Mono<UserDto> create(@RequestBody UserDto dto) {
        return service.create(dto);
    }

    @PutMapping("/{id}")
    @Timed(value = "api.users.update")
    public Mono<UserDto> update(@PathVariable String id, @RequestBody UserDto dto) {
        return service.update(id, dto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Timed(value = "api.users.delete")
    public Mono<Void> delete(@PathVariable String id) {
        return service.delete(id);
    }
}
