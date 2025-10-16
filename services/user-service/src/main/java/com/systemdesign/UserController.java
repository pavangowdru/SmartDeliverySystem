package com.systemdesign;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/user")
public class UserController {

    @Autowired
    UserService userService;

    @GetMapping("/profile")
    public String profile(Authentication authentication) {
        return "Hello, " + authentication.getName() + "!";
    }

    @GetMapping("/{id}")
    public ResponseEntity<User> getUserById(@PathVariable Long id) {

        User user = userService.getUserById(id);

        if(user == null) {
            throw new UserNotFoundException("user not found");
        }

        return ResponseEntity.ok(user);
    }

    @GetMapping("/test/create-sample-users")
    public String createSampleUsers() {
        // Create some sample users for testing cache
        User user1 = new User();
        user1.setUsername("john_doe");
        //user1.setEmail("john@example.com");
        user1.setPassword("password123");
        
        User user2 = new User();
        user2.setUsername("jane_smith");
        //user2.setEmail("jane@example.com");
        user2.setPassword("password456");

        User user3 = new User();
        user3.setUsername("bob_wilson");
        //user3.setEmail("bob@example.com");
        user3.setPassword("password789");

        userService.createUser(user1);
        userService.createUser(user2);
        userService.createUser(user3);

        return "Sample users created successfully!";
    }

    @GetMapping("/test/load-cache")
    public String loadCache() {
        // Load some users into cache by accessing them
        userService.getUserById(1L);
        userService.getUserById(2L);
        userService.getUserById(3L);
        
        return "Cache loaded with user data!";
    }
}
