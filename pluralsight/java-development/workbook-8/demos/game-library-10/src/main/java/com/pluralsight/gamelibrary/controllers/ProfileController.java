package com.pluralsight.gamelibrary.controllers;

import com.pluralsight.gamelibrary.security.User;
import com.pluralsight.gamelibrary.security.UserService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;

// Answers with the user who sent the request, read from the token.
// @RestController: what each method returns is the answer itself, as JSON.
@RestController
@RequestMapping("/profile")
// @CrossOrigin: a web page loaded from another address (another origin)
// may call this API from the browser.
@CrossOrigin
public class ProfileController {
    private final UserService userService;

    public ProfileController(UserService userService) {
        this.userService = userService;
    }

    // GET /profile
    // The security filter read the token before this method ran. Spring passes the
    // logged-in user in as a Principal; getName() is the username stored in the token.
    @GetMapping
    // Needs a valid token. Without one the answer is 401
    @PreAuthorize("isAuthenticated()")
    public User getProfile(Principal principal) {
        return userService.getByUserName(principal.getName());
    }
}
