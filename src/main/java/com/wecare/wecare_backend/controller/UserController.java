
package com.wecare.wecare_backend.controller;

import com.wecare.wecare_backend.entity.User;
import com.wecare.wecare_backend.service.UserService;
import com.wecare.wecare_backend.dto.LoginResponse;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = {
    "http://localhost:5173",
    "https://wecare-healthcare.vercel.app"
})
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/register")
public ResponseEntity<?> registerUser(
        @RequestBody User user) {

    System.out.println("========== REGISTRATION CONTROLLER REACHED ==========");

    User registeredUser = userService.registerUser(user);

    return ResponseEntity
            .status(HttpStatus.CREATED)
            .body("User registered successfully. ID: "
                    + registeredUser.getId());
}

    // User Login with JWT
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> loginUser(
            @RequestBody User user) {

        LoginResponse response =
                userService.loginUser(
                    user.getEmail(),
                    user.getPassword()
                );

        return ResponseEntity.ok(response);
    }
}

