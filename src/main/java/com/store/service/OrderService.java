package com.store.service;

import com.store.entity.*;
import com.store.repository.*;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class OrderService {

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private OrdersRepository ordersRepository;

    @Autowired
    private OrderItemRepository orderItemRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private PaymentRepository paymentRepository;

    /**
     * Full order placement flow:
     * 1. Save customer
     * 2. Create order
     * 3. Create order items + reduce stock
     * 4. Calculate and update total
     */
    @Transactional
    public Orders placeOrder(String firstName, String lastName, String phone,
                             List<CartItem> cartItems) {

        // Validate cart
        if (cartItems == null || cartItems.isEmpty()) {
            throw new IllegalArgumentException("Cart is empty. Cannot place order.");
        }

        // Step 1: Validate stock for all items before doing anything
        for (CartItem cartItem : cartItems) {
            Product product = productRepository.findById(cartItem.getProductId())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Product not found: " + cartItem.getProductId()));
            if (product.getStockQty() < cartItem.getQuantity()) {
                throw new IllegalArgumentException(
                        "Insufficient stock for product: " + product.getProductName()
                        + ". Available: " + product.getStockQty()
                        + ", Requested: " + cartItem.getQuantity());
            }
        }

        // Step 2: Save customer
        Customer customer = new Customer();
        customer.setFirstName(firstName);
        customer.setLastName(lastName);
        customer.setPhone(phone);
        customer = customerRepository.save(customer);

        // Step 3: Create order with placeholder total (0.0 initially)
        Orders order = new Orders();
        order.setCustomer(customer);
        order.setOrderDate(LocalDate.now());
        order.setTotalAmount(0.0);
        order = ordersRepository.save(order);

        // Step 4: Create order items, reduce stock, calculate total
        double total = 0.0;
        List<OrderItem> orderItems = new ArrayList<>();

        for (CartItem cartItem : cartItems) {
            Product product = productRepository.findById(cartItem.getProductId())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Product not found: " + cartItem.getProductId()));

            // Create order item
            OrderItem item = new OrderItem();
            item.setOrder(order);
            item.setProduct(product);
            item.setQuantity(cartItem.getQuantity());
            orderItemRepository.save(item);

            // Reduce stock
            product.setStockQty(product.getStockQty() - cartItem.getQuantity());
            productRepository.save(product);

            total += product.getPrice() * cartItem.getQuantity();
        }

        // Step 5: Update order total
        order.setTotalAmount(total);
        ordersRepository.save(order);

        return order;
    }

    public List<Orders> getAllOrders() {
        return ordersRepository.findAllWithCustomer();
    }

    public Optional<Orders> getOrderById(Long id) {
        return ordersRepository.findByIdWithCustomer(id);
    }
    /**
     * Payment flow: create payment record for the order
     */
    @Transactional
    public Payment processPayment(Long orderId) {
        Orders order = ordersRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found: " + orderId));

        Payment payment = new Payment();
        payment.setOrder(order);
        payment.setAmount(order.getTotalAmount());
        payment.setPaymentDate(LocalDate.now());

        return paymentRepository.save(payment);
    }

    public List<Payment> getAllPayments() {
        return paymentRepository.findAllWithOrderAndCustomer();
    }
}
