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
@Import({ RecetaService.class, RecetaIngredienteService.class })
public class RecetaIngredienteServiceTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private RecetaIngredienteService recetaIngredienteService;

    private PodamFactory factory = new PodamFactoryImpl();

    private List<IngredienteEntity> ingredientesList = new ArrayList<>();
    private List<RecetaEntity> recetasList = new ArrayList<>();

    @BeforeEach
    void setUp() {
        clearData();
        insertData();
    }

    private void clearData() {
        entityManager.getEntityManager().createQuery("delete from RecetaEntity").executeUpdate();
        entityManager.getEntityManager().createQuery("delete from IngredienteEntity").executeUpdate();
    }

    private void insertData() {
        for (int i = 0; i < 3; i++) {
            IngredienteEntity ingrediente = factory.manufacturePojo(IngredienteEntity.class);
            entityManager.persist(ingrediente);
            ingredientesList.add(ingrediente);
        }
        for (int i = 0; i < 3; i++) {
            RecetaEntity entity = factory.manufacturePojo(RecetaEntity.class);
            entityManager.persist(entity);
            recetasList.add(entity);
            if (i == 0) {
                ingredientesList.get(i).setRecetas(recetasList);
                entity.getIngredientes().add(ingredientesList.get(i));
            }
        }
    }

    @Test
    void testGetIngredientes() throws EntityNotFoundException {
        List<IngredienteEntity> list = recetaIngredienteService.getIngredientes(recetasList.get(0).getId());
        assertEquals(1, list.size());
    }

    @Test
    void testGetIngredientesInvalidReceta() {
        assertThrows(EntityNotFoundException.class, () -> {
            recetaIngredienteService.getIngredientes(0L);
        });
    }

    @Test
    void testGetIngrediente() throws EntityNotFoundException, IllegalOperationException {
        RecetaEntity entity = recetasList.get(0);
        IngredienteEntity ingredienteEntity = ingredientesList.get(0);
        IngredienteEntity response = recetaIngredienteService.getIngrediente(entity.getId(), ingredienteEntity.getId());

        assertEquals(ingredienteEntity.getId(), response.getId());
        assertEquals(ingredienteEntity.getNombre(), response.getNombre());
        assertEquals(ingredienteEntity.getRecetas(), response.getRecetas());
        assertEquals(ingredienteEntity.getUrlFoto(), response.getUrlFoto());
    }

    @Test
    void testGetIngredienteInvalidReceta() {
        assertThrows(EntityNotFoundException.class, () -> {
            IngredienteEntity ingredienteEntity = ingredientesList.get(0);
            recetaIngredienteService.getIngrediente(0L, ingredienteEntity.getId());
        });
    }
}
