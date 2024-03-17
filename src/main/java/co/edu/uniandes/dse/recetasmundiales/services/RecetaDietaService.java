package co.edu.uniandes.dse.recetasmundiales.services;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import co.edu.uniandes.dse.recetasmundiales.entities.DietaEntity;
import co.edu.uniandes.dse.recetasmundiales.entities.RecetaEntity;
import co.edu.uniandes.dse.recetasmundiales.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.recetasmundiales.exceptions.ErrorMessage;
import co.edu.uniandes.dse.recetasmundiales.repositories.DietaRepository;
import co.edu.uniandes.dse.recetasmundiales.repositories.RecetaRepository;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class RecetaDietaService {

    @Autowired
    private RecetaRepository recetaRepository;

    @Autowired
    private DietaRepository dietaRepository;

    /**
	 * Asocia una receta y una dieta. Si se llama a este método con una receta que ya tiene una dieta asociada, la dieta anterior se reemplaza por la nueva.
	 *
	 * @param recetaId Id de la receta.
	 * @param dietaId Id de la dieta.
	 * @return Dieta que fue asociada a la receta.
	 * @throws EntityNotFoundException Si no existe la dieta o la receta.
	 */
	@Transactional
	public DietaEntity addDieta(Long recetaId, Long dietaId) throws EntityNotFoundException {
		log.info("Inicia el proceso de asociarle la dieta con id = {0} a la receta con id = {1}.", dietaId, recetaId);
		Optional<DietaEntity> dietaEntity = dietaRepository.findById(dietaId);
		if (dietaEntity.isEmpty())
			throw new EntityNotFoundException(ErrorMessage.DIETA_NO_ENCONTRADA);

		Optional<RecetaEntity> recetaEntity = recetaRepository.findById(recetaId);
		if (recetaEntity.isEmpty())
			throw new EntityNotFoundException(ErrorMessage.RECETA_NO_ENCONTRADA);

		recetaEntity.get().setDieta(dietaEntity.get());
		log.info("Termina el proceso de asociarle la dieta con id = {0} a la receta con id = {1}.", dietaId, recetaId);
		return dietaEntity.get();
	}

    /**
	 *
	 * Retorna la dieta asociada a una receta.
	 *
	 * @param recetaId Id de la receta a ser buscada.
	 * @return La dieta asociada a la receta.
	 * @throws EntityNotFoundException Si la receta no existe o cuando la dieta de la receta es nula.
	 */

	@Transactional
	public DietaEntity getDieta(Long recetaId) throws EntityNotFoundException {
		log.info("Inicia el proceso de consultar la dieta de la receta con id = {0}.", recetaId);
		Optional<RecetaEntity> recetaEntity = recetaRepository.findById(recetaId);
		if (recetaEntity.isEmpty())
			throw new EntityNotFoundException(ErrorMessage.RECETA_NO_ENCONTRADA);

		DietaEntity dietaEntity = recetaEntity.get().getDieta();

		if (dietaEntity == null)
			throw new EntityNotFoundException(ErrorMessage.DIETA_NO_ASOCIADA);

		log.info("Termina el proceso de consultar la dieta de la receta con id = {0}.", recetaId);
		return dietaEntity;
    }

    /**
	 * Desasociar la dieta de una receta.
	 *
	 * @param recetaId Id de la receta a la cual se le quiere desasociar la dieta.
	 * @throws EntityNotFoundException Si la receta no existe o si no tiene una dieta asociada.
	 */
    @Transactional
	public void removeDieta(Long recetaId) throws EntityNotFoundException {
		log.info("Inicia el proceso de desasociar la dieta de la receta con id = {0}.", recetaId);
		Optional<RecetaEntity> recetaEntity = recetaRepository.findById(recetaId);
		if (recetaEntity.isEmpty())
			throw new EntityNotFoundException(ErrorMessage.RECETA_NO_ENCONTRADA);

		if (recetaEntity.get().getDieta() == null) {
			throw new EntityNotFoundException(ErrorMessage.DIETA_NO_ASOCIADA);
		}
		Optional<DietaEntity> dietaEntity = dietaRepository.findById(recetaEntity.get().getDieta().getId());

		dietaEntity.ifPresent(dieta -> {
			recetaEntity.get().setDieta(null);
			dieta.getRecetas().remove(recetaEntity.get());
		});

		log.info("Termina el proceso de desasociar la dieta de la receta con id = {0}.", recetaId);
	}

}