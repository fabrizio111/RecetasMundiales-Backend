package co.edu.uniandes.dse.recetasmundiales.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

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
@Import({ CulturaService.class, CulturaRecetaService.class })
public class CulturaRecetaServiceTest {
    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private CulturaRecetaService culturaRecetaService;

    private PodamFactory factory = new PodamFactoryImpl();

    private List<RecetaEntity> recetasList = new ArrayList<>();
    private List<CulturaEntity> culturasList = new ArrayList<>();

    @BeforeEach
    void setUp() {
        clearData();
        insertData();
    }

    private void clearData() {
        entityManager.getEntityManager().createQuery("delete from PaisEntity").executeUpdate();
        entityManager.getEntityManager().createQuery("delete from RecetaEntity").executeUpdate();
        entityManager.getEntityManager().createQuery("delete from CulturaEntity").executeUpdate();
    }

    private void insertData() {
        for (int i = 0; i < 3; i++) {
            RecetaEntity receta = factory.manufacturePojo(RecetaEntity.class);
            entityManager.persist(receta);
            recetasList.add(receta);
        }
        for (int i = 0; i < 3; i++) {
            CulturaEntity entity = factory.manufacturePojo(CulturaEntity.class);
            entityManager.persist(entity);
            culturasList.add(entity);
            if (i == 0) {
                recetasList.get(i).setCulturas(culturasList);
                entity.getRecetas().add(recetasList.get(i));
            }
        }
    }

    @Test
    void testGetRecetas() throws EntityNotFoundException {
        List<RecetaEntity> list = culturaRecetaService.getRecetas(culturasList.get(0).getId());
        assertEquals(1, list.size());
    }

    @Test
    void testGetRecetasInvalidCultura() {
        assertThrows(EntityNotFoundException.class, () -> {
            // Attempt to retrieve recetas for an invalid cultura ID
            culturaRecetaService.getRecetas(0L);
        });
    }

    @Test
    void testGetReceta() throws EntityNotFoundException, IllegalOperationException {
        CulturaEntity culturaEntity = culturasList.get(0); // Assuming you have a list of culturas
        RecetaEntity recetaEntity = recetasList.get(0); // Assuming you have a list of recetas

        RecetaEntity response = culturaRecetaService.getReceta(culturaEntity.getId(), recetaEntity.getId());

        assertEquals(recetaEntity.getId(), response.getId());
        assertEquals(recetaEntity.getNombre(), response.getNombre());
        assertEquals(recetaEntity.getComentarios(), response.getComentarios());
        assertEquals(recetaEntity.getDescripcion(), response.getDescripcion());
        assertEquals(recetaEntity.getProcesoPreparacion(), response.getProcesoPreparacion());
    }

    @Test
    void testGetRecetaInvalidCultura() {
        assertThrows(EntityNotFoundException.class, () -> {
            RecetaEntity recetaEntity = recetasList.get(0); // Assuming you have a list of recetas
            culturaRecetaService.getReceta(0L, recetaEntity.getId());
        });
    }

    @Test
    void testGetInvalidReceta() {
        assertThrows(EntityNotFoundException.class, () -> {
            CulturaEntity culturaEntity = culturasList.get(0); // Assuming you have a list of culturas
            culturaRecetaService.getReceta(culturaEntity.getId(), 0L);
        });
    }

    @Test
    void testGetNotAssociatedReceta() {
        assertThrows(IllegalOperationException.class, () -> {
            CulturaEntity culturaEntity = culturasList.get(0); // Assuming you have a list of culturas
            RecetaEntity recetaEntity = factory.manufacturePojo(RecetaEntity.class);
            entityManager.persist(recetaEntity);

            culturaRecetaService.getReceta(culturaEntity.getId(), recetaEntity.getId());
        });
    }
}
