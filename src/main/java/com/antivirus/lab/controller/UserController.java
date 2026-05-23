package com.antivirus.lab.controller;

import com.antivirus.lab.model.User;
import com.antivirus.lab.service.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public List<User> getAll() {
        return userService.getAll();
    }

    @GetMapping("/{id}")
    public User getById(@PathVariable Long id) {
        return userService.getById(id);
    }

    @PostMapping
    public User create(@RequestBody User user) {
        return userService.create(user);
    }

    @PutMapping("/me")
    public User updateMyself(@RequestBody User request,
                             Authentication auth) {
        String username = auth.getName();
        return userService.updateMyProfile(username, request);
    }

    @PutMapping("/{id}")
    public User updateByAdmin(@PathVariable Long id,
                              @RequestBody User request) {
        return userService.updateByAdmin(id, request);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id,
                       Authentication auth) {
        userService.deleteByAdmin(id, auth.getAuthorities());
    }
}