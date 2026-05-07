package com.store.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "product")
@Data
@NoArgsConstructor
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "product_id")
    private Long productId;

    @Column(name = "product_name", nullable = false)
    private String productName;

    @Column(name = "price", nullable = false)
    private Double price;

    @Column(name = "stock_qty", nullable = false)
    private Integer stockQty;

    // Each product belongs to one collaborator (seller)
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "collaborator_id", nullable = true)
    private Collaborator collaborator;
}
