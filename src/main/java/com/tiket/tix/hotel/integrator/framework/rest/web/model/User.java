package main.java.com.tiket.tix.hotel.integrator.framework.rest.web.model;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "users")
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class User {
    @Id
    private String id;
    private String name;
    private String email;
}
