package com.store.controller;

import com.store.entity.CartItem;
import com.store.service.ProductService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.ArrayList;
import java.util.List;

@Controller
public class ProductController {

    @Autowired
    private ProductService productService;

    @GetMapping({"/", "/products"})
    public String listProducts(Model model) {
        model.addAttribute("products", productService.getAllProducts());
        return "products";
    }

    @PostMapping("/cart/add")
    public String addToCart(@RequestParam Long productId,
                            @RequestParam(defaultValue = "1") Integer quantity,
                            HttpSession session,
                            RedirectAttributes redirectAttributes) {

        var productOpt = productService.getProductById(productId);
        if (productOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Product not found.");
            return "redirect:/products";
        }

        var product = productOpt.get();

        if (product.getStockQty() <= 0) {
            redirectAttributes.addFlashAttribute("error", "Product is out of stock.");
            return "redirect:/products";
        }

        if (quantity > product.getStockQty()) {
            redirectAttributes.addFlashAttribute("error",
                    "Only " + product.getStockQty() + " units available.");
            return "redirect:/products";
        }

        // Get or create cart in session
        @SuppressWarnings("unchecked")
        List<CartItem> cart = (List<CartItem>) session.getAttribute("cart");
        if (cart == null) {
            cart = new ArrayList<>();
        }

        // Check if product already in cart - update quantity
        boolean found = false;
        for (CartItem item : cart) {
            if (item.getProductId().equals(productId)) {
                int newQty = item.getQuantity() + quantity;
                if (newQty > product.getStockQty()) {
                    redirectAttributes.addFlashAttribute("error",
                            "Cannot add more. Only " + product.getStockQty() + " units in stock.");
                    return "redirect:/products";
                }
                item.setQuantity(newQty);
                found = true;
                break;
            }
        }

        if (!found) {
            cart.add(new CartItem(
                    product.getProductId(),
                    product.getProductName(),
                    product.getPrice(),
                    quantity
            ));
        }

        session.setAttribute("cart", cart);
        redirectAttributes.addFlashAttribute("success", "Added to cart!");
        return "redirect:/products";
    }

    @GetMapping("/cart")
    public String viewCart(HttpSession session, Model model) {
        @SuppressWarnings("unchecked")
        List<CartItem> cart = (List<CartItem>) session.getAttribute("cart");
        if (cart == null) cart = new ArrayList<>();

        double total = cart.stream().mapToDouble(CartItem::getSubtotal).sum();
        model.addAttribute("cart", cart);
        model.addAttribute("total", total);
        return "cart";
    }

    @PostMapping("/cart/remove")
    public String removeFromCart(@RequestParam Long productId, HttpSession session) {
        @SuppressWarnings("unchecked")
        List<CartItem> cart = (List<CartItem>) session.getAttribute("cart");
        if (cart != null) {
            cart.removeIf(item -> item.getProductId().equals(productId));
            session.setAttribute("cart", cart);
        }
        return "redirect:/cart";
    }

    @PostMapping("/cart/clear")
    public String clearCart(HttpSession session) {
        session.removeAttribute("cart");
        return "redirect:/cart";
    }
}
