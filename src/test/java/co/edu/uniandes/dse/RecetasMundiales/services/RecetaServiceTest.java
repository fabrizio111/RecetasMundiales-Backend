package co.edu.uniandes.dse.RecetasMundiales.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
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

import co.edu.uniandes.dse.RecetasMundiales.entities.RecetaEntity;
import co.edu.uniandes.dse.RecetasMundiales.entities.UsuarioEntity;
import co.edu.uniandes.dse.RecetasMundiales.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.RecetasMundiales.exceptions.IllegalOperationException;
import uk.co.jemos.podam.api.PodamFactory;
import uk.co.jemos.podam.api.PodamFactoryImpl;

@ExtendWith(SpringExtension.class)
@DataJpaTest
@Transactional
@Import(RecetaService.class)
public class RecetaServiceTest {
    
    @Autowired
    private RecetaService recetaService;

    @Autowired
    private TestEntityManager entityManager;

    private PodamFactory factory = new PodamFactoryImpl();

    private List<RecetaEntity> recetaList = new ArrayList<>();
    private List<UsuarioEntity> usuarioList = new ArrayList<>();

    @BeforeEach
    void setUp() {
        clearData();
        insertData();
    }

    private void clearData() {
        entityManager.getEntityManager().createQuery("delete from RecetaEntity");
        entityManager.getEntityManager().createQuery("delete from UsuarioEntity");
    }

    private void insertData() {
        for (int i = 0; i < 3; i++) {
            UsuarioEntity usuarioEntity = factory.manufacturePojo(UsuarioEntity.class);
            entityManager.persist(usuarioEntity);
            usuarioList.add(usuarioEntity);
        }

        for (int i = 0; i < 3; i++) {
            RecetaEntity recetaEntity = factory.manufacturePojo(RecetaEntity.class);
            recetaEntity.setUsuario(usuarioList.get(0));
            entityManager.persist(recetaEntity);
            recetaList.add(recetaEntity);
        }
    }

    @Test
    void testCreateReceta() throws EntityNotFoundException, IllegalOperationException {
        RecetaEntity newEntity = factory.manufacturePojo(RecetaEntity.class);
        newEntity.setUsuario(usuarioList.get(0));
        RecetaEntity result = recetaService.createReceta(newEntity);
        assertNotNull(result);
        RecetaEntity entity = entityManager.find(RecetaEntity.class, result.getId());
        assertEquals(newEntity.getId(), entity.getId());
        assertEquals(newEntity.getNombre(), entity.getNombre());
        assertEquals(newEntity.getDescripcion(), entity.getDescripcion());
        assertEquals(newEntity.getFotos(), entity.getFotos());
        assertEquals(newEntity.getDieta(), entity.getDieta());
        assertEquals(newEntity.getCulturas(), entity.getCulturas());
        assertEquals(newEntity.getIngredientes(), entity.getIngredientes());
        assertEquals(newEntity.getProcesoPreparacion(), entity.getProcesoPreparacion());
    }

    @Test
    void testCreateRecetaWithInValidUsuario() {
        assertThrows(IllegalOperationException.class, () -> {
            RecetaEntity newEntity = factory.manufacturePojo(RecetaEntity.class);
            UsuarioEntity usuarioEntity = new UsuarioEntity();
            usuarioEntity.setId(0L);
            newEntity.setUsuario(usuarioEntity);
            recetaService.createReceta(newEntity);
        });
    }

    @Test
    void testGetRecetas() {
        List<RecetaEntity> list = recetaService.getRecetas();
        assertEquals(recetaList.size(), list.size());
        for (RecetaEntity entity : list) {
            boolean found = false;
            for (RecetaEntity storedEntity : recetaList) {
                if (entity.getId().equals(storedEntity.getId())) {
                    found = true;
                }
            }
            assertTrue(found);
        }
    }

    @Test
    void testGetReceta() throws EntityNotFoundException {
        RecetaEntity entity = recetaList.get(0);
        RecetaEntity resultEntity = recetaService.getReceta(entity.getId());
        assertNotNull(resultEntity);
        assertEquals(entity.getId(), resultEntity.getId());
        assertEquals(entity.getNombre(), resultEntity.getNombre());
        assertEquals(entity.getDescripcion(), resultEntity.getDescripcion());
        assertEquals(entity.getCulturas(), resultEntity.getCulturas());
        assertEquals(entity.getFotos(), resultEntity.getFotos());
        assertEquals(entity.getIngredientes(), resultEntity.getIngredientes());
        assertEquals(entity.getProcesoPreparacion(), resultEntity.getProcesoPreparacion());
    }

    @Test
    void testGetInvalidReceta() {
        assertThrows(EntityNotFoundException.class, ()->{
            recetaService.getReceta(0L);
        });
    }

    @Test
    void testUpdateReceta() throws EntityNotFoundException, IllegalOperationException {
        RecetaEntity entity = recetaList.get(0);
        RecetaEntity pojoEntity = factory.manufacturePojo(RecetaEntity.class);
        pojoEntity.setId(entity.getId());
        recetaService.updateReceta(entity.getId(), pojoEntity);

        RecetaEntity resp = entityManager.find(RecetaEntity.class, entity.getId());
        assertEquals(pojoEntity.getId(), resp.getId());
        assertEquals(pojoEntity.getNombre(), resp.getNombre());
        assertEquals(pojoEntity.getDescripcion(), resp.getDescripcion());
        assertEquals(pojoEntity.getCulturas(), resp.getCulturas());
        assertEquals(pojoEntity.getFotos(), resp.getFotos());
        assertEquals(pojoEntity.getIngredientes(), resp.getIngredientes());
        assertEquals(pojoEntity.getProcesoPreparacion(), resp.getProcesoPreparacion());
    }

    @Test
    void testUpdateRecetaInvalid() {
        assertThrows(EntityNotFoundException.class, ()-> {
            RecetaEntity pojoEntity = factory.manufacturePojo(RecetaEntity.class);
            pojoEntity.setId(0L);
            recetaService.updateReceta(0L, pojoEntity);
        });
    }

    @Test
    void testDeleteBook() throws EntityNotFoundException, IllegalOperationException {
        RecetaEntity entity = recetaList.get(1);
        recetaService.deleteReceta(entity.getId());
        RecetaEntity deleted = entityManager.find(RecetaEntity.class, entity.getId());
        assertNull(deleted);
    }

    @Test
    void testDeleteInvalidReceta() {
        assertThrows(EntityNotFoundException.class, ()->{
            recetaService.deleteReceta(0L);
        });
    }


}
