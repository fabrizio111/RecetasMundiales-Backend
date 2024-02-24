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

import co.edu.uniandes.dse.RecetasMundiales.entities.FotoEntity;
import co.edu.uniandes.dse.RecetasMundiales.entities.RecetaEntity;
import co.edu.uniandes.dse.RecetasMundiales.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.RecetasMundiales.exceptions.IllegalOperationException;
import uk.co.jemos.podam.api.PodamFactory;
import uk.co.jemos.podam.api.PodamFactoryImpl;

@ExtendWith(SpringExtension.class)
@DataJpaTest
@Transactional
@Import({ RecetaService.class, RecetaFotoService.class })
public class RecetaFotoServiceTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private RecetaFotoService recetaFotoService;

    private PodamFactory factory = new PodamFactoryImpl();

    private List<FotoEntity> fotosList = new ArrayList<>();
    private List<RecetaEntity> recetasList = new ArrayList<>();

    @BeforeEach
    void setUp() {
        clearData();
        insertData();
    }

    private void clearData() {
        entityManager.getEntityManager().createQuery("delete from RecetaEntity").executeUpdate();
        entityManager.getEntityManager().createQuery("delete from FotoEntity").executeUpdate();
    }

    private void insertData() {
        for (int i = 0; i < 3; i++) {
            FotoEntity foto = factory.manufacturePojo(FotoEntity.class);
            entityManager.persist(foto);
            fotosList.add(foto);
        }
        for (int i = 0; i < 3; i++) {
            RecetaEntity entity = factory.manufacturePojo(RecetaEntity.class);
            entityManager.persist(entity);
            recetasList.add(entity);
            if (i == 0) {
                fotosList.get(i).setReceta(entity);
                entity.getFotos().add(fotosList.get(i));
            }
        }
    }

    @Test
    void testGetFoto() throws EntityNotFoundException, IllegalOperationException {
        RecetaEntity entity = recetasList.get(0);
        FotoEntity fotoEntity = fotosList.get(0);
        FotoEntity response = recetaFotoService.getFoto(entity.getId(), fotoEntity.getId());

        assertEquals(fotoEntity.getId(), response.getId());
        assertEquals(fotoEntity.getReceta(), response.getReceta());
        assertEquals(fotoEntity.getUrl(), response.getUrl());

    }

    @Test
    void testGetInvalidFoto() {
        assertThrows(EntityNotFoundException.class, ()->{
            recetaFotoService.getFoto(recetasList.get(0).getId(), 0L);
        });
    }

    @Test
    void testGetFotoInvalidReceta() {
        assertThrows(EntityNotFoundException.class, () -> {
            FotoEntity fotoEntity = fotosList.get(0);
            recetaFotoService.getFoto(0L, fotoEntity.getId());
        });
    }

}
