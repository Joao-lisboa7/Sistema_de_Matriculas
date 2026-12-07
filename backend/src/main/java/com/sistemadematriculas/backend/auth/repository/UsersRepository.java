package com.sistemadematriculas.backend.auth.repository;
import java.util.Optional;

import com.sistemadematriculas.backend.auth.model.Users;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UsersRepository extends MongoRepository<Users, String> {

    Optional<Users> findByEmail(String email);

    // Método auxiliar para validar se o e-mail já existe no registro
    boolean existsByEmail(String email);
}