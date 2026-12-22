package com.pluralsight.sneakerdrops.controllers;

import com.pluralsight.sneakerdrops.security.User;
import com.pluralsight.sneakerdrops.security.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.security.Principal;

// Receives GET /profile: the user who sent the request, read from the token.
// There is no id in the address: the token already says who is asking.
@RestController
@RequestMapping("/profile")
@CrossOrigin
public class ProfileController {

    private final UserService userService;

    public ProfileController(UserService userService) {
        this.userService = userService;
    }

    // Spring hands over the Principal: the logged-in user, as the security filter found it in the token.
    // Without a token, isAuthenticated() refuses the request with 401 before this method runs.
    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public User getProfile(Principal principal) {
        User user = userService.getByUserName(principal.getName());
        if (user == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No user named " + principal.getName());
        }
        return user;
    }
}
