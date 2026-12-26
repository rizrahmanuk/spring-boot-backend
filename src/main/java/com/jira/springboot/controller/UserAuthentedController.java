package com.jira.springboot.controller;

import com.jira.springboot.entity.AuthRequest;
import com.jira.springboot.entity.User;
import com.jira.springboot.security.BasicAuthExtractor;
import com.jira.springboot.service.JwtService;
import com.jira.springboot.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.*;

@CrossOrigin(origins = "http://localhost:3000", maxAge = 3600)
@RestController
@RequestMapping("/auth")

public class UserAuthentedController {

    @Autowired
    private UserService userService;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private AuthenticationManager authenticationManager;

    @GetMapping("/welcome")
    public String welcome() {
        return "Welcome this endpoint is not secure";
    }

    @GetMapping("/login")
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
    @PreAuthorize("hasRole('ROLE_ADMIN)")
    public String addNewUser(@RequestBody User user) {
        return userService.addUser(user);
    }

    @PutMapping("/updateUser")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public User updateUser(@RequestBody User user) {
        return userService.updateUser(user);
    }

    @DeleteMapping ("/deleteUser/{id}")
    @PreAuthorize("hasRole('ROLE_ADMIN)")
    public boolean deleteUser(@PathVariable int id) {
        return userService.deleteUser(id);
    }


   @GetMapping("/user/userProfile")
    public ResponseEntity<User> userProfile(@RequestHeader("Authorization") String authHeader, @RequestParam( "username") String username) {
        User jiraUser = userService.loadUserByUsername(username);
        return ResponseEntity.ok().contentType(MediaType.APPLICATION_JSON).body(jiraUser);
    }

    @PostMapping("/generateToken")
    @PreAuthorize("hasRole('ROLE_ADMIN)")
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
