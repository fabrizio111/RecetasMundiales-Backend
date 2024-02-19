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
import co.edu.uniandes.dse.RecetasMundiales.entities.UsuarioEntity;
import co.edu.uniandes.dse.RecetasMundiales.exceptions.EntityNotFoundException;
import uk.co.jemos.podam.api.PodamFactory;
import uk.co.jemos.podam.api.PodamFactoryImpl;


import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(SpringExtension.class)
@Import(ComentarioUsuarioService.class)
@DataJpaTest
@Transactional
class ComentarioUsuarioServiceTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired 
    private ComentarioUsuarioService comentarioUsuarioService;

    private PodamFactory factory = new PodamFactoryImpl();
    private List<UsuarioEntity> usuariosList = new ArrayList<>();
	private List<ComentarioEntity> comentariosList = new ArrayList<>();

    @BeforeEach
	void setUp() {
		clearData();
		insertData();
	}

    private void clearData() {
		entityManager.getEntityManager().createQuery("delete from ComentarioEntity").executeUpdate();
		entityManager.getEntityManager().createQuery("delete from UsuarioEntity").executeUpdate();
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
	void testAddComentario() throws EntityNotFoundException {
		UsuarioEntity entity = usuariosList.get(0);
		ComentarioEntity comentarioEntity = comentariosList.get(1);
		ComentarioEntity response = comentarioUsuarioService.addComentario(comentarioEntity.getId(), entity.getId());

		assertNotNull(response);
		assertEquals(comentarioEntity.getId(), response.getId());
	}

    @Test
	void testAddInvalidComentario() {
		assertThrows(EntityNotFoundException.class, ()->{
			UsuarioEntity entity = usuariosList.get(0);
			comentarioUsuarioService.addComentario(0L, entity.getId());
		});
	}

    @Test
	void testAddComentarioInvalidUsuario() {
		assertThrows(EntityNotFoundException.class, ()->{
			ComentarioEntity comentarioEntity = comentariosList.get(1);
			comentarioUsuarioService.addComentario(comentarioEntity.getId(), 0L);
		});
	}

    @Test
	void testGetUsuario() throws EntityNotFoundException {
        ComentarioEntity entity = comentariosList.get(0);
        UsuarioEntity usuarioEntity = usuariosList.get(0);
        UsuarioEntity response = comentarioUsuarioService.getUsuario(entity.getId());
        assertEquals(usuarioEntity.getId(), response.getId());
        assertEquals(usuarioEntity.getLogin(), response.getLogin());
        assertEquals(usuarioEntity.getNacionalidad(), response.getNacionalidad());
        assertEquals(usuarioEntity.getUrlFotoPerfil(), response.getUrlFotoPerfil());
	}

    @Test
	void testGetUsuarioInvalidComentario()  {
		assertThrows(EntityNotFoundException.class, ()->{
			//UsuarioEntity usuarioEntity = usuariosList.get(0);
			comentarioUsuarioService.getUsuario(0L);
		});
	}

    @Test
	void testReplaceUsuarios() throws EntityNotFoundException {
		ComentarioEntity comentario = comentariosList.get(0);
		UsuarioEntity usuario = usuariosList.get(0);
		comentarioUsuarioService.replaceUsuario(comentario.getId(), usuario.getId());

		UsuarioEntity b = entityManager.find(UsuarioEntity.class, usuario.getId());
		
        assertTrue(b.getComentarios().contains(comentario));
		
	}

    @Test
	void testReplaceInvalidUsuarios() {
		assertThrows(EntityNotFoundException.class, ()->{
			ComentarioEntity entity = comentariosList.get(0);
			
			List<UsuarioEntity> usuarios = new ArrayList<>();
			UsuarioEntity newUsuario = factory.manufacturePojo(UsuarioEntity.class);
			newUsuario.setId(0L);
			usuarios.add(newUsuario);
			
			comentarioUsuarioService.replaceUsuario(entity.getId(), 0L);
		});
	}

}
