package co.edu.uniandes.dse.RecetasMundiales.services;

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

import co.edu.uniandes.dse.RecetasMundiales.entities.IngredienteEntity;
import co.edu.uniandes.dse.RecetasMundiales.entities.RecetaEntity;
import co.edu.uniandes.dse.RecetasMundiales.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.RecetasMundiales.exceptions.IllegalOperationException;
import uk.co.jemos.podam.api.PodamFactory;
import uk.co.jemos.podam.api.PodamFactoryImpl;

@ExtendWith(SpringExtension.class)
@DataJpaTest
@Transactional
@Import({ RecetaIngredienteService.class, IngredienteService.class })
public class RecetaIngredienteServiceTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private RecetaIngredienteService recetaIngredienteService;

    @Autowired
    private IngredienteService ingredienteService;

    private PodamFactory factory = new PodamFactoryImpl();

    private RecetaEntity receta = new RecetaEntity();
    private List<IngredienteEntity> ingredientesList = new ArrayList<>();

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
        receta = factory.manufacturePojo(RecetaEntity.class);
        entityManager.persist(receta);

        for (int i = 0; i < 3; i++) {
            IngredienteEntity entity = factory.manufacturePojo(IngredienteEntity.class);
            entity.getRecetas().add(receta);
            entityManager.persist(entity);
            ingredientesList.add(entity);
            receta.getIngredientes().add(entity);
        }
    }

    @Test
    void testGetIngredientes() throws EntityNotFoundException {
        List<IngredienteEntity> ingredientesEntities = recetaIngredienteService.getIngredientes(receta.getId());

        assertEquals(ingredientesList.size(), ingredientesEntities.size());

        for (int i = 0; i < ingredientesList.size(); i++) {
            assertTrue(ingredientesEntities.contains(ingredientesList.get(0)));
        }
    }

    @Test
    void testGetIngredientesInvalidReceta() {
        assertThrows(EntityNotFoundException.class, () -> {
            recetaIngredienteService.getIngredientes(0L);
        });
    }

    @Test
    void testGetIngrediente() throws EntityNotFoundException, IllegalOperationException {
        IngredienteEntity ingredienteEntity = ingredientesList.get(0);
        IngredienteEntity response = recetaIngredienteService.getIngrediente(receta.getId(), ingredienteEntity.getId());
        assertNotNull(response);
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

    @Test
    void testGetInvalidIngrediente() {
        assertThrows(EntityNotFoundException.class, () -> {
            recetaIngredienteService.getIngrediente(receta.getId(), 0L);
        });
    }

    @Test
    void testGetIngredienteNotAssociatedReceta() {
        assertThrows(IllegalOperationException.class, () -> {
            RecetaEntity recetaEntity = factory.manufacturePojo(RecetaEntity.class);
            entityManager.persist(recetaEntity);

            IngredienteEntity ingredienteEntity = factory.manufacturePojo(IngredienteEntity.class);
            entityManager.persist(ingredienteEntity);

            recetaIngredienteService.getIngrediente(recetaEntity.getId(), ingredienteEntity.getId());
        });
    }

    @Test
    void testAddIngrediente() throws EntityNotFoundException, IllegalOperationException {
        IngredienteEntity newIngrediente = factory.manufacturePojo(IngredienteEntity.class);
        ingredienteService.createIngrediente(newIngrediente);

        IngredienteEntity ingredienteEntity = recetaIngredienteService.addIngrediente(receta.getId(),
                newIngrediente.getId());
        assertNotNull(ingredienteEntity);

        assertEquals(ingredienteEntity.getId(), newIngrediente.getId());
        assertEquals(ingredienteEntity.getNombre(), newIngrediente.getNombre());
        assertEquals(ingredienteEntity.getRecetas(), newIngrediente.getRecetas());
        assertEquals(ingredienteEntity.getUrlFoto(), newIngrediente.getUrlFoto());

        IngredienteEntity lastIngrediente = recetaIngredienteService.getIngrediente(receta.getId(),
                newIngrediente.getId());
        assertEquals(lastIngrediente.getId(), newIngrediente.getId());
        assertEquals(lastIngrediente.getNombre(), newIngrediente.getNombre());
        assertEquals(lastIngrediente.getRecetas(), newIngrediente.getRecetas());
        assertEquals(lastIngrediente.getUrlFoto(), newIngrediente.getUrlFoto());
    }

    @Test
    void testAddIngredienteInvalidReceta() {
        assertThrows(EntityNotFoundException.class, () -> {
            IngredienteEntity newIngrediente = factory.manufacturePojo(IngredienteEntity.class);
            ingredienteService.createIngrediente(newIngrediente);
            recetaIngredienteService.addIngrediente(0L, newIngrediente.getId());
        });
    }

    @Test
    void testAddInvalidIngrediente() {
        assertThrows(EntityNotFoundException.class, () -> {
            recetaIngredienteService.addIngrediente(receta.getId(), 0L);
        });
    }

    @Test
    void testReplaceIngredientes() throws EntityNotFoundException, IllegalOperationException {
        List<IngredienteEntity> nuevaLista = new ArrayList<>();

        for (int i = 0; i < 3; i++) {
            IngredienteEntity entity = factory.manufacturePojo(IngredienteEntity.class);
            entityManager.persist(entity);
            nuevaLista.add(entity);
        }

        recetaIngredienteService.replaceIngredientes(receta.getId(), nuevaLista);
        List<IngredienteEntity> ingredientesEntities = entityManager.find(RecetaEntity.class, receta.getId())
                .getIngredientes();
        for (IngredienteEntity item : nuevaLista) {
            assertTrue(ingredientesEntities.contains(item));
        }
    }

    @Test
    void testReplaceIngredientesInvalidReceta() {
        assertThrows(EntityNotFoundException.class, () -> {
            List<IngredienteEntity> nuevaLista = new ArrayList<>();
            for (int i = 0; i < 3; i++) {
                IngredienteEntity entity = factory.manufacturePojo(IngredienteEntity.class);
                ingredienteService.createIngrediente(entity);
                nuevaLista.add(entity);
            }
            recetaIngredienteService.replaceIngredientes(0L, nuevaLista);
        });
    }

    @Test
    void testReplaceInvalidIngredientes() {
        assertThrows(EntityNotFoundException.class, () -> {
            List<IngredienteEntity> nuevaLista = new ArrayList<>();
            IngredienteEntity entity = factory.manufacturePojo(IngredienteEntity.class);
            entity.setId(0L);
            nuevaLista.add(entity);
            recetaIngredienteService.replaceIngredientes(receta.getId(), nuevaLista);
        });
    }

    @Test
    void testRemoveIngrediente() throws EntityNotFoundException {
        for (IngredienteEntity ingrediente : ingredientesList) {
            recetaIngredienteService.removeIngrediente(receta.getId(), ingrediente.getId());
        }
        assertTrue(recetaIngredienteService.getIngredientes(receta.getId()).isEmpty());
    }

    @Test
    void testRemoveIngredienteInvalidReceta() {
        assertThrows(EntityNotFoundException.class, () -> {
            for (IngredienteEntity ingrediente : ingredientesList) {
                recetaIngredienteService.removeIngrediente(0L, ingrediente.getId());
            }
        });
    }

    @Test
    void testRemoveInvalidIngrediente() {
        assertThrows(EntityNotFoundException.class, () -> {
            recetaIngredienteService.removeIngrediente(receta.getId(), 0L);
        });
    }
}
