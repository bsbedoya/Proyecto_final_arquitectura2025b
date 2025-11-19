package com.corhuila.pulidorojo.User_service.application.services;

import com.corhuila.pulidorojo.User_service.domain.models.User;

import jakarta.mail.MessagingException;

import java.util.List;
import java.util.Optional;

public interface IUserService {

    List<User> findAll();

    User findById(String identificacion);

    User save(User user);

    void delete(String identificacion);

    User findByEmail(String email);

    Optional<User> login(String email, String password);

    void SEmail(String paraQuien, String asunto, String cuerpo) throws MessagingException;

    String contraRandom();
}
