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

import co.edu.uniandes.dse.recetasmundiales.entities.DietaEntity;
import co.edu.uniandes.dse.recetasmundiales.entities.RecetaEntity;
import co.edu.uniandes.dse.recetasmundiales.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.recetasmundiales.exceptions.IllegalOperationException;
import uk.co.jemos.podam.api.PodamFactory;
import uk.co.jemos.podam.api.PodamFactoryImpl;

@ExtendWith(SpringExtension.class)
@DataJpaTest
@Transactional
@Import(DietaRecetaService.class)
public class DietaRecetaServiceTest {

    @Autowired
    private DietaRecetaService dietaRecetaService;

    @Autowired
    private TestEntityManager entityManager;

    private PodamFactory factory = new PodamFactoryImpl();

    private DietaEntity dietaEntity;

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
		entityManager.getEntityManager().createQuery("delete from DietaEntity").executeUpdate();
		entityManager.getEntityManager().createQuery("delete from RecetaEntity").executeUpdate();
	}

    /**
	 * Inserta los datos iniciales para el correcto funcionamiento de las pruebas.
	 */
    private void insertData() {
        dietaEntity = factory.manufacturePojo(DietaEntity.class);
        dietaEntity.setTipo(DietaEntity.TipoDieta.ESTANDAR);
        entityManager.persist(dietaEntity);

        for (int i = 0; i < 3; i++) {
            RecetaEntity receta = factory.manufacturePojo(RecetaEntity.class);
            entityManager.persist(receta);
            recetaList.add(receta);
            receta.setDieta(dietaEntity);
            dietaEntity.getRecetas().add(receta);
        }
	}

    /**
	 * Prueba para consultar la lista de recetas asociadas a una dieta.
	 */
	@Test
	void testGetRecetas() throws EntityNotFoundException{
		List<RecetaEntity> recetaEntities = dietaRecetaService.getRecetas(dietaEntity.getId());

		assertEquals(recetaList.size(), recetaEntities.size());

		for (int i = 0; i < recetaList.size(); i++) {
			assertTrue(recetaEntities.contains(recetaList.get(i)));
		}
	}

    /**
	 * Prueba para consultar la lista de recetas de una dieta que no existe.
	 */
	@Test
	void testGetRecetasInvalidDieta() {
		assertThrows(EntityNotFoundException.class, () -> {
			dietaRecetaService.getRecetas(0L);
		});
	}

    /**
	 * Prueba para consultar una receta de una dieta.
	 */
	@Test
	void testGetReceta() throws EntityNotFoundException, IllegalOperationException{
		RecetaEntity recetaLocal = recetaList.get(0);
		RecetaEntity recetaPersistencia = dietaRecetaService.getReceta(dietaEntity.getId(), recetaLocal.getId());
		assertNotNull(recetaPersistencia);

        assertEquals(recetaLocal.getId(), recetaPersistencia.getId());
        assertEquals(recetaLocal.getNombre(), recetaPersistencia.getNombre());
        assertEquals(recetaLocal.getDescripcion(), recetaPersistencia.getDescripcion());
        assertEquals(recetaLocal.getProcesoPreparacion(), recetaPersistencia.getProcesoPreparacion());
        assertEquals(recetaLocal.getUrlVideo(), recetaPersistencia.getUrlVideo());
        assertEquals(recetaLocal.getCalificacionPromedio(), recetaPersistencia.getCalificacionPromedio());
	}

    /**
	 * Prueba para consultar una receta de una dieta que no existe.
	 */
	@Test
	void testGetRecetaInvalidDieta() {
		assertThrows(EntityNotFoundException.class, () -> {
			RecetaEntity recetaEntity = recetaList.get(0);
			dietaRecetaService.getReceta(0L, recetaEntity.getId());
		});
	}

	/**
	 * Prueba para consultar una receta que no existe de una dieta.
	 */
	@Test
	void testGetRecetaInvalidReceta() {
		assertThrows(EntityNotFoundException.class, () -> {
			dietaRecetaService.getReceta(dietaEntity.getId(), 0L);
		});
	}

	/**
	 * Prueba para consultar una receta que no está asociada a una dieta.
	 */
	@Test
	void testGetRecetaNotAssociatedDieta() {
		assertThrows(IllegalOperationException.class, () -> {
			DietaEntity dietaEntity = factory.manufacturePojo(DietaEntity.class);
			entityManager.persist(dietaEntity);

			RecetaEntity recetaEntity = factory.manufacturePojo(RecetaEntity.class);
			entityManager.persist(recetaEntity);

			dietaRecetaService.getReceta(dietaEntity.getId(), recetaEntity.getId());
		});
	}

}
