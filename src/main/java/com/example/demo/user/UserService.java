package com.example.demo.user;

import com.example.demo.model.User;
import com.example.demo.user.dto.UserRequest;
import com.example.demo.user.dto.UserResponse;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public UserResponse createUser(UserRequest request) {
        User user = new User();
        user.setName(request.name());
        user.setEmail(request.email());

        User saved = userRepository.save(user);
        return UserResponse.from(saved);
    }
}