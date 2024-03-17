package co.edu.uniandes.dse.recetasmundiales.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import javax.transaction.Transactional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import co.edu.uniandes.dse.recetasmundiales.entities.ComentarioEntity;
import co.edu.uniandes.dse.recetasmundiales.entities.RecetaEntity;
import co.edu.uniandes.dse.recetasmundiales.entities.UsuarioEntity;
import co.edu.uniandes.dse.recetasmundiales.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.recetasmundiales.exceptions.IllegalOperationException;
import uk.co.jemos.podam.api.PodamFactory;
import uk.co.jemos.podam.api.PodamFactoryImpl;

/**
 * Pruebas de logica de Usuario
 *
 * @author ISIS2603
 */
@ExtendWith(SpringExtension.class)
@DataJpaTest
@Transactional
@Import(UsuarioService.class)
class UsuarioServiceTest {

	@Autowired
	private UsuarioService usuarioService;

	@Autowired
	private TestEntityManager entityManager;

	private PodamFactory factory = new PodamFactoryImpl();

	private List<UsuarioEntity> usuarioList = new ArrayList<>();

	/**
	 * Configuración inicial de la prueba.
	 */
	@BeforeEach
	void setUp() {
		clearData();
		insertData();
	}

	/**
	 * Limpia las tablas que están implicadas en la prueba.
	 */
	private void clearData() {
		entityManager.getEntityManager().createQuery("delete from RecetaEntity").executeUpdate();
		entityManager.getEntityManager().createQuery("delete from UsuarioEntity").executeUpdate();
	}

	/**
	 * Inserta los datos iniciales para el correcto funcionamiento de las pruebas.
	 */
	private void insertData() {
		for (int i = 0; i < 3; i++) {
			UsuarioEntity usuarioEntity = factory.manufacturePojo(UsuarioEntity.class);
			entityManager.persist(usuarioEntity);
			usuarioList.add(usuarioEntity);
		}
	}

	/**
	 * Prueba para crear un Usuario.
	 * 
	 * @throws IllegalOperationException
	 */
	@Test
	void testCreateUsuario() throws IllegalOperationException {
		UsuarioEntity newEntity = factory.manufacturePojo(UsuarioEntity.class);

		UsuarioEntity result = usuarioService.createUser(newEntity);
		assertNotNull(result);

		UsuarioEntity entity = entityManager.find(UsuarioEntity.class, result.getId());

		assertEquals(newEntity.getId(), entity.getId());
		assertEquals(newEntity.getLogin(), entity.getLogin());
		assertEquals(newEntity.getBio(), entity.getBio());
		assertEquals(newEntity.getUrlFotoPerfil(), entity.getUrlFotoPerfil());
	}

	/**
	 * Prueba para crear un Usuario con un login en null.
	 */
	@Test
	void testCreateUserWithNullLogin() {
		assertThrows(IllegalOperationException.class, () -> {
			UsuarioEntity newEntity = factory.manufacturePojo(UsuarioEntity.class);
			newEntity.setLogin(null);
			usuarioService.createUser(newEntity);
		});
	}

	/**
	 * Prueba para crear un Usuario con un login en vacio.
	 */
	void testCreateUserWithEmptyLogin() {
		assertThrows(IllegalOperationException.class, () -> {
			UsuarioEntity newEntity = factory.manufacturePojo(UsuarioEntity.class);
			newEntity.setLogin("");
			usuarioService.createUser(newEntity);
		});
	}

	/**
	 * Prueba para crear un Usuario con el mismo login de un usuario que ya
	 * existe.
	 *
	 * @throws IllegalOperationException
	 */
	@Test
	void testCreateUserWithSameLogin() {
		assertThrows(IllegalOperationException.class, () -> {
			UsuarioEntity newEntity = factory.manufacturePojo(UsuarioEntity.class);
			newEntity.setLogin(usuarioList.get(0).getLogin());
			usuarioService.createUser(newEntity);
		});
	}

	/**
	 * Prueba para consultar la lista de Usuarios.
	 */
	@Test
	void testGetUsuarios() {
		List<UsuarioEntity> usuariosList = usuarioService.getUsuarios();
		assertEquals(usuarioList.size(), usuariosList.size());

		for (UsuarioEntity usuarioEntity : usuariosList) {
			boolean found = false;
			for (UsuarioEntity storedEntity : usuarioList) {
				if (usuarioEntity.getId().equals(storedEntity.getId())) {
					found = true;
				}
			}
			assertTrue(found);
		}
	}

