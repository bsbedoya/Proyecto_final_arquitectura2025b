package com.corhuila.pulidorojo.User_service.infraestructure.Rest;

import com.corhuila.pulidorojo.User_service.domain.models.LoginRequest;
import com.corhuila.pulidorojo.User_service.domain.models.User;
import com.corhuila.pulidorojo.User_service.application.services.IUserService;
import com.corhuila.pulidorojo.User_service.infraestructure.repositories.IUserRepository;
import jakarta.mail.MessagingException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;


@CrossOrigin(origins = "http://localhost:4200")
@RestController
@RequestMapping("/api")
public class UserRestController {

    @Autowired
    private IUserService userService;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @GetMapping("/users")
    public List<User> listarUsuarios() {
        return userService.findAll();
    }

    @GetMapping("/users/{identificacion}")
    public User obtenerUsuario(@PathVariable String identificacion) {
        return userService.findById(identificacion);
    }

    @PostMapping("/users")
    @ResponseStatus(HttpStatus.CREATED)
    public User registrarUsuario(@RequestBody User user) {
        // Encriptar la contraseña antes de guardar
        String encryptedPassword = passwordEncoder.encode(user.getPassword());
        user.setPassword(encryptedPassword);
        return userService.save(user);
    }

    @PutMapping("/users/{identificacion}")
    @ResponseStatus(HttpStatus.CREATED)
    public User actualizarUsuario(@RequestBody User user, @PathVariable String identificacion) {
        User usuarioActual = userService.findById(identificacion);

        usuarioActual.setFullname(user.getFullname());
        usuarioActual.setEmail(user.getEmail());
        usuarioActual.setPhone(user.getPhone());
        usuarioActual.setUrl(user.getUrl());
        usuarioActual.setRol(user.getRol());

        // Encriptar la nueva contraseña si fue modificada
        if (user.getPassword() != null && !user.getPassword().isBlank()) {
            usuarioActual.setPassword(passwordEncoder.encode(user.getPassword()));
        }

        return userService.save(usuarioActual);
    }

    @DeleteMapping("/users/{identificacion}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminarUsuario(@PathVariable String identificacion) {
        userService.delete(identificacion);
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest loginRequest) {
        if (loginRequest.getContrasenia() == null || loginRequest.getContrasenia().trim().isEmpty()) {
            return ResponseEntity.badRequest().body("La contraseña no puede ser nula o vacía");
        }

        Optional<User> usuario = userService.login(loginRequest.getEmail(), loginRequest.getContrasenia());

        return usuario
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Credenciales incorrectas"));
    }

    @PostMapping("/sendEmail")
    public ResponseEntity<String> SEmail(@RequestBody Map<String, String> datos) {
        String paraQuien = datos.get("paraQuien");
        String asunto = datos.get("asunto");
        String cuerpo = datos.get("cuerpo");

        try {
            userService.SEmail(paraQuien, asunto, cuerpo);
            return ResponseEntity.ok("Correo enviado correctamente a " + paraQuien);
        } catch (MessagingException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error enviando el correo: " + e.getMessage());
        }
    }

    @PostMapping("/recover")
    public ResponseEntity<?> recuperarContra(@RequestBody Map<String, String> body) {
        String email = body.get("email");
        if (email == null || email.isEmpty()) {
            return ResponseEntity.badRequest().body("El parámetro 'email' es obligatorio.");
        }

        User user = userService.findByEmail(email);
        if (user == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Correo no registrado");
        }

        String newContra = this.userService.contraRandom();
        user.setPassword(newContra); // password en texto plano temporal
        this.userService.save(user); // save() encripta automáticamente

        String asunto = "Recuperación de contraseña";
        String cuerpo = "Tu nueva contraseña es: " + newContra;

        try {
            userService.SEmail(email, asunto, cuerpo);
            return ResponseEntity.ok("Se ha enviado un correo con la nueva contraseña.");
        } catch (MessagingException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error al enviar el correo.");
        }
    }

}
