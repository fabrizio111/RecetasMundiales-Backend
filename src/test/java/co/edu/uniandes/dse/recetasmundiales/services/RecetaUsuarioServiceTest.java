package co.edu.uniandes.dse.recetasmundiales.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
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

import co.edu.uniandes.dse.recetasmundiales.entities.RecetaEntity;
import co.edu.uniandes.dse.recetasmundiales.entities.UsuarioEntity;
import co.edu.uniandes.dse.recetasmundiales.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.recetasmundiales.exceptions.IllegalOperationException;
import uk.co.jemos.podam.api.PodamFactory;
import uk.co.jemos.podam.api.PodamFactoryImpl;

/**
 * Pruebas de logica de la relacion Receta - Usuario
 *
 * @author ISIS2603
 */
@ExtendWith(SpringExtension.class)
@DataJpaTest
@Transactional
@Import(RecetaUsuarioService.class)
class RecetaUsuarioServiceTest {
	
	@Autowired
	private RecetaUsuarioService recetaUsuarioService;
	
	@Autowired
    private TestEntityManager entityManager;


	private PodamFactory factory = new PodamFactoryImpl();

	private UsuarioEntity usuario = new UsuarioEntity();
    private RecetaEntity receta = new RecetaEntity();
	private List<RecetaEntity> recetaList = new ArrayList<>();

	

	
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

        receta = factory.manufacturePojo(RecetaEntity.class);
        entityManager.persist(receta);

