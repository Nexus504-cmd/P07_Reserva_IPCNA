package pe.edu.icpna.mvc.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import pe.edu.icpna.mvc.model.EstadoUsuario;
import pe.edu.icpna.mvc.repository.UsuarioRepository;

@Configuration
public class SecurityConfig {

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/", "/login", "/css/**", "/js/**", "/error").permitAll()
                        .requestMatchers("/administracion/**").hasRole("ADMINISTRADOR")
                        .requestMatchers("/coordinacion/**").hasAnyRole("COORDINADOR", "ADMINISTRADOR")
                        .requestMatchers("/asistencias/**").hasAnyRole("PERSONAL_ADMINISTRATIVO", "ADMINISTRADOR")
                        .requestMatchers(HttpMethod.GET, "/estudiantes").hasRole("ADMINISTRADOR")
                        .requestMatchers(HttpMethod.POST, "/estudiantes").hasRole("ADMINISTRADOR")
                        .requestMatchers("/estudiantes/**").hasAnyRole("ESTUDIANTE", "ADMINISTRADOR")
                        .requestMatchers("/acceso", "/acceso-denegado").authenticated()
                        .anyRequest().authenticated())
                .formLogin(login -> login
                        .loginPage("/login")
                        .loginProcessingUrl("/login")
                        .defaultSuccessUrl("/acceso", true)
                        .failureUrl("/login?error")
                        .permitAll())
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login?logout")
                        .invalidateHttpSession(true)
                        .deleteCookies("JSESSIONID"))
                .exceptionHandling(errors -> errors.accessDeniedPage("/acceso-denegado"));
        return http.build();
    }

    @Bean
    UserDetailsService userDetailsService(UsuarioRepository usuarios) {
        return username -> usuarios.findByUsernameIgnoreCase(username)
                .map(usuario -> User.withUsername(usuario.getUsername())
                        .password(usuario.getContrasena())
                        .roles(usuario.getRol().name())
                        .disabled(usuario.getEstado() == EstadoUsuario.INACTIVO)
                        .accountLocked(usuario.getEstado() == EstadoUsuario.BLOQUEADO)
                        .build())
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado"));
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
