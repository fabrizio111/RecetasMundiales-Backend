package co.edu.uniandes.dse.recetasmundiales.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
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

import co.edu.uniandes.dse.recetasmundiales.entities.RecetaEntity;
import co.edu.uniandes.dse.recetasmundiales.entities.UsuarioEntity;
import co.edu.uniandes.dse.recetasmundiales.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.recetasmundiales.exceptions.IllegalOperationException;
import uk.co.jemos.podam.api.PodamFactory;
import uk.co.jemos.podam.api.PodamFactoryImpl;

/**
 * Pruebas de logica de la relacion Usuario - Receta
 *
 * @author ISIS2603
 */

@ExtendWith(SpringExtension.class)
@DataJpaTest
@Transactional
@Import({ UsuarioRecetaService.class, RecetaService.class })

public class UsuarioRecetaServiceTest {
    @Autowired
	private UsuarioRecetaService usuarioRecetaService;

	@Autowired
	private TestEntityManager entityManager;

	private PodamFactory factory = new PodamFactoryImpl();

	private UsuarioEntity usuario = new UsuarioEntity();
	private List<RecetaEntity> recetaList = new ArrayList<>();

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
		entityManager.getEntityManager().createQuery("delete from UsuarioEntity").executeUpdate();
		entityManager.getEntityManager().createQuery("delete from RecetaEntity").executeUpdate();
	}

	/**
	 * Inserta los datos iniciales para el correcto funcionamiento de las pruebas.
	 */
	private void insertData() {

		usuario = factory.manufacturePojo(UsuarioEntity.class);
		entityManager.persist(usuario);

		for (int i = 0; i < 3; i++) {
			RecetaEntity entity = factory.manufacturePojo(RecetaEntity.class);
			entity.setUsuario(usuario);
			entityManager.persist(entity);
			recetaList.add(entity);
			usuario.getRecetas().add(entity);
		}
	}

	

	/**
	 * Prueba para consultar la lista de recetas de un usuario.
	 */
	@Test
	void testGetRecetas() throws EntityNotFoundException {
		List<RecetaEntity> recetaEntities = usuarioRecetaService.getRecetas(usuario.getId());

		assertEquals(recetaList.size(), recetaEntities.size());

		for (int i = 0; i < recetaList.size(); i++) {
			assertTrue(recetaEntities.contains(recetaList.get(0)));
		}
	}

	/**
	 * Prueba para consultar la lista de recetas de un usuario que no existe.
	 */
	@Test
	void testGetBooksInvalidUsuario() {
		assertThrows(EntityNotFoundException.class, () -> {
			usuarioRecetaService.getRecetas(0L);
		});
	}

	/**
	 * Prueba para consultar una receta de un usuario.
	 *
	 * @throws throws EntityNotFoundException, IllegalOperationException
	 */
	@Test
	void testGetReceta() throws EntityNotFoundException, IllegalOperationException {
		RecetaEntity recetaEntity = recetaList.get(0);
		RecetaEntity receta = usuarioRecetaService.getReceta(usuario.getId(), recetaEntity.getId());
		assertNotNull(receta);

		assertEquals(recetaEntity.getId(), receta.getId());
		assertEquals(recetaEntity.getNombre(), receta.getNombre());
		assertEquals(recetaEntity.getDescripcion(), receta.getDescripcion());
		assertEquals(recetaEntity.getProcesoPreparacion(), receta.getProcesoPreparacion());
		assertEquals(recetaEntity.getUrlVideo(), receta.getUrlVideo());
	}

	/**
	 * Prueba para consultar un receta de un usuario que no existe.
	 *
	 * @throws throws EntityNotFoundException, IllegalOperationException
	 */
	@Test
	void testGetBookInvalidUsuario() {
		assertThrows(EntityNotFoundException.class, () -> {
			RecetaEntity recetaEntity = recetaList.get(0);
			usuarioRecetaService.getReceta(0L, recetaEntity.getId());
		});
	}

	/**
	 * Prueba para consultar una receta que no existe de un usuario.
	 *
	 * @throws throws EntityNotFoundException, IllegalOperationException
	 */
	@Test
	void testGetInvalidReceta() {
		assertThrows(EntityNotFoundException.class, () -> {
			usuarioRecetaService.getReceta(usuario.getId(), 0L);
		});
	}

	/**
	 * Prueba para consultar una receta que no está asociado a un usuario.
	 *
	 * @throws throws EntityNotFoundException, IllegalOperationException
	 */
	@Test
	void testGetRecetaNotAssociatedUsuario() {
		assertThrows(IllegalOperationException.class, () -> {
			UsuarioEntity usuarioEntity = factory.manufacturePojo(UsuarioEntity.class);
			entityManager.persist(usuarioEntity);

			RecetaEntity recetaEntity = factory.manufacturePojo(RecetaEntity.class);
			entityManager.persist(recetaEntity);

			usuarioRecetaService.getReceta(usuarioEntity.getId(), recetaEntity.getId());
		});
	}

	/**
	 * Prueba para consultar una receta que no está asociada a ningún usuario.
	 */
	@Test
	void testGetRecetaNotAssociatedToAnyUsuario() {
		RecetaEntity recetaSinUsuario = factory.manufacturePojo(RecetaEntity.class);
		recetaSinUsuario.setUsuario(null);
		entityManager.persist(recetaSinUsuario);

		UsuarioEntity usuarioParaPrueba = factory.manufacturePojo(UsuarioEntity.class);
		entityManager.persist(usuarioParaPrueba);

		assertThrows(IllegalOperationException.class, () -> {
			usuarioRecetaService.getReceta(usuarioParaPrueba.getId(), recetaSinUsuario.getId());
		}, "The recipe is not associated to the user");
	}

	@Test
	void testGetRecetaNotAssociatedToUsuario() {
		UsuarioEntity newUsuario = factory.manufacturePojo(UsuarioEntity.class);
		entityManager.persist(newUsuario);

		RecetaEntity recetaEntity = recetaList.get(0);
		recetaEntity.setUsuario(null);entityManager.persist(recetaEntity);

		assertThrows(IllegalOperationException.class, () -> {
			usuarioRecetaService.getReceta(newUsuario.getId(), recetaEntity.getId());
		}, "The recipe is not associated to the user");

		UsuarioEntity otroUsuario = factory.manufacturePojo(UsuarioEntity.class);
		entityManager.persist(otroUsuario);
		recetaEntity.setUsuario(otroUsuario); 
		entityManager.persist(recetaEntity);

		assertThrows(IllegalOperationException.class, () -> {
			usuarioRecetaService.getReceta(newUsuario.getId(), recetaEntity.getId());
		}, "The recipe is not associated to the user");
	}


    
}