	/**
	 * Prueba para consultar un Usuario.
	 */
	@Test
	void testGetUsuario() throws EntityNotFoundException {
		UsuarioEntity usuarioEntity = usuarioList.get(0);

		UsuarioEntity resultEntity = usuarioService.getUsuario(usuarioEntity.getId());
		assertNotNull(resultEntity);

		assertEquals(usuarioEntity.getId(), resultEntity.getId());
		assertEquals(usuarioEntity.getLogin(), resultEntity.getLogin());
		assertEquals(usuarioEntity.getBio(), resultEntity.getBio());
		assertEquals(usuarioEntity.getUrlFotoPerfil(), resultEntity.getUrlFotoPerfil());
	}

	/**
	 * Prueba para consultar un Usuario que no existe.
	 */
	@Test
	void testGetInvalidUsuario() {
		assertThrows(EntityNotFoundException.class, () -> {
			usuarioService.getUsuario(0L);
		});
	}

	/**
	 * Prueba para actualizar un Usuario.
	 */
	@Test
	void testUpdateUsuario() throws EntityNotFoundException {
		UsuarioEntity usuarioEntity = usuarioList.get(0);
		UsuarioEntity pojoEntity = factory.manufacturePojo(UsuarioEntity.class);

		pojoEntity.setId(usuarioEntity.getId());

		usuarioService.updateUsuario(usuarioEntity.getId(), pojoEntity);

		UsuarioEntity response = entityManager.find(UsuarioEntity.class, usuarioEntity.getId());

		assertEquals(pojoEntity.getId(), response.getId());
		assertEquals(pojoEntity.getLogin(), response.getLogin());
		assertEquals(pojoEntity.getBio(), response.getBio());
		assertEquals(pojoEntity.getUrlFotoPerfil(), response.getUrlFotoPerfil());
	}

	/**
	 * Prueba para actualizar un Usuario que no existe.
	 */
	@Test
	void testUpdateInvalidUsuario() {
		assertThrows(EntityNotFoundException.class, () -> {
			UsuarioEntity pojoEntity = factory.manufacturePojo(UsuarioEntity.class);
			usuarioService.updateUsuario(0L, pojoEntity);
		});
	}

	/**
	 * Prueba para eliminar un Usuario
	 *
	 */
	@Test
	void testDeleteUsuario() throws EntityNotFoundException, IllegalOperationException {
		UsuarioEntity usuarioEntity = usuarioList.get(0);
		usuarioService.deleteUsuario(usuarioEntity.getId());
		UsuarioEntity deleted = entityManager.find(UsuarioEntity.class, usuarioEntity.getId());
		assertNull(deleted);
	}

	/**
	 * Prueba para eliminar un Usuario que no existe
	 *
	 */
	@Test
	void testDeleteInvalidUsuario() {
		assertThrows(EntityNotFoundException.class, () -> {
			usuarioService.deleteUsuario(0L);
		});
	}

	/**
	 * Prueba para eliminar un Usuario que tiene una receta asociada
	 *
	 */
	@Test
	void testDeleteUserWithAssociatedRecipes() {
		UsuarioEntity usuarioWithRecipe = usuarioList.get(0);

		RecetaEntity receta = factory.manufacturePojo(RecetaEntity.class);
		receta.setUsuario(usuarioWithRecipe);
		entityManager.persist(receta);

		entityManager.refresh(usuarioWithRecipe);

		assertThrows(IllegalOperationException.class, () -> {
			usuarioService.deleteUsuario(usuarioWithRecipe.getId());
		}, "Unable to delete the usuario because he/she has associated recetas");
	}

	/**
	 * Prueba para eliminar un Usuario que tiene un comentario asociado
	 *
	 */

	@Test
	void testDeleteUserWithAssociatedComments() {
		UsuarioEntity usuarioWithComments = factory.manufacturePojo(UsuarioEntity.class);
		entityManager.persist(usuarioWithComments);

		ComentarioEntity comentario = factory.manufacturePojo(ComentarioEntity.class);
		comentario.setUsuario(usuarioWithComments);
		entityManager.persist(comentario);

		usuarioWithComments.getComentarios().add(comentario);
		entityManager.persist(usuarioWithComments);

		assertThrows(IllegalOperationException.class, () -> {
			usuarioService.deleteUsuario(usuarioWithComments.getId());
		}, "Unable to delete the usuario because he/she has associated comentarios");
	}

}
