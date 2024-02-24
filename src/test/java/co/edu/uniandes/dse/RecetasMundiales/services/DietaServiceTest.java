package co.edu.uniandes.dse.RecetasMundiales.services;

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

import co.edu.uniandes.dse.RecetasMundiales.entities.DietaEntity;
import co.edu.uniandes.dse.RecetasMundiales.entities.RecetaEntity;
import co.edu.uniandes.dse.RecetasMundiales.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.RecetasMundiales.exceptions.IllegalOperationException;
import uk.co.jemos.podam.api.PodamFactory;
import uk.co.jemos.podam.api.PodamFactoryImpl;

@ExtendWith(SpringExtension.class)
@DataJpaTest
@Transactional
@Import(DietaService.class)
public class DietaServiceTest {

    @Autowired
    private DietaService dietaService;

    @Autowired
    private TestEntityManager entityManager;

    private PodamFactory factory = new PodamFactoryImpl();

    private List<DietaEntity> dietaList = new ArrayList<>();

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
	}

    /**
	 * Inserta los datos iniciales para el correcto funcionamiento de las pruebas.
	 */
    private void insertData() {
        DietaEntity entity = factory.manufacturePojo(DietaEntity.class);
        // Se reasignan los tipos de dieta manualmente para tener repeticiones controladas
        // porque solo hay tres tipos de dieta y en total solo pueden haber tres instancias
        // de dieta en la base de datos.
        entity.setTipo(DietaEntity.TipoDieta.ESTANDAR);
        entityManager.persist(entity);
        dietaList.add(entity);

        DietaEntity entity2 = factory.manufacturePojo(DietaEntity.class);
        entity2.setTipo(DietaEntity.TipoDieta.VEGETARIANA);
        entityManager.persist(entity2);
        dietaList.add(entity2);
	}

    /**
	 * Prueba para crear una dieta
	 */
	@Test
	void testCreateDieta() throws EntityNotFoundException, IllegalOperationException {
		DietaEntity newEntity = factory.manufacturePojo(DietaEntity.class);
        newEntity.setTipo(DietaEntity.TipoDieta.VEGANA);
        newEntity.setDescripcion("Dieta vegetariana");
        newEntity.setUrlFoto("https://www.google.com");

		DietaEntity result = dietaService.createDieta(newEntity);
		assertNotNull(result);
		DietaEntity entity = entityManager.find(DietaEntity.class, result.getId());
		assertEquals(newEntity.getId(), entity.getId());
		assertEquals(newEntity.getTipo(), entity.getTipo());
		assertEquals(newEntity.getDescripcion(), entity.getDescripcion());
		assertEquals(newEntity.getUrlFoto(), entity.getUrlFoto());
	}

    /**
	 * Prueba para crear una dieta con tipo repetido.
	 */
	@Test
	void testCreateOrganizationWithSameTipo() {
		assertThrows(IllegalOperationException.class, () -> {
			DietaEntity newEntity = factory.manufacturePojo(DietaEntity.class);
			newEntity.setTipo(dietaList.get(0).getTipo());
			dietaService.createDieta(newEntity);
		});
	}

    /**
	 * Prueba para crear un dieta con tipo nulo.
	 */
	@Test
	void testCreateDietaWithNullTipo() {
		assertThrows(IllegalOperationException.class, () -> {
			DietaEntity newEntity = factory.manufacturePojo(DietaEntity.class);
			newEntity.setTipo(null);
            newEntity.setDescripcion("Dieta vegetariana");
            newEntity.setUrlFoto("https://www.google.com");
			dietaService.createDieta(newEntity);
		});
	}

    /**
     * Prueba para crear un dieta con descripción nula.
     */
    @Test
	void testCreateDietaWithNullDescripcion() {
		assertThrows(IllegalOperationException.class, () -> {
			DietaEntity newEntity = factory.manufacturePojo(DietaEntity.class);
			newEntity.setTipo(DietaEntity.TipoDieta.VEGANA);
            newEntity.setDescripcion(null);
            newEntity.setUrlFoto("https://www.google.com");
			dietaService.createDieta(newEntity);
		});
	}

    /**
     * Prueba para crear un dieta con descripción vacía.
     */
    @Test
	void testCreateDietaWithEmptyDescripcion() {
		assertThrows(IllegalOperationException.class, () -> {
			DietaEntity newEntity = factory.manufacturePojo(DietaEntity.class);
			newEntity.setTipo(DietaEntity.TipoDieta.VEGANA);
            newEntity.setDescripcion("");
            newEntity.setUrlFoto("https://www.google.com");
			dietaService.createDieta(newEntity);
		});
	}

    /**
     * Prueba para crear un dieta con URL de foto nula.
     */
    @Test
    void testCreateDietaWithNullUrlFoto() {
        assertThrows(IllegalOperationException.class, () -> {
            DietaEntity newEntity = factory.manufacturePojo(DietaEntity.class);
            newEntity.setTipo(DietaEntity.TipoDieta.VEGANA);
            newEntity.setDescripcion("Dieta vegetariana");
            newEntity.setUrlFoto(null);
            dietaService.createDieta(newEntity);
        });
    }

    /**
     * Prueba para crear un dieta con URL de foto vacía.
     */
    @Test
    void testCreateDietaWithEmptyUrlFoto() {
        assertThrows(IllegalOperationException.class, () -> {
            DietaEntity newEntity = factory.manufacturePojo(DietaEntity.class);
            newEntity.setTipo(DietaEntity.TipoDieta.VEGANA);
            newEntity.setDescripcion("Dieta vegetariana");
            newEntity.setUrlFoto("");
            dietaService.createDieta(newEntity);
        });
    }

    /**
	 * Prueba para consultar la lista de dietas.
	 */
	@Test
	void testGetDietas() {
		List<DietaEntity> list = dietaService.getDietas();
		assertEquals(dietaList.size(), list.size());
		for (DietaEntity entity : list) {
			boolean found = false;
			for (DietaEntity storedEntity : dietaList) {
				if (entity.getId().equals(storedEntity.getId())) {
					found = true;
				}
			}
			assertTrue(found);
		}
	}

    /**
	 * Prueba para consultar una dieta.
	 */
	@Test
	void testGetDieta() throws EntityNotFoundException {
		DietaEntity entity = dietaList.get(0);
		DietaEntity resultEntity = dietaService.getDieta(entity.getId());
		assertNotNull(resultEntity);
		assertEquals(entity.getId(), resultEntity.getId());
		assertEquals(entity.getTipo(), resultEntity.getTipo());
		assertEquals(entity.getDescripcion(), resultEntity.getDescripcion());
		assertEquals(entity.getUrlFoto(), resultEntity.getUrlFoto());
	}

    /**
	 * Prueba para consultar una dieta que no existe.
	 */
	@Test
	void testGetInvalidDieta() {
		assertThrows(EntityNotFoundException.class,()->{
			dietaService.getDieta(0L);
		});
	}

    /**
	 * Prueba para actualizar una dieta.
	 */
	@Test
	void testUpdateDieta() throws EntityNotFoundException, IllegalOperationException {
		DietaEntity entity = dietaList.get(0);
		DietaEntity pojoEntity = factory.manufacturePojo(DietaEntity.class);
		pojoEntity.setId(entity.getId());
		dietaService.updateDieta(entity.getId(), pojoEntity);

		DietaEntity resp = entityManager.find(DietaEntity.class, entity.getId());
		assertEquals(pojoEntity.getId(), resp.getId());
		assertEquals(pojoEntity.getTipo(), resp.getTipo());
		assertEquals(pojoEntity.getDescripcion(), resp.getDescripcion());
		assertEquals(pojoEntity.getUrlFoto(), resp.getUrlFoto());
	}

	/**
	 * Prueba para actualizar una dieta que no existe.
	 */
	@Test
	void testUpdateInvalidDieta() {
		assertThrows(EntityNotFoundException.class, () -> {
			DietaEntity pojoEntity = factory.manufacturePojo(DietaEntity.class);
			pojoEntity.setId(0L);
			dietaService.updateDieta(0L, pojoEntity);
		});
	}

	/**
	 * Prueba para actualizar una dieta con tipo nulo.
	 */
	@Test
	void testUpdateDietaWithNullTipo() {
		assertThrows(IllegalOperationException.class, () -> {
			DietaEntity entity = dietaList.get(0);
			DietaEntity pojoEntity = factory.manufacturePojo(DietaEntity.class);
			pojoEntity.setTipo(null);
			pojoEntity.setId(entity.getId());
			dietaService.updateDieta(entity.getId(), pojoEntity);
		});
	}

	/**
	 * Prueba para actualizar una dieta con descripción nula.
	 */
	@Test
	void testUpdateDietaWithNullDescripcion() {
		assertThrows(IllegalOperationException.class, () -> {
			DietaEntity entity = dietaList.get(0);
			DietaEntity pojoEntity = factory.manufacturePojo(DietaEntity.class);
			pojoEntity.setDescripcion(null);
			pojoEntity.setId(entity.getId());
			dietaService.updateDieta(entity.getId(), pojoEntity);
		});
	}

	/**
	 * Prueba para actualizar una dieta con descripción vacía.
	 */
	@Test
	void testUpdateDietaWithEmptyDescripcion() {
		assertThrows(IllegalOperationException.class, () -> {
			DietaEntity entity = dietaList.get(0);
			DietaEntity pojoEntity = factory.manufacturePojo(DietaEntity.class);
			pojoEntity.setDescripcion("");
			pojoEntity.setId(entity.getId());
			dietaService.updateDieta(entity.getId(), pojoEntity);
		});
	}

	/**
	 * Prueba para actualizar una dieta con URL de foto nula.
	 */
	@Test
	void testUpdateDietaWithNullUrlFoto() {
		assertThrows(IllegalOperationException.class, () -> {
			DietaEntity entity = dietaList.get(0);
			DietaEntity pojoEntity = factory.manufacturePojo(DietaEntity.class);
			pojoEntity.setUrlFoto(null);
			pojoEntity.setId(entity.getId());
			dietaService.updateDieta(entity.getId(), pojoEntity);
		});
	}

	/**
	 * Prueba para actualizar una dieta con URL de foto vacío.
	 */
	@Test
	void testUpdateDietaWithEmptyUrlFoto() {
		assertThrows(IllegalOperationException.class, () -> {
			DietaEntity entity = dietaList.get(0);
			DietaEntity pojoEntity = factory.manufacturePojo(DietaEntity.class);
			pojoEntity.setUrlFoto("");
			pojoEntity.setId(entity.getId());
			dietaService.updateDieta(entity.getId(), pojoEntity);
		});
	}

	/**
	 * Prueba para eliminar una dieta.
	 */
	@Test
	void testDeleteDieta() throws EntityNotFoundException, IllegalOperationException {
		DietaEntity entity = dietaList.get(1);
		dietaService.deleteDieta(entity.getId());
		DietaEntity deleted = entityManager.find(DietaEntity.class, entity.getId());
		assertNull(deleted);
	}

	/**
	 * Prueba para eliminar una dieta que no existe.
	 */
	@Test
	void testDeleteInvalidDieta() {
		assertThrows(EntityNotFoundException.class, ()->{
			dietaService.deleteDieta(0L);
		});
	}

	/**
	 * Prueba para eliminar una dieta con un recetas asociadas.
	 */
	@Test
	void testDeleteDietaWithRecetas() {
		assertThrows(IllegalOperationException.class, () -> {
			DietaEntity dietaEntity = dietaList.get(0);
			RecetaEntity recetaEntity = factory.manufacturePojo(RecetaEntity.class);
			dietaEntity.getRecetas().add(recetaEntity);
			dietaService.deleteDieta(dietaEntity.getId());
		});
	}

}
