package com.pluralsight.foodtruck.controllers;

import com.pluralsight.foodtruck.models.Order;
import com.pluralsight.foodtruck.models.User;
import com.pluralsight.foodtruck.service.OrderService;
import com.pluralsight.foodtruck.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.security.Principal;
import java.util.List;

// Receives every request for /orders and decides the answer. Only logged-in users get in.
@RestController
@RequestMapping("/orders")
@CrossOrigin
public class OrderController {
    private final OrderService orderService;
    private final UserService userService;

    public OrderController(OrderService orderService, UserService userService) {
        this.orderService = orderService;
        this.userService = userService;
    }

    // Ticket 7: the user comes from the token (Principal), so each user sees only their own orders.
    // GET /orders: the orders of the user who is logged in, and no one else's
    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public List<Order> getMine(Principal principal) {
        User user = userService.getByUserName(principal.getName());
        return orderService.getByUserId(user.getId());
    }

    // POST /orders
    @PostMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Order> placeOrder(@RequestBody Order order, Principal principal) {
        // Principal: the user Spring found in the token. Its name is the username.
        User user = userService.getByUserName(principal.getName());

        try {
            Order placed = orderService.placeOrder(user.getId(), order);
            return ResponseEntity.status(HttpStatus.CREATED).body(placed);
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }
}
