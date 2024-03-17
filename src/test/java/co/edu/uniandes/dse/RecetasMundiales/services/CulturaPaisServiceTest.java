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

import co.edu.uniandes.dse.recetasmundiales.entities.CulturaEntity;
import co.edu.uniandes.dse.recetasmundiales.entities.PaisEntity;
import co.edu.uniandes.dse.recetasmundiales.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.recetasmundiales.exceptions.IllegalOperationException;
import uk.co.jemos.podam.api.PodamFactory;
import uk.co.jemos.podam.api.PodamFactoryImpl;

@ExtendWith(SpringExtension.class)
@DataJpaTest
@Transactional
@Import(CulturaPaisService.class)
public class CulturaPaisServiceTest {
    
    @Autowired
	private CulturaPaisService culturaService;
	
	@Autowired
	private TestEntityManager entityManager;

	private PodamFactory factory = new PodamFactoryImpl();

	private CulturaEntity cultura = new CulturaEntity();
	private List<PaisEntity> paisList = new ArrayList<>();

    @BeforeEach
	void setUp() {
		clearData();
		insertData();
	}
	
	/**
	 * Limpia las tablas que están implicadas en la prueba.
	 */
	private void clearData() {
		entityManager.getEntityManager().createQuery("delete from PaisEntity").executeUpdate();
		entityManager.getEntityManager().createQuery("delete from CulturaEntity").executeUpdate();
	}

	/**
	 * Inserta los datos iniciales para el correcto funcionamiento de las pruebas.
	 */
	private void insertData() {
		cultura = factory.manufacturePojo(CulturaEntity.class);
		entityManager.persist(cultura);

		for (int i = 0; i < 3; i++) {
			PaisEntity entity = factory.manufacturePojo(PaisEntity.class);
			entityManager.persist(entity);
			entity.getCulturas().add(cultura);
			paisList.add(entity);
			cultura.getPaises().add(entity);	
		}
	}

    @Test
	void testAddPais() throws EntityNotFoundException, IllegalOperationException {
		CulturaEntity newCultura = factory.manufacturePojo(CulturaEntity.class);
		entityManager.persist(newCultura);
		
		PaisEntity pais = factory.manufacturePojo(PaisEntity.class);
		entityManager.persist(pais);
		
		culturaService.addPais(newCultura.getId(), pais.getId());
		
		PaisEntity lastPais = culturaService.getPais(newCultura.getId(), pais.getId());
		assertEquals(pais.getId(), lastPais.getId());
		assertEquals(pais.getNombre(), lastPais.getNombre());
		assertEquals(pais.getUrlFoto(), lastPais.getUrlFoto());
	}
	
	@Test
	void testAddInvalidPais() {
		assertThrows(EntityNotFoundException.class, ()->{
			CulturaEntity newCultura = factory.manufacturePojo(CulturaEntity.class);
			entityManager.persist(newCultura);
			culturaService.addPais(newCultura.getId(), 0L);
		});
	}
	
	/**
	 * Prueba para asociar un autor a un libro que no existe.
	 *
	 */
	@Test
	void testAddPaisInvalidCultura() throws EntityNotFoundException, IllegalOperationException {
		assertThrows(EntityNotFoundException.class, ()->{
			PaisEntity pais = factory.manufacturePojo(PaisEntity.class);
			entityManager.persist(pais);
			culturaService.addPais(0L, pais.getId());
		});
	}

	/**
	 * Prueba para consultar la lista de autores de un libro.
	 */
	@Test
	void testGetPaises() throws EntityNotFoundException {
		List<PaisEntity> paisEntities = culturaService.getPaises(cultura.getId());

		assertEquals(paisList.size(), paisEntities.size());

		for (int i = 0; i < paisList.size(); i++) {
			assertTrue(paisEntities.contains(paisList.get(0)));
		}
	}
	
	/**
	 * Prueba para consultar la lista de autores de un libro que no existe.
	 */
	@Test
	void testGetPaisesInvalidCultura(){
		assertThrows(EntityNotFoundException.class, ()->{
			culturaService.getPaises(0L);
		});
	}

	/**
	 * Prueba para consultar un autor de un libro.
	 *
	 * @throws throws EntityNotFoundException, IllegalOperationException
	 */
	@Test
	void testGetPais() throws EntityNotFoundException, IllegalOperationException {
		PaisEntity paisEntity = paisList.get(0);
		PaisEntity pais = culturaService.getPais(cultura.getId(), paisEntity.getId());
		assertNotNull(pais);

		assertEquals(paisEntity.getId(), pais.getId());
		assertEquals(paisEntity.getNombre(), pais.getNombre());
		assertEquals(paisEntity.getUrlFoto(), pais.getUrlFoto());
	}
	
	/**
	 * Prueba para consultar un autor que no existe de un libro.
	 *
	 * @throws throws EntityNotFoundException, IllegalOperationException
	 */
	@Test
	void testGetInvalidPais()  {
		assertThrows(EntityNotFoundException.class, ()->{
			culturaService.getPais(cultura.getId(),0l);
		});
	}
	
