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

import co.edu.uniandes.dse.recetasmundiales.entities.CulturaEntity;
import co.edu.uniandes.dse.recetasmundiales.entities.PaisEntity;
import co.edu.uniandes.dse.recetasmundiales.entities.RecetaEntity;
import co.edu.uniandes.dse.recetasmundiales.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.recetasmundiales.exceptions.IllegalOperationException;
import uk.co.jemos.podam.api.PodamFactory;
import uk.co.jemos.podam.api.PodamFactoryImpl;

@ExtendWith(SpringExtension.class)
@DataJpaTest
@Transactional
@Import(CulturaService.class)
public class CulturaServiceTest {

    //CulturaService inyected dependency
    @Autowired
	private CulturaService culturaService;

    //Entity Manager instance of the db
	@Autowired
	private TestEntityManager entityManager;

    //Podam Factory 
	private PodamFactory factory = new PodamFactoryImpl();

    //List of Cultures in the Test Scenario
	private List<CulturaEntity> culturaList = new ArrayList<>();

    /**
     * 
	 * Initial config of the Test Scenario 
	 */
	@BeforeEach
	void setUp() {
		clearData();
		insertData();
	}


    /**
     * 
	 * Clean the tables related to the scenario 
	 */
	private void clearData() {
		entityManager.getEntityManager().createQuery("delete from PaisEntity").executeUpdate();
		entityManager.getEntityManager().createQuery("delete from RecetaEntity").executeUpdate();
        entityManager.getEntityManager().createQuery("delete from CulturaEntity").executeUpdate();
    }

    /**
     * 
	 * Inserts the correct data, for the correctness of the JUnit proofs.
	 */
	private void insertData() { 

		for (int i = 0; i < 3; i++) {
            CulturaEntity culturaEntity = factory.manufacturePojo(CulturaEntity.class);
            entityManager.persist(culturaEntity);
            culturaList.add(culturaEntity);
        }

        RecetaEntity recetaEntity = factory.manufacturePojo(RecetaEntity.class);
        entityManager.persist(recetaEntity);
		PaisEntity paisEntity = factory.manufacturePojo(PaisEntity.class); 
		entityManager.persist(paisEntity); 

        recetaEntity.getCulturas().add(culturaList.get(0));
        culturaList.get(0).getRecetas().add(recetaEntity);

		paisEntity.getCulturas().add(culturaList.get(0)); 
		culturaList.get(0).getPaises().add(paisEntity); 
	}

    /**
     * 
	 * Tests the procedure of creating a Valid Culture  
	 */
	@Test
	void testCreateCultura() throws EntityNotFoundException, IllegalOperationException {
		CulturaEntity newEntity = factory.manufacturePojo(CulturaEntity.class);

		CulturaEntity result = culturaService.createCultura(newEntity);
		assertNotNull(result);

		CulturaEntity entity = entityManager.find(CulturaEntity.class, result.getId());
		assertEquals(newEntity.getId(), entity.getId());
        assertEquals(newEntity.getNombre(), entity.getNombre());
		assertEquals(newEntity.getDescripcion(), entity.getDescripcion());
		assertEquals(newEntity.getUrlFoto(), entity.getUrlFoto());
	}

    /**
     * 
	 * Tests the procedure of creating a Culture with null name value
	 */
	@Test
	void testCreateCulturaWithNullName() {
		assertThrows(IllegalOperationException.class, () -> {
			CulturaEntity newEntity = factory.manufacturePojo(CulturaEntity.class);
			newEntity.setNombre(null);
			culturaService.createCultura(newEntity);
		});
	}

    /**
     * 
	 * Tests the procedure of creating a Culture with empty name value
	 */
    @Test
    void testCreateCulturaWithEmptyName() {
        assertThrows(IllegalOperationException.class, () -> {
                CulturaEntity newEntity = factory.manufacturePojo(CulturaEntity.class);
                newEntity.setNombre("");
                culturaService.createCultura(newEntity);
        });
    }



    /**
	 * Tests agains creating a Culture with a repeated name
	 *
	 * @throws IllegalOperationException
	 */
	@Test
	void testCreateCulturaWithSameName() {
		assertThrows(IllegalOperationException.class, () -> {
			CulturaEntity newEntity = factory.manufacturePojo(CulturaEntity.class);
			newEntity.setNombre(culturaList.get(0).getNombre());
			culturaService.createCultura(newEntity);
		});
	}

    /**
     * 
	 * Tests the procedure of creating a Culture with null description value
	 */
	@Test
	void testCreateCulturaWithNullDescription() {
		assertThrows(IllegalOperationException.class, () -> {
			CulturaEntity newEntity = factory.manufacturePojo(CulturaEntity.class);
			newEntity.setDescripcion(null);
			culturaService.createCultura(newEntity);
		});
	}

    /**
     * 
	 * Tests the procedure of creating a Culture with empty description value
	 */
    @Test
    void testCreateCulturaWithEmptyDescription() {
        assertThrows(IllegalOperationException.class, () -> {
                CulturaEntity newEntity = factory.manufacturePojo(CulturaEntity.class);
                newEntity.setDescripcion("");
                culturaService.createCultura(newEntity);
        });
    }

    /**
     * 
	 * Tests the procedure of creating a Culture with null urlPhoto value
	 */
	@Test
	void testCreateCulturaWithNullUrlPhoto() {
		assertThrows(IllegalOperationException.class, () -> {
			CulturaEntity newEntity = factory.manufacturePojo(CulturaEntity.class);
			newEntity.setUrlFoto(null);
			culturaService.createCultura(newEntity);
		});
	}

    /**
     * 
	 * Tests the procedure of creating a Culture with empty urlPhoto value
	 */
    @Test
    void testCreateCulturaWithEmptyUrlPhoto() {
        assertThrows(IllegalOperationException.class, () -> {
                CulturaEntity newEntity = factory.manufacturePojo(CulturaEntity.class);
                newEntity.setUrlFoto("");
                culturaService.createCultura(newEntity);
        });
    }

    /**
     * 
	 * Tests the getCulturas method
	 */
	@Test
	void testGetCulturas() {
		List<CulturaEntity> list = culturaService.getCulturas();
		assertEquals(culturaList.size(), list.size());
		for (CulturaEntity entity : list) {
			boolean found = false;
			for (CulturaEntity storedEntity : culturaList) {
				if (entity.getId().equals(storedEntity.getId())) {
					found = true;
				}
			}
			assertTrue(found);
		}
	}

    /**
     * 
	 * Tests the getCultura method
	 */
	@Test
	void testGetCultura() throws EntityNotFoundException {
		CulturaEntity entity = culturaList.get(0);
		CulturaEntity resultEntity = culturaService.getCultura(entity.getId());
		assertNotNull(resultEntity);
		assertEquals(entity.getId(), entity.getId());
        assertEquals(entity.getNombre(), entity.getNombre());
		assertEquals(entity.getDescripcion(), entity.getDescripcion());
		assertEquals(entity.getUrlFoto(), entity.getUrlFoto());
        assertEquals(entity.getRecetas(), entity.getRecetas());
	}

    /**
     * 
	 * Test against getting a non-existing Culture
	 */
	@Test
	void testGetInvalidCultura() {
		assertThrows(EntityNotFoundException.class,()->{
			culturaService.getCultura(0L);
		});
	}

    /**
     * 
	 * Test the updateCulture method 
	 */
	@Test
	void testUpdateCultura() throws EntityNotFoundException, IllegalOperationException {
		CulturaEntity entity = culturaList.get(1);
		CulturaEntity pojoEntity = factory.manufacturePojo(CulturaEntity.class);
		pojoEntity.setId(entity.getId());
		culturaService.updateCultura(entity.getId(), pojoEntity);

		CulturaEntity resp = entityManager.find(CulturaEntity.class, entity.getId());
		assertEquals(entity.getId(), resp.getId());
        assertEquals(entity.getNombre(), resp.getNombre());
		assertEquals(entity.getDescripcion(), resp.getDescripcion());
		assertEquals(entity.getUrlFoto(), resp.getUrlFoto());

	}

	/**
     * Test to verify that updating a CulturaEntity with a null nombre attribute throws IllegalOperationException.
     */
    @Test
    void testUpdateCulturaWithNullNombre() {
        assertThrows(IllegalOperationException.class, () -> {
            CulturaEntity entity = culturaList.get(0);
            CulturaEntity pojoEntity = factory.manufacturePojo(CulturaEntity.class);
            pojoEntity.setId(entity.getId());
            pojoEntity.setNombre(null);
            culturaService.updateCultura(entity.getId(), pojoEntity);
        });
    }

