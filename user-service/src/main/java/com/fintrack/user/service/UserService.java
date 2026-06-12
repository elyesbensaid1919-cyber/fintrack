package com.fintrack.user.service;

import com.fintrack.user.dto.UpdateUserRequest;
import com.fintrack.user.dto.UserResponse;
import com.fintrack.user.entity.User;
import com.fintrack.user.exception.UserNotFoundException;
import com.fintrack.user.repository.UserRepository;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
@Transactional
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional
    public UserResponse getOrCreateCurrentUser(Jwt jwt) {
        String userId = extractUserId(jwt);

        return userRepository.findById(userId)
                .map(UserResponse::from)
                .orElseGet(() -> {
                    User newUser = new User(
                            userId,
                            extractEmail(jwt),
                            jwt.getClaimAsString("given_name"),
                            jwt.getClaimAsString("family_name")
                    );
                    return UserResponse.from(userRepository.save(newUser));
                });
    }

    @Transactional
    public UserResponse updateCurrentUser(Jwt jwt, UpdateUserRequest request) {
        String userId = extractUserId(jwt);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException(userId));

        if (request.firstName() != null) user.setFirstName(request.firstName());
        if (request.lastName()  != null) user.setLastName(request.lastName());
        user.setUpdatedAt(Instant.now());

        return UserResponse.from(userRepository.save(user));
    }

    private String extractUserId(Jwt jwt) {
        return jwt.getSubject();
    }

    private String extractEmail(Jwt jwt) {
        return jwt.getClaimAsString("email");
    }
}
