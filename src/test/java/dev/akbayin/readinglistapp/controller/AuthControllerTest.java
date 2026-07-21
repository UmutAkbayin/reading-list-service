package dev.akbayin.readinglistapp.controller;

import dev.akbayin.readinglistapp.config.SecurityConfig;
import dev.akbayin.readinglistapp.dto.AuthRequest;
import dev.akbayin.readinglistapp.entity.Role;
import dev.akbayin.readinglistapp.entity.User;
import dev.akbayin.readinglistapp.repository.UserRepository;
import dev.akbayin.readinglistapp.service.TokenService;
import dev.akbayin.readinglistapp.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.client.RestTestClient;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@WebMvcTest(AuthController.class)
@AutoConfigureRestTestClient
@Import(SecurityConfig.class)
class AuthControllerTest {

    @Autowired
    RestTestClient restTestClient;

    @MockitoBean
    UserService userService;
    @MockitoBean
    TokenService tokenService;
    @MockitoBean
    AuthenticationManager authenticationManager;
    @MockitoBean
    UserRepository userRepository;
    @MockitoBean
    JwtDecoder jwtDecoder;

    @Test
    void register_whenValidRequest_returnsCreated() {
        var request = new AuthRequest("newuser", "password123");

        restTestClient.post().uri("/api/auth/register")
            .contentType(MediaType.APPLICATION_JSON)
            .body(request)
            .exchange()
            .expectStatus()
            .isCreated();

        verify(userService).createUser("newuser", "password123");
    }

    @Test
    void login_whenValidCredentials_returnsOkWithToken() {
        var request = new AuthRequest("john", "secret");
        var user = User.builder().username("john").password("encoded").role(Role.USER).build();
        var authentication = new UsernamePasswordAuthenticationToken(user, null, user.getAuthorities());

        when(authenticationManager.authenticate(any())).thenReturn(authentication);
        when(tokenService.generateToken(user)).thenReturn("jwt-token-value");

        restTestClient.post().uri("/api/auth/login")
            .contentType(MediaType.APPLICATION_JSON)
            .body(request)
            .exchange()
            .expectStatus()
            .isOk()
            .expectBody()
            .jsonPath("$.token").isEqualTo("jwt-token-value");
    }

    @Test
    void login_whenInvalidCredentials_returnsUnauthorized() {
        var request = new AuthRequest("john", "wrong-password");

        when(authenticationManager.authenticate(any())).thenThrow(new BadCredentialsException("Bad credentials"));

        restTestClient.post().uri("/api/auth/login")
            .contentType(MediaType.APPLICATION_JSON)
            .body(request)
            .exchange()
            .expectStatus()
            .isUnauthorized();
    }
}
