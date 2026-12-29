package api.catalog.controller;

import api.catalog.controller.request.LoginRequest;
import api.catalog.controller.request.RegisterRequest;
import api.catalog.controller.response.UserResponse;
import api.catalog.mapper.UserMapper;
import api.catalog.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
public class UserController {
    private final UserService users;
    private final UserMapper mapper;

    @PostMapping("/login")
    public UserResponse login(@Valid @RequestBody LoginRequest request) {
        return mapper.toResponse(users.login(mapper.toDomain(request)));
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse register(@Valid @RequestBody RegisterRequest request) {
        return mapper.toResponse(users.register(mapper.toDomain(request)));
    }
}
