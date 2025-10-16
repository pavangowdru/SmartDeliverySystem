package com.systemdesign;

//import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {
    @Autowired
    private UserRepository userRepo;

    @GetMapping
    public String returnString() {
        return "Yes I am working";
    }

    @PostMapping("/signup")
    public String signup( @RequestBody User user) {
        System.out.println("Signup endpoint hit with user: " + user.getUsername());
        user.setPassword("{noop}" + user.getPassword()); // {noop} = no password encoder
        userRepo.save(user);
        return "User registered!";
    }

    @PostMapping("/login")
    public String login(@RequestBody User user) {
        User dbUser = userRepo.findByUsername(user.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!dbUser.getPassword().equals("{noop}" + user.getPassword())) {
            throw new RuntimeException("Invalid credentials");
        }

        System.out.println("User logged in successfully: " + dbUser.getUsername());
        return "Login successful for user: " + dbUser.getUsername();
    }
}
