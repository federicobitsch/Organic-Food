package com.Proyectochacras.FoodOrganic;

import com.Proyectochacras.FoodOrganic.models.*;
import com.Proyectochacras.FoodOrganic.repositories.BlogRepository;
import com.Proyectochacras.FoodOrganic.repositories.ChacraRepository;
import com.Proyectochacras.FoodOrganic.repositories.EventoRepository;
import com.Proyectochacras.FoodOrganic.repositories.PersonaRepository;
import com.Proyectochacras.FoodOrganic.repositories.UsuarioRepository;
import com.Proyectochacras.FoodOrganic.service.UsuarioService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.time.LocalDateTime;

@SpringBootApplication(scanBasePackages = "com.Proyectochacras.FoodOrganic")
public class FoodOrganicApplication implements CommandLineRunner {

	@Autowired
	private UsuarioService usuarioService;

	@Autowired
	private UsuarioRepository usuarioRepository;

	@Autowired
	private PersonaRepository personaRepository;

	@Autowired
	private ChacraRepository chacraRepository;

	@Autowired
	private BlogRepository blogRepository;

	@Autowired
	private EventoRepository eventoRepository;


	public static void main(String[] args) {
		SpringApplication.run(FoodOrganicApplication.class, args);
	}


	@Override
	public void run(String... args) throws Exception {

		// ==========================================================
		// 1. ADMINISTRADOR DEL SISTEMA
		// ==========================================================

		if (usuarioRepository.findByEmail("admin@admin.com").isEmpty()) {

			try {

				// ------------------------------------------
				// PERSONA DEL ADMINISTRADOR
				// ------------------------------------------

				Persona personaAdmin = new Persona();

				personaAdmin.setNombre("Administrador");
				personaAdmin.setApellido("Organic Food");
				personaAdmin.setDni("00000001");
				personaAdmin.setTelefono("2964000001");

				personaRepository.save(personaAdmin);


				// ------------------------------------------
				// USUARIO ADMINISTRADOR
				// ------------------------------------------

				Usuario admin = new Usuario();

				admin.setPersona(personaAdmin);

				admin.setNombreUsuario("Administrador");

				admin.setEmail("admin@admin.com");

				admin.setPassword("admin123");

				admin.setRole(Rol.ADMINISTRADOR);

				admin.setFotoPerfil("/imagenes/avatar-session.jpg");

				admin.setBio(
						"Administrador general de la plataforma Organic Food."
				);

				admin.setActivo(true);

				usuarioService.saveUsuario(admin);


				System.out.println(
						"****** ADMINISTRADOR CREADO CON ÉXITO ******"
				);

			} catch (Exception e) {

				System.out.println(
						"Error al crear administrador: "
								+ e.getMessage()
				);
			}
		}


		// ==========================================================
		// 2. PRODUCTOR DE PRUEBA
		// ==========================================================

		if (usuarioRepository
				.findByEmail("productor1@correo.com")
				.isEmpty()) {

			try {

				// ------------------------------------------
				// PERSONA
				// ------------------------------------------

				Persona personaProductor = new Persona();

				personaProductor.setNombre("Juan");
				personaProductor.setApellido("Productor");
				personaProductor.setDni("00000002");
				personaProductor.setTelefono("2964123456");

				personaRepository.save(personaProductor);


				// ------------------------------------------
				// USUARIO
				// ------------------------------------------

				Usuario userProductor = new Usuario();

				userProductor.setPersona(personaProductor);

				userProductor.setNombreUsuario("Juan Productor");

				userProductor.setEmail(
						"productor1@correo.com"
				);

				userProductor.setPassword("1234");

				userProductor.setRole(Rol.PRODUCTOR);

				userProductor.setFotoPerfil("");

				userProductor.setBio(
						"Productor local de Río Grande."
				);

				userProductor.setActivo(true);


				// ------------------------------------------
				// PERFIL PRODUCTOR
				// ------------------------------------------

				Productor perfilProductor =
						new Productor();

				perfilProductor.setDireccion(
						"Ruta 3, Río Grande"
				);

				perfilProductor.setDescripcion(
						"Productor de productos orgánicos locales."
				);


				// ------------------------------------------
				// RELACIÓN USUARIO <-> PRODUCTOR
				// ------------------------------------------

				perfilProductor.setUsuario(
						userProductor
				);

				userProductor.setProductor(
						perfilProductor
				);


				// UsuarioService guarda usuario
				// y Productor mediante cascade
				usuarioService.saveUsuario(
						userProductor
				);


				// ------------------------------------------
				// CHACRA DEL PRODUCTOR
				// ------------------------------------------

				Chacra chacra = new Chacra();

				chacra.setNombre(
						"Chacra Bitsch"
				);

				chacra.setDescripcion(
						"Verduras y hortalizas frescas "
								+ "producidas en Tierra del Fuego."
				);

				chacra.setUbicacion(
						"Río Grande, Tierra del Fuego"
				);

				chacra.setImagenPrincipal("");

				chacra.setEstadoChacra(
						EstadoChacra.DISPONIBLE
				);

				chacra.setProductor(
						userProductor.getProductor()
				);

				chacraRepository.save(chacra);


				System.out.println(
						"****** PRODUCTOR Y CHACRA CREADOS ******"
				);

			} catch (Exception e) {

				System.out.println(
						"Error al crear productor: "
								+ e.getMessage()
				);
			}
		}


		// ==========================================================
		// 3. BLOGS INICIALES
		// ==========================================================

		Usuario admin = usuarioRepository
				.findByEmail("admin@admin.com")
				.orElse(null);


		if (admin != null && blogRepository.count() == 0) {

			// ------------------------------------------
			// BLOG INFORMATIVO
			// ------------------------------------------

			Blog blogNutricion = new Blog();

			blogNutricion.setTitulo(
					"Beneficios de la Nutrición Orgánica"
			);

			blogNutricion.setContenido(
					"Los productos orgánicos permiten "
							+ "promover una alimentación saludable "
							+ "y fortalecer la producción local."
			);

			blogNutricion.setImagenUrl(
					"/imagenes/index-organic.jpg"
			);

			blogNutricion.setAutor(admin);

			blogNutricion.setActivo(true);


			// ------------------------------------------
			// BLOG PRODUCCIÓN LOCAL
			// ------------------------------------------

			Blog blogProduccion = new Blog();

			blogProduccion.setTitulo(
					"Producción local"
			);

			blogProduccion.setContenido(
					"Río Grande cuenta con productores "
							+ "comprometidos con la producción local. "
							+ "Conocer el origen de los alimentos "
							+ "fortalece el vínculo entre productores "
							+ "y consumidores."
			);

			blogProduccion.setImagenUrl(
					"/imagenes/comida-organica-3.jpg"
			);

			blogProduccion.setAutor(admin);

			blogProduccion.setActivo(true);


			blogRepository.save(blogNutricion);
			blogRepository.save(blogProduccion);


			System.out.println(
					"****** BLOGS INICIALES CREADOS ******"
			);
		}


		// ==========================================================
		// 4. BLOG + EVENTO / FERIA DE PRODUCTORES
		// ==========================================================

		if (admin != null && eventoRepository.count() == 0) {

			// ------------------------------------------
			// PUBLICACIÓN DEL BLOG
			// ------------------------------------------

			Blog blogFeria = new Blog();

			blogFeria.setTitulo(
					"Feria de Productores Locales"
			);

			blogFeria.setContenido(
					"Se realizará una feria destinada a "
							+ "productores locales de Río Grande. "
							+ "Los productores registrados en Organic Food "
							+ "podrán solicitar su inscripción al evento."
			);

			blogFeria.setImagenUrl(
					"/imagenes/index-organic.jpg"
			);

			blogFeria.setAutor(admin);

			blogFeria.setActivo(true);


			blogFeria = blogRepository.save(blogFeria);


			// ------------------------------------------
			// EVENTO ASOCIADO AL BLOG
			// ------------------------------------------

			Evento feria = new Evento();

			feria.setBlog(blogFeria);

			feria.setFechaInicio(
					LocalDateTime.now().plusDays(7)
			);

			feria.setFechaLimiteInscripcion(
					LocalDateTime.now().plusDays(5)
			);

			feria.setUbicacion(
					"Río Grande, Tierra del Fuego"
			);

			feria.setCupoMaximo(30);

			feria.setEstado(
					EstadoEvento.INSCRIPCION_ABIERTA
			);


			eventoRepository.save(feria);


			System.out.println(
					"****** FERIA DE PRODUCTORES CREADA ******"
			);
		}
	}
}