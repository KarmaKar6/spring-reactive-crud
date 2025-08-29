package main.java.com.tiket.tix.hotel.integrator.framework.rest.web.repository;

import main.java.com.tiket.tix.hotel.integrator.framework.rest.web.model.User;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import reactor.core.publisher.Mono;

public interface UserRepository extends ReactiveMongoRepository<User, String> {
    Mono<User> findByEmail(String email);
}
