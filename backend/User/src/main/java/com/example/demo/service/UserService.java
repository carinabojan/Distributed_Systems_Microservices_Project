package com.example.demo.service;


import com.example.demo.dto.UserDTO;
import com.example.demo.dto.UserDetailsDTO;
import com.example.demo.dto.constructor.UserBuilder;
import com.example.demo.entity.User;
import com.example.demo.handler.exceptions.ResourceNotFoundException;
import com.example.demo.rabbitmq.UserToAuthEventPublisher;
import com.example.demo.rabbitmq.UserToDeviceEventPublisher;
import com.example.demo.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.example.demo.entity.Role;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class UserService {
    private static final Logger LOGGER = LoggerFactory.getLogger(UserService.class);
    private final UserRepository userRepository;
    private final UserToDeviceEventPublisher publisher;
    private final UserToDeviceEventPublisher publisher2;
    private final UserToAuthEventPublisher publisher3;
    @Autowired
    public UserService(UserRepository userRepository, UserToDeviceEventPublisher publisher,
                       UserToDeviceEventPublisher publisher2,  UserToAuthEventPublisher publisher3) {
        this.userRepository = userRepository;
        this.publisher = publisher;
        this.publisher2 = publisher2;
        this.publisher3 = publisher3;
    }

    public List<UserDTO> findUser() {
        List<User> userList = userRepository.findAll();
        return userList.stream()
                .map(UserBuilder::toUserDTO)
                .collect(Collectors.toList());
    }

    public UserDetailsDTO findUserById(UUID id) {
        Optional<User> prosumerOptional = userRepository.findById(id);
        if (!prosumerOptional.isPresent()) {
            LOGGER.error("User with id {} was not found in db", id);
            throw new ResourceNotFoundException(User.class.getSimpleName() + " with id: " + id);
        }
        return UserBuilder.toUserDetailsDTO(prosumerOptional.get());
    }

    public UUID insert(UserDetailsDTO dto) {
        if (dto.getId() == null) {
            throw new IllegalArgumentException("User id must be provided (Auth id).");
        }
        if (userRepository.existsById(dto.getId())) {
            throw new IllegalArgumentException("Profile for this id already exists.");
        }
        User user = UserBuilder.toEntity(dto); // maps username/email/fullName/role/age
        user.setId(dto.getId());               // enforce the ID that came from Auth
        userRepository.save(user);

        publisher.publishUserCreated(user.getId());

        return user.getId();
    }

    @Transactional
    public UserDetailsDTO update(UUID id, UserDetailsDTO dto) {
        User u = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User " + id + " not found"));

        if (dto.getUsername()!=null && !dto.getUsername().isBlank()
                && !dto.getUsername().equals(u.getUsername())
                && userRepository.existsByUsername(dto.getUsername())) {
            throw new IllegalArgumentException("Username already used");
        }
        if (dto.getEmail()!=null && !dto.getEmail().isBlank()
                && !dto.getEmail().equalsIgnoreCase(u.getEmail())
                && userRepository.existsByEmail(dto.getEmail())) {
            throw new IllegalArgumentException("Email already used");
        }
        if (dto.getRole() != null) {
            try {
                u.setRole(Role.valueOf(dto.getRole().name())); // dto already has Role, no need to parse
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException("Invalid role. Allowed: CLIENT, ADMIN");
            }
        }
        if (dto.getUsername()!=null) u.setUsername(dto.getUsername());
        if (dto.getEmail()!=null)    u.setEmail(dto.getEmail());
        if (dto.getFullName()!=null) u.setFullName(dto.getFullName());
        if (dto.getAge()!=null) u.setAge(dto.getAge());

        return UserBuilder.toUserDetailsDTO(u); // managed entity
    }

    @Transactional
    public void delete(UUID id) {
        if (!userRepository.existsById(id)) {
            throw new ResourceNotFoundException("User " + id + " not found");
        }

        // NEW: notify Auth
        publisher3.publishUserDeleted(id);

        // NEW: notify Device (same event reused)
        publisher2.publishUserDeleted(id);
        userRepository.deleteById(id);
    }

}
