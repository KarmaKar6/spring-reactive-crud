package main.java.com.tiket.tix.hotel.integrator.framework.rest.web.repository;

import main.java.com.tiket.tix.hotel.integrator.framework.rest.web.model.Order;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OrderRepository extends ReactiveMongoRepository<Order, String> {
}
