package co.edu.uniandes.dse.recetasmundiales.services;


import static org.junit.jupiter.api.Assertions.assertEquals;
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

import co.edu.uniandes.dse.recetasmundiales.entities.ComentarioEntity;
import co.edu.uniandes.dse.recetasmundiales.entities.RecetaEntity;
import co.edu.uniandes.dse.recetasmundiales.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.recetasmundiales.exceptions.IllegalOperationException;
import uk.co.jemos.podam.api.PodamFactory;
import uk.co.jemos.podam.api.PodamFactoryImpl;

@ExtendWith(SpringExtension.class)
@DataJpaTest
@Transactional
@Import(RecetaComentarioService.class)
public class RecetaComentarioServiceTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private RecetaComentarioService recetaComentarioService;

    private PodamFactory factory = new PodamFactoryImpl();
    private List<ComentarioEntity> comentariosList = new ArrayList<>();
    private List<RecetaEntity> recetasList = new ArrayList<>();
    
    @BeforeEach
    void setUp() {
        clearData();
        insertData();
    }
    private void clearData() {
        entityManager.getEntityManager().createQuery("delete from RecetaEntity").executeUpdate();
        entityManager.getEntityManager().createQuery("delete from ComentarioEntity").executeUpdate();
    }

    private void insertData() {
        for (int i = 0; i < 3; i++) {
            ComentarioEntity comentario = factory.manufacturePojo(ComentarioEntity.class);
            entityManager.persist(comentario);
            comentariosList.add(comentario);
        }
        for (int i = 0; i < 3; i++) {
            RecetaEntity entity = factory.manufacturePojo(RecetaEntity.class);
            entityManager.persist(entity);
            recetasList.add(entity);
            if (i == 0) {
                comentariosList.get(i).setReceta(entity);
                entity.getComentarios().add(comentariosList.get(i));
            }
        }
    }

    @Test
    void testGetComentario() throws EntityNotFoundException, IllegalOperationException {
        RecetaEntity entity = recetasList.get(0);
        ComentarioEntity comentarioEntity = comentariosList.get(0);
        ComentarioEntity response = recetaComentarioService.getComentario(entity.getId(), comentarioEntity.getId());
        assertEquals(comentarioEntity.getId(), response.getId());
        assertEquals(comentarioEntity.getReceta(), response.getReceta());
        assertEquals(comentarioEntity.getContenido(), response.getContenido());
        assertEquals(comentarioEntity.getFechaPublicacion(), response.getFechaPublicacion());
        assertEquals(comentarioEntity.getCalificacion(), response.getCalificacion());
        assertEquals(comentarioEntity.getUsuario(), response.getUsuario());
    }

    @Test
    void testGetInvalidComentario() {
        assertThrows(EntityNotFoundException.class, ()->{
            recetaComentarioService.getComentario(recetasList.get(0).getId(), 0L);
        });
    }

    @Test
    void testGetComentarioInvalidReceta() {
        assertThrows(EntityNotFoundException.class, () -> {
            ComentarioEntity comentarioEntity = comentariosList.get(0);
            recetaComentarioService.getComentario(0L, comentarioEntity.getId());
        });
    }
}
