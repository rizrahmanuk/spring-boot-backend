package com.jira.springboot.controller;

import com.jira.springboot.entity.AuthRequest;
import com.jira.springboot.entity.User;
import com.jira.springboot.entity.User;
import com.jira.springboot.security.BasicAuthExtractor;
import com.jira.springboot.service.JwtService;
import com.jira.springboot.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class UserAuthentedController {

    @Autowired
    private UserService service;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private AuthenticationManager authenticationManager;

    @GetMapping("/welcome")
    public String welcome() {
        return "Welcome this endpoint is not secure";
    }

    @PostMapping("/login")
    public ResponseEntity<String> extract(@RequestHeader("Authorization") String authHeader) {
        String[] credentials = BasicAuthExtractor.extractCredentials(authHeader);

        if (credentials != null) {
            String username = credentials[0];
            String password = credentials[1];
//            return ResponseEntity.ok("Extracted Username: " + username +
//                    " Extracted Password: " + password);
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(username, password)
            );
            if (authentication.isAuthenticated()) {
                return ResponseEntity.ok(jwtService.generateToken(username));
            } else {
                throw new UsernameNotFoundException("Invalid user request!");
            }
        }

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
    }

    @PostMapping("/addNewUser")
    @PreAuthorize("hasRole('ROLE_USER')")
    public String addNewUser(@RequestBody User user) {
        return service.addUser(user);
    }

    @PutMapping("/updateUser")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public User updateUser(@RequestBody User user) {
        return service.updateUser(user);
    }

    @DeleteMapping ("/deleteUser/{id}")
    public boolean deleteUser(@PathVariable int id) {
        return service.deleteUser(id);
    }


   @GetMapping("/user/userProfile")
   @PreAuthorize("hasRole('ROLE_USER')")
    public String userProfile() {
        return "Welcome to User Profile";
    }

    @PostMapping("/generateToken")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public String authenticateAndGetToken(@RequestBody AuthRequest authRequest) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(authRequest.getUsername(), authRequest.getPassword())
        );
        if (authentication.isAuthenticated()) {
            return jwtService.generateToken(authRequest.getUsername());
        } else {
            throw new UsernameNotFoundException("Invalid user request!");
        }
    }
}
