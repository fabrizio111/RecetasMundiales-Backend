package co.edu.uniandes.dse.RecetasMundiales.services;

import static org.junit.jupiter.api.Assertions.*;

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

import co.edu.uniandes.dse.RecetasMundiales.entities.UsuarioEntity;
import co.edu.uniandes.dse.RecetasMundiales.entities.RecetaEntity;
import co.edu.uniandes.dse.RecetasMundiales.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.RecetasMundiales.exceptions.IllegalOperationException;
import co.edu.uniandes.dse.RecetasMundiales.services.RecetaUsuarioService;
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

}
