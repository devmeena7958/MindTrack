package com.dev.MindTrack.controller;

import com.dev.MindTrack.DTO.request.UserRequest;
import com.dev.MindTrack.DTO.response.UserResponse;
import com.dev.MindTrack.service.JwtService;
import com.dev.MindTrack.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/user")
public class UserController {

    private final UserService userService;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;


    @GetMapping
    public ResponseEntity<?> getAllUsers() {
        return ResponseEntity.ok(userService.getAll());
    }

    @PostMapping()
    public ResponseEntity<?> createUser(@RequestBody UserRequest request) {
        UserResponse response = userService.saveNewUser(request);
        return ResponseEntity.ok("New User Created: " + response);
    }

    @PostMapping("/login")
    public ResponseEntity<?> loginUser(@RequestBody UserRequest request) {

        try {
            Authentication authentication =
                    authenticationManager.authenticate(
                            new UsernamePasswordAuthenticationToken(
                                    request.userName(),
                                    request.password()
                            )
                    );

            if (authentication.isAuthenticated()) {

                UserDetails userDetails =
                        (UserDetails) authentication.getPrincipal();

                String token = jwtService.generateToken(userDetails);

                return ResponseEntity.ok(token);
            }
        } catch (org.springframework.security.core.AuthenticationException e) {
            return ResponseEntity
                    .status(401)
                    .body("Invalid username or password");
        }

        return ResponseEntity
                .status(401)
                .body("Invalid username or password");
    }


}
