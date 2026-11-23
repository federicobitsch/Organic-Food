package com.Proyectochacras.FoodOrganic.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Autowired
    private UserDetailsService userDetailsService;

    @Bean
    public BCryptPasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider auth = new DaoAuthenticationProvider();
        auth.setUserDetailsService(userDetailsService);
        auth.setPasswordEncoder(passwordEncoder());
        return auth;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {

        http
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth

                        // 1. Archivos estáticos y multimedia
                        .requestMatchers("/css/**", "/js/**", "/imagenes/**", "/uploads/**", "/static/**").permitAll()


                        // 2. Rutas súper específicas y RESTRINGIDAS (Admin)
                        .requestMatchers("/blog/nuevo", "/blog/editar/**", "/blog/eliminar/**").hasRole("ADMINISTRADOR")
                        .requestMatchers("/admin/**", "/admin/blogs/**").hasRole("ADMINISTRADOR")
                        .requestMatchers("/productor/**", "/mi-chacra/**").hasAnyRole("PRODUCTOR", "ADMINISTRADOR")
                        // 3. Rutas públicas generales
                        .requestMatchers("/", "/index", "/login", "/register",
                                "/contactoSoporte", "/productosOrganicos", "/publicaciones",
                                "/api/publicaciones/**", "/chacra/{id}","/error","/ferias").permitAll()

                        // 4. Sección de blog pública (solo ver, porque lo de crear ya lo bloqueamos arriba)
                        .requestMatchers("/blog", "/blog/{id}", "/blog/detalle/**").permitAll()

                        // 5. Perfil requiere login (Cualquier usuario logueado)
                        .requestMatchers("/perfil/**").authenticated()

                        // 6. Todo lo demás requiere login por defecto (Seguridad por defecto)
                        .anyRequest().authenticated()
                )
                .formLogin(form -> form
                        .loginPage("/login")
                        .defaultSuccessUrl("/index", true)
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutRequestMatcher(new AntPathRequestMatcher("/logout"))
                        .logoutSuccessUrl("/login?logout")
                        .permitAll()
                );

        return http.build();
    }
}
