package com.store.repository;

import com.store.entity.Orders;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface OrdersRepository extends JpaRepository<Orders, Long> {

    @Query("SELECT o FROM Orders o JOIN FETCH o.customer ORDER BY o.orderDate DESC")
    List<Orders> findAllWithCustomer();

    @Query("SELECT o FROM Orders o JOIN FETCH o.customer WHERE o.orderId = :id")
    Optional<Orders> findByIdWithCustomer(@Param("id") Long id);
}
