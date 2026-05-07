package com.store.controller;

import com.store.entity.CartItem;
import com.store.entity.Orders;
import com.store.entity.Payment;
import com.store.service.OrderService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
public class OrderController {

    @Autowired
    private OrderService orderService;

    // ── CHECKOUT ──────────────────────────────────────────────────

    @GetMapping("/checkout")
    public String showCheckout(HttpSession session, Model model, RedirectAttributes ra) {
        @SuppressWarnings("unchecked")
        List<CartItem> cart = (List<CartItem>) session.getAttribute("cart");

        if (cart == null || cart.isEmpty()) {
            ra.addFlashAttribute("error", "Your cart is empty. Please add products first.");
            return "redirect:/products";
        }

        double total = cart.stream().mapToDouble(CartItem::getSubtotal).sum();
        model.addAttribute("cart", cart);
        model.addAttribute("total", total);
        return "checkout";
    }

    @PostMapping("/checkout/place-order")
    public String placeOrder(@RequestParam String firstName,
                             @RequestParam String lastName,
                             @RequestParam String phone,
                             HttpSession session,
                             RedirectAttributes ra) {

        @SuppressWarnings("unchecked")
        List<CartItem> cart = (List<CartItem>) session.getAttribute("cart");

        if (firstName == null || firstName.isBlank()
                || lastName == null || lastName.isBlank()
                || phone == null || phone.isBlank()) {
            ra.addFlashAttribute("error", "All fields are required.");
            return "redirect:/checkout";
        }

        if (cart == null || cart.isEmpty()) {
            ra.addFlashAttribute("error", "Your cart is empty.");
            return "redirect:/products";
        }

        try {
            Orders order = orderService.placeOrder(firstName, lastName, phone, cart);
            session.setAttribute("pendingOrderId", order.getOrderId());
            session.removeAttribute("cart");
            return "redirect:/payment";
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("error", e.getMessage());
            return "redirect:/checkout";
        }
    }

    // ── PAYMENT ───────────────────────────────────────────────────

    @GetMapping("/payment")
    public String showPayment(HttpSession session, Model model) {
        Long orderId = (Long) session.getAttribute("pendingOrderId");

        // If no pending order, show the page with a clear error message
        if (orderId == null) {
            model.addAttribute("noOrder", true);
            return "payment";
        }

        var orderOpt = orderService.getOrderById(orderId);
        if (orderOpt.isEmpty()) {
            model.addAttribute("noOrder", true);
            return "payment";
        }

        model.addAttribute("order", orderOpt.get());
        return "payment";
    }

    @PostMapping("/payment/confirm")
    public String confirmPayment(HttpSession session, RedirectAttributes ra) {
        Long orderId = (Long) session.getAttribute("pendingOrderId");

        if (orderId == null) {
            ra.addFlashAttribute("error", "No pending order found. Please place an order first.");
            return "redirect:/products";
        }

        try {
            Payment payment = orderService.processPayment(orderId);
            session.removeAttribute("pendingOrderId");
            ra.addFlashAttribute("payment", payment);
            ra.addFlashAttribute("orderId", orderId);
            return "redirect:/success";
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Payment failed: " + e.getMessage());
            return "redirect:/payment";
        }
    }

    @GetMapping("/success")
    public String success() {
        return "success";
    }

    // ── HISTORY ───────────────────────────────────────────────────

    @GetMapping("/orders")
    public String listOrders(Model model) {
        model.addAttribute("orders", orderService.getAllOrders());
        return "orders";
    }

    @GetMapping("/payments")
    public String listPayments(Model model) {
        model.addAttribute("payments", orderService.getAllPayments());
        return "payments";
    }
}