		for (int i = 0; i < 3; i++) {
			RecetaEntity entity = factory.manufacturePojo(RecetaEntity.class);
			entity.setUsuario(usuario);
			entityManager.persist(entity);
			recetaList.add(entity);
			usuario.getRecetas().add(entity);
		}
	}

	/**
	 * Prueba para asociar un usuario a una receta.
	 *
	 */
	@Test
	void testAddusuario() throws EntityNotFoundException, IllegalOperationException {
		RecetaEntity newReceta = factory.manufacturePojo(RecetaEntity.class);
		entityManager.persist(newReceta);
		
		UsuarioEntity usuario = factory.manufacturePojo(UsuarioEntity.class);
		entityManager.persist(usuario);
		
		recetaUsuarioService.addUsuario(newReceta.getId(), usuario.getId());
		
		UsuarioEntity lastUsuario = recetaUsuarioService.getUsuario(newReceta.getId(), usuario.getId());
		assertEquals(usuario.getId(), lastUsuario.getId());
		assertEquals(usuario.getLogin(), lastUsuario.getLogin());
		assertEquals(usuario.getBio(), lastUsuario.getBio());
		assertEquals(usuario.getUrlFotoPerfil(), lastUsuario.getUrlFotoPerfil());
		assertEquals(usuario.getNacionalidad(), lastUsuario.getNacionalidad());
	}
	
	/**
	 * Prueba para asociar un usuario que no existe a una receta.
	 *
	 */
	@Test
	void testAddInvalidUser() {
		assertThrows(EntityNotFoundException.class, ()->{
			RecetaEntity newReceta = factory.manufacturePojo(RecetaEntity.class);
			entityManager.persist(newReceta);
			recetaUsuarioService.addUsuario(newReceta.getId(), 0L);
		});
	}
	
	/**
	 * Prueba para asociar un Usuario a una receta que no existe.
	 *
	 */
	@Test
	void testAddUsuarioInvalidReceta() throws EntityNotFoundException, IllegalOperationException {
		assertThrows(EntityNotFoundException.class, ()->{
			UsuarioEntity usuario = factory.manufacturePojo(UsuarioEntity.class);
			entityManager.persist(usuario);
			recetaUsuarioService.addUsuario(0L, usuario.getId());
		});
	}

	/**
	 * Prueba para consultar la lista de recetas de un usuario.
	 */
	@Test
	void testGetReceta() throws EntityNotFoundException {
		List<RecetaEntity> recetaEntities = recetaUsuarioService.getRecetas(usuario.getId());

		assertEquals(recetaList.size(), recetaEntities.size());

		for (int i = 0; i < recetaList.size(); i++) {
			assertTrue(recetaEntities.contains(recetaList.get(0)));
		}
	}
	
	/**
	 * Prueba para consultar la lista de recetas de un usuario que no existe.
	 */
	@Test
	void testGetRecetasInvalidUser(){
		assertThrows(EntityNotFoundException.class, ()->{
			recetaUsuarioService.getRecetas(0L);
		});
	}

	
	/**
	 * Prueba para consultar un usuario que no existe de una receta.
	 *
	 * @throws throws EntityNotFoundException, IllegalOperationException
	 */
	@Test
	void testGetInvalidUsuario()  {
		assertThrows(EntityNotFoundException.class, ()->{
			recetaUsuarioService.getUsuario(receta.getId(), 0L);
		});
	}

	/**
	 * Prueba para obtener una colección de instancias de recetas asociadas a una
	 * instancia Usuario.
	 * 
	 * @throws EntityNotFoundException
	 */

	 @Test
	 void testGetRecipes() throws EntityNotFoundException {
		 List<RecetaEntity> list = recetaUsuarioService.getRecetas(usuario.getId());
		 assertEquals(3, list.size());
	 }

	 /**
	 * Prueba para obtener una colección de instancias de Recetas asociadas a una
	 * instancia Usuario que no existe.
	 * 
	 * @throws EntityNotFoundException
	 */

	@Test
	void testGetRecipesInvalidUser() {
		assertThrows(EntityNotFoundException.class,()->{
			recetaUsuarioService.getRecetas(0L);
		});
	}

	@Test
	void testGetUsuarioWithNonExistentReceta() {
		UsuarioEntity usuario = factory.manufacturePojo(UsuarioEntity.class);
		entityManager.persist(usuario);
		Long recetaIdInexistente = Long.MAX_VALUE; 
		Long usuarioId = usuario.getId();

		assertThrows(EntityNotFoundException.class, () -> {
			recetaUsuarioService.getUsuario(recetaIdInexistente, usuarioId);
		}, "The recipe not exists");
	}

	@Test
	void testGetUsuarioWithNonExistentReceta2() {
		Long recetaIdInexistente = Long.MAX_VALUE;
		UsuarioEntity usuario = factory.manufacturePojo(UsuarioEntity.class);
		usuario = entityManager.persist(usuario);
		Long usuarioId = usuario.getId();

		assertThrows(EntityNotFoundException.class, () -> {
			recetaUsuarioService.getUsuario(recetaIdInexistente, usuarioId);
		}, "The recipe not exists");
	}



	/**
     * Prueba para reemplazar las instancias de Recetas asociadas a una instancia de Usuario.
     */
    @Test
    void testReplaceUsuario() throws EntityNotFoundException, IllegalOperationException {
        UsuarioEntity nuevoUsuario = new UsuarioEntity();
        entityManager.persist(nuevoUsuario);

        RecetaEntity receta = new RecetaEntity();
        receta.setUsuario(usuario); 
        receta = entityManager.persistAndFlush(receta);

        recetaUsuarioService.replaceUsuarios(receta.getId(), nuevoUsuario.getId());

        RecetaEntity recetaActualizada = entityManager.find(RecetaEntity.class, receta.getId());
        assertEquals(nuevoUsuario.getId(), recetaActualizada.getUsuario().getId(), "El usuario asociado a la receta no se actualizó correctamente.");
    }
	
	/**
	 * Prueba para remplazar las instancias de Recetas asociadas a una instancia de
	 * Usuario con una receta que no existe
	 * 
	 * @throws EntityNotFoundException
	 */
	@Test
	void testReplaceUsuarioInvalidRecipe() {
		assertThrows(EntityNotFoundException.class, ()->{
			recetaUsuarioService.replaceUsuarios(0L, usuario.getId());
		});
	}
	
	/**
	 * Prueba para remplazar las instancias de Recetas asociadas a una instancia de
	 * Usuario que no existe.
	 * 
	 * @throws EntityNotFoundException
	 */
	@Test
	void testReplaceInvalidUsuario() {
		assertThrows(EntityNotFoundException.class, ()->{
			RecetaEntity entity = recetaList.get(0);
			recetaUsuarioService.replaceUsuarios(entity.getId(), 0L);
		});
	}


	@Test
	void testReplaceUsuarioWithDifferentUser() throws EntityNotFoundException, IllegalOperationException {
		
		UsuarioEntity usuarioInicial = factory.manufacturePojo(UsuarioEntity.class);
		usuarioInicial = entityManager.persist(usuarioInicial);

		
		UsuarioEntity nuevoUsuario = factory.manufacturePojo(UsuarioEntity.class);
		nuevoUsuario = entityManager.persist(nuevoUsuario);

	
		RecetaEntity receta = factory.manufacturePojo(RecetaEntity.class);
		receta.setUsuario(usuarioInicial); 
		receta = entityManager.persist(receta);


		recetaUsuarioService.replaceUsuarios(receta.getId(), nuevoUsuario.getId());

	
		RecetaEntity recetaActualizada = entityManager.find(RecetaEntity.class, receta.getId());
		assertEquals(nuevoUsuario.getId(), recetaActualizada.getUsuario().getId(),
				"El usuario asociado a la receta debería haber sido reemplazado por el nuevo usuario.");
	}


	 /**
     * Prueba para desasociar una receta existente de un usuario existente.
     */
	@Test
	void testRemoveUsuario() throws EntityNotFoundException {
		UsuarioEntity usuarioPersistido = entityManager.persist(new UsuarioEntity());
		RecetaEntity recetaPersistida = new RecetaEntity();
		recetaPersistida.setUsuario(usuarioPersistido);
		recetaPersistida = entityManager.persistAndFlush(recetaPersistida);

		usuarioPersistido.getRecetas().add(recetaPersistida);
		entityManager.persistAndFlush(usuarioPersistido);
		
		
		recetaUsuarioService.removeRecetaFromUsuario(usuarioPersistido.getId(), recetaPersistida.getId());
		
		entityManager.refresh(usuarioPersistido);
		RecetaEntity recetaDesasociada = entityManager.find(RecetaEntity.class, recetaPersistida.getId());
		
		assertNull(recetaDesasociada.getUsuario(), "La receta aún está asociada al usuario.");
	}



	
	/**
	 * Prueba para desasociar una Receta que no existe de un Usuario
	 * 
	 * @throws EntityNotFoundException
	 *
	 * @throws co.edu.uniandes.csw.bookstore.exceptions.BusinessLogicException
	 */
	@Test
	void testRemoveEditorialInvalidBook() throws EntityNotFoundException {
		assertThrows(EntityNotFoundException.class, ()->{
			recetaUsuarioService.removeRecetaFromUsuario(usuario.getId(), 0L);
		});
	}


	@Test
	void testRemoveRecetaFromUsuarioNotAssociated() {
		UsuarioEntity usuarioEntity = factory.manufacturePojo(UsuarioEntity.class);
		usuarioEntity = entityManager.persist(usuarioEntity);

		RecetaEntity recetaEntity = factory.manufacturePojo(RecetaEntity.class);
		recetaEntity = entityManager.persist(recetaEntity);

		Long usuarioId = usuarioEntity.getId();
		Long recetaId = recetaEntity.getId();

		assertThrows(EntityNotFoundException.class, () -> {
			recetaUsuarioService.removeRecetaFromUsuario(usuarioId, recetaId);
		}, "La receta con id = " + recetaId + " no está asociada con el usuario con id = " + usuarioId);
	}



}
