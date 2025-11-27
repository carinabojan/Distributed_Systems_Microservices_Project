package com.example.demo.rabbitmq;

import com.example.demo.repository.AuthRepository;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class AuthUserEventConsumer {

    private final AuthRepository repo;

    public AuthUserEventConsumer(AuthRepository repo) {
        this.repo = repo;
    }

    @RabbitListener(queues = "${app.queue.user-to-auth-deleted}")
    public void handleUserDeleted(String idString) {
        try {
            UUID id = UUID.fromString(idString);

            if (repo.existsById(id)) {
                repo.deleteById(id);
                System.out.println("AUTH deleted credentials for user " + id);
            } else {
                System.out.println("AUTH received delete for unknown user " + id);
            }

        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }
}
