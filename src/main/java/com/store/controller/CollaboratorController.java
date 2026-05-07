package com.store.controller;

import com.store.entity.Collaborator;
import com.store.entity.Product;
import com.store.repository.CollaboratorRepository;
import com.store.repository.ProductRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/collaborator")
public class CollaboratorController {

    @Autowired
    private CollaboratorRepository collaboratorRepository;

    @Autowired
    private ProductRepository productRepository;

    // ── REGISTRATION ─────────────────────────────────────────

    @GetMapping("/register")
    public String showRegister() {
        return "collab-register";
    }

    @PostMapping("/register")
    public String doRegister(@RequestParam String name,
                             @RequestParam String email,
                             @RequestParam String phone,
                             @RequestParam String password,
                             RedirectAttributes ra) {

        if (collaboratorRepository.findByEmail(email).isPresent()) {
            ra.addFlashAttribute("error", "Email already registered. Please login.");
            return "redirect:/collaborator/register";
        }

        Collaborator c = new Collaborator();
        c.setName(name);
        c.setEmail(email);
        c.setPhone(phone);
        c.setPassword(password);
        collaboratorRepository.save(c);

        ra.addFlashAttribute("success", "Account created! Please login.");
        return "redirect:/collaborator/login";
    }

    // ── LOGIN ─────────────────────────────────────────────────

    @GetMapping("/login")
    public String showLogin() {
        return "collab-login";
    }

    @PostMapping("/login")
    public String doLogin(@RequestParam(required = false) String email,
                          @RequestParam(required = false) String password,
                          HttpSession session,
                          RedirectAttributes ra) {

        if (email == null || email.isBlank() || password == null || password.isBlank()) {
            ra.addFlashAttribute("error", "Email and password are required.");
            return "redirect:/collaborator/login";
        }

        Optional<Collaborator> found = collaboratorRepository.findByEmailAndPassword(
                email.trim(), password);

        if (found.isEmpty()) {
            ra.addFlashAttribute("error", "Invalid email or password.");
            return "redirect:/collaborator/login";
        }

        // ✅ Store full object under "collaborator" key
        session.setAttribute("collaborator", found.get());
        return "redirect:/collaborator/dashboard";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        // ✅ Remove the same key that was set at login
        session.removeAttribute("collaborator");
        return "redirect:/collaborator/login";
    }

    // ── DASHBOARD ─────────────────────────────────────────────

    // ✅ Fixed: was "/collaborator/dashboard" — caused 404 due to double-prefix
    @GetMapping("/dashboard")
    public String dashboard(HttpSession session, Model model, RedirectAttributes ra) {
        Collaborator collab = (Collaborator) session.getAttribute("collaborator");

        if (collab == null) {
            ra.addFlashAttribute("error", "Please login first.");
            return "redirect:/collaborator/login";
        }

        // Reload fresh from DB
        Collaborator fresh = collaboratorRepository.findById(collab.getCollaboratorId())
                .orElse(collab);
        session.setAttribute("collaborator", fresh);

        List<Product> products = productRepository.findByCollaborator(fresh);
        model.addAttribute("collaborator", fresh);
        model.addAttribute("products", products);
        return "collab-dashboard";
    }

    // ── ADD PRODUCT ───────────────────────────────────────────

    @GetMapping("/add-product")
    public String showAddProduct(HttpSession session, RedirectAttributes ra) {
        // ✅ Fixed: was reading "collaboratorId" (wrong key, never stored)
        if (session.getAttribute("collaborator") == null) {
            ra.addFlashAttribute("error", "Please login first.");
            return "redirect:/collaborator/login";
        }
        return "collab-add-product";
    }

    @PostMapping("/add-product")
    public String doAddProduct(@RequestParam String productName,
                               @RequestParam Double price,
                               @RequestParam Integer stockQty,
                               HttpSession session,
                               RedirectAttributes ra) {

        // ✅ Fixed: was casting Long to Collaborator (ClassCastException)
        Collaborator collab = (Collaborator) session.getAttribute("collaborator");
        if (collab == null) {
            ra.addFlashAttribute("error", "Session expired. Please login.");
            return "redirect:/collaborator/login";
        }

        if (productName == null || productName.isBlank() || price <= 0 || stockQty < 0) {
            ra.addFlashAttribute("error", "Please fill all fields correctly.");
            return "redirect:/collaborator/add-product";
        }

        Product p = new Product();
        p.setProductName(productName);
        p.setPrice(price);
        p.setStockQty(stockQty);
        p.setCollaborator(collab);
        productRepository.save(p);

        ra.addFlashAttribute("success", "Product \"" + productName + "\" added successfully!");
        return "redirect:/collaborator/dashboard";
    }

    // ── DELETE PRODUCT ────────────────────────────────────────

    @PostMapping("/delete-product")
    public String deleteProduct(@RequestParam Long productId,
                                HttpSession session,
                                RedirectAttributes ra) {

        // ✅ Fixed: was reading "collaboratorId" (wrong key, never stored)
        Collaborator collab = (Collaborator) session.getAttribute("collaborator");
        if (collab == null) {
            return "redirect:/collaborator/login";
        }

        productRepository.findById(productId).ifPresent(p -> {
            if (p.getCollaborator() != null &&
                    p.getCollaborator().getCollaboratorId().equals(collab.getCollaboratorId())) {
                productRepository.delete(p);
                ra.addFlashAttribute("success", "Product deleted.");
            } else {
                ra.addFlashAttribute("error", "You can only delete your own products.");
            }
        });

        return "redirect:/collaborator/dashboard";
    }
}