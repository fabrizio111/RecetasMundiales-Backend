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
import co.edu.uniandes.dse.recetasmundiales.entities.UsuarioEntity;
import co.edu.uniandes.dse.recetasmundiales.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.recetasmundiales.exceptions.IllegalOperationException;
import uk.co.jemos.podam.api.PodamFactory;
import uk.co.jemos.podam.api.PodamFactoryImpl;

@ExtendWith(SpringExtension.class)
@DataJpaTest
@Transactional
@Import(UsuarioComentarioService.class)
public class UsuarioComentarioServiceTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private UsuarioComentarioService usuarioComentarioService;

    private PodamFactory factory = new PodamFactoryImpl();
    private List<ComentarioEntity> comentariosList = new ArrayList<>();
    private List<UsuarioEntity> usuariosList = new ArrayList<>();
    
    @BeforeEach
    void setUp() {
        clearData();
        insertData();
    }
    private void clearData() {
        entityManager.getEntityManager().createQuery("delete from UsuarioEntity").executeUpdate();
        entityManager.getEntityManager().createQuery("delete from ComentarioEntity").executeUpdate();
    }

    private void insertData() {
        for (int i = 0; i < 3; i++) {
            ComentarioEntity comentario = factory.manufacturePojo(ComentarioEntity.class);
            entityManager.persist(comentario);
            comentariosList.add(comentario);
        }
        for (int i = 0; i < 3; i++) {
            UsuarioEntity entity = factory.manufacturePojo(UsuarioEntity.class);
            entityManager.persist(entity);
            usuariosList.add(entity);
            if (i == 0) {
                comentariosList.get(i).setUsuario(entity);
                entity.getComentarios().add(comentariosList.get(i));
            }
        }
    }

    @Test
    void testGetComentario() throws EntityNotFoundException, IllegalOperationException {
        UsuarioEntity entity = usuariosList.get(0);
        ComentarioEntity comentarioEntity = comentariosList.get(0);
        ComentarioEntity response = usuarioComentarioService.getComentario(entity.getId(), comentarioEntity.getId());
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
            usuarioComentarioService.getComentario(usuariosList.get(0).getId(), 0L);
        });
    }

    @Test
    void testGetComentarioInvalidUsuario() {
        assertThrows(EntityNotFoundException.class, () -> {
            ComentarioEntity comentarioEntity = comentariosList.get(0);
            usuarioComentarioService.getComentario(0L, comentarioEntity.getId());
        });
    }
}