	/**
     * Test to verify that updating a CulturaEntity with an empty nombre attribute throws IllegalOperationException.
     */
    @Test
    void testUpdateCulturaWithEmptyNombre() {
        assertThrows(IllegalOperationException.class, () -> {
            CulturaEntity entity = culturaList.get(0);
            CulturaEntity pojoEntity = factory.manufacturePojo(CulturaEntity.class);
            pojoEntity.setId(entity.getId());
            pojoEntity.setNombre("");
            culturaService.updateCultura(entity.getId(), pojoEntity);
        });
    }

	/**
     * Test to verify that updating a CulturaEntity with a null descripcion attribute throws IllegalOperationException.
     */
    @Test
    void testUpdateCulturaWithNullDescripcion() {
        assertThrows(IllegalOperationException.class, () -> {
            CulturaEntity entity = culturaList.get(0);
            CulturaEntity pojoEntity = factory.manufacturePojo(CulturaEntity.class);
            pojoEntity.setId(entity.getId());
            pojoEntity.setDescripcion(null);
            culturaService.updateCultura(entity.getId(), pojoEntity);
        });
    }

	/**
     * Test to verify that updating a CulturaEntity with an empty descripcion attribute throws IllegalOperationException.
     */
    @Test
    void testUpdateCulturaWithEmptyDescripcion() {
        assertThrows(IllegalOperationException.class, () -> {
            CulturaEntity entity = culturaList.get(0);
            CulturaEntity pojoEntity = factory.manufacturePojo(CulturaEntity.class);
            pojoEntity.setId(entity.getId());
            pojoEntity.setDescripcion("");
            culturaService.updateCultura(entity.getId(), pojoEntity);
        });
    }

	/**
     * Test to verify that updating a CulturaEntity with a null urlFoto attribute throws IllegalOperationException.
     */
    @Test
    void testUpdateCulturaWithNullUrlFoto() {
        assertThrows(IllegalOperationException.class, () -> {
            CulturaEntity entity = culturaList.get(0);
            CulturaEntity pojoEntity = factory.manufacturePojo(CulturaEntity.class);
            pojoEntity.setId(entity.getId());
            pojoEntity.setUrlFoto(null);
            culturaService.updateCultura(entity.getId(), pojoEntity);
        });
    }

	/**
     * Test to verify that updating a CulturaEntity with an empty urlFoto attribute throws IllegalOperationException.
     */
    @Test
    void testUpdateCulturaWithEmptyUrlFoto() {
        assertThrows(IllegalOperationException.class, () -> {
            CulturaEntity entity = culturaList.get(0);
            CulturaEntity pojoEntity = factory.manufacturePojo(CulturaEntity.class);
            pojoEntity.setId(entity.getId());
            pojoEntity.setUrlFoto("");
            culturaService.updateCultura(entity.getId(), pojoEntity);
        });
    }

    /**
     * 
	 * Test the updateCulture method invalid case
	 */
	@Test
	void testUpdateCulturaInvalid() {
		assertThrows(EntityNotFoundException.class, () -> {
			CulturaEntity pojoEntity = factory.manufacturePojo(CulturaEntity.class);
			pojoEntity.setId(0L);
			culturaService.updateCultura(0L, pojoEntity);
		});
	}

    /**
     * 
	 * Test to proof the deleteCulture method 
	 */
	@Test
	void testDeleteCultura() throws EntityNotFoundException, IllegalOperationException {
		CulturaEntity entity = culturaList.get(1);
		ArrayList<RecetaEntity> recetas = new ArrayList<>();
        entity.setRecetas(recetas);
		culturaService.deleteCulture(entity.getId());
		CulturaEntity deleted = entityManager.find(CulturaEntity.class, entity.getId());
		assertNull(deleted);
	}
	
	/**
     * 
	 * Test to proof the deleteCulture method on an invalid case
	 */
	@Test
	void testDeleteInvalidCultura() {
		assertThrows(EntityNotFoundException.class, ()->{
			culturaService.deleteCulture(0L);
		});
	}

	/**
     * 
	 * Test against the deletion of a Culture that has recipes
	 */
	@Test
	void testDeleteCulturaWithReceta() {
		assertThrows(IllegalOperationException.class, () -> {
			CulturaEntity entity = culturaList.get(0);
			culturaService.deleteCulture(entity.getId());
		});
	}

	/**
     * 
	 * Test against the deletion of a Culture that has countries
	 */
	@Test
	void testDeleteCulturaWithPais() {
		assertThrows(IllegalOperationException.class, () -> {
			CulturaEntity entity = culturaList.get(0);
			culturaService.deleteCulture(entity.getId());
		});
	}
}
