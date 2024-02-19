package co.edu.uniandes.dse.RecetasMundiales.services;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import co.edu.uniandes.dse.RecetasMundiales.entities.DietaEntity;
import co.edu.uniandes.dse.RecetasMundiales.entities.RecetaEntity;
import co.edu.uniandes.dse.RecetasMundiales.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.RecetasMundiales.repositories.DietaRepository;
import co.edu.uniandes.dse.RecetasMundiales.repositories.RecetaRepository;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class RecetaDietaService {

    @Autowired
    private RecetaRepository recetaRepository;

    @Autowired
    private DietaRepository dietaRepository;

    /**
	 * Asocia a una receta una dieta
	 *
	 * @param recetaId   Identificador de la instancia de Receta
	 * @param dietaId Identificador de la instancia de Dieta
	 * @return Instancia de DietaEntity que fue asociada a Book
	 */
	@Transactional
	public DietaEntity addDieta(Long recetaId, Long dietaId) throws EntityNotFoundException {
		log.info("Inicia proceso de asociarle una dieta a la receta con id = {0}", recetaId);
		Optional<DietaEntity> dietaEntity = dietaRepository.findById(dietaId);
		if (dietaEntity.isEmpty())
			throw new EntityNotFoundException("La dieta con id = " + dietaId + " no existe");

		Optional<RecetaEntity> recetaEntity = recetaRepository.findById(recetaId);
		if (recetaEntity.isEmpty())
			throw new EntityNotFoundException("La receta con id = " + recetaId + " no existe");

		recetaEntity.get().setDieta(dietaEntity.get());
		log.info("Termina proceso de asociarle una dieta a la receta con id = {0}", recetaId);
		return dietaEntity.get();
	}

    /**
	 *
	 * Retorna la dieta asociada a una receta.
	 *
	 * @param recetaId id de la receta a ser buscada.
	 * @return la dieta asociada a la receta.
	 * @throws EntityNotFoundException cuando la receta no existe o cuando la dieta de la receta es nula.
	 */

	@Transactional
	public DietaEntity getDieta(Long recetaId) throws EntityNotFoundException {
		log.info("Inicia proceso de consultar la dieta de la receta con id = {0}", recetaId);
		Optional<RecetaEntity> recetaEntity = recetaRepository.findById(recetaId);
		if (recetaEntity.isEmpty())
			throw new EntityNotFoundException("La receta con id = " + recetaId + " no existe");

		DietaEntity dietaEntity = recetaEntity.get().getDieta();

		if (dietaEntity == null)
			throw new EntityNotFoundException("La dieta de la receta con id = " + recetaId + " es nula");

		log.info("Termina proceso de consultar la dieta de la receta con id = {0}", recetaId);
		return dietaEntity;
    }

    /**
	 * Remplazar la dieta de una receta
	 *
	 * @param recetaId  el id de la receta que se quiere actualizar.
	 * @param dietaId el id de la nueva dieta para asociar a la receta.
	 * @return la nueva dieta asociada.
	 * @throws EntityNotFoundException cuando la ideta no existe o la receta no existe.
	 */

	@Transactional
	public DietaEntity replaceAuthor(Long recetaId, Long dietaId) throws EntityNotFoundException {
		log.info("Inicia proceso de asociar la nueva dieta con la receta de id = {0}", recetaId);
		Optional<DietaEntity> dietaEntity = dietaRepository.findById(dietaId);
		if (dietaEntity.isEmpty())
			throw new EntityNotFoundException("La dieta con id = " + dietaId + " no existe");

		Optional<RecetaEntity> recetaEntity = recetaRepository.findById(recetaId);
		if (recetaEntity.isEmpty())
			throw new EntityNotFoundException("La receta con id = " + recetaId + " no existe");

		recetaEntity.get().setDieta(dietaEntity.get());
		log.info("Termina proceso de asociar la nueva dieta con id = {0} a la receta con id = " + recetaId, dietaId);
		return dietaEntity.get();
	}

    /**
	 * Desasociar la dieta de una receta
	 *
	 * @param recetaId La receta a la cual se le quiere desasociar la dieta.
	 * @throws EntityNotFoundException si la receta no existe o si no tiene una dieta asociada.
	 */
    @Transactional
	public void removeDieta(Long recetaId) throws EntityNotFoundException {
		log.info("Inicia proceso de desasociar la dieta de la receta con id = {0}", recetaId);
		Optional<RecetaEntity> recetaEntity = recetaRepository.findById(recetaId);
		if (recetaEntity.isEmpty())
			throw new EntityNotFoundException("La receta con id = " + recetaId + " no existe");

		if (recetaEntity.get().getDieta() == null) {
			throw new EntityNotFoundException("La receta con id = " + recetaId + " no tiene una dieta asociada");
		}
		Optional<DietaEntity> dietaEntity = dietaRepository.findById(recetaEntity.get().getDieta().getId());

		dietaEntity.ifPresent(dieta -> {
			recetaEntity.get().setDieta(null);
			dieta.getRecetas().remove(recetaEntity.get());
		});

		log.info("Termina proceso de desasociar la dieta de la receta con id = " + recetaId);
	}

}