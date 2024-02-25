package co.edu.uniandes.dse.RecetasMundiales.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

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
@Import(RecetaDietaService.class)
public class RecetaDietaServiceTest {

    @Autowired
    private RecetaDietaService recetaDietaService;

    @Autowired
    private TestEntityManager entityManager;

    private PodamFactory factory = new PodamFactoryImpl();

    private RecetaEntity recetaEntity;

    private DietaEntity dietaEntity;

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
        recetaEntity = factory.manufacturePojo(RecetaEntity.class);
        entityManager.persist(recetaEntity);

        dietaEntity = factory.manufacturePojo(DietaEntity.class);
        //Se fija un tipo particular para tener un valor conocido.
        dietaEntity.setTipo(DietaEntity.TipoDieta.ESTANDAR);
        entityManager.persist(dietaEntity);

        recetaEntity.setDieta(dietaEntity);
        dietaEntity.getRecetas().add(recetaEntity);
	}

    /**
	 * Prueba para asociar una receta y una dieta.
	 *
	 */
	@Test
	void testAddDieta() throws EntityNotFoundException, IllegalOperationException{
		DietaEntity newDieta = factory.manufacturePojo(DietaEntity.class);
		entityManager.persist(newDieta);

		DietaEntity dietaPersistencia= recetaDietaService.addDieta(recetaEntity.getId(), newDieta.getId());
		assertNotNull(dietaPersistencia);

        assertEquals(dietaPersistencia.getId(), newDieta.getId());
        assertEquals(dietaPersistencia.getTipo(), newDieta.getTipo());
        assertEquals(dietaPersistencia.getDescripcion(), newDieta.getDescripcion());
        assertEquals(dietaPersistencia.getUrlFoto(), newDieta.getUrlFoto());

		DietaEntity lastDieta = recetaDietaService.getDieta(recetaEntity.getId());

        assertEquals(lastDieta.getId(), newDieta.getId());
        assertEquals(lastDieta.getTipo(), newDieta.getTipo());
        assertEquals(lastDieta.getDescripcion(), newDieta.getDescripcion());
        assertEquals(lastDieta.getUrlFoto(), newDieta.getUrlFoto());
	}

    /**
	 * Prueba para asociar una dieta que no existe y una receta.
	 *
	 */

	@Test
	void testAddDietaInvalidDieta() {
		assertThrows(EntityNotFoundException.class, () -> {
			DietaEntity newDieta = factory.manufacturePojo(DietaEntity.class);
			entityManager.persist(newDieta);
			recetaDietaService.addDieta(recetaEntity.getId(), 0L);
		});
	}

    /**
	 * Prueba para asociar una dieta y una receta que no existe.
	 */
	@Test
	void testAddDietaInvalidReceta() {
		assertThrows(EntityNotFoundException.class, () -> {
			DietaEntity newDieta = factory.manufacturePojo(DietaEntity.class);
			entityManager.persist(newDieta);
			recetaDietaService.addDieta(0L, newDieta.getId());
		});
	}

    /**
	 * Prueba para consultar una dieta de una receta.
	 */
	@Test
	void testGetDieta() throws EntityNotFoundException, IllegalOperationException{
		DietaEntity dietaPersistencia = recetaDietaService.getDieta(recetaEntity.getId());
		assertNotNull(dietaPersistencia);

        assertEquals(dietaEntity.getId(), dietaPersistencia.getId());
        assertEquals(dietaEntity.getTipo(), dietaPersistencia.getTipo());
        assertEquals(dietaEntity.getDescripcion(), dietaPersistencia.getDescripcion());
        assertEquals(dietaEntity.getUrlFoto(), dietaPersistencia.getUrlFoto());
	}

    /**
	 * Prueba para consultar una dieta de una receta que no existe.
	 */
	@Test
	void testGetRecetaInvalidReceta() {
		assertThrows(EntityNotFoundException.class, () -> {
			recetaDietaService.getDieta(0L);
		});
	}

    /**
	 * Prueba para consultar una dieta que es nula de una receta.
	 */
	@Test
	void testGetRecetaInvalidDieta() {
		assertThrows(EntityNotFoundException.class, () -> {
            RecetaEntity newReceta = factory.manufacturePojo(RecetaEntity.class);
            entityManager.persist(newReceta);
			recetaDietaService.getDieta(newReceta.getId());
		});
	}

    /**
	 * Prueba para remplazar la dieta de una receta.
	 */
	@Test
	void testReplaceDieta() throws EntityNotFoundException {
		DietaEntity newDieta = factory.manufacturePojo(DietaEntity.class);
        newDieta.setTipo(DietaEntity.TipoDieta.VEGETARIANA);
        entityManager.persist(newDieta);
		recetaDietaService.replaceDieta(recetaEntity.getId(), newDieta.getId());

		RecetaEntity recetaPersistencia = entityManager.find(RecetaEntity.class, recetaEntity.getId());
		assertTrue(recetaPersistencia.getDieta().equals(newDieta));
	}

    /**
	 * Prueba para remplazar la dieta de una receta con una dieta que no existe.
	 */
	@Test
	void testReplaceDietaInvalidDieta() throws EntityNotFoundException {
		assertThrows(EntityNotFoundException.class, () -> {
			recetaDietaService.replaceDieta(recetaEntity.getId(), 0L);

		});
	}

    /**
    * Prueba para remplazar la dieta de una receta que no existe.
    */
	@Test
	void testReplaceDietaInvalidReceta() {
		assertThrows(EntityNotFoundException.class, () -> {
			recetaDietaService.replaceDieta(0L, dietaEntity.getId());
		});
	}

    /**
     * Prueba para desasociar la dieta de una receta.
     */
	@Test
	public void testRemoveDieta() throws EntityNotFoundException {
		recetaDietaService.removeDieta(recetaEntity.getId());
		RecetaEntity recetaPersistencia = entityManager.find(RecetaEntity.class, recetaEntity.getId());
		assertNull(recetaPersistencia.getDieta());
	}

    /**
     * Prueba para desasociar la dieta de una receta que no existe.
     */
	@Test
	public void testRemoveDietaInvalidReceta(){
		assertThrows(EntityNotFoundException.class, ()->{
			recetaDietaService.removeDieta(0L);
		});
	}

    /**
     * Prueba para desasociar la dieta de una receta que no tiene una dieta asociada.
     */
    @Test
    public void testRemoveDietaNotAssociatedDieta(){
        assertThrows(EntityNotFoundException.class, ()->{
            RecetaEntity newReceta = factory.manufacturePojo(RecetaEntity.class);
            entityManager.persist(newReceta);
            recetaDietaService.removeDieta(newReceta.getId());
        });
    }

}
