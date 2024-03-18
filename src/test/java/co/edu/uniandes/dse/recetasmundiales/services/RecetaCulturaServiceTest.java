package co.edu.uniandes.dse.recetasmundiales.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.transaction.annotation.Transactional;

import co.edu.uniandes.dse.recetasmundiales.entities.CulturaEntity;
import co.edu.uniandes.dse.recetasmundiales.entities.RecetaEntity;
import co.edu.uniandes.dse.recetasmundiales.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.recetasmundiales.exceptions.IllegalOperationException;
import uk.co.jemos.podam.api.PodamFactory;
import uk.co.jemos.podam.api.PodamFactoryImpl;

@ExtendWith(SpringExtension.class)
@DataJpaTest
@Transactional
@Import({ RecetaCulturaService.class, CulturaService.class })
public class RecetaCulturaServiceTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private RecetaCulturaService recetaCulturaService;

    @Autowired
    private CulturaService culturaService;

    private PodamFactory factory = new PodamFactoryImpl();

    private RecetaEntity receta = new RecetaEntity();
    private List<CulturaEntity> culturasList = new ArrayList<>();

    @BeforeEach
    void setUp() {
        clearData();
        insertData();
    }

    private void clearData() {
        entityManager.getEntityManager().createQuery("delete from RecetaEntity").executeUpdate();
        entityManager.getEntityManager().createQuery("delete from CulturaEntity").executeUpdate();
    }

    private void insertData() {
        receta = factory.manufacturePojo(RecetaEntity.class);
        entityManager.persist(receta);

        for (int i = 0; i < 3; i++) {
            CulturaEntity entity = factory.manufacturePojo(CulturaEntity.class);
            entity.getRecetas().add(receta);
            entityManager.persist(entity);
            culturasList.add(entity);
            receta.getCulturas().add(entity);
        }
    }

    @Test
    void testGetCulturas() throws EntityNotFoundException {
        // Get the list of cultures associated with the recipe
        List<CulturaEntity> culturasEntities = recetaCulturaService.getCulturas(receta.getId());

        // Check if the size of the retrieved list matches the expected size
        assertEquals(culturasList.size(), culturasEntities.size());

        // Iterate over each culture in the expected list and check if it exists in the
        // retrieved list
        for (int i = 0; i < culturasList.size(); i++) {
            assertTrue(culturasEntities.contains(culturasList.get(0)));
        }
    }

    @Test
    void testAddRecetaToExistingCulture() throws EntityNotFoundException {
        // Assuming you have existing recetaId and culturaId in the database
        Long recetaId = 1L;
        Long culturaId = 1L;

        RecetaEntity addedReceta = recetaCulturaService.addReceta(recetaId, culturaId);

        // Assert that the returned RecetaEntity is not null
        assertNotNull(addedReceta);

        // Add more assertions if necessary
    }

    @Test
    void testAddRecetaWithInvalidRecipe() {
        assertThrows(EntityNotFoundException.class, () -> {
            // Assuming you have a valid culturaId but an invalid recetaId
            Long culturaId = 1L;
            Long invalidRecetaId = 100L;

            recetaCulturaService.addReceta(invalidRecetaId, culturaId);
        });
    }

    @Test
    void testGetCulturaWithInvalidRecetaId() {
        assertThrows(EntityNotFoundException.class, () -> {
            // Assuming you have a valid culturaId
            Long culturaId = 1L;
            // Assuming you have an invalid recetaId that doesn't exist in the database
            Long invalidRecetaId = 100L;
            recetaCulturaService.getCultura(culturaId, invalidRecetaId);
        });
    }


    @Test
    void testAddRecetaToMissingCulture() {
        assertThrows(EntityNotFoundException.class, () -> {
            // Assuming you have a valid recetaId but an invalid culturaId
            Long recetaId = 1L;
            Long missingCulturaId = 100L;

            recetaCulturaService.addReceta(recetaId, missingCulturaId);
        });
    }

    @Test
    void testGetCulturasInvalidReceta() {
        assertThrows(EntityNotFoundException.class, () -> {
            recetaCulturaService.getCulturas(0L);
        });
    }

    @Test
    void testGetCultura() throws EntityNotFoundException, IllegalOperationException {
        CulturaEntity culturaEntity = culturasList.get(0);
        CulturaEntity response = recetaCulturaService.getCultura(culturaEntity.getId(), receta.getId());
        assertNotNull(response);
        assertEquals(culturaEntity.getId(), response.getId());
        assertEquals(culturaEntity.getNombre(), response.getNombre());
        assertEquals(culturaEntity.getDescripcion(), response.getDescripcion());
        assertEquals(culturaEntity.getUrlFoto(), response.getUrlFoto());
    }

    @Test
    void testGetCulturaInvalidReceta() {
        assertThrows(EntityNotFoundException.class, () -> {
            CulturaEntity culturaEntity = culturasList.get(0);
            recetaCulturaService.getCultura(0L, culturaEntity.getId());
        });
    }

    @Test
    void testGetInvalidCultura() {
        assertThrows(EntityNotFoundException.class, () -> {
            recetaCulturaService.getCultura(receta.getId(), 0L);
        });
    }

    @Test
    void testGetCulturaNotAssociatedReceta() {
        assertThrows(IllegalOperationException.class, () -> {
            RecetaEntity recetaEntity = factory.manufacturePojo(RecetaEntity.class);
            entityManager.persist(recetaEntity);

            CulturaEntity culturaEntity = factory.manufacturePojo(CulturaEntity.class);
            entityManager.persist(culturaEntity);

            recetaCulturaService.getCultura(culturaEntity.getId(), recetaEntity.getId());
        });
    }

    @Test
    void testAddCultura() throws EntityNotFoundException, IllegalOperationException {
        // Create a new CulturaEntity
        CulturaEntity newCultura = factory.manufacturePojo(CulturaEntity.class);
        culturaService.createCultura(newCultura);

        // Create a new RecetaEntity
        RecetaEntity receta = factory.manufacturePojo(RecetaEntity.class);
        entityManager.persist(receta);

        // Add the cultura to the receta
        CulturaEntity culturaEntity = recetaCulturaService.addCultura(receta.getId(), newCultura.getId());
        assertNotNull(culturaEntity);

        // Validate that the added cultura matches the expected values
        assertEquals(culturaEntity.getId(), newCultura.getId());
        assertEquals(culturaEntity.getNombre(), newCultura.getNombre());
        assertEquals(culturaEntity.getDescripcion(), newCultura.getDescripcion());
        assertEquals(culturaEntity.getUrlFoto(), newCultura.getUrlFoto());

        // Retrieve the last added cultura and validate its attributes
        CulturaEntity lastCultura = recetaCulturaService.getCultura(newCultura.getId(), receta.getId());
        assertEquals(lastCultura.getId(), newCultura.getId());
        assertEquals(lastCultura.getNombre(), newCultura.getNombre());
        assertEquals(lastCultura.getDescripcion(), newCultura.getDescripcion());
        assertEquals(lastCultura.getUrlFoto(), newCultura.getUrlFoto());
    }

    @Test
    void testAddCulturaInvalidReceta() {
        assertThrows(EntityNotFoundException.class, () -> {
            // Create a new cultura entity
            CulturaEntity newCultura = factory.manufacturePojo(CulturaEntity.class);
            culturaService.createCultura(newCultura);

            // Attempt to add the cultura to an invalid receta (ID = 0)
            recetaCulturaService.addCultura(0L, newCultura.getId());
        });
    }

    @Test
    void testAddInvalidCultura() {
        assertThrows(EntityNotFoundException.class, () -> {
            // Attempt to add a cultura to a valid receta with an invalid cultura ID (ID =
            // 0)
            recetaCulturaService.addCultura(receta.getId(), 0L);
        });
    }

    @Test
    void testReplaceCulturas() throws EntityNotFoundException, IllegalOperationException {
        // Create a list of nuevaLista CulturaEntities
        List<CulturaEntity> nuevaLista = new ArrayList<>();
        for (int i = 0; i < 3; i++) {
            CulturaEntity entity = factory.manufacturePojo(CulturaEntity.class);
            entityManager.persist(entity);
            nuevaLista.add(entity);
        }

        // Replace the culturas associated with the receta with nuevaLista
        recetaCulturaService.replaceCulturas(receta.getId(), nuevaLista);

        // Retrieve the updated list of culturas associated with the receta
        List<CulturaEntity> culturasEntities = entityManager.find(RecetaEntity.class, receta.getId())
                .getCulturas();

        // Ensure that each cultura in nuevaLista is now associated with the receta
        for (CulturaEntity item : nuevaLista) {
            assertTrue(culturasEntities.contains(item));
        }
    }

    @Test
    void testReplaceCulturasInvalidReceta() {
        assertThrows(EntityNotFoundException.class, () -> {
            List<CulturaEntity> nuevaLista = new ArrayList<>();
            for (int i = 0; i < 3; i++) {
                CulturaEntity entity = factory.manufacturePojo(CulturaEntity.class);
                culturaService.createCultura(entity);
                nuevaLista.add(entity);
            }
            recetaCulturaService.replaceCulturas(0L, nuevaLista);
        });
    }

    @Test
    void testReplaceInvalidCulturas() {
        assertThrows(EntityNotFoundException.class, () -> {
            List<CulturaEntity> nuevaLista = new ArrayList<>();
            CulturaEntity entity = factory.manufacturePojo(CulturaEntity.class);
            entity.setId(0L);
            nuevaLista.add(entity);
            recetaCulturaService.replaceCulturas(receta.getId(), nuevaLista);
        });
    }

    @Test
    void testRemoveCultura() throws EntityNotFoundException {
        for (CulturaEntity cultura : culturasList) {
            recetaCulturaService.removeCultura(receta.getId(), cultura.getId());
        }
        assertTrue(recetaCulturaService.getCulturas(receta.getId()).isEmpty());
    }

    @Test
    void testRemoveCulturaInvalidReceta() {
        assertThrows(EntityNotFoundException.class, () -> {
            for (CulturaEntity cultura : culturasList) {
                recetaCulturaService.removeCultura(0L, cultura.getId());
            }
        });
    }

    @Test
    void testRemoveInvalidCultura() {
        assertThrows(EntityNotFoundException.class, () -> {
            recetaCulturaService.removeCultura(receta.getId(), 0L);
        });
    }

}
