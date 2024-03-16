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
        entityManager.getEntityManager().createQuery("delete from FotoEntity").executeUpdate();
        entityManager.getEntityManager().createQuery("delete from RecetaEntity").executeUpdate();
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

        recetaEntity.setFotos(fotoList);
    }

    @Test
    void testCreateFoto() throws EntityNotFoundException, IllegalOperationException {
        FotoEntity newEntity = factory.manufacturePojo(FotoEntity.class);

        FotoEntity result = fotoService.createFoto(recetaEntity.getId(), newEntity);
        assertNotNull(result);
        FotoEntity entity = entityManager.find(FotoEntity.class, result.getId());
        assertEquals(newEntity.getId(), entity.getId());
        assertEquals(newEntity.getReceta(), entity.getReceta());
        assertEquals(newEntity.getUrl(), entity.getUrl());
    }

    @Test
    void testCreateFotoWithInvalidReceta() {
        assertThrows(EntityNotFoundException.class, () -> {
            FotoEntity newEntity = factory.manufacturePojo(FotoEntity.class);
            fotoService.createFoto(0L, newEntity);
        });
    }

    @Test
    void testCreateFotoWithInvalidUrl() {
        assertThrows(IllegalOperationException.class, () -> {
            FotoEntity newEntity = factory.manufacturePojo(FotoEntity.class);
            newEntity.setUrl("");
            fotoService.createFoto(recetaEntity.getId(), newEntity);
        });
    }

    @Test
    void testCreateFotoWithNullUrl() {
        assertThrows(IllegalOperationException.class, () -> {
            FotoEntity newEntity = factory.manufacturePojo(FotoEntity.class);
            newEntity.setUrl(null);
            fotoService.createFoto(recetaEntity.getId(), newEntity);
        });
    }

    @Test
    void testGetFotos() throws EntityNotFoundException {
        List<FotoEntity> list = fotoService.getFotos(recetaEntity.getId());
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
    void testGetFotosInvalidReceta() {
        assertThrows(EntityNotFoundException.class, () -> {
            fotoService.getFotos(0L);
        });
    }

    @Test
    void testGetFoto() throws EntityNotFoundException {
        FotoEntity entity = fotoList.get(0);
        FotoEntity resultEntity = fotoService.getFoto(recetaEntity.getId(), entity.getId());
        assertNotNull(resultEntity);
        assertEquals(entity.getId(), resultEntity.getId());
        assertEquals(entity.getReceta(), resultEntity.getReceta());
        assertEquals(entity.getUrl(), resultEntity.getUrl());
    }

    @Test
    void testGetInvalidFoto() {
        assertThrows(EntityNotFoundException.class, () -> {
            fotoService.getFoto(recetaEntity.getId(), 0L);
        });
    }

    @Test
    void testGetFotoInvalidReceta() {
        assertThrows(EntityNotFoundException.class, () -> {
            FotoEntity entity = fotoList.get(0);
            fotoService.getFoto(0L, entity.getId());
        });
    }

    @Test
    void testUpdateFoto() throws EntityNotFoundException {
        FotoEntity entity = fotoList.get(0);
        FotoEntity pojoEntity = factory.manufacturePojo(FotoEntity.class);

        pojoEntity.setId(entity.getId());

        fotoService.updateFoto(recetaEntity.getId(), entity.getId(), pojoEntity);

        FotoEntity resp = entityManager.find(FotoEntity.class, entity.getId());

        assertEquals(pojoEntity.getId(), resp.getId());
        assertEquals(pojoEntity.getReceta(), resp.getReceta());
        assertEquals(pojoEntity.getUrl(), resp.getUrl());
    }

    @Test
    void testUpdateFotoInvalidReceta() throws EntityNotFoundException {
        assertThrows(EntityNotFoundException.class, () -> {
            FotoEntity entity = fotoList.get(0);
            FotoEntity pojoEntity = factory.manufacturePojo(FotoEntity.class);
            pojoEntity.setId(entity.getId());
            fotoService.updateFoto(0L, entity.getId(), pojoEntity);
        });
    }

    @Test
    void testUpdateFotoInvalid() {
        assertThrows(EntityNotFoundException.class, () -> {
            FotoEntity pojoEntity = factory.manufacturePojo(FotoEntity.class);
            fotoService.updateFoto(recetaEntity.getId(), 0L, pojoEntity);
        });
    }

    @Test
    void testDeleteFoto() throws EntityNotFoundException, IllegalOperationException {
        FotoEntity entity = fotoList.get(0);
        fotoService.deleteFoto(recetaEntity.getId(), entity.getId());
        FotoEntity deleted = entityManager.find(FotoEntity.class, entity.getId());
        assertNull(deleted);
    }

    @Test
    void testDeleteFotoInvalidReceta() {
        assertThrows(EntityNotFoundException.class, () -> {
            FotoEntity entity = fotoList.get(0);
            fotoService.deleteFoto(0l, entity.getId());
        });
    }

    @Test
    void testDeleteFotoWithNoAssociatedReceta() {
        assertThrows(EntityNotFoundException.class, () -> {

            RecetaEntity newReceta = factory.manufacturePojo(RecetaEntity.class);
            entityManager.persist(newReceta);

            FotoEntity entity = fotoList.get(0);
            fotoService.deleteFoto(newReceta.getId(), entity.getId());
        });
    }
}
