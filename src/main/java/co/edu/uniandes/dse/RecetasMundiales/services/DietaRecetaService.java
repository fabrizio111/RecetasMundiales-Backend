package co.edu.uniandes.dse.RecetasMundiales.services;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import co.edu.uniandes.dse.RecetasMundiales.entities.DietaEntity;
import co.edu.uniandes.dse.RecetasMundiales.entities.RecetaEntity;
import co.edu.uniandes.dse.RecetasMundiales.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.RecetasMundiales.exceptions.ErrorMessage;
import co.edu.uniandes.dse.RecetasMundiales.exceptions.IllegalOperationException;
import co.edu.uniandes.dse.RecetasMundiales.repositories.DietaRepository;
import co.edu.uniandes.dse.RecetasMundiales.repositories.RecetaRepository;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class DietaRecetaService {

    @Autowired
    private DietaRepository dietaRepository;

    @Autowired
    private RecetaRepository recetaRepository;

    /**
	 * Retorna todas las recetas asociadas a una dieta.
	 *
	 * @param dietaId El ID de la dieta a buscar.
	 * @return La lista de recetas de la dieta.
	 * @throws EntityNotFoundException Si la dieta no existe.
	 */
	@Transactional
	public List<RecetaEntity> getRecetas(Long dietaId) throws EntityNotFoundException {
		log.info("Inicia el proceso de consultar las recetas asociadas a la dieta con id = {0}.", dietaId);
		Optional<DietaEntity> dietaEntity = dietaRepository.findById(dietaId);
		if(dietaEntity.isEmpty())
			throw new EntityNotFoundException(ErrorMessage.DIETA_NO_ENCONTRADA);

        log.info("Termina el proceso de consultar las recetas asociadas a la dieta con id = {0}.", dietaId);
		return dietaEntity.get().getRecetas();
	}

    /**
	 * Retorna una receta asociada a una dieta
	 *
	 * @param dietaId El id de la dieta a buscar
	 * @param recetaId El id de la receta a buscar
	 * @return La receta encontrada dentro de la editorial
	 * @throws EntityNotFoundException Si la receta no existe o la dieta no existe
	 * @throws IllegalOperationException Si la receta no está asociada a la dieta
	 */
	@Transactional
	public RecetaEntity getReceta(Long dietaId, Long recetaId) throws EntityNotFoundException, IllegalOperationException {
		log.info("Inicia el proceso de consultar la receta con id = {0} de la dieta con id = {1}.", recetaId, dietaId);

		Optional<DietaEntity> dietaEntity = dietaRepository.findById(dietaId);
		if(dietaEntity.isEmpty())
			throw new EntityNotFoundException(ErrorMessage.DIETA_NO_ENCONTRADA);

		Optional<RecetaEntity> recetaEntity = recetaRepository.findById(recetaId);
		if(recetaEntity.isEmpty())
			throw new EntityNotFoundException(ErrorMessage.RECETA_NO_ENCONTRADA);

		if(!dietaEntity.get().getRecetas().contains(recetaEntity.get()))
			throw new IllegalOperationException("La receta con id = " + recetaId + " no está asociada a la dieta con id = " + dietaId + ".");

        log.info("Termina el proceso de consultar la receta con id = {0} de la dieta con id = {1}.", recetaId, dietaId);
		return recetaEntity.get();
	}
}
