package com.mudra.tiendamudra_backend.controller;

import com.mudra.tiendamudra_backend.model.Producto;
import com.mudra.tiendamudra_backend.repository.ProductoRepository;
import com.mudra.tiendamudra_backend.model.Usuario;
import com.mudra.tiendamudra_backend.repository.UsuarioRepository;
import com.mudra.tiendamudra_backend.service.JwtService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UsuarioRepository usuarioRepository;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;

    public AuthController(UsuarioRepository usuarioRepository,
                          JwtService jwtService,
                          PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.jwtService = jwtService;
        this.passwordEncoder = passwordEncoder;
    }

    @Bean
    public CommandLineRunner cargarUsuariosIniciales(UsuarioRepository repo,
                                                     ProductoRepository productoRepo,
                                                     PasswordEncoder encoder) {
        return args -> {
            if (repo.findByUsername("admin").isEmpty()) {
                repo.save(new Usuario(null, "admin", encoder.encode("admin123"), "ROLE_ADMIN"));
            }
            if (repo.findByUsername("user").isEmpty()) {
                repo.save(new Usuario(null, "user", encoder.encode("user123"), "ROLE_USER"));
            }

            if (productoRepo.count() == 0) {
                productoRepo.save(new Producto(
                        null,
                        "Polerón Oversize Hoodie",
                        29990.0,
                        10,
                        3,
                        "Polerones",
                        "Polerón urbano corte oversize 100% algodón franela.",
                        "Algodón franela",
                        "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcSSTt2Y6t0-9FY60nDY8MUmk_99Tbw8pxxR1MTjNCfQcg&s=10"
                ));

                productoRepo.save(new Producto(
                        null,
                        "Pantalón Oversize",
                        34990.0,
                        8,
                        3,
                        "Pantalones",
                        "Pantalón cargo urbano de corte ancho con bolsillos laterales.",
                        "Gabardina algodón",
                        "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcQRMkgRXffxVzlFd3ditJA-mVDHek44FfC7dpLMm5YtrQ&s=10"
                ));

                productoRepo.save(new Producto(
                        null,
                        "Mochila Cordura",
                        45990.0,
                        15,
                        3,
                        "Accesorios",
                        "Mochila urbana resistente de alta durabilidad para uso diario.",
                        "Cordura impermeable",
                        "https://images.unsplash.com/photo-1553062407-98eeb64c6a62?w=500&auto=format&fit=crop&q=60"
                ));

                productoRepo.save(new Producto(
                        null,
                        "Polera Urbana",
                        18990.0,
                        20,
                        5,
                        "Poleras",
                        "Polera gráfica estilo streetwear de calce relajado.",
                        "Algodón peinado",
                        "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcRopC8QhHmsTrmZipIQ8_hIlp6O4luUYKxwMOM-2OFhzA&s=10"
                ));

                productoRepo.save(new Producto(
                        null,
                        "Zapatillas Urbanas Skaters",
                        59990.0,
                        7,
                        3,
                        "Calzado",
                        "Zapatillas urbanas estilo skater con suela vulcanizada de alto agarre.",
                        "Lona y gamuza sintética",
                        "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcS4YPJ325TLXnJshKUzI1R_owl9_Gn5js0KXpuTnkcOuQ&s=10"
                ));

                productoRepo.save(new Producto(
                        null,
                        "Chaqueta Mezclilla Urbana",
                        42990.0,
                        6,
                        3,
                        "Chaquetas",
                        "Chaqueta de mezclilla negra estilo streetwear de calce relajado.",
                        "Denim 100% algodón",
                        "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcQQjaaIVgiz3MelEdalK9RNi_qHVWp2tJ2HMdDEvNtgyw&s=10"
                ));

                productoRepo.save(new Producto(
                        null,
                        "Conjunto Urbano",
                        30990.0,
                        16,
                        4,
                        "Conjuntos",
                        "Conjunto urbano de dos piezas cómodo y versátil para uso diario.",
                        "Algodón poliéster",
                        "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcRt1LSl0-vmtALD_tVZx4Q34POh3uIlDaz8GRO7EZydRQ&s=10"
                ));

                productoRepo.save(new Producto(
                        null,
                        "Polerón Oversize",
                        32990.0,
                        9,
                        3,
                        "Polerones",
                        "Polerón oversize verde oscuro con detalles en contraste.",
                        "Algodón franela",
                        "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcSEgGoHoynyw-Si5maxr58UaCpAm3fNne1RKim52mAnXA&s=10"
                ));
            }
        };
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> credenciales) {
        String username = credenciales.get("username");
        String password = credenciales.get("password");

        return usuarioRepository.findByUsername(username)
                .filter(u -> passwordEncoder.matches(password, u.getPassword()))
                .map(u -> {
                    String token = jwtService.generarToken(u.getUsername(), u.getRol());
                    return ResponseEntity.ok(Map.of(
                            "token", token,
                            "username", u.getUsername(),
                            "rol", u.getRol()
                    ));
                })
                .orElseGet(() -> ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("error", "Credenciales inválidas")));
    }
}