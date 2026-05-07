package com.store.repository;

import com.store.entity.Collaborator;
import com.store.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    List<Product> findByCollaborator(Collaborator collaborator);
}
