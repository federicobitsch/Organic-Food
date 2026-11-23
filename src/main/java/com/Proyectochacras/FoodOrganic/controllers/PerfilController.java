package com.Proyectochacras.FoodOrganic.controllers;

import com.Proyectochacras.FoodOrganic.dto.UsuarioDTO;
import com.Proyectochacras.FoodOrganic.models.Persona;
import com.Proyectochacras.FoodOrganic.models.Usuario;
import com.Proyectochacras.FoodOrganic.repositories.PersonaRepository;
import com.Proyectochacras.FoodOrganic.service.UsuarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

@Controller
@RequestMapping("/perfil")
public class PerfilController {

    @Autowired
    private PersonaRepository personaRepository;

    @Autowired
    private UsuarioService usuarioService;

    @GetMapping
    public String mostrarPerfil(Model model, @AuthenticationPrincipal UserDetails userDetails) {
        if (userDetails == null) {
            return "redirect:/login"; // Seguridad: si no hay sesión, al login
        }

        // Buscamos al usuario real en la base de datos por su email (username)
        Usuario usuarioActual = usuarioService.buscarPorEmail(userDetails.getUsername());

        // ESTA ES LA LÍNEA CLAVE: El nombre "usuario" debe coincidir con tu HTML
        model.addAttribute("usuario", usuarioActual);

        return "perfil";
    }

    @GetMapping("/datos")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> obtenerDatosPerfil(@AuthenticationPrincipal UserDetails userDetails) {
        Usuario usuario = usuarioService.buscarPorEmail(userDetails.getUsername());
        Map<String, Object> datos = new HashMap<>();

        datos.put("username", usuario.getNombreUsuario());
        datos.put("email", usuario.getEmail());
        datos.put("bio", usuario.getBio());
        datos.put("rol", usuario.getRole().name());
        datos.put("fechaRegistro", usuario.getFechaRegistro().toString());
        String dniPersona = (usuario.getPersona() != null) ? usuario.getPersona().getDni() : "";
        datos.put("dni", dniPersona);
        String foto = (usuario.getFotoPerfil() != null) ? usuario.getFotoPerfil() : "/imagenes/avatar-session.jpg";
        datos.put("profilePic", foto);

        return ResponseEntity.ok(datos);
    }

    // Datos para el nombre y foto en el navbar
    @GetMapping("/navbar")
    @ResponseBody
    public ResponseEntity<UsuarioDTO> obtenerDatosNavbar(@AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(usuarioService.obtenerDatosUsuarioPorEmail(userDetails.getUsername()));
    }

    @PostMapping("/actualizar")
    @ResponseBody
    public ResponseEntity<?> actualizarPerfil(@AuthenticationPrincipal UserDetails userDetails,
                                              @RequestParam("username") String username,
                                              @RequestParam("nombrePersona") String nombrePersona,
                                              @RequestParam("apellidoPersona") String apellidoPersona,
                                              @RequestParam("dni") String dni,
                                              @RequestParam("bio") String bio,
                                              @RequestParam(value = "profilePic", required = false) MultipartFile profilePic) {
        try {
            Usuario usuario = usuarioService.buscarPorEmail(userDetails.getUsername());
            usuario.setNombreUsuario(username);
            usuario.setBio(bio);

            // 1. OBTENER O CREAR PERSONA DE FORMA SEGURA
            Persona persona = usuario.getPersona();
            if (persona == null) {
                persona = new Persona();
            }

            // Actualizamos los datos de la Persona
            persona.setNombre(nombrePersona);
            persona.setApellido(apellidoPersona);
            persona.setDni(dni);
            persona.setTelefono("Sin registrar");

            // Guardamos la Persona primero para asegurar que exista en la BD con ID válido
            persona = personaRepository.save(persona);

            // Re-vinculamos la Persona al Usuario por si no estaba asociada
            usuario.setPersona(persona);

            // 2. PROCESAR IMAGEN BASE64
            if (profilePic != null && !profilePic.isEmpty()) {
                String imagenBase64 = Base64.getEncoder().encodeToString(profilePic.getBytes());
                usuario.setFotoPerfil("data:" + profilePic.getContentType() + ";base64," + imagenBase64);
            }

            // 3. GUARDAR USUARIO
            usuarioService.actualizarPerfilDatos(usuario);

            return ResponseEntity.ok().body("{\"message\": \"Perfil actualizado con éxito\"}");
        } catch (Exception e) {
            e.printStackTrace(); // Imprime el error exacto en la consola de IntelliJ
            return ResponseEntity.internalServerError().body("{\"error\": \"" + e.getMessage() + "\"}");
        }
    }
}