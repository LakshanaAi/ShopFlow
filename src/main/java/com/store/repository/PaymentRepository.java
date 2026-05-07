package com.store.repository;

import com.store.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {

    @Query("SELECT p FROM Payment p JOIN FETCH p.order o JOIN FETCH o.customer ORDER BY p.paymentDate DESC")
    List<Payment> findAllWithOrderAndCustomer();
}
