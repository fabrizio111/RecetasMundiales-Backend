package co.edu.uniandes.dse.RecetasMundiales.services;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import co.edu.uniandes.dse.RecetasMundiales.entities.UsuarioEntity;
import co.edu.uniandes.dse.RecetasMundiales.entities.RecetaEntity;
import co.edu.uniandes.dse.RecetasMundiales.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.RecetasMundiales.exceptions.IllegalOperationException;
import co.edu.uniandes.dse.RecetasMundiales.repositories.UsuarioRepository;
import co.edu.uniandes.dse.RecetasMundiales.repositories.RecetaRepository;
import lombok.extern.slf4j.Slf4j;

/**
 * Clase que implementa la conexion con la persistencia para la relación entre
 * la entidad de Receta y Usuario.
 *
 * @author ISIS2603
 */

@Slf4j
@Service

public class RecetaUsuarioService {

    @Autowired
	private RecetaRepository recetaRepository;

	@Autowired
	private UsuarioRepository usuarioRepository;
	
	/**
	 * Asocia un Usuario existente a una Receta
	 *
	 * @param recetaId   Identificador de la instancia de Receta
	 * @param usuarioId Identificador de la instancia de Usuario
	 * @return Instancia de RecetaEntity que fue asociada a Receta
	 */
	@Transactional
	public UsuarioEntity addUsuario(Long recetaId, Long usuarioId) throws EntityNotFoundException {
		log.info("Inicia proceso de asociarle un usuario a la receta con id = {0}", recetaId);
		Optional<UsuarioEntity> usuarioEntity = usuarioRepository.findById(usuarioId);
		if (usuarioEntity.isEmpty())
			throw new EntityNotFoundException("The user not exists");

		Optional<RecetaEntity> recetaEntity = recetaRepository.findById(recetaId);
		if (recetaEntity.isEmpty())
			throw new EntityNotFoundException("The recipe not exists");

		recetaEntity.get().setUsuario(usuarioEntity.get());
		log.info("Termina proceso de asociarle un usuario a la receta con id = {0}", recetaId);
		return usuarioEntity.get();
	}

    /**
	 * Obtiene una instancia de usuarioEntity asociada a una instancia de Receta
	 *
	 * @param recetaId   Identificador de la instancia de Receta
	 * @param usuarioId Identificador de la instancia de Usuario
	 * @return La entidad del Usuario asociada a la receta
	 */
	@Transactional
	public UsuarioEntity getUsuario(Long recetaId, Long usuarioId)
			throws EntityNotFoundException, IllegalOperationException {
		log.info("Inicia proceso de consultar un usuario de la receta con id = {0}", recetaId);
		Optional<UsuarioEntity> usuarioEntity = usuarioRepository.findById(usuarioId);
		Optional<RecetaEntity> recetaEntity = recetaRepository.findById(recetaId);

		if (usuarioEntity.isEmpty())
			throw new EntityNotFoundException("The user not exists");

		if (recetaEntity.isEmpty())
			throw new EntityNotFoundException("The recipe not exists");
		log.info("Termina proceso de consultar un usuario de la receta con id = {0}", recetaId);
		if (!recetaEntity.get().getUsuario().equals(usuarioEntity.get()))
			throw new IllegalOperationException("The user is not associated to the recipe");
		
		return usuarioEntity.get();
	}

	/**
	 * Obtiene una colección de instancias de RecetaEntity asociadas a una instancia
	 * de Usuario
	 *
	 * @param usuarioId Identificador de la instancia de Usuario
	 * @return Colección de instancias de RecetaEntity asociadas a la instancia de
	 *         Usuario
	 */
	@Transactional
	public List<RecetaEntity> getRecetas(Long usuarioId) throws EntityNotFoundException {
		log.info("Inicia proceso de consultar todos las recetas del usuario con id = {0}", usuarioId);
		Optional<UsuarioEntity> usuarioEntity = usuarioRepository.findById(usuarioId);
		if (usuarioEntity.isEmpty())
			throw new EntityNotFoundException("The user not exists");

		log.info("Termina proceso de consultar todos los libros del autor con id = {0}", usuarioId);
		return usuarioEntity.get().getRecetas();
	}

    @Transactional
	/**
	 * Remplaza las instancia de Usuario asociadas a una instancia de Receta
	 *
	 * @param recetaId Identificador de la instancia de Receta
	 * @param usuarioId Identificador de la instancia de Usuario
	 * @return Nueva UsuarioEntity asociado a la instancia de Receta
	 */
    public UsuarioEntity replaceUsuarios(Long recetaId, Long usuarioId) throws EntityNotFoundException, IllegalOperationException {
        log.info("Inicia proceso de reemplazar el usuario de la receta con id = {0}", recetaId);
        Optional<RecetaEntity> recetaEntity = recetaRepository.findById(recetaId);
        if (recetaEntity.isEmpty())
            throw new EntityNotFoundException("The recipe not exists");

        Optional<UsuarioEntity> usuarioEntity = usuarioRepository.findById(usuarioId);
        if (usuarioEntity.isEmpty())
            throw new EntityNotFoundException("The user not exists");

        if (!recetaEntity.get().getUsuario().equals(usuarioEntity.get()))
            recetaEntity.get().setUsuario(usuarioEntity.get());
        log.info("Termina proceso de reemplazar los usuario de la receta con id = {0}", recetaId);
        return getUsuario(recetaId, usuarioId);
    }
    /**
     * Elimina una receta específica de un usuario.
     * 
     * @param usuarioId El ID del usuario.
     * @param recetaId El ID de la receta a eliminar del usuario.
     * @throws EntityNotFoundException Si el usuario o la receta no existen.
     */
    @Transactional
    public void removeRecetaFromUsuario(Long usuarioId, Long recetaId) throws EntityNotFoundException {
        log.info("Inicia proceso de borrar la receta con id = {} del usuario con id = {}", recetaId, usuarioId);
        
        UsuarioEntity usuario = usuarioRepository.findById(usuarioId)
            .orElseThrow(() -> new EntityNotFoundException("El usuario no existe"));
        
        RecetaEntity receta = recetaRepository.findById(recetaId)
            .orElseThrow(() -> new EntityNotFoundException("La receta no existe"));
        
        boolean removed = usuario.getRecetas().remove(receta);
        if (!removed) {
            throw new EntityNotFoundException("La receta con id = " + recetaId + " no está asociada con el usuario con id = " + usuarioId);
        }
		receta.setUsuario(null);
    	usuarioRepository.save(usuario);
    	recetaRepository.save(receta);
        
        log.info("Termina proceso de borrar la receta del usuario con id = {}", usuarioId);
    }

}
