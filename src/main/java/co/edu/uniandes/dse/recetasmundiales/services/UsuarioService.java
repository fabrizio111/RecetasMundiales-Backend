package co.edu.uniandes.dse.recetasmundiales.services;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import co.edu.uniandes.dse.recetasmundiales.entities.ComentarioEntity;
import co.edu.uniandes.dse.recetasmundiales.entities.RecetaEntity;
import co.edu.uniandes.dse.recetasmundiales.entities.UsuarioEntity;
import co.edu.uniandes.dse.recetasmundiales.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.recetasmundiales.exceptions.IllegalOperationException;
import co.edu.uniandes.dse.recetasmundiales.repositories.UsuarioRepository;
import lombok.extern.slf4j.Slf4j;


@Slf4j
@Service
public class UsuarioService {

    @Autowired
    private UsuarioRepository usuarioRepository;

    /**
	 * Se encarga de crear un Usuario en la base de datos.
	 *
	 * @param usuario Objeto de UsuarioEntity con los datos nuevos
	 * @return Objeto de UsuarioEntity con los datos nuevos y su ID.
	 * @throws IllegalOperationException 
	 */

    @Transactional
    public UsuarioEntity createUser(UsuarioEntity usuario) throws IllegalOperationException, DataIntegrityViolationException {
        log.info("Inicia proceso de creación de usuario");

        if (usuario.getLogin() == null || usuario.getLogin().isEmpty()) {
            throw new IllegalOperationException("El login no puede estar vacío");
        }  		

		if (!usuarioRepository.findByLogin(usuario.getLogin()).isEmpty())
			throw new IllegalOperationException("Login already exists");

        

		log.info("Termina proceso de crear un usuario");
        return usuarioRepository.save(usuario);
        
    }

    /**
	 * Obtiene la lista de los registros de Usuario.
	 *
	 * @return Colección de objetos de UsuarioEntity.
	 */
    @Transactional
    public List<UsuarioEntity> getUsuarios() {
        log.info("Inicia proceso de consultar todos los usuarios");
		return usuarioRepository.findAll();
    }


    /**
	 * Obtiene los datos de una instancia de Usuario a partir de su ID.
	 *
	 * @param usuarioId Identificador de la instancia a consultar
	 * @return Instancia de UsuarioEntity con los datos del Usuario consultado.
	 */
    @Transactional
    public UsuarioEntity getUsuario(Long usuarioId) throws EntityNotFoundException {
        log.info("Inicia proceso de consultar el usuario con id = {0}", usuarioId);
        Optional<UsuarioEntity> usuarioEntity = usuarioRepository.findById(usuarioId);
        if (usuarioEntity.isEmpty())
            throw new EntityNotFoundException("User not found");
        log.info("Termina proceso de consultar el autor con id = {0}", usuarioId);
        return usuarioEntity.get();
    }

    /**
	 * Actualiza la información de una instancia de Usuario.
	 *
	 * @param usuarioId     Identificador de la instancia a actualizar
	 * @param usuarioEntity Instancia de UsuarioEntity con los nuevos datos.
	 * @return Instancia de UsuarioEntity con los datos actualizados.
	 */
	@Transactional
	public UsuarioEntity updateUsuario(Long usuarioId, UsuarioEntity usuario) throws EntityNotFoundException {
		log.info("Inicia proceso de actualizar el usuario con id = {0}", usuarioId);
        Optional<UsuarioEntity> usuarioEntity = usuarioRepository.findById(usuarioId);
		if (usuarioEntity.isEmpty())
			throw new EntityNotFoundException("User not found");
		log.info("Termina proceso de actualizar el autor con id = {0}", usuarioId);
		usuario.setId(usuarioId);
		return usuarioRepository.save(usuario);
	}


    /**
	 * Elimina una instancia de Usuario de la base de datos.
	 *
	 * @param usuarioId Identificador de la instancia a eliminar.
     * @throws BusinessLogicException si el usuario tiene recetas asociadas y comentarios asociados.
	 */
    @Transactional
	public void deleteUsuario(Long usuarioId) throws IllegalOperationException, EntityNotFoundException {
		log.info("Inicia proceso de borrar el usuario con id = {0}", usuarioId);
		Optional<UsuarioEntity> usuarioEntity = usuarioRepository.findById(usuarioId);
		if (usuarioEntity.isEmpty())
			throw new EntityNotFoundException("User not found");

		List<RecetaEntity> recetas = usuarioEntity.get().getRecetas();
		if (!recetas.isEmpty())
			throw new IllegalOperationException("Unable to delete the usuario because he/she has associated recetas");

		List<ComentarioEntity> usuario = usuarioEntity.get().getComentarios();
		if (!usuario.isEmpty())
			throw new IllegalOperationException("Unable to delete the usuario because he/she has associated comentarios");

		usuarioRepository.deleteById(usuarioId);
		log.info("Termina proceso de borrar el usuario con id = {0}", usuarioId);
	}


	/**
	 * Obtiene una lista de usuarios que tengan un número de recetas mayor o igual al dado.
	 *
	 * @param minRecipes Número mínimo de recetas que deben tener los usuarios.
	 * @return Lista de objetos de UsuarioEntity que cumplen con la condición.
	 */
	

	 @Transactional
	public List<UsuarioEntity> filterUsuariosByRecipeCount(int minRecipes) {
		log.info("Filtering usuarios with at least {} recetas", minRecipes);
		List<UsuarioEntity> usuarios = usuarioRepository.filterUsuariosByRecipeCount(minRecipes);
		log.info("Found {} usuarios", usuarios.size());
		return usuarios;
	}
 

}