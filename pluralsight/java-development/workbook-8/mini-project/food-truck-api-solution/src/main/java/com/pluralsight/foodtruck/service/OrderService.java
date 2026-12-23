package com.pluralsight.foodtruck.service;

import com.pluralsight.foodtruck.models.MenuItem;
import com.pluralsight.foodtruck.models.Order;
import com.pluralsight.foodtruck.models.OrderLine;
import com.pluralsight.foodtruck.repository.MenuItemRepository;
import com.pluralsight.foodtruck.repository.OrderLineRepository;
import com.pluralsight.foodtruck.repository.OrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

// The work on orders: reading them with their lines, and placing a new one.
@Service
public class OrderService {
    private final OrderRepository orderRepository;
    private final OrderLineRepository orderLineRepository;
    private final MenuItemRepository menuItemRepository;

    public OrderService(OrderRepository orderRepository, OrderLineRepository orderLineRepository,
                        MenuItemRepository menuItemRepository) {
        this.orderRepository = orderRepository;
        this.orderLineRepository = orderLineRepository;
        this.menuItemRepository = menuItemRepository;
    }

    // Ticket 7: this was getAll(), which returned the orders of every user.
    // The orders of one user, each with its lines
    public List<Order> getByUserId(int userId) {
        List<Order> orders = orderRepository.findByUserId(userId);

        for (Order order : orders) {
            order.setLines(orderLineRepository.findByOrderId(order.getOrderId()));
        }
        return orders;
    }

    // Saves the order row, then one row per line.
    // @Transactional: all of it is saved, or none of it. If a line fails,
    // the order row and the lines already saved are rolled back.
    // Throws IllegalArgumentException when the order cannot be placed.
    @Transactional
    public Order placeOrder(int userId, Order order) {
        if (order.getLines() == null || order.getLines().isEmpty()) {
            throw new IllegalArgumentException("An order needs at least one line");
        }

        // First the order row, so that each line can carry its id
        Order newOrder = new Order(0, userId, LocalDateTime.now(), BigDecimal.ZERO);
        Order savedOrder = orderRepository.save(newOrder);

        BigDecimal total = BigDecimal.ZERO;
        List<OrderLine> savedLines = new ArrayList<>();

        for (OrderLine line : order.getLines()) {
            MenuItem item = menuItemRepository.findById(line.getMenuItemId()).orElse(null);
            if (item == null) {
                throw new IllegalArgumentException("No menu item with id " + line.getMenuItemId());
            }
            if (line.getQuantity() < 1) {
                throw new IllegalArgumentException("The quantity of menu item " + line.getMenuItemId() + " must be at least 1");
            }

            // The price is taken from the menu, never from the body
            OrderLine newLine = new OrderLine(0, savedOrder.getOrderId(), item.getMenuItemId(), line.getQuantity(), item.getPrice());
            savedLines.add(orderLineRepository.save(newLine));

            BigDecimal lineTotal = item.getPrice().multiply(new BigDecimal(line.getQuantity()));
            total = total.add(lineTotal);
        }

        savedOrder.setTotal(total);
        Order finalOrder = orderRepository.save(savedOrder);
        finalOrder.setLines(savedLines);
        return finalOrder;
    }
}
