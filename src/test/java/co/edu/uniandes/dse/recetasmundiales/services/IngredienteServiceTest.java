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

import co.edu.uniandes.dse.recetasmundiales.entities.IngredienteEntity;
import co.edu.uniandes.dse.recetasmundiales.entities.RecetaEntity;
import co.edu.uniandes.dse.recetasmundiales.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.recetasmundiales.exceptions.IllegalOperationException;
import uk.co.jemos.podam.api.PodamFactory;
import uk.co.jemos.podam.api.PodamFactoryImpl;

/**
 * Pruebas de logica de Ingrediente
 *
 * @author ISIS2603
 */
@ExtendWith(SpringExtension.class)
@DataJpaTest
@Transactional
@Import(IngredienteService.class)

public class IngredienteServiceTest {

    @Autowired
	private IngredienteService ingredienteService;

	@Autowired
	private TestEntityManager entityManager;

	private PodamFactory factory = new PodamFactoryImpl();

	private List<IngredienteEntity> ingredienteList = new ArrayList<>();
    private List<RecetaEntity> recetasList = new ArrayList<>();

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
		entityManager.getEntityManager().createQuery("delete from IngredienteEntity");
		entityManager.getEntityManager().createQuery("delete from RecetaEntity");
	}

	/**
	 * Inserta los datos iniciales para el correcto funcionamiento de las pruebas.
	 */
	private void insertData() {

		for (int i = 0; i < 3; i++) {
			IngredienteEntity ingredienteEntity = factory.manufacturePojo(IngredienteEntity.class);
			entityManager.persist(ingredienteEntity);
			ingredienteList.add(ingredienteEntity);
		}

		for (int i = 0; i < 3; i++) {
			
		}

		RecetaEntity recetaEntity = factory.manufacturePojo(RecetaEntity.class);
		entityManager.persist(recetaEntity);
		recetaEntity.getIngredientes().add(ingredienteList.get(0));
		ingredienteList.get(0).getRecetas().add(recetaEntity);
	}
	

	/**
	 * Prueba para crear un Ingrediente
	 */
	@Test
	void testCreateIngrediente() throws EntityNotFoundException, IllegalOperationException {
		IngredienteEntity newEntity = factory.manufacturePojo(IngredienteEntity.class);
		newEntity.setRecetas(recetasList);
		IngredienteEntity result = ingredienteService.createIngrediente(newEntity);
		assertNotNull(result);
		IngredienteEntity entity = entityManager.find(IngredienteEntity.class, result.getId());
		assertEquals(newEntity.getId(), entity.getId());
		assertEquals(newEntity.getNombre(), entity.getNombre());
		assertEquals(newEntity.getUrlFoto(), entity.getUrlFoto());
	}

	/**
	 * Prueba para crear un Ingrediente con un Nombre en null.
	 */
	@Test
	void testCreateIngredienteWithNullNombre() {
		assertThrows(IllegalOperationException.class, () -> {
			IngredienteEntity newEntity = factory.manufacturePojo(IngredienteEntity.class);
			newEntity.setNombre(null);
            newEntity.setUrlFoto("www.google.com");
			ingredienteService.createIngrediente(newEntity);
		});
	}

	/**
	 * Prueba para crear un Ingrediente con un nombre en vacio.
	 */
	void testCreateIngredienteWithEmptyName() {
		assertThrows(IllegalOperationException.class, () -> {
			IngredienteEntity newEntity = factory.manufacturePojo(IngredienteEntity.class);
			newEntity.setNombre("");
            newEntity.setUrlFoto("www.google.com");
			ingredienteService.createIngrediente(newEntity);
		});
	}

    /**
	 * Prueba para crear un Ingrediente con un Url en null.
	 */
	@Test
	void testCreateIngredienteWithNullUrl() {
		assertThrows(IllegalOperationException.class, () -> {
			IngredienteEntity newEntity = factory.manufacturePojo(IngredienteEntity.class);
			newEntity.setNombre("Papa");
            newEntity.setUrlFoto(null);
			ingredienteService.createIngrediente(newEntity);
		});
	}

	/**
	 * Prueba para crear un Ingrediente con un URl en vacio.
	 */
	void testCreateIngredienteWithEmptyUrl() {
		assertThrows(IllegalOperationException.class, () -> {
			IngredienteEntity newEntity = factory.manufacturePojo(IngredienteEntity.class);
			newEntity.setNombre("Papa");
            newEntity.setUrlFoto("");
			ingredienteService.createIngrediente(newEntity);
		});
	}

    /**
	 * Prueba para crear un Ingrediente con el mismo nombre de un ingrediente que ya
	 * existe.
	 *
	 * @throws IllegalOperationException
	 */
	@Test
	void testCreateEditorialWithSameName() {
		assertThrows(IllegalOperationException.class, () -> {
			IngredienteEntity newEntity = factory.manufacturePojo(IngredienteEntity.class);
			newEntity.setNombre(ingredienteList.get(0).getNombre());
			ingredienteService.createIngrediente(newEntity);
		});
	}	

	/**
	 * Prueba para consultar la lista de Recetas.
	 */
	@Test
	void testGetIngredientes() {
		List<IngredienteEntity> list = ingredienteService.getIngredientes();
		assertEquals(ingredienteList.size(), list.size());
		for (IngredienteEntity entity : list) {
			boolean found = false;
			for (IngredienteEntity storedEntity : ingredienteList) {
				if (entity.getId().equals(storedEntity.getId())) {
					found = true;
				}
			}
			assertTrue(found);
		}
	}

	/**
	 * Prueba para consultar un Ingrediente.
	 */
	@Test
	void testGetIngrediente() throws EntityNotFoundException {
		IngredienteEntity entity = ingredienteList.get(0);
		IngredienteEntity resultEntity = ingredienteService.getIngrediente(entity.getId());
		assertNotNull(resultEntity);
		assertEquals(entity.getUrlFoto(), resultEntity.getUrlFoto());
		assertEquals(entity.getNombre(), resultEntity.getNombre());
	}
	
	/**
	 * Prueba para consultar una Ingrediente que no existe.
	 */
	@Test
	void testGetInvalidIngrediente() {
		assertThrows(EntityNotFoundException.class,()->{
			ingredienteService.getIngrediente(0L);
		});
	}


	/**
	 * Prueba para actualizar un Ingrediente.
	 */
	@Test
	void testUpdateIngrediente() throws EntityNotFoundException, IllegalOperationException {
		IngredienteEntity entity = ingredienteList.get(0);
		IngredienteEntity pojoEntity = factory.manufacturePojo(IngredienteEntity.class);
		pojoEntity.setId(entity.getId());
		ingredienteService.updateIngrediente(entity.getId(), pojoEntity);

		IngredienteEntity resp = entityManager.find(IngredienteEntity.class, entity.getId());
		assertEquals(pojoEntity.getId(), resp.getId());
		assertEquals(pojoEntity.getNombre(), resp.getNombre());
		assertEquals(pojoEntity.getUrlFoto(), resp.getUrlFoto());
	}
	
	/**
	 * Prueba para actualizar un Ingrediente inválido.
	 */
	@Test
	void testUpdateIngredienteInvalid() {
		assertThrows(EntityNotFoundException.class, () -> {
			IngredienteEntity pojoEntity = factory.manufacturePojo(IngredienteEntity.class);
			pojoEntity.setId(0L);
			ingredienteService.updateIngrediente(0L, pojoEntity);
		});
	}

	

	

	/**
	 * Prueba para eliminar un Ingrediente.
	 */
	@Test
	void testDeleteIngrediente() throws EntityNotFoundException, IllegalOperationException {
		IngredienteEntity entity = ingredienteList.get(1);
		ingredienteService.deleteIngrediente(entity.getId());
		IngredienteEntity deleted = entityManager.find(IngredienteEntity.class, entity.getId());
		assertNull(deleted);
	}
	
	/**
	 * Prueba para eliminar un Ingrediente que no existe.
	 */
	@Test
	void testDeleteInvalidIngrediente() {
		assertThrows(EntityNotFoundException.class, ()->{
			ingredienteService.deleteIngrediente(0L);
		});
	}

	/**
	 * Prueba para eliminar un Ingrediente con una receta asociado.
	 */
	@Test
	void testDeleteBookWithReceta() {
		assertThrows(IllegalOperationException.class, () -> {
			IngredienteEntity entity = ingredienteList.get(0);
			ingredienteService.deleteIngrediente(entity.getId());
		});
	}
    
}
