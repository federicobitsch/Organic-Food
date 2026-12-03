package com.Proyectochacras.FoodOrganic;

import com.Proyectochacras.FoodOrganic.models.*;
import com.Proyectochacras.FoodOrganic.repositories.*;
import com.Proyectochacras.FoodOrganic.service.HistorialAuditoriaService;
import com.Proyectochacras.FoodOrganic.service.UsuarioService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.time.LocalDate;
import java.time.LocalDateTime;

@SpringBootApplication(scanBasePackages = "com.Proyectochacras.FoodOrganic")
public class FoodOrganicApplication implements CommandLineRunner {

	@Autowired private UsuarioService usuarioService;
	@Autowired private UsuarioRepository usuarioRepository;
	@Autowired private ChacraRepository chacraRepository;
	@Autowired private ProductoRepository productoRepository;
	@Autowired private BlogRepository blogRepository;
	@Autowired private EventoRepository eventoRepository;
	@Autowired private CertificacionRepository certificacionRepository;
	@Autowired private ChacraCertificacionRepository chacraCertificacionRepository;
	@Autowired private ComentarioRepository comentarioRepository;
	@Autowired private InscripcionEventoRepository inscripcionEventoRepository;
	@Autowired private HistorialAuditoriaService auditoriaService;
	@Autowired private AuditoriaChacraRepository auditoriaChacraRepository;

	public static void main(String[] args) {
		SpringApplication.run(FoodOrganicApplication.class, args);
	}

