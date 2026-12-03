package com.Proyectochacras.FoodOrganic.service;

import com.Proyectochacras.FoodOrganic.models.*;
import com.Proyectochacras.FoodOrganic.repositories.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Collections;
import java.util.List;

@Service
public class ChacraService {

    @Autowired
    private ChacraRepository chacraRepository;

    @Autowired
    private ProductorRepository productorRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private HistorialAuditoriaService auditoriaService;

    @Autowired
    private AuditoriaChacraRepository auditoriaChacraRepository;

    public void pausarChacra(Long idChacra, String emailAdmin) {
        Chacra chacra = chacraRepository.findById(idChacra).orElse(null);

        if (chacra != null) {
            chacra.setEstadoChacra(EstadoChacra.INACTIVO);
            chacraRepository.save(chacra);

            auditoriaService.registrarAccion(
                    "MODIFICACION",
                    "El administrador pausó la publicación de la chacra: " + chacra.getNombre(),
                    "Chacra",
                    chacra.getId(),
                    emailAdmin
            );
        }
    }

    @Transactional
    public void crearChacraUsuario(String email, Chacra chacra) throws Exception {

        // 1. Buscamos al usuario autenticado
        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new Exception("Usuario no encontrado"));

        // 2. Verificamos DNI completo
        Persona persona = usuario.getPersona();
        if (persona == null || persona.getDni().startsWith("PENDIENTE") || persona.getDni().isEmpty()) {
            throw new RuntimeException("Debes completar tu DNI y tus datos personales en la sección 'Mi Perfil' antes de registrar una chacra.");
        }

        // 3. Verificamos si ya tiene perfil de productor; si no, lo creamos
        Productor productor = usuario.getProductor();
        if (productor == null) {
            productor = new Productor();
            productor.setDireccion(chacra.getUbicacion());

            String nombreParaMostrar = (usuario.getPersona() != null)
                    ? usuario.getPersona().getNombreCompleto()
                    : usuario.getNombreUsuario();

            productor.setDescripcion("Perfil comercial de: " + nombreParaMostrar);
            productor.setUsuario(usuario);
            productor = productorRepository.save(productor);

            usuario.setProductor(productor);
            usuario.setRole(Rol.PRODUCTOR);
            usuarioRepository.save(usuario);

            // Actualizar sesión activa de Spring Security (Evita Error 403 al instante)
            Authentication authActual = SecurityContextHolder.getContext().getAuthentication();
            if (authActual != null) {
                SimpleGrantedAuthority nuevoRol = new SimpleGrantedAuthority("ROLE_PRODUCTOR");
                Authentication nuevaAuth = new UsernamePasswordAuthenticationToken(
                        authActual.getPrincipal(),
                        authActual.getCredentials(),
                        Collections.singletonList(nuevoRol)
                );
                SecurityContextHolder.getContext().setAuthentication(nuevaAuth);
            }
        }

        // =========================================================================
        // VALIDACIONES DE UNICIDAD (SIEMPRE SE EJECUTAN, EXISTA O NO EL PRODUCTOR)
        // =========================================================================
        if (productor.getChacras() != null && !productor.getChacras().isEmpty()) {
            throw new RuntimeException("Ya tenés una chacra publicada ('" + productor.getChacras().get(0).getNombre() + "'). Podés editar sus datos desde 'Panel de Productor -> Mi Chacra'.");
        }

        String nombreLimpio = chacra.getNombre().trim().replaceAll("\\s+", " ");
        if (chacraRepository.existsByNombreIgnoreCase(nombreLimpio)) {
            throw new RuntimeException("Ya existe una chacra registrada con el nombre '" + nombreLimpio + "'.");
        }
        chacra.setNombre(nombreLimpio);

        // 4. Asociamos la chacra al productor
        chacra.setProductor(productor);

        // 5. Estado inicial
        if (chacra.getEstadoChacra() == null) {
            chacra.setEstadoChacra(EstadoChacra.DISPONIBLE);
        }

        // 6. Guardamos la chacra
        chacraRepository.save(chacra);
    }

    public List<Chacra> obtenerChacrasActivas() {
        return chacraRepository.findByEstadoChacraNot(EstadoChacra.INACTIVO);
    }

    public List<Chacra> obtenerTodasLasChacras() {
        return chacraRepository.findAll();
    }

    public Chacra obtenerPorId(Long id) {
        return chacraRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Chacra no encontrada"));
    }

    public Chacra modificarChacra(Long id, Chacra nuevaData) {
        return chacraRepository.findById(id)
                .map(chacra -> {
                    chacra.setNombre(nuevaData.getNombre());
                    chacra.setDescripcion(nuevaData.getDescripcion());
                    chacra.setUbicacion(nuevaData.getUbicacion());
                    chacra.setEstadoChacra(nuevaData.getEstadoChacra());
                    chacra.setTelefono(nuevaData.getTelefono());
                    if (nuevaData.getImagenPrincipal() != null && !nuevaData.getImagenPrincipal().isBlank()) {
                        chacra.setImagenPrincipal(nuevaData.getImagenPrincipal());
                    }
                    return chacraRepository.save(chacra);
                })
                .orElse(null);
    }

    public boolean eliminarChacra(Long id) {
        return chacraRepository.findById(id)
                .map(chacra -> {
                    chacra.setEstadoChacra(EstadoChacra.INACTIVO);
                    chacraRepository.save(chacra);
                    return true;
                })
                .orElse(false);
    }

    public void modificarChacraConAuditoria(Long id, Chacra chacraForm, String usuarioEmail) {
        Chacra chacraActual = chacraRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Chacra no encontrada"));

        String estadoAnterior = chacraActual.getEstadoChacra() != null ? chacraActual.getEstadoChacra().name() : "DESCONOCIDO";
        String estadoNuevo = chacraForm.getEstadoChacra() != null ? chacraForm.getEstadoChacra().name() : estadoAnterior;

        String nombreAnterior = chacraActual.getNombre();
        String nombreNuevo = chacraForm.getNombre().trim();

        // Actualizamos los datos
        chacraActual.setNombre(nombreNuevo);
        chacraActual.setDescripcion(chacraForm.getDescripcion());
        chacraActual.setUbicacion(chacraForm.getUbicacion());
        chacraActual.setEstadoChacra(chacraForm.getEstadoChacra());
        chacraActual.setTelefono(chacraForm.getTelefono());

        // Protegemos la imagen: solo se pisa si el usuario seleccionó una nueva foto
        if (chacraForm.getImagenPrincipal() != null && !chacraForm.getImagenPrincipal().isBlank()) {
            chacraActual.setImagenPrincipal(chacraForm.getImagenPrincipal());
        }

        chacraRepository.save(chacraActual);

        // Registramos en la auditoría cualquier actualización realizada
        String detalle = "Se modificó la chacra '" + nombreAnterior + "'. Título: [" + nombreAnterior + " ➔ " + nombreNuevo + "], Estado: [" + estadoAnterior + " ➔ " + estadoNuevo + "], Ubicación: " + chacraForm.getUbicacion();

        auditoriaService.registrarAccion(
                "MODIFICACION",
                detalle,
                "Chacra",
                chacraActual.getId(),
                usuarioEmail
        );
    }
}