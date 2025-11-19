package com.corhuila.pulidorojo.User_service.infraestructure.repositories;

import com.corhuila.pulidorojo.User_service.domain.models.User;

import java.util.Optional;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface IUserRepository extends CrudRepository<User, String> {

    Optional<User> findByEmail(String email);
}
