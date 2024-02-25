package co.edu.uniandes.dse.RecetasMundiales.services;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Transactional;

import co.edu.uniandes.dse.RecetasMundiales.entities.ComentarioEntity;
import co.edu.uniandes.dse.RecetasMundiales.entities.RecetaEntity;
import co.edu.uniandes.dse.RecetasMundiales.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.RecetasMundiales.exceptions.IllegalOperationException;
import uk.co.jemos.podam.api.PodamFactory;
import uk.co.jemos.podam.api.PodamFactoryImpl;


import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(SpringExtension.class)
@Import(ComentarioRecetaService.class)
@DataJpaTest
@Transactional
class ComentarioRecetaServiceTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired 
    private ComentarioRecetaService comentarioRecetaService;

    private PodamFactory factory = new PodamFactoryImpl();
	private ComentarioEntity comentario = new ComentarioEntity();
    private List<RecetaEntity> recetasList = new ArrayList<>();
	private List<ComentarioEntity> comentariosList = new ArrayList<>();

    @BeforeEach
	void setUp() {
		clearData();
		insertData();
	}

    private void clearData() {
		entityManager.getEntityManager().createQuery("delete from ComentarioEntity").executeUpdate();
		entityManager.getEntityManager().createQuery("delete from RecetaEntity").executeUpdate();
	}

    private void insertData() {
		comentario = factory.manufacturePojo(ComentarioEntity.class);
		entityManager.persist(comentario);
		for (int i = 0; i < 3; i++) {
			ComentarioEntity comentarios = factory.manufacturePojo(ComentarioEntity.class);
			entityManager.persist(comentarios);
			comentariosList.add(comentarios);
		}
        for (int i = 0; i < 3; i++) {
			RecetaEntity receta = factory.manufacturePojo(RecetaEntity.class);
			entityManager.persist(receta);
			receta.getComentarios().add(comentario);
			recetasList.add(receta);
			
		}
    }

    @Test
	void testAddReceta() throws EntityNotFoundException {
		RecetaEntity recetaEntity = recetasList.get(0);
		ComentarioEntity comentarioEntity = comentariosList.get(1);
		RecetaEntity response = comentarioRecetaService.addReceta(comentarioEntity.getId(), recetaEntity.getId());

		assertNotNull(response);
		assertEquals(recetaEntity.getId(), response.getId());
		assertEquals(recetaEntity.getCalificacionPromedio(), response.getCalificacionPromedio());
		assertEquals(recetaEntity.getUrlVideo(), response.getUrlVideo());
		assertEquals(recetaEntity.getProcesoPreparacion(), response.getProcesoPreparacion());
		assertEquals(recetaEntity.getNombre(), response.getNombre());
		assertEquals(recetaEntity.getComentarios(), response.getComentarios());
		assertEquals(recetaEntity.getIngredientes(), response.getIngredientes());
		assertEquals(recetaEntity.getCulturas(), response.getCulturas());
		assertEquals(recetaEntity.getFotos(), response.getFotos());
		assertEquals(recetaEntity.getDescripcion(), response.getDescripcion());
		assertEquals(recetaEntity.getUsuario(), response.getUsuario());
	}

    @Test
	void testAddInvalidReceta() {
		assertThrows(EntityNotFoundException.class, ()->{
			ComentarioEntity comentario = comentariosList.get(1);
			comentarioRecetaService.addReceta(comentario.getId(),0L );
		});
	}

    @Test
	void testAddRecetaInvalidComentario() {
		assertThrows(EntityNotFoundException.class, ()->{
			RecetaEntity receta = recetasList.get(0);
			comentarioRecetaService.addReceta(0L, receta.getId());
		});
	}

    @Test
	void testGetReceta() throws EntityNotFoundException, IllegalOperationException {
        RecetaEntity recetaEntity = recetasList.get(0);
		comentario.setReceta(recetaEntity);
        RecetaEntity response = comentarioRecetaService.getReceta(comentario.getId(), recetaEntity.getId());
		assertNotNull(response);
        assertEquals(recetaEntity.getId(), response.getId());
		assertEquals(recetaEntity.getCalificacionPromedio(), response.getCalificacionPromedio());
		assertEquals(recetaEntity.getUrlVideo(), response.getUrlVideo());
		assertEquals(recetaEntity.getProcesoPreparacion(), response.getProcesoPreparacion());
		assertEquals(recetaEntity.getNombre(), response.getNombre());
		assertEquals(recetaEntity.getComentarios(), response.getComentarios());
		assertEquals(recetaEntity.getIngredientes(), response.getIngredientes());
		assertEquals(recetaEntity.getCulturas(), response.getCulturas());
		assertEquals(recetaEntity.getFotos(), response.getFotos());
		assertEquals(recetaEntity.getDescripcion(), response.getDescripcion());
		assertEquals(recetaEntity.getUsuario(), response.getUsuario());
	}

	@Test
	void testGetInvalidReceta() {
		assertThrows(EntityNotFoundException.class, () -> {
            comentarioRecetaService.getReceta(comentario.getId(), 0L);
        });
	}

    @Test
	void testGetRecetaInvalidComentario()  {
		assertThrows(EntityNotFoundException.class, ()->{
			RecetaEntity recetaEntity = recetasList.get(0);
			comentarioRecetaService.getReceta(0L, recetaEntity.getId());
		});
	}

	@Test
	void testGetNotAsociatedReceta() {
		assertThrows(IllegalOperationException.class, () -> {
			ComentarioEntity comentario = factory.manufacturePojo(ComentarioEntity.class);
			entityManager.persist(comentario);
			RecetaEntity recetaEntity = factory.manufacturePojo(RecetaEntity.class);
			entityManager.persist(recetaEntity);
			comentarioRecetaService.getReceta(comentario.getId(), recetaEntity.getId());
		});
	}

    @Test
	void testReplaceReceta() throws EntityNotFoundException {
		RecetaEntity recetaEntity = recetasList.get(0);
		comentarioRecetaService.replaceReceta(comentariosList.get(1).getId(), recetaEntity.getId());

		ComentarioEntity comentario = entityManager.find(ComentarioEntity.class, comentariosList.get(1).getId());
		assertTrue(comentario.getReceta().equals(recetaEntity));
		
	}

    @Test
	void testReplaceInvalidReceta() {
		assertThrows(EntityNotFoundException.class, ()->{
			comentarioRecetaService.replaceReceta(comentariosList.get(1).getId(), 0L);
		});
	}

	@Test 
	void testReplaceRecetaInvalidComentario() {
		assertThrows(EntityNotFoundException.class, ()->{
			RecetaEntity recetaEntity = recetasList.get(0);
			comentarioRecetaService.replaceReceta(0L, recetaEntity.getId());
		});
	}

	@Test
	void testRemoveReceta() throws EntityNotFoundException {
		RecetaEntity recetaEntity = recetasList.get(0);
		comentario.setReceta(recetaEntity);
		comentarioRecetaService.removeReceta(comentario.getId());
		ComentarioEntity comentario = entityManager.find(ComentarioEntity.class, this.comentario.getId());
		assertNull(comentario.getReceta());
	}

	@Test
	void testRemoveInvalidReceta() {
		assertThrows(EntityNotFoundException.class, ()->{
			comentarioRecetaService.removeReceta(0L);
		});
	}

	@Test 
	void testRemoveComentario() {
		assertThrows(EntityNotFoundException.class, () -> {
			comentarioRecetaService.removeReceta(comentariosList.get(1).getId());
		});
		
	}

}

