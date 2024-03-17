package co.edu.uniandes.dse.recetasmundiales.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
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
import co.edu.uniandes.dse.recetasmundiales.entities.UsuarioEntity;
import co.edu.uniandes.dse.recetasmundiales.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.recetasmundiales.exceptions.IllegalOperationException;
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
    private List<ComentarioEntity> comentarioRecipeList = new ArrayList<>();
    private List<ComentarioEntity> comentarioUserList = new ArrayList<>();
    private RecetaEntity recetaEntity;
    private UsuarioEntity usuarioEntity;

    @BeforeEach
    void setUp(){
        clearData();
        insertData();
    }

    private void clearData(){
        entityManager.getEntityManager().createQuery("delete from ComentarioEntity").executeUpdate();
        entityManager.getEntityManager().createQuery("delete from RecetaEntity").executeUpdate();
        entityManager.getEntityManager().createQuery("delete from UsuarioEntity").executeUpdate();
    }

    private void insertData(){
        recetaEntity = factory.manufacturePojo(RecetaEntity.class);
		entityManager.persist(recetaEntity);

        usuarioEntity = factory.manufacturePojo(UsuarioEntity.class);
		entityManager.persist(usuarioEntity);
		
		for (int i = 0; i < 3; i++) {
			ComentarioEntity entity = factory.manufacturePojo(ComentarioEntity.class);
			entity.setReceta(recetaEntity);
            entity.setUsuario(usuarioEntity);
			entityManager.persist(entity);
			comentarioList.add(entity);
		}
		
		recetaEntity.setComentarios(comentarioRecipeList);
        usuarioEntity.setComentarios(comentarioUserList);
    }

    @Test
    void createComentario() throws EntityNotFoundException, IllegalOperationException{
        ComentarioEntity newEntity = factory.manufacturePojo(ComentarioEntity.class);

        newEntity.setCalificacion(4);

        ComentarioEntity result = comentarioService.createComentario(recetaEntity.getId(), usuarioEntity.getId(), newEntity);
        assertNotNull(result);

        ComentarioEntity entity = entityManager.find(ComentarioEntity.class, result.getId());
        assertEquals(entity.getCalificacion(), newEntity.getCalificacion());
        assertEquals(entity.getContenido(), newEntity.getContenido());
        assertEquals(entity.getReceta().getId(), newEntity.getReceta().getId());
        assertEquals(entity.getUsuario().getId(), newEntity.getUsuario().getId());
    }

	/**
	 * Prueba para crear un Comentario con una receta que no existe.
	 */
	@Test
	void testCreateComentarioInvalidReceta() throws EntityNotFoundException {
		assertThrows(EntityNotFoundException.class, () -> {
			ComentarioEntity newEntity = factory.manufacturePojo(ComentarioEntity.class);
			comentarioService.createComentario(0L, usuarioEntity.getId(), newEntity);
		});
	}

	/**
	 * Prueba para crear un Comentario con un usuario que no existe.
	 */
	@Test
	void testCreateComentarioInvalidUser() throws EntityNotFoundException {
		assertThrows(EntityNotFoundException.class, () -> {
			ComentarioEntity newEntity = factory.manufacturePojo(ComentarioEntity.class);
			comentarioService.createComentario(recetaEntity.getId(), 0L, newEntity);
		});
	}

    @Test
    void testCreateComentarioInvalidCalificacionNull(){
    assertThrows(IllegalOperationException.class, () -> {
        ComentarioEntity newEntity = factory.manufacturePojo(ComentarioEntity.class);
        newEntity.setCalificacion(null);
        comentarioService.createComentario(recetaEntity.getId(), usuarioEntity.getId(), newEntity);
    });
    }

    @Test
    void testCreateComentarioInvalidCalificacionBelowRange(){
    assertThrows(IllegalOperationException.class, () -> {
        ComentarioEntity newEntity = factory.manufacturePojo(ComentarioEntity.class);
        newEntity.setCalificacion(-1);
        comentarioService.createComentario(recetaEntity.getId(), usuarioEntity.getId(), newEntity);
    });
    }

    @Test
    void testCreateComentarioInvalidCalificacionAboveRange() {
    assertThrows(IllegalOperationException.class, () -> {
        ComentarioEntity newEntity = factory.manufacturePojo(ComentarioEntity.class);
        newEntity.setCalificacion(6);
        comentarioService.createComentario(recetaEntity.getId(), usuarioEntity.getId(), newEntity);
    });
}

	@Test
	void testCreateComentarioInvalidContenidoNull(){
		assertThrows(IllegalOperationException.class, () -> {
			ComentarioEntity newEntity = factory.manufacturePojo(ComentarioEntity.class);
			newEntity.setContenido(null);
			comentarioService.createComentario(recetaEntity.getId(), usuarioEntity.getId(), newEntity);
		});
	}

	@Test
	void testCreateComentarioInvalidContenidoVoid(){
		assertThrows(IllegalOperationException.class, () -> {
			ComentarioEntity newEntity = factory.manufacturePojo(ComentarioEntity.class);
			newEntity.setContenido("");
			comentarioService.createComentario(recetaEntity.getId(), usuarioEntity.getId(), newEntity);
		});
	}

	@Test
	void testCreateComentarioInvalidDateNull(){
		assertThrows(IllegalOperationException.class, () -> {
			ComentarioEntity newEntity = factory.manufacturePojo(ComentarioEntity.class);
			newEntity.setFechaPublicacion(null);
			comentarioService.createComentario(recetaEntity.getId(), usuarioEntity.getId(), newEntity);
		});
	}

	@Test
	void testCreateComentarioInvalidDate(){
		assertThrows(IllegalOperationException.class, () -> {
			ComentarioEntity newEntity = factory.manufacturePojo(ComentarioEntity.class);
			Date fechaActual = new Date();
			newEntity.setFechaPublicacion(fechaActual);
			comentarioService.createComentario(recetaEntity.getId(), usuarioEntity.getId(), newEntity);
		});
	}


	@Test
	void testCreateComentarioWithNullContent() {
		ComentarioEntity newEntity = factory.manufacturePojo(ComentarioEntity.class);
		newEntity.setContenido(null); 

		assertThrows(IllegalOperationException.class, () -> {
			comentarioService.createComentario(recetaEntity.getId(), usuarioEntity.getId(), newEntity);
		}, "Contenido is not valid");
	}


	@Test
	void testCreateComentarioWithEmptyContent() {
		ComentarioEntity newEntity = factory.manufacturePojo(ComentarioEntity.class);
		newEntity.setContenido(""); 

		assertThrows(IllegalOperationException.class, () -> {
			comentarioService.createComentario(recetaEntity.getId(), usuarioEntity.getId(), newEntity);
		}, "Contenido is not valid");
	}


	@Test
	void testCreateComentarioWithFuturePublicationDate() {
		ComentarioEntity newEntity = factory.manufacturePojo(ComentarioEntity.class);
		Calendar futureDate = Calendar.getInstance();
		futureDate.add(Calendar.DAY_OF_YEAR, 1);
		newEntity.setFechaPublicacion(futureDate.getTime());

		assertThrows(IllegalOperationException.class, () -> {
			comentarioService.createComentario(recetaEntity.getId(), usuarioEntity.getId(), newEntity);
		}, "Fecha de publicación is not valid");
	}



    /**
	 * Prueba para consultar la lista de Comentarios de una receta.
	 */
	@Test
	void testGetReviewsofRecipe() throws EntityNotFoundException {
		List<ComentarioEntity> list = comentarioService.getComentariosOfReceta(recetaEntity.getId());
		assertEquals(comentarioRecipeList.size(), list.size());
		for (ComentarioEntity entity : list) {
			boolean found = false;
			for (ComentarioEntity storedEntity : comentarioRecipeList) {
				if (entity.getId().equals(storedEntity.getId())) {
					found = true;
				}
			}
			assertTrue(found);
		}
	}

	/**
	 * Prueba para consultar la lista de Comentarios de una Receta que no existe.
	 */
	@Test
	void testGetComentariosInvalidRecipe() {
		assertThrows(EntityNotFoundException.class, () -> {
			comentarioService.getComentariosOfReceta(0L);
		});
	}


    /**
	 * Prueba para consultar la lista de Comentarios de un usuario.
	 */
	@Test
	void testGetReviewsofUser() throws EntityNotFoundException {
		List<ComentarioEntity> list = comentarioService.getComentariosOfUser(usuarioEntity.getId());
		assertEquals(comentarioUserList.size(), list.size());
		for (ComentarioEntity entity : list) {
			boolean found = false;
			for (ComentarioEntity storedEntity : comentarioUserList) {
				if (entity.getId().equals(storedEntity.getId())) {
					found = true;
				}
			}
			assertTrue(found);
		}
	}

	/**
	 * Prueba para consultar la lista de Comentarios de un Usuario que no existe.
	 */
	@Test
	void testGetComentariosInvalidUser() {
		assertThrows(EntityNotFoundException.class, () -> {
			comentarioService.getComentariosOfUser(0L);
		});
	}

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
    

    /**
	 * Prueba para actualizar un Comentario.
     * @throws IllegalOperationException 
	 */
	@Test
	void testUpdateComentario() throws EntityNotFoundException, IllegalOperationException {
		ComentarioEntity entity = comentarioList.get(0);
		ComentarioEntity pojoEntity = factory.manufacturePojo(ComentarioEntity.class);

		pojoEntity.setId(entity.getId());
        pojoEntity.setCalificacion(3);
        pojoEntity.setContenido("Contenido actualizado");

		comentarioService.updateComentario(recetaEntity.getId(), usuarioEntity.getId(), entity.getId(), pojoEntity);

		ComentarioEntity resp = entityManager.find(ComentarioEntity.class, entity.getId());

		assertEquals(pojoEntity.getId(), resp.getId());
		assertEquals(pojoEntity.getCalificacion(), resp.getCalificacion());
		assertEquals(pojoEntity.getContenido(), resp.getContenido());
        assertEquals(pojoEntity.getReceta().getId(), resp.getReceta().getId());
        assertEquals(pojoEntity.getUsuario().getId(), resp.getUsuario().getId());
	}
    

    /**
	 * Prueba para actualizar un Comentario de una receta que no existe.
	 */
	@Test
	void testUpdateComentarioInvalidRecipe() throws EntityNotFoundException {
		assertThrows(EntityNotFoundException.class, ()->{
			ComentarioEntity entity = comentarioList.get(0);
			ComentarioEntity pojoEntity = factory.manufacturePojo(ComentarioEntity.class);
			pojoEntity.setId(entity.getId());
			comentarioService.updateComentario(0L, usuarioEntity.getId(), entity.getId(), pojoEntity);
		});
		
	}

    /**
	 * Prueba para actualizar un Comentario de una receta que no existe.
	 */
	@Test
	void testUpdateComentarioInvalidUser() throws EntityNotFoundException {
		assertThrows(EntityNotFoundException.class, ()->{
			ComentarioEntity entity = comentarioList.get(0);
			ComentarioEntity pojoEntity = factory.manufacturePojo(ComentarioEntity.class);
			pojoEntity.setId(entity.getId());
			comentarioService.updateComentario(recetaEntity.getId(), 0L, entity.getId(), pojoEntity);
		});
		
	}
	
	/**
	 * Prueba para actualizar un Comentario que no existe de una receta.
	 */
	@Test
	void testUpdateInvalidComentario(){
		assertThrows(EntityNotFoundException.class, ()->{
			ComentarioEntity pojoEntity = factory.manufacturePojo(ComentarioEntity.class);
			comentarioService.updateComentario(recetaEntity.getId(), usuarioEntity.getId(), 0L, pojoEntity);
		});
	}


	@Test
    void testUpdateComentarioInvalidCalificacionNull(){
	assertThrows(IllegalOperationException.class, () -> {
		ComentarioEntity entity = comentarioList.get(0);
		ComentarioEntity pojoEntity = factory.manufacturePojo(ComentarioEntity.class);
		pojoEntity.setId(entity.getId());
		pojoEntity.setCalificacion(null);
		comentarioService.updateComentario(recetaEntity.getId(), usuarioEntity.getId(), entity.getId(), pojoEntity);
	});
	}

    @Test
    void testUpdateComentarioInvalidCalificacionBelowRange(){
	assertThrows(IllegalOperationException.class, () -> {
		ComentarioEntity entity = comentarioList.get(0);
		ComentarioEntity pojoEntity = factory.manufacturePojo(ComentarioEntity.class);
		pojoEntity.setId(entity.getId());
		pojoEntity.setCalificacion(-1);
		comentarioService.updateComentario(recetaEntity.getId(), usuarioEntity.getId(), entity.getId(), pojoEntity);
	});
	}

    @Test
    void testUpdateComentarioInvalidCalificacionAboveRange() {
	assertThrows(IllegalOperationException.class, () -> {
		ComentarioEntity entity = comentarioList.get(0);
		ComentarioEntity pojoEntity = factory.manufacturePojo(ComentarioEntity.class);
		pojoEntity.setId(entity.getId());
		pojoEntity.setCalificacion(6);
		comentarioService.updateComentario(recetaEntity.getId(), usuarioEntity.getId(), entity.getId(), pojoEntity);
	});
	}

	@Test
	void testUpdateComentarioInvalidContenidoNull(){
		assertThrows(IllegalOperationException.class, () -> {
			ComentarioEntity entity = comentarioList.get(0);
			ComentarioEntity pojoEntity = factory.manufacturePojo(ComentarioEntity.class);
			pojoEntity.setId(entity.getId());
			pojoEntity.setContenido(null);
			comentarioService.updateComentario(recetaEntity.getId(), usuarioEntity.getId(), entity.getId(), pojoEntity);
		});
	}

	@Test
	void testupdateComentarioInvalidContenidoVoid(){
		assertThrows(IllegalOperationException.class, () -> {
			ComentarioEntity entity = comentarioList.get(0);
			ComentarioEntity pojoEntity = factory.manufacturePojo(ComentarioEntity.class);
			pojoEntity.setId(entity.getId());
			pojoEntity.setContenido("");
			comentarioService.updateComentario(recetaEntity.getId(), usuarioEntity.getId(), entity.getId(), pojoEntity);
		});
	}

	@Test
	void testUpdateComentarioWithNullContent() throws EntityNotFoundException {
		ComentarioEntity existingEntity = comentarioList.get(0); 
		ComentarioEntity updatedEntity = factory.manufacturePojo(ComentarioEntity.class);
		updatedEntity.setContenido(null); 

		assertThrows(IllegalOperationException.class, () -> {
			comentarioService.updateComentario(recetaEntity.getId(), usuarioEntity.getId(), existingEntity.getId(), updatedEntity);
		}, "Descripcion is not valid");
	}

	@Test
	void testUpdateComentarioWithEmptyContent() throws EntityNotFoundException {
		ComentarioEntity existingEntity = comentarioList.get(0); 
		ComentarioEntity updatedEntity = factory.manufacturePojo(ComentarioEntity.class);
		updatedEntity.setContenido("");

		assertThrows(IllegalOperationException.class, () -> {
			comentarioService.updateComentario(recetaEntity.getId(), usuarioEntity.getId(), existingEntity.getId(), updatedEntity);
		}, "Descripcion is not valid");
	}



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
