package co.edu.uniandes.dse.recetasmundiales.services;

import java.util.List;
import java.util.Optional;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import co.edu.uniandes.dse.recetasmundiales.entities.RecetaEntity;
import co.edu.uniandes.dse.recetasmundiales.entities.UsuarioEntity;
import co.edu.uniandes.dse.recetasmundiales.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.recetasmundiales.exceptions.IllegalOperationException;
import co.edu.uniandes.dse.recetasmundiales.repositories.RecetaRepository;
import co.edu.uniandes.dse.recetasmundiales.repositories.UsuarioRepository;
import lombok.extern.slf4j.Slf4j;

/**
 * Clase que implementa la conexion con la persistencia para la relación entre
 * la entidad de Usuario y Receta.
 *
 * @author ISIS2603
 */

@Slf4j
@Service
public class UsuarioRecetaService {

    @Autowired
	private RecetaRepository recetaRepository;

	@Autowired
	private UsuarioRepository usuarioRepository;

    /**
	 * Obtiene una colección de instancias de RecetasEntity asociadas a una instancia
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

		log.info("Termina proceso de consultar todos las recetas del usuario con id = {0}", usuarioId);
		return usuarioEntity.get().getRecetas();
	}

    /**
	 * Obtiene una instancia de RecetaEntity asociada a una instancia de Usuario
	 *
	 * @param usuarioId Identificador de la instancia de Usuario
	 * @param recetaId   Identificador de la instancia de Receta
	 * @return La entidadd de Receta del usuario
	 */
	@Transactional
	public RecetaEntity getReceta(Long usuarioId, Long recetaId) throws EntityNotFoundException, IllegalOperationException {
		log.info("Inicia proceso de consultar la receta con id = {0} del usuario con id = " + usuarioId, recetaId);
		Optional<UsuarioEntity> usuarioEntity = usuarioRepository.findById(usuarioId);
		Optional<RecetaEntity> recetaEntity = recetaRepository.findById(recetaId);

		if (usuarioEntity.isEmpty())
			throw new EntityNotFoundException("The user not exists");

		if (recetaEntity.isEmpty())
			throw new EntityNotFoundException("The recipe not exists");

		log.info("Termina proceso de consultar la receta con id = {0} del usuario con id = " + usuarioId, recetaId);
		if (recetaEntity.get().getUsuario() == null || !recetaEntity.get().getUsuario().equals(usuarioEntity.get()))
    		throw new IllegalOperationException("The recipe is not associated to the user");

		
		return recetaEntity.get();
	}
    
}
