package dev.akbayin.readinglistapp.controller;

import dev.akbayin.readinglistapp.dto.AuthRequest;
import dev.akbayin.readinglistapp.entity.User;
import dev.akbayin.readinglistapp.service.TokenService;
import dev.akbayin.readinglistapp.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;
    private final AuthenticationManager authenticationManager;
    private final TokenService tokenService;

    @Operation(
        summary = "Register a new user",
        description = "Creates a new account with the USER role. Usernames must be unique."
    )
    @SecurityRequirements
    @PostMapping("/register")
    public ResponseEntity<Void> register(@RequestBody AuthRequest request) {
        userService.createUser(request.username(), request.password());
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @Operation(
        summary = "Log in and obtain a JWT",
        description = "Validates the given username and password and returns a signed JWT bearer token "
            + "to use as the Authorization header on subsequent requests."
    )
    @ApiResponse(responseCode = "401", description = "Invalid username or password")
    @SecurityRequirements
    @PostMapping("/login")
    public ResponseEntity<Map<String, String>> login(@RequestBody AuthRequest request) {
        var auth = authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(request.username(), request.password())
        );
        String token = tokenService.generateToken((User) auth.getPrincipal());
        return ResponseEntity.ok(Map.of("token", token));
    }
}
