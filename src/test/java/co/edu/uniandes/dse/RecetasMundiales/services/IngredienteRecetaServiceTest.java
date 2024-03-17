package co.edu.uniandes.dse.RecetasMundiales.services;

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

import co.edu.uniandes.dse.RecetasMundiales.entities.IngredienteEntity;
import co.edu.uniandes.dse.RecetasMundiales.entities.RecetaEntity;
import co.edu.uniandes.dse.RecetasMundiales.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.RecetasMundiales.exceptions.IllegalOperationException;
import uk.co.jemos.podam.api.PodamFactory;
import uk.co.jemos.podam.api.PodamFactoryImpl;

@ExtendWith(SpringExtension.class)
@DataJpaTest
@Transactional
@Import({ IngredienteService.class, IngredienteRecetaService.class })
public class IngredienteRecetaServiceTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private IngredienteRecetaService ingredienteRecetaService;

    private PodamFactory factory = new PodamFactoryImpl();

    private List<RecetaEntity> recetasList = new ArrayList<>();
    private List<IngredienteEntity> ingredientesList = new ArrayList<>();

    @BeforeEach
    void setUp() {
        clearData();
        insertData();
    }

    private void clearData() {
        entityManager.getEntityManager().createQuery("delete from IngredienteEntity").executeUpdate();
        entityManager.getEntityManager().createQuery(("delete from RecetaEntity")).executeUpdate();
    }

    private void insertData() {
        for (int i = 0; i < 3; i++) {
            RecetaEntity receta = factory.manufacturePojo(RecetaEntity.class);
            entityManager.persist(receta);
            recetasList.add(receta);
        }
        for (int i = 0; i < 3; i++) {
            IngredienteEntity entity = factory.manufacturePojo(IngredienteEntity.class);
            entityManager.persist(entity);
            ingredientesList.add(entity);
            if (i == 0) {
                recetasList.get(i).setIngredientes(ingredientesList);
                entity.getRecetas().add(recetasList.get(i));
            }
        }
    }

    @Test
    void testGetRecetas() throws EntityNotFoundException {
        List<RecetaEntity> list = ingredienteRecetaService.getRecetas(ingredientesList.get(0).getId());
        assertEquals(1, list.size());
    }

    @Test
    void testGetRecetasInvalidIngrediente() {
        assertThrows(EntityNotFoundException.class, () -> {
            ingredienteRecetaService.getRecetas(0L);
        });
    }

    @Test
    void testGetReceta() throws EntityNotFoundException, IllegalOperationException {
        IngredienteEntity entity = ingredientesList.get(0);
        RecetaEntity recetaEntity = recetasList.get(0);
        RecetaEntity response = ingredienteRecetaService.getReceta(entity.getId(), recetaEntity.getId());

        assertEquals(recetaEntity.getId(), response.getId());
        assertEquals(recetaEntity.getNombre(), response.getNombre());
        assertEquals(recetaEntity.getComentarios(), response.getComentarios());
        assertEquals(recetaEntity.getDescripcion(), response.getDescripcion());
        assertEquals(recetaEntity.getProcesoPreparacion(), response.getProcesoPreparacion());
    }

    @Test
    void testGetRecetaInvalidIngrediente() {
        assertThrows(EntityNotFoundException.class, () -> {
            RecetaEntity recetaEntity = recetasList.get(0);
            ingredienteRecetaService.getReceta(0L, recetaEntity.getId());
        });
    }

    @Test
    void testGetInvalidReceta() {
        assertThrows(EntityNotFoundException.class, () -> {
            ingredienteRecetaService.getReceta(ingredientesList.get(0).getId(), 0L);
        });
    }

    @Test
    void testGetNotAssociatedReceta() {
        assertThrows(IllegalOperationException.class, () -> {
            IngredienteEntity ingredienteEntity = factory.manufacturePojo(IngredienteEntity.class);
            entityManager.persist(ingredienteEntity);

            RecetaEntity recetaEntity = factory.manufacturePojo(RecetaEntity.class);
            entityManager.persist(recetaEntity);

            ingredienteRecetaService.getReceta(ingredienteEntity.getId(), recetaEntity.getId());
        });
    }
}
