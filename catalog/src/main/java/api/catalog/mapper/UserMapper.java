package api.catalog.mapper;

import api.catalog.controller.request.LoginRequest;
import api.catalog.controller.request.RegisterRequest;
import api.catalog.controller.response.UserResponse;
import api.catalog.domain.User;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {
    public User toDomain(LoginRequest request) {
        return new User(request.username(), request.password());
    }

    public User toDomain(RegisterRequest request) {
        return new User(request.username(), request.password());
    }

    public UserResponse toResponse(User user) {
        return new UserResponse(user.getId(), user.getUsername());
    }
}
