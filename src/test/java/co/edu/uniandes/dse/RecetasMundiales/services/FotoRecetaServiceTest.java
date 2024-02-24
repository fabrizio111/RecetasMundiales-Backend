package co.edu.uniandes.dse.RecetasMundiales.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.List;

import javax.transaction.Transactional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import co.edu.uniandes.dse.RecetasMundiales.entities.FotoEntity;
import co.edu.uniandes.dse.RecetasMundiales.entities.RecetaEntity;
import co.edu.uniandes.dse.RecetasMundiales.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.RecetasMundiales.exceptions.IllegalOperationException;
import uk.co.jemos.podam.api.PodamFactory;
import uk.co.jemos.podam.api.PodamFactoryImpl;

@ExtendWith(SpringExtension.class)
@DataJpaTest
@Transactional
@Import({ FotoService.class, FotoRecetaService.class })
public class FotoRecetaServiceTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private FotoRecetaService fotoRecetaService;

    @Autowired
    private FotoService fotoService;

    private PodamFactory factory = new PodamFactoryImpl();

    private FotoEntity foto = new FotoEntity();
    private List<RecetaEntity> recetasList = new ArrayList<>();
    private List<FotoEntity> fotosList = new ArrayList<>();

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
        foto = factory.manufacturePojo(FotoEntity.class);
        entityManager.persist(foto);

        for (int i = 0; i < 3; i++) {
            FotoEntity fotos = factory.manufacturePojo(FotoEntity.class);
            entityManager.persist(fotos);
            fotosList.add(fotos);
        }

        for (int i = 0; i < 3; i++) {
            RecetaEntity receta = factory.manufacturePojo(RecetaEntity.class);
            entityManager.persist(receta);
            receta.getFotos().add(foto);
            recetasList.add(receta);
        }
    }

    @Test
    void testAddReceta() throws EntityNotFoundException, IllegalOperationException {
        FotoEntity newFoto = factory.manufacturePojo(FotoEntity.class);
        entityManager.persist(newFoto);

        RecetaEntity receta = factory.manufacturePojo(RecetaEntity.class);
        entityManager.persist(receta);

        fotoRecetaService.addReceta(newFoto.getId(), receta.getId());

        RecetaEntity lastReceta = fotoRecetaService.getReceta(newFoto.getId(), receta.getId());
        assertEquals(receta.getId(), lastReceta.getId());
        assertEquals(receta.getCalificacionPromedio(), lastReceta.getCalificacionPromedio());
        assertEquals(receta.getComentarios(), lastReceta.getComentarios());
        assertEquals(receta.getCulturas(), lastReceta.getCulturas());
        assertEquals(receta.getDescripcion(), lastReceta.getDescripcion());
        assertEquals(receta.getDieta(), lastReceta.getDieta());
        assertEquals(receta.getProcesoPreparacion(), lastReceta.getProcesoPreparacion());
        assertEquals(receta.getNombre(), lastReceta.getNombre());
        assertEquals(receta.getIngredientes(), lastReceta.getIngredientes());
        assertEquals(receta.getUrlVideo(), lastReceta.getUrlVideo());
        assertEquals(receta.getUsuario(), lastReceta.getUsuario());
    }

    @Test
    void testAddInvalidReceta() {
        assertThrows(EntityNotFoundException.class, () -> {
            FotoEntity newFoto = factory.manufacturePojo(FotoEntity.class);
            entityManager.persist(newFoto);
            fotoRecetaService.addReceta(newFoto.getId(), 0L);
        });
    }

    @Test
    void testAddRecetaInvalidFoto() throws EntityNotFoundException, IllegalOperationException {
        assertThrows(EntityNotFoundException.class, () -> {
            RecetaEntity receta = factory.manufacturePojo(RecetaEntity.class);
            entityManager.persist(receta);
            fotoRecetaService.addReceta(0L, receta.getId());
        });
    }

    @Test
    void testGetReceta() throws EntityNotFoundException, IllegalOperationException {
        RecetaEntity recetaEntity = recetasList.get(0);
        foto.setReceta(recetaEntity);
        RecetaEntity receta = fotoRecetaService.getReceta(foto.getId(), recetaEntity.getId());
        assertNotNull(receta);

        assertEquals(recetaEntity.getId(), receta.getId());
        assertEquals(recetaEntity.getCalificacionPromedio(), receta.getCalificacionPromedio());
        assertEquals(recetaEntity.getComentarios(), receta.getComentarios());
        assertEquals(recetaEntity.getCulturas(), receta.getCulturas());
        assertEquals(recetaEntity.getDescripcion(), receta.getDescripcion());
        assertEquals(recetaEntity.getDieta(), receta.getDieta());
        assertEquals(recetaEntity.getFotos(), receta.getFotos());
        assertEquals(recetaEntity.getIngredientes(), receta.getIngredientes());
        assertEquals(recetaEntity.getNombre(), receta.getNombre());
        assertEquals(recetaEntity.getProcesoPreparacion(), receta.getProcesoPreparacion());
        assertEquals(recetaEntity.getUrlVideo(), receta.getUrlVideo());
        assertEquals(recetaEntity.getUsuario(), receta.getUsuario());
    }

    @Test
    void testGetInvalidReceta() {
        assertThrows(EntityNotFoundException.class, () -> {
            fotoRecetaService.getReceta(foto.getId(), 0L);
        });
    }

    @Test
    void testGetRecetaInvalidFoto() {
        assertThrows(EntityNotFoundException.class, () -> {
            RecetaEntity recetaEntity = recetasList.get(0);
            fotoRecetaService.getReceta(0L, recetaEntity.getId());
        });
    }

    @Test
    void testGetNotAssociatedReceta() {
        assertThrows(IllegalOperationException.class, () -> {
            FotoEntity newFoto = factory.manufacturePojo(FotoEntity.class);
            entityManager.persist(newFoto);
            RecetaEntity receta = factory.manufacturePojo(RecetaEntity.class);
            entityManager.persist(receta);
            fotoRecetaService.getReceta(newFoto.getId(), receta.getId());
        });
    }

    @Test
    void testReplaceReceta() throws EntityNotFoundException {
        FotoEntity entity = foto;
        fotoRecetaService.replaceReceta(entity.getId(), recetasList.get(1).getId());
        entity = fotoService.getFoto(entity.getId());
        assertEquals(entity.getReceta(), recetasList.get(1));
    }

    @Test
    void testReplaceRecetaInvalidFoto() {
        assertThrows(EntityNotFoundException.class, () -> {
            fotoRecetaService.replaceReceta(0L, recetasList.get(1).getId());
        });
    }

    @Test
    void testReplaceInvalidReceta() {
        assertThrows(EntityNotFoundException.class, () -> {
            FotoEntity entity = foto;
            fotoRecetaService.replaceReceta(entity.getId(), 0L);
        });
    }

    @Test
    void testRemoveReceta() throws EntityNotFoundException {
        RecetaEntity recetaEntity = recetasList.get(0);
        foto.setReceta(recetaEntity);
        fotoRecetaService.removeReceta(foto.getId());
        FotoEntity response = fotoService.getFoto(foto.getId());
        assertNull(response.getReceta());
    }

    @Test
    void testRemoveRecetaInvalidFoto() {
        assertThrows(EntityNotFoundException.class, ()->{
            fotoRecetaService.removeReceta(0L);
        });
    }

}
