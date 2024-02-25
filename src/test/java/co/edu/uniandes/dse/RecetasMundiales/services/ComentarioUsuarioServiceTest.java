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
import co.edu.uniandes.dse.RecetasMundiales.exceptions.IllegalOperationException;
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
	private ComentarioEntity comentario = new ComentarioEntity();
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
		comentario = factory.manufacturePojo(ComentarioEntity.class);
		entityManager.persist(comentario);
		for (int i = 0; i < 3; i++) {
			ComentarioEntity comentario = factory.manufacturePojo(ComentarioEntity.class);
			entityManager.persist(comentario);
			comentariosList.add(comentario);
		}
        for (int i = 0; i < 3; i++) {
			UsuarioEntity usuario = factory.manufacturePojo(UsuarioEntity.class);
			entityManager.persist(usuario);
			usuario.getComentarios().add(comentario);
			usuariosList.add(usuario);
			
		}
    }

    @Test
	void testAddUsuario() throws EntityNotFoundException {
		UsuarioEntity usuarioEntity = usuariosList.get(0);
		ComentarioEntity comentarioEntity = comentariosList.get(1);
		UsuarioEntity response = comentarioUsuarioService.addUsuario(comentarioEntity.getId(), usuarioEntity.getId());

		assertNotNull(response);
		assertEquals(usuarioEntity.getId(), response.getId());
		assertEquals(usuarioEntity.getLogin(), response.getLogin());
		assertEquals(usuarioEntity.getNacionalidad(), response.getNacionalidad());
		assertEquals(usuarioEntity.getUrlFotoPerfil(), response.getUrlFotoPerfil());
		assertEquals(usuarioEntity.getComentarios(), response.getComentarios());
		assertEquals(usuarioEntity.getRecetas(), response.getRecetas());
		assertEquals(usuarioEntity.getBio(), response.getBio());
	}

    @Test
	void testAddInvalidUsuario() {
		assertThrows(EntityNotFoundException.class, ()->{
			ComentarioEntity comentario = comentariosList.get(1);
			comentarioUsuarioService.addUsuario(comentario.getId(),0L);
		});
	}

    @Test
	void testAddUsuarioInvalidComentario() {
		assertThrows(EntityNotFoundException.class, ()->{
			UsuarioEntity usuario = usuariosList.get(0);
			comentarioUsuarioService.addUsuario(0L, usuario.getId());
		});
	}

    @Test
	void testGetUsuario() throws EntityNotFoundException, IllegalOperationException {
        UsuarioEntity usuarioEntity = usuariosList.get(0);
		comentario.setUsuario(usuarioEntity);
        UsuarioEntity response = comentarioUsuarioService.getUsuario(comentario.getId(), usuarioEntity.getId());
        assertNotNull(response);
		assertEquals(usuarioEntity.getId(), response.getId());
		assertEquals(usuarioEntity.getLogin(), response.getLogin());
		assertEquals(usuarioEntity.getNacionalidad(), response.getNacionalidad());
		assertEquals(usuarioEntity.getUrlFotoPerfil(), response.getUrlFotoPerfil());
		assertEquals(usuarioEntity.getComentarios(), response.getComentarios());
		assertEquals(usuarioEntity.getRecetas(), response.getRecetas());
		assertEquals(usuarioEntity.getBio(), response.getBio());
	}

	@Test
	void testGetInvalidUsuario() {
		assertThrows(EntityNotFoundException.class, ()->{
			comentarioUsuarioService.getUsuario(comentario.getId(), 0L);
		});
	}

    @Test
	void testGetUsuarioInvalidComentario()  {
		assertThrows(EntityNotFoundException.class, ()->{
			UsuarioEntity usuarioEntity = usuariosList.get(0);
			comentarioUsuarioService.getUsuario(0L, usuarioEntity.getId());
		});
	}

	@Test
	void testGetNotAsociatedUsuario() {
		assertThrows(IllegalOperationException.class, () -> {
			ComentarioEntity comentario = factory.manufacturePojo(ComentarioEntity.class);
			entityManager.persist(comentario);
			UsuarioEntity usuarioEntity = factory.manufacturePojo(UsuarioEntity.class);
			entityManager.persist(usuarioEntity);
			comentarioUsuarioService.getUsuario(comentario.getId(), usuarioEntity.getId());
		});
	}

    @Test
	void testReplaceUsuario() throws EntityNotFoundException {
		UsuarioEntity usuario = usuariosList.get(0);
		comentarioUsuarioService.replaceUsuario(comentariosList.get(1).getId(), usuario.getId());

		ComentarioEntity comentario = entityManager.find(ComentarioEntity.class, comentariosList.get(1).getId());
		
        assertTrue(comentario.getUsuario().equals(usuario));
		
	}

    @Test
	void testReplaceInvalidUsuario() {
		assertThrows(EntityNotFoundException.class, ()->{
			comentarioUsuarioService.replaceUsuario(comentariosList.get(1).getId(), 0L);
		});
	}

	@Test 
	void testReplaceUsuarioInvalidComentario() {
		assertThrows(EntityNotFoundException.class, ()->{
			UsuarioEntity usuarioEntity = usuariosList.get(0);
			comentarioUsuarioService.replaceUsuario(0L, usuarioEntity.getId());
		});
	}

	@Test
	void testRemoveUsuario() throws EntityNotFoundException {
		UsuarioEntity usuarioEntity = usuariosList.get(0);
		comentario.setUsuario(usuarioEntity);
		comentarioUsuarioService.removeUsuario(comentario.getId());
		ComentarioEntity comentario = entityManager.find(ComentarioEntity.class, this.comentario.getId());
		assertNull(comentario.getReceta());
	}

	@Test
	void testRemoveInvalidUsuario() {
		assertThrows(EntityNotFoundException.class, ()->{
			comentarioUsuarioService.removeUsuario(0L);
		});
	}

	@Test 
	void testRemoveComentario() {
		assertThrows(EntityNotFoundException.class, () -> {
			comentarioUsuarioService.removeUsuario(comentariosList.get(1).getId());
		});
		
	}
}
