package hexlet.code.app.controller.api;

import hexlet.code.app.dto.AuthRequest;
import hexlet.code.app.util.JWTUtils;

import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/api")
public class AuthenticationController {
    @Autowired private AuthenticationManager authenticationManager;
    @Autowired private JWTUtils jwtUtils;

    @PostMapping("/login")
    public String login(@Valid @RequestBody AuthRequest data) {
        var credentials = new UsernamePasswordAuthenticationToken(data.getUsername(), data.getPassword());
        var user = authenticationManager.authenticate(credentials);
        return jwtUtils.generateToken(user.getName());
    }

    @ExceptionHandler({
            AuthenticationException.class,
            HttpMessageNotReadableException.class,
            MethodArgumentNotValidException.class})
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public String invalidLogin() {
        log.warn("Login failed");
        return "Unauthorized";
    }
}