	@Override
	public void run(String... args) throws Exception {

		// ==========================================================
		// 1. ADMINISTRADOR DEL SISTEMA (usuarios + personas)
		// ==========================================================
		// ==========================================================
// 1. ADMINISTRADOR DEL SISTEMA (usuarios + personas + productor base)
// ==========================================================
		Usuario admin = usuarioRepository.findByEmail("admin@admin.com").orElse(null);
		if (admin == null) {
			try {
				admin = new Usuario();
				admin.setNombreUsuario("Administrador");
				admin.setEmail("admin@admin.com");
				admin.setPassword("admin123");
				admin.setRole(Rol.ADMINISTRADOR);
				admin.setFotoPerfil("/imagenes/avatar-session.jpg");
				admin.setBio("Administrador general de la plataforma Organic Food.");
				admin.setActivo(true);

				Persona personaAdmin = new Persona();
				personaAdmin.setNombre("Admin");
				personaAdmin.setApellido("Sistema");
				personaAdmin.setDni("10000000");
				personaAdmin.setTelefono("2964000000");
				admin.setPersona(personaAdmin);

				// Creamos su perfil base para que productor_id nunca quede NULL en MySQL
				Productor productorAdmin = new Productor();
				productorAdmin.setDireccion("Río Grande, Tierra del Fuego (Administración)");
				productorAdmin.setDescripcion("Perfil institucional de administración del sistema.");
				productorAdmin.setUsuario(admin);
				admin.setProductor(productorAdmin);

				usuarioService.saveUsuario(admin);
				System.out.println("****** 1. ADMINISTRADOR, PERSONA Y PRODUCTOR BASE CREADOS ******");
			} catch (Exception e) {
				System.out.println("Error al crear administrador: " + e.getMessage());
			}
		}


		// ==========================================================
		// 2. PRODUCTOR, PERSONA, CHACRA Y PRODUCTOS
		// ==========================================================
		Usuario userProductor = usuarioRepository.findByEmail("productor1@correo.com").orElse(null);
		Chacra chacra = null;
		Productor perfilProductor = null;

		if (userProductor == null) {
			try {
				userProductor = new Usuario();
				userProductor.setNombreUsuario("Juan Productor");
				userProductor.setEmail("productor1@correo.com");
				userProductor.setPassword("1234");
				userProductor.setRole(Rol.PRODUCTOR);
				userProductor.setFotoPerfil("/imagenes/avatar-session.jpg");
				userProductor.setBio("Productor local de Río Grande.");
				userProductor.setActivo(true);

				Persona personaProd = new Persona();
				personaProd.setNombre("Juan");
				personaProd.setApellido("Bitsch");
				personaProd.setDni("38123456");
				personaProd.setTelefono("2964123456");
				userProductor.setPersona(personaProd);

				perfilProductor = new Productor();
				perfilProductor.setDireccion("Ruta 3, Río Grande");
				perfilProductor.setDescripcion("Productor de productos orgánicos locales.");
				perfilProductor.setUsuario(userProductor);
				userProductor.setProductor(perfilProductor);

				usuarioService.saveUsuario(userProductor);
				userProductor = usuarioRepository.findByEmail("productor1@correo.com").orElse(null);
				perfilProductor = userProductor.getProductor();

				chacra = new Chacra();
				chacra.setNombre("Chacra Bitsch");
				chacra.setDescripcion("Verduras y hortalizas frescas producidas en Tierra del Fuego.");
				chacra.setUbicacion("Río Grande, Tierra del Fuego");
				chacra.setTelefono("2964123456");
				chacra.setImagenPrincipal("/imagenes/index-organic.jpg");
				chacra.setEstadoChacra(EstadoChacra.DISPONIBLE);
				chacra.setProductor(perfilProductor);
				chacra = chacraRepository.save(chacra);

				Producto prod1 = new Producto();
				prod1.setNombre("Lechuga Orgánica (Planta)");
				prod1.setDescripcion("Cosechada diariamente en invernadero local.");
				prod1.setPrecio(1500.0);
				prod1.setStockDisponible(20);
				prod1.setActivo(true);
				prod1.setChacra(chacra);

				Producto prod2 = new Producto();
				prod2.setNombre("Tomate Cherry (Kg)");
				prod2.setDescripcion("Cultivo sin pesticidas ni químicos.");
				prod2.setPrecio(3200.0);
				prod2.setStockDisponible(10);
				prod2.setActivo(true);
				prod2.setChacra(chacra);

				productoRepository.save(prod1);
				productoRepository.save(prod2);

				System.out.println("****** 2. PRODUCTOR, CHACRA Y PRODUCTOS CREADOS ******");
			} catch (Exception e) {
				System.out.println("Error al crear productor: " + e.getMessage());
			}
		}

		// ==========================================================
		// 3. CERTIFICACION Y CHACRA_CERTIFICACION (CERO NULL)
		// ==========================================================
		if (chacra != null && certificacionRepository.count() == 0) {
			Certificacion cert = new Certificacion();
			cert.setNombreCert("Sello Orgánico Fueguino");
			cert.setEntidadEmisora("Agencia de Desarrollo Local Río Grande");
			cert.setActivo(true);
			cert = certificacionRepository.save(cert);

			ChacraCertificacion cc = new ChacraCertificacion();
			cc.setChacra(chacra);
			cc.setCertificacion(cert);
			cc.setFechaOtorgamiento(LocalDate.now().minusMonths(1));
			cc.setFechaVencimiento(LocalDate.now().plusYears(1));
			cc.setNumeroCertificado("CERT-RG-2026-001");
			cc.setActivo(true);
			chacraCertificacionRepository.save(cc);
			System.out.println("****** 3. CERTIFICACION VINCULADA A CHACRA ******");
		}

		// ==========================================================
		// 4. BLOGS Y COMENTARIOS
		// ==========================================================
		if (admin != null && blogRepository.count() == 0) {
			Blog blogNutricion = new Blog();
			blogNutricion.setTitulo("Beneficios de la Nutrición Orgánica");
			blogNutricion.setContenido("Los productos orgánicos permiten promover una alimentación saludable y fortalecer la producción local.");
			blogNutricion.setImagenUrl("/imagenes/index-organic.jpg");
			blogNutricion.setAutor(admin);
			blogNutricion.setActivo(true);
			blogNutricion = blogRepository.save(blogNutricion);

			Blog blogProduccion = new Blog();
			blogProduccion.setTitulo("Producción local");
			blogProduccion.setContenido("Río Grande cuenta con productores comprometidos con la producción local. Conocer el origen de los alimentos fortalece el vínculo entre productores y consumidores.");
			blogProduccion.setImagenUrl("/imagenes/comida-organica-3.jpg");
			blogProduccion.setAutor(admin);
			blogProduccion.setActivo(true);
			blogRepository.save(blogProduccion);

			if (userProductor != null && comentarioRepository.count() == 0) {
				Comentario comentario = new Comentario();
				comentario.setTexto("Excelente iniciativa para apoyar a los productores de nuestra ciudad.");
				comentario.setFechaComentario(LocalDateTime.now());
				comentario.setBlog(blogNutricion);
				comentario.setUsuario(userProductor);
				comentarioRepository.save(comentario);
			}
			System.out.println("****** 4. BLOGS Y COMENTARIO CREADOS ******");
		}
// ==========================================================
		// 5. EVENTOS Y INSCRIPCIONES_EVENTO (CERO NULL)
		// ==========================================================
		if (admin != null && eventoRepository.count() == 0) {
			Blog blogFeria = new Blog();
			blogFeria.setTitulo("Feria de Productores Locales");
			blogFeria.setContenido("Se realizará una feria destinada a productores locales de Río Grande. Los productores registrados en Organic Food podrán solicitar su inscripción al evento.");
			blogFeria.setImagenUrl("/imagenes/index-organic.jpg");
			blogFeria.setAutor(admin);
			blogFeria.setActivo(true);
			blogFeria = blogRepository.save(blogFeria);

			Evento feria = new Evento();
			feria.setTitulo("Feria de Productores Locales 2026");
			feria.setBlog(blogFeria);
			feria.setFechaInicio(LocalDateTime.now().plusDays(7));
			feria.setFechaFin(LocalDateTime.now().plusDays(7).plusHours(6));
			feria.setFechaLimiteInscripcion(LocalDateTime.now().plusDays(5));
			feria.setUbicacion("Río Grande, Tierra del Fuego");
			feria.setCupoMaximo(30);
			feria.setEstado(EstadoEvento.INSCRIPCION_ABIERTA);
			feria = eventoRepository.save(feria);

			if (perfilProductor != null && inscripcionEventoRepository.count() == 0) {
				InscripcionEvento insc = new InscripcionEvento();
				insc.setEvento(feria);
				insc.setProductor(perfilProductor);
				insc.setFechaInscripcion(LocalDateTime.now());
				insc.setEstado(EstadoInscripcion.values()[0]);
				inscripcionEventoRepository.save(insc);
			}
			System.out.println("****** 5. FERIA E INSCRIPCIÓN DE PRODUCTOR CREADAS ******");
		}

		// ==========================================================
		// 6. AUDITORÍAS INICIALES (historial_auditoria + auditoria_chacras)
		// ==========================================================
		if (chacra != null && admin != null) {
			auditoriaService.registrarAccion(
					"ALTA",
					"Alta inicial de Chacra verificada en el sistema: " + chacra.getNombre(),
					"Chacra",
					chacra.getId(),
					admin.getEmail()
			);

			if (auditoriaChacraRepository.count() == 0) {
				AuditoriaChacra audChacra = new AuditoriaChacra(
						"ALTA",
						"Chacra",
						"Habilitación inicial de establecimiento orgánico en plataforma.",
						admin.getEmail(),
						chacra.getId(),
						"SIN_REGISTRO",
						"DISPONIBLE"
				);
				auditoriaChacraRepository.save(audChacra);
			}
			System.out.println("****** 6. REGISTROS DE AUDITORÍA CREADOS ******");
		}
	}
}