package co.edu.uniandes.dse.RecetasMundiales.services;


import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


import co.edu.uniandes.dse.RecetasMundiales.entities.IngredienteEntity;
import co.edu.uniandes.dse.RecetasMundiales.entities.RecetaEntity;
import co.edu.uniandes.dse.RecetasMundiales.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.RecetasMundiales.exceptions.IllegalOperationException;
import co.edu.uniandes.dse.RecetasMundiales.repositories.IngredienteRepository;
import lombok.extern.slf4j.Slf4j;


@Slf4j
@Service
public class IngredienteService {

    @Autowired
	IngredienteRepository ingredienteRepository;

	/**
	 * Crea un ingrediente en la persistencia.
	 *
	 * @param ingredienteEntity La entidad que representa el ingrediente a persistir.
	 * @return La entidad del ingrediente luego de persistirla.
	 * @throws IllegalOperationException Si el ingrediente a persistir ya existe.
	 */
	@Transactional
	public IngredienteEntity createIngrediente(IngredienteEntity ingredienteEntity) throws IllegalOperationException {
		log.info("Inicia proceso de creación de ingrediente");
		if (ingredienteEntity.getNombre() == null || ingredienteEntity.getNombre().trim().isEmpty()) {
			throw new IllegalOperationException("El nombre del ingrediente no puede estar vacío o ser nulo");
		}
	
		if (ingredienteEntity.getUrlFoto() == null || ingredienteEntity.getUrlFoto().trim().isEmpty()) {
			throw new IllegalOperationException("La URL de la foto del ingrediente no puede estar vacía o ser nula");
		}
		if (!ingredienteRepository.findByNombre(ingredienteEntity.getNombre()).isEmpty()) {
			throw new IllegalOperationException("Ingrediente name already exists");
		}
		log.info("Termina proceso de creación del ingrediente");
		return ingredienteRepository.save(ingredienteEntity);
	}

	/**
	 *
	 * Obtener todas los ingredientes existentes en la base de datos.
	 *
	 * @return una lista de ingredientes.
	 */
	@Transactional
	public List<IngredienteEntity> getIngredientes() {
		log.info("Inicia proceso de consultar todas los ingredientes");
		return ingredienteRepository.findAll();
	}

	/**
	 *
	 * Obtener una ingrediente por medio de su id.
	 *
	 * @param ingredienteId: id del ingrediente para ser buscado.
	 * @return el ingrediente solicitado por medio de su id.
	 */
	@Transactional
	public IngredienteEntity getIngrediente(Long ingredienteId) throws EntityNotFoundException {
		log.info("Inicia proceso de consultar el ingrediente con id = {0}", ingredienteId);
        Optional<IngredienteEntity> ingrediente = ingredienteRepository.findById(ingredienteId);
		if (ingrediente.isEmpty())
			throw new EntityNotFoundException("Ingrediente not found");
		log.info("Termina proceso de consultar el ingrediente con id = {0}", ingredienteId);
		return ingrediente.get();
	}

	/**
	 *
	 * Actualizar un ingrediente.
	 *
	 * @param ingredienteId:    id del ingrediente para buscar en la base de datos.
	 * @param ingrediente: ingrediente con los cambios para ser actualizado.
	 * @return el ingrediente con los cambios actualizados en la base de datos.
	 */
	@Transactional
	public IngredienteEntity updateIngrediente(Long ingredienteId, IngredienteEntity ingrediente) throws EntityNotFoundException {
		log.info("Inicia proceso de actualizar el ingrediente con id = {0}", ingredienteId);
        Optional<IngredienteEntity> editorialEntity = ingredienteRepository.findById(ingredienteId);
		if (editorialEntity.isEmpty())
			throw new EntityNotFoundException("Ingrediente not found");

		ingrediente.setId(ingredienteId);
		log.info("Termina proceso de actualizar el ingrediente con id = {0}", ingredienteId);
		return ingredienteRepository.save(ingrediente);
	}

	/**
	 * Borrar un ingrediente
	 *
	 * @param ingredienteId: id del ingrediente a borrar
	 * @throws BusinessLogicException Si el ingrediente a eliminar tiene recetas.
	 */
    @Transactional
	public void deleteIngrediente(Long ingredienteId) throws EntityNotFoundException, IllegalOperationException {
		log.info("Inicia proceso de borrar el ingrediente con id = {0}", ingredienteId);
        Optional<IngredienteEntity> ingredienteEntity = ingredienteRepository.findById(ingredienteId);
		if (ingredienteEntity.isEmpty())
			throw new EntityNotFoundException("Ingrediente not found");

		List<RecetaEntity> recetas = ingredienteEntity.get().getRecetas();

		if (!recetas.isEmpty()) {
			throw new IllegalOperationException(
					"Unable to delete ingrediente because it has associated recetas");
		}

		ingredienteRepository.deleteById(ingredienteId);
		log.info("Termina proceso de borrar el ingrediente con id = {0}", ingredienteId);
	}
    
}
