package co.edu.uniandes.dse.RecetasMundiales.services;

import static org.junit.jupiter.api.Assertions.*;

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

import co.edu.uniandes.dse.RecetasMundiales.entities.ComentarioEntity;
import co.edu.uniandes.dse.RecetasMundiales.entities.RecetaEntity;
import co.edu.uniandes.dse.RecetasMundiales.entities.UsuarioEntity;
import co.edu.uniandes.dse.RecetasMundiales.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.RecetasMundiales.exceptions.IllegalOperationException;
import uk.co.jemos.podam.api.PodamFactory;
import uk.co.jemos.podam.api.PodamFactoryImpl;

@ExtendWith(SpringExtension.class)
@Import(ComentarioService.class)
@DataJpaTest
@Transactional
public class ComentarioServiceTest {

    @Autowired
    private ComentarioService comentarioService;

    @Autowired
	private TestEntityManager entityManager;

    private PodamFactory factory = new PodamFactoryImpl();

    private List<ComentarioEntity> comentarioList = new ArrayList<>();

    @BeforeEach
    void setUp(){
        clearData();
        insertData();
    }

    private void clearData(){
        entityManager.getEntityManager().createQuery("delete from ComentarioEntity");
    }

    private void insertData(){
        for (int i = 0; i < 3; i++) {
            ComentarioEntity comentario = factory.manufacturePojo(ComentarioEntity.class);
            entityManager.persist(comentario);
            comentarioList.add(comentario);
        }
    }

    @Test
    void createComentario() throws EntityNotFoundException, IllegalOperationException{
        ComentarioEntity newEntity = factory.manufacturePojo(ComentarioEntity.class);
        RecetaEntity recetaEntity = factory.manufacturePojo(RecetaEntity.class);
        entityManager.persist(recetaEntity);
        UsuarioEntity usuarioEntity = factory.manufacturePojo(UsuarioEntity.class);
        entityManager.persist(usuarioEntity);

        newEntity.setUsuario(usuarioEntity);
        newEntity.setCalificacion(4);
        newEntity.setReceta(recetaEntity);

        ComentarioEntity result = comentarioService.createComentario(newEntity);
        assertNotNull(result);

        ComentarioEntity entity = entityManager.find(ComentarioEntity.class, result.getId());
        assertEquals(entity.getCalificacion(), newEntity.getCalificacion());
        assertEquals(entity.getContenido(), newEntity.getContenido());
        assertEquals(entity.getReceta().getId(), newEntity.getReceta().getId());
        assertEquals(entity.getUsuario().getId(), newEntity.getUsuario().getId());
    }

    @Test
    void testCreateComentarioInvalidCalificacionNull(){
    assertThrows(IllegalOperationException.class, () -> {
        ComentarioEntity newEntity = factory.manufacturePojo(ComentarioEntity.class);
        newEntity.setUsuario(null);
        comentarioService.createComentario(newEntity);
    });
    }

    @Test
    void testCreateComentarioInvalidCalificacionBelowRange(){
    assertThrows(IllegalOperationException.class, () -> {
        ComentarioEntity newEntity = factory.manufacturePojo(ComentarioEntity.class);
        newEntity.setCalificacion(-1);
        comentarioService.createComentario(newEntity);
    });
    }

    @Test
    void testCreateComentarioInvalidCalificacionAboveRange() {
    assertThrows(IllegalOperationException.class, () -> {
        ComentarioEntity newEntity = factory.manufacturePojo(ComentarioEntity.class);
        newEntity.setCalificacion(6);
        comentarioService.createComentario(newEntity);
    });
}

    /**@Test
    void testGetComentarios(){
        List<ComentarioEntity> list = comentarioService.getComentarios();
        assertEquals(comentarioList.size(), list.size());
        for (ComentarioEntity entity : list) {
            boolean found = false;
            for (ComentarioEntity storedEntity : comentarioList) {
                if (entity.getId().equals(storedEntity.getId())) {
                    found = true;
                }
            }
            assertTrue(found);
        }
    }*/

    @Test
    void testGetComentario() throws EntityNotFoundException{
        ComentarioEntity entity = comentarioList.get(0);
        ComentarioEntity resultEntity = comentarioService.getComentario(entity.getId());
        assertNotNull(resultEntity);
        assertEquals(entity.getId(), resultEntity.getId());
        assertEquals(entity.getCalificacion(), resultEntity.getCalificacion());
        assertEquals(entity.getContenido(), resultEntity.getContenido());
    }

    @Test
    void testGetComentarioInvalidId(){
        assertThrows(EntityNotFoundException.class, () -> {
            comentarioService.getComentario(1000L);
        });
    }
    
    
    /**@Test
    void testUpdateComentario() throws EntityNotFoundException, IllegalOperationException{
        ComentarioEntity entity = comentarioList.get(0);
        ComentarioEntity pojoEntity = factory.manufacturePojo(ComentarioEntity.class);
        
        RecetaEntity recetaentity = factory.manufacturePojo(RecetaEntity.class);
        entityManager.persist(recetaentity);
        UsuarioEntity usuarioEntity = factory.manufacturePojo(UsuarioEntity.class);
        entityManager.persist(usuarioEntity);
        pojoEntity.setUsuario(usuarioEntity);
        pojoEntity.setCalificacion(4);
        pojoEntity.setReceta(recetaentity);
        entity.setUsuario(usuarioEntity);
        entity.setCalificacion(4);
        entity.setReceta(recetaentity);
        entityManager.persist(pojoEntity);

        comentarioService.updateComentario(pojoEntity.getId(), entity);

        ComentarioEntity resp = entityManager.find(ComentarioEntity.class, entity.getId());

        assertEquals(pojoEntity.getId(), resp.getId());
        assertEquals(pojoEntity.getCalificacion(), resp.getCalificacion());
        assertEquals(pojoEntity.getContenido(), resp.getContenido());
        assertEquals(pojoEntity.getReceta().getId(), resp.getReceta().getId());
        assertEquals(pojoEntity.getUsuario().getId(), resp.getUsuario().getId());
    }*/

    /*@Test
    void testUpdateComentarioInvalidId(){
        assertThrows(EntityNotFoundException.class, () -> {
            ComentarioEntity pojoEntity = factory.manufacturePojo(ComentarioEntity.class);
            comentarioService.updateComentario(1000L, pojoEntity);
        });

    }*/

    @Test
    void testDeleteResena() throws EntityNotFoundException, IllegalOperationException{
        ComentarioEntity entity = comentarioList.get(0);
        comentarioService.deleteComentario(entity.getId());
        ComentarioEntity deleted = entityManager.find(ComentarioEntity.class, entity.getId());
        assertNull(deleted);
    }

    @Test
    void testDeleteResenaInvalidId(){
        assertThrows(EntityNotFoundException.class, () -> {
            comentarioService.deleteComentario(1000L);
        });
    }
}
