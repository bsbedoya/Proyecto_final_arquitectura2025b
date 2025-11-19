package com.corhuila.pulidorojo.User_service.application.services;

import com.corhuila.pulidorojo.User_service.domain.models.User;
import com.corhuila.pulidorojo.User_service.infraestructure.repositories.IUserRepository;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.util.List;
import java.util.Optional;

@Service
public class UserServiceImpl implements IUserService {

    @Autowired
    private IUserRepository userRepository;

    @Autowired
    private JavaMailSender ESender;

    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Override
    @Transactional(readOnly = true)
    public List<User> findAll() {
        return (List<User>) userRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public User findById(String identificacion) {
        return userRepository.findById(identificacion).orElse(null);
    }

    @Override
    @Transactional
    public User save(User user) {
        if (user.getPassword() != null && !user.getPassword().startsWith("$2a$")) {
            user.setPassword(passwordEncoder.encode(user.getPassword()));
        }
        return userRepository.save(user);
    }

    public Optional<User> login(String email, String rawPassword) {
        Optional<User> userOpt = userRepository.findByEmail(email);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            if (passwordEncoder.matches(rawPassword, user.getPassword())) {
                return Optional.of(user);
            }
        }
        return Optional.empty();
    }

    public String contraRandom() {
        String contenido = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
        SecureRandom random = new SecureRandom();
        StringBuilder limite = new StringBuilder(8);
        random.ints(8, 0, contenido.length()).forEach(i -> limite.append(contenido.charAt(i)));
        return limite.toString();
    }

    public User findByEmail(String email) {
        return userRepository.findByEmail(email).orElse(null);
    }

    public void SEmail(String paraQuien, String asunto, String cuerpo) throws MessagingException {
        MimeMessage mensaje = this.ESender.createMimeMessage();
        MimeMessageHelper info = new MimeMessageHelper(mensaje, true);
        info.setTo(paraQuien);
        info.setSubject(asunto);
        info.setText(cuerpo, true);
        info.setFrom("sistemapulidorojo@gmail.com");
        ESender.send(mensaje);
    }

    @Override
    @Transactional
    public void delete(String identificacion) {
        userRepository.deleteById(identificacion);
    }
}
