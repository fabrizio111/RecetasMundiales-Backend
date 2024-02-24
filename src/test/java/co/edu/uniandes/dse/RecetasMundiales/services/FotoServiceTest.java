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

import co.edu.uniandes.dse.RecetasMundiales.entities.FotoEntity;
import co.edu.uniandes.dse.RecetasMundiales.entities.RecetaEntity;
import co.edu.uniandes.dse.RecetasMundiales.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.RecetasMundiales.exceptions.IllegalOperationException;
import uk.co.jemos.podam.api.PodamFactory;
import uk.co.jemos.podam.api.PodamFactoryImpl;

@ExtendWith(SpringExtension.class)
@DataJpaTest
@Transactional
@Import(FotoService.class)
public class FotoServiceTest {
    
    @Autowired
    private FotoService fotoService;

    @Autowired
    private TestEntityManager entityManager;

    private PodamFactory factory = new PodamFactoryImpl();

    private List<FotoEntity> fotoList = new ArrayList<>();
    private RecetaEntity recetaEntity;

    @BeforeEach
    void setUp() {
        clearData();
        insertData();
    }

    private void clearData() {
        entityManager.getEntityManager().createQuery("delete from FotoEntity");
        entityManager.getEntityManager().createQuery("delete from RecetaEntity");
    }

    private void insertData() {
        recetaEntity = factory.manufacturePojo(RecetaEntity.class);
        entityManager.persist(recetaEntity);

        for (int i = 0; i < 3; i++) {
            FotoEntity fotoEntity = factory.manufacturePojo(FotoEntity.class);
            fotoEntity.setReceta(recetaEntity);
            entityManager.persist(fotoEntity);
            fotoList.add(fotoEntity);
        }

    }

    @Test
    void testCreateFoto() throws EntityNotFoundException, IllegalOperationException {
        FotoEntity newEntity = factory.manufacturePojo(FotoEntity.class);
        newEntity.setReceta(recetaEntity);
        FotoEntity result = fotoService.createFoto(newEntity);
        assertNotNull(result);
        FotoEntity entity = entityManager.find(FotoEntity.class, result.getId());
        assertEquals(newEntity.getId(), entity.getId());
        assertEquals(newEntity.getReceta(), entity.getReceta());
        assertEquals(newEntity.getUrl(), entity.getUrl());
    }

    @Test
    void testCreateFotoWithInvalidReceta() {
        assertThrows(IllegalOperationException.class, () -> {
            FotoEntity newEntity = factory.manufacturePojo(FotoEntity.class);
            RecetaEntity recetaEntity = new RecetaEntity();
            recetaEntity.setId(0L);
            newEntity.setReceta(recetaEntity);
            fotoService.createFoto(newEntity);
        });
    }

    @Test
    void testCreateFotoWithInvalidUrl() {
        assertThrows(IllegalOperationException.class, ()-> {
            FotoEntity newEntity = factory.manufacturePojo(FotoEntity.class);
            newEntity.setUrl(null);
            fotoService.createFoto(newEntity);
        });
    }

    @Test
    void testGetFotos() {
        List<FotoEntity> list = fotoService.getFotos();
        assertEquals(fotoList.size(), list.size());
        for (FotoEntity entity : list) {
            boolean found = false;
            for (FotoEntity storedEntity : fotoList) {
                if (entity.getId().equals(storedEntity.getId())) {
                    found = true;
                }
            }
            assertTrue(found);
        }
    }

    @Test
    void testGetFoto() throws EntityNotFoundException {
        FotoEntity entity = fotoList.get(0);
        FotoEntity resultEntity = fotoService.getFoto(entity.getId());
        assertNotNull(resultEntity);
        assertEquals(entity.getId(), resultEntity.getId());
        assertEquals(entity.getReceta(), resultEntity.getReceta());
        assertEquals(entity.getUrl(), resultEntity.getUrl());
    }

    @Test
    void testGetInvalidFoto() {
        assertThrows(EntityNotFoundException.class, ()->{
            fotoService.getFoto(0L);
        });
    }

    @Test
    void testUpdateFoto() throws EntityNotFoundException, IllegalOperationException {
        FotoEntity entity = fotoList.get(0);
        FotoEntity pojoEntity = factory.manufacturePojo(FotoEntity.class);
        pojoEntity.setId(entity.getId());
        fotoService.updateFoto(entity.getId(), pojoEntity);

        FotoEntity resp = entityManager.find(FotoEntity.class, entity.getId());
        assertEquals(pojoEntity.getId(), resp.getId());
        assertEquals(pojoEntity.getReceta(), resp.getReceta());
        assertEquals(pojoEntity.getUrl(), resp.getUrl());
    }

    @Test
    void testUpdateFotoInvalid() {
        assertThrows(EntityNotFoundException.class, ()->{
            FotoEntity pojoEntity = factory.manufacturePojo(FotoEntity.class);
            pojoEntity.setId(0L);
            fotoService.updateFoto(0L, pojoEntity);
        });
    }

    @Test
    void testDeleteFoto() throws EntityNotFoundException, IllegalOperationException {
        FotoEntity entity = fotoList.get(1);
        fotoService.deleteFoto(entity.getId());
        FotoEntity deleted = entityManager.find(FotoEntity.class, entity.getId());
        assertNull(deleted);
    }

    @Test
    void testDeleteInvalidReceta() {
        assertThrows(EntityNotFoundException.class, ()->{
            fotoService.deleteFoto(0L);
        });
    }
}
