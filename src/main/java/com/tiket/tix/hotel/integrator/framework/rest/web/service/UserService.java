package main.java.com.tiket.tix.hotel.integrator.framework.rest.web.service;

import main.java.com.tiket.tix.hotel.integrator.framework.rest.web.dto.Mappers;
import main.java.com.tiket.tix.hotel.integrator.framework.rest.web.dto.UserDto;
import main.java.com.tiket.tix.hotel.integrator.framework.rest.web.model.User;
import main.java.com.tiket.tix.hotel.integrator.framework.rest.web.repository.UserRepository;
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

    private final UserRepository repo;
    private final ReactiveRedisTemplate<String, UserDto> redisTemplate;

    private static final String CACHE_PREFIX = "user:";
    private static final String CACHE_ALL = "users:all";

    public Mono<UserDto> getById(String id) {
        String key = CACHE_PREFIX + id;

        return redisTemplate.opsForValue().get(key)
                .doOnNext(cached -> log.info("CACHE HIT: user id={}", id))
                .switchIfEmpty(
                        repo.findById(id)
                                .map(Mappers::toDto)
                                .flatMap(user ->
                                        redisTemplate.opsForValue()
                                                .set(key, user)
                                                .thenReturn(user)
                                )
                                .doOnNext(u -> log.info("DB HIT: user id={}", id))
                );
    }

    public Flux<UserDto> getAll() {
        return redisTemplate.opsForList().range(CACHE_ALL, 0, -1)
                .filter(listItem -> listItem != null)
                .switchIfEmpty(
                        repo.findAll()
                                .map(Mappers::toDto)
                                .collectList()
                                .flatMapMany(list ->
                                        redisTemplate.opsForList()
                                                .rightPushAll(CACHE_ALL, list)
                                                .thenMany(Flux.fromIterable(list))
                                )
                                .doOnSubscribe(s -> log.info("DB HIT: find all users"))
                )
                .doOnSubscribe(s -> log.info("CACHE HIT: users list"));
    }

    public Mono<UserDto> create(UserDto dto) {
        User toSave = Mappers.toModel(dto);
        toSave.setId(null);

        return repo.save(toSave)
                .map(Mappers::toDto)
                .flatMap(saved -> redisTemplate.opsForValue()
                        .set(CACHE_PREFIX + saved.getId(), saved)
                        .then(redisTemplate.delete(CACHE_ALL)) // invalidate list cache
                        .thenReturn(saved));
    }

    public Mono<UserDto> update(String id, UserDto dto) {
        return repo.findById(id)
                .switchIfEmpty(Mono.error(new IllegalArgumentException("User not found: " + id)))
                .flatMap(existing -> {
                    existing.setName(dto.getName());
                    existing.setEmail(dto.getEmail());
                    return repo.save(existing);
                })
                .map(Mappers::toDto)
                .flatMap(updated -> redisTemplate.opsForValue()
                        .set(CACHE_PREFIX + updated.getId(), updated)
                        .then(redisTemplate.delete(CACHE_ALL))
                        .thenReturn(updated));
    }

    public Mono<Void> delete(String id) {
        return repo.deleteById(id)
                .then(redisTemplate.delete(CACHE_PREFIX + id).then())
                .then(redisTemplate.delete(CACHE_ALL).then())
                .doOnSuccess(v -> log.info("Deleted user id={} and evicted from cache", id));
    }
}
