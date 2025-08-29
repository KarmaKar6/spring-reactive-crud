package main.java.com.tiket.tix.hotel.integrator.framework.rest.web.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import main.java.com.tiket.tix.hotel.integrator.framework.rest.web.model.Order;
import main.java.com.tiket.tix.hotel.integrator.framework.rest.web.repository.OrderRepository;
import org.springframework.data.redis.core.ReactiveRedisTemplate;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Duration;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final ReactiveRedisTemplate<String, Order> redisTemplate;

    private static final String CACHE_PREFIX = "order:";
    private static final String CACHE_ALL = "orders:all";

    // TTL = 15 seconds
    private static final Duration TTL = Duration.ofSeconds(15);

    public Mono<Order> getOrderById(String id) {
        String key = CACHE_PREFIX + id;

        return redisTemplate.opsForValue().get(key)
                .doOnNext(cached -> log.info("CACHE HIT: order id={}", id))
                .switchIfEmpty(
                        orderRepository.findById(id)
                                .flatMap(order ->
                                        redisTemplate.opsForValue()
                                                .set(key, order, TTL) // TTL applied
                                                .thenReturn(order)
                                )
                                .doOnNext(o -> log.info("DB HIT: order id={}", id))
                );
    }

    public Flux<Order> getAllOrders() {
        return redisTemplate.opsForList().range(CACHE_ALL, 0, -1)
                .doOnSubscribe(s -> log.info("CACHE HIT: all orders"))
                .switchIfEmpty(
                        orderRepository.findAll()
                                .collectList()
                                .flatMapMany(list ->
                                        redisTemplate.opsForList()
                                                .rightPushAll(CACHE_ALL, list)
                                                .then(redisTemplate.expire(CACHE_ALL, TTL)) // TTL applied
                                                .thenMany(Flux.fromIterable(list))
                                )
                                .doOnSubscribe(s -> log.info("DB HIT: find all orders"))
                );
    }

    public Mono<Order> createOrder(Order order) {
        return orderRepository.save(order)
                .flatMap(saved -> redisTemplate.opsForValue()
                        .set(CACHE_PREFIX + saved.getId(), saved, TTL)
                        .then(redisTemplate.delete(CACHE_ALL)) // invalidate list cache
                        .thenReturn(saved)
                );
    }

    public Mono<Order> updateOrder(String id, Order order) {
        return orderRepository.findById(id)
                .flatMap(existing -> {
                    existing.setCustomerName(order.getCustomerName());
                    existing.setProduct(order.getProduct());
                    existing.setPrice(order.getPrice());
                    return orderRepository.save(existing);
                })
                .flatMap(updated -> redisTemplate.opsForValue()
                        .set(CACHE_PREFIX + updated.getId(), updated, TTL)
                        .then(redisTemplate.delete(CACHE_ALL))
                        .thenReturn(updated)
                );
    }

    public Mono<Void> deleteOrder(String id) {
        return orderRepository.deleteById(id)
                .then(redisTemplate.delete(CACHE_PREFIX + id))
                .then(redisTemplate.delete(CACHE_ALL))
                .doOnSuccess(v -> log.info("Deleted order id={} and evicted from cache", id))
                .then();
    }
}
