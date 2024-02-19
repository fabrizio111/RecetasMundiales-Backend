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
	void testAddComentario() throws EntityNotFoundException {
		RecetaEntity entity = recetasList.get(0);
		ComentarioEntity comentarioEntity = comentariosList.get(1);
		ComentarioEntity response = comentarioRecetaService.addComentario(comentarioEntity.getId(), entity.getId());

		assertNotNull(response);
		assertEquals(comentarioEntity.getId(), response.getId());
	}

    @Test
	void testAddInvalidComentario() {
		assertThrows(EntityNotFoundException.class, ()->{
			RecetaEntity entity = recetasList.get(0);
			comentarioRecetaService.addComentario(0L, entity.getId());
		});
	}

    @Test
	void testAddComentarioInvalidReceta() {
		assertThrows(EntityNotFoundException.class, ()->{
			ComentarioEntity comentarioEntity = comentariosList.get(1);
			comentarioRecetaService.addComentario(comentarioEntity.getId(), 0L);
		});
	}

    @Test
	void testGetReceta() throws EntityNotFoundException {
        ComentarioEntity entity = comentariosList.get(0);
        RecetaEntity recetaEntity = recetasList.get(0);
        RecetaEntity response = comentarioRecetaService.getReceta(entity.getId());
        assertEquals(recetaEntity.getId(), response.getId());
        assertEquals(recetaEntity.getIngredientes(), response.getIngredientes());
        assertEquals(recetaEntity.getNombre(), response.getNombre());
	}

    @Test
	void testGetRecetaInvalidComentario()  {
		assertThrows(EntityNotFoundException.class, ()->{
			//UsuarioEntity usuarioEntity = usuariosList.get(0);
			comentarioRecetaService.getReceta(0L);
		});
	}

    @Test
	void testReplaceRecetas() throws EntityNotFoundException {
		ComentarioEntity comentario = comentariosList.get(0);
		RecetaEntity usuario = recetasList.get(0);
		ComentarioEntity response = comentarioRecetaService.replaceReceta(comentario.getId(), usuario.getId());
        assertEquals(usuario.getId(), response.getReceta().getId());
		
	}

    @Test
	void testReplaceInvalidRecetas() {
		assertThrows(EntityNotFoundException.class, ()->{
			ComentarioEntity entity = comentariosList.get(0);
			
			List<RecetaEntity> recetas = new ArrayList<>();
			RecetaEntity newReceta = factory.manufacturePojo(RecetaEntity.class);
			newReceta.setId(0L);
			recetas.add(newReceta);
			
			comentarioRecetaService.replaceReceta(entity.getId(), 0L);
		});
	}

}

