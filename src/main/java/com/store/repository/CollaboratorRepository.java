package com.store.repository;

import com.store.entity.Collaborator;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CollaboratorRepository extends JpaRepository<Collaborator, Long> {

    Optional<Collaborator> findByEmailAndPassword(String email, String password);

    Optional<Collaborator> findByEmail(String email);
}