	/**
	 * Prueba para consultar un autor de un libro que no existe.
	 *
	 * @throws throws EntityNotFoundException, IllegalOperationException
	 */
	@Test
	void testGetPaisInvalidCultura() {
		assertThrows(EntityNotFoundException.class, ()->{
			PaisEntity paisEntity = paisList.get(0);
			culturaService.getPais(0L, paisEntity.getId());
		});
	}
	
	/**
	 * Prueba para obtener un autor no asociado a un libro.
	 *
	 */
	@Test
	void testGetNotAssociatedPais() {
		assertThrows(IllegalOperationException.class, ()->{
			CulturaEntity newCultura = factory.manufacturePojo(CulturaEntity.class);
			entityManager.persist(newCultura);
			PaisEntity pais = factory.manufacturePojo(PaisEntity.class);
			entityManager.persist(pais);
			culturaService.getPais(newCultura.getId(), pais.getId());
		});
	}

	/**
	 * Prueba para actualizar los autores de un libro.
	 *
	 * @throws EntityNotFoundException
	 */
	@Test
	void testReplacePaises() throws EntityNotFoundException {
		List<PaisEntity> nuevaLista = new ArrayList<>();
		for (int i = 0; i < 3; i++) {
			PaisEntity entity = factory.manufacturePojo(PaisEntity.class);
			entityManager.persist(entity);
			cultura.getPaises().add(entity);
			nuevaLista.add(entity);
		}
		culturaService.replacePaises(cultura.getId(), nuevaLista);
		
		List<PaisEntity> paisEntities = culturaService.getPaises(cultura.getId());
		for (PaisEntity aNuevaLista : nuevaLista) {
			assertTrue(paisEntities.contains(aNuevaLista));
		}
	}
	
	/**
	 * Prueba para actualizar los autores de un libro.
	 *
	 * @throws EntityNotFoundException
	 */
	@Test
	void testReplacePaises2() throws EntityNotFoundException {
		List<PaisEntity> nuevaLista = new ArrayList<>();
		for (int i = 0; i < 3; i++) {
			PaisEntity entity = factory.manufacturePojo(PaisEntity.class);
			entityManager.persist(entity);
			nuevaLista.add(entity);
		}
		culturaService.replacePaises(cultura.getId(), nuevaLista);
		
		List<PaisEntity> paisEntities = culturaService.getPaises(cultura.getId());
		for (PaisEntity aNuevaLista : nuevaLista) {
			assertTrue(paisEntities.contains(aNuevaLista));
		}
	}
	
	
	@Test
	void testReplacePaisesInvalidCultura(){
		assertThrows(EntityNotFoundException.class, ()->{
			List<PaisEntity> nuevaLista = new ArrayList<>();
			for (int i = 0; i < 3; i++) {
				PaisEntity entity = factory.manufacturePojo(PaisEntity.class);
				entity.getCulturas().add(cultura);		
				entityManager.persist(entity);
				nuevaLista.add(entity);
			}
			culturaService.replacePaises(0L, nuevaLista);
		});
	}
	

	@Test
	void testReplaceInvalidPaises() {
		assertThrows(EntityNotFoundException.class, ()->{
			List<PaisEntity> nuevaLista = new ArrayList<>();
			PaisEntity entity = factory.manufacturePojo(PaisEntity.class);
			entity.setId(0L);
			nuevaLista.add(entity);
			culturaService.replacePaises(cultura.getId(), nuevaLista);
		});
	}
	

	@Test
	void testReplacePaisesInvalidPais(){
		assertThrows(EntityNotFoundException.class, ()->{
			List<PaisEntity> nuevaLista = new ArrayList<>();
			for (int i = 0; i < 3; i++) {
				PaisEntity entity = factory.manufacturePojo(PaisEntity.class);
				entity.getCulturas().add(cultura);		
				entityManager.persist(entity);
				nuevaLista.add(entity);
			}
			culturaService.replacePaises(0L, nuevaLista);
		});
	}

	@Test
	void testRemovePais() throws EntityNotFoundException {
		for (PaisEntity pais : paisList) {
			culturaService.removePais(cultura.getId(), pais.getId());
		}
		assertTrue(culturaService.getPaises(cultura.getId()).isEmpty());
	}
	
	/**
	 * Prueba desasociar un autor que no existe con un libro.
	 *
	 */
	@Test
	void testRemoveInvalidPais(){
		assertThrows(EntityNotFoundException.class, ()->{
			culturaService.removePais(cultura.getId(), 0L);
		});
	}
	
	/**
	 * Prueba desasociar un autor con un libro que no existe.
	 *
	 */
	@Test
	void testRemovePaisInvalidCultura(){
		assertThrows(EntityNotFoundException.class, ()->{
			culturaService.removePais(0L, paisList.get(0).getId());
		});
	}

}
