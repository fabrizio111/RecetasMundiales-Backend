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
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class DietaService {
    @Autowired
    DietaRepository dietaRepository;

    /**
	 * Verifica que el atributo de tipo String no sea nulo ni vacío.
	 *
	 * @param atributo Atributo de tipo String a verificar.
	 * @return True si el atributo es válido.
	 */
    private boolean validateStringAttribute(String atributo) {
		return !(atributo == null || atributo.isEmpty());
	}

    /**
	 * Guardar una nueva dieta en la persistencia.
	 *
	 * @param dietaEntity La entidad de tipo dieta de la nueva dieta a persistir.
	 * @return La entidad luego de persistirla.
	 * @throws IllegalOperationException Si el tipo es nulo, la descripción es nula o vacía,
	 *                                   el URL de la foto es nula o vacía
     *                                   o ya existe una dieta con el mismo tipo.
	 */
    @Transactional
    public DietaEntity createDieta (DietaEntity dietaEntity) throws IllegalOperationException{
        log.info("Inicia el proceso de creación de la dieta.");

        if (dietaEntity.getTipo() == null)
            throw new IllegalOperationException("El tipo de dieta es nulo.");

        if (!validateStringAttribute(dietaEntity.getDescripcion()))
            throw new IllegalOperationException("La descripción de la dieta no es válida.");

        if (!validateStringAttribute(dietaEntity.getUrlFoto()))
            throw new IllegalOperationException("El URL de la foto de la dieta no es válido.");

        if (!dietaRepository.findByTipo(dietaEntity.getTipo()).isEmpty())
            throw new IllegalOperationException("Ya existe una dieta con el mismo tipo.");

        log.info("Termina el proceso de creación de la dieta.");
        return dietaRepository.save(dietaEntity);
    }

    /**
	 * Obtener todas las dietas existentes en la base de datos.
	 *
	 * @return Una lista de dietas.
	 */
    @Transactional
    public List<DietaEntity> getDietas() {
            log.info("Inicia el proceso de consultar todas las dietas.");
            return dietaRepository.findAll();
    }

    /**
	 * Obtener una dieta por medio de su id.
	 *
	 * @param dietaId Id de la dieta que se quiere buscar.
	 * @return La dieta solicitada por medio de su id.
     * @throws EntityNotFoundException Si la dieta no existe.
	 */
    @Transactional
    public DietaEntity getDieta(Long dietaId) throws EntityNotFoundException {
        log.info("Inicia el proceso de consultar la dieta con id = {0}.", dietaId);
        Optional<DietaEntity> dietaEntity = dietaRepository.findById(dietaId);
        if (dietaEntity.isEmpty())
                throw new EntityNotFoundException(ErrorMessage.DIETA_NO_ENCONTRADA);
        log.info("Termina el proceso de consultar la dieta con id = {0}.", dietaId);
        return dietaEntity.get();
    }

    /**
	 * Actualizar una dieta.
	 *
	 * @param dietaId Id de la dieta que se quiere actualizar.
	 * @param dieta   Dieta con los cambios para ser actualizada.
	 * @return La dieta con los cambios actualizados en la base de datos.
     * @throws EntityNotFoundException Si la dieta no existe.
     * @throws IllegalOperationException Si el tipo es nulo, la descripción es nula o vacía o
     *                                  el URL de la foto es nula o vacía.
	 */
    @Transactional
    public DietaEntity updateDieta(Long dietaId, DietaEntity dieta)
                        throws EntityNotFoundException, IllegalOperationException {
        log.info("Inicia el proceso de actualizar la dieta con id = {0}.", dietaId);
        Optional<DietaEntity> dietaEntity = dietaRepository.findById(dietaId);
        if (dietaEntity.isEmpty())
                throw new EntityNotFoundException(ErrorMessage.DIETA_NO_ENCONTRADA);

        if (dieta.getTipo() == null)
                throw new IllegalOperationException("El tipo de dieta es nulo.");

        if (!validateStringAttribute(dieta.getDescripcion()))
                throw new IllegalOperationException("La descripción de la dieta no es válida.");

        if (!validateStringAttribute(dieta.getUrlFoto()))
                throw new IllegalOperationException("El URL de la foto de la dieta no es válido.");

        dieta.setId(dietaId);
        log.info("Termina el proceso de actualizar la dieta con id = {0}.", dietaId);
        return dietaRepository.save(dieta);
    }

    /**
	 * Borrar un dieta.
	 *
	 * @param dietaId Id de la dieta a borrar.
     * @throws IllegalOperationException Si la dieta tiene recetas asociadas.
	 * @throws EntityNotFoundException Si la dieta no existe.
	 */
    @Transactional
    public void deleteDieta(Long dietaId) throws EntityNotFoundException, IllegalOperationException {
        log.info("Inicia el proceso de borrar la dieta con id = {0}.", dietaId);
        Optional<DietaEntity> dietaEntity = dietaRepository.findById(dietaId);
        if (dietaEntity.isEmpty())
                throw new EntityNotFoundException(ErrorMessage.DIETA_NO_ENCONTRADA);

        List<RecetaEntity> recetas = dietaEntity.get().getRecetas();

        if (!recetas.isEmpty())
                throw new IllegalOperationException("No se puede borrar la dieta con id = " + dietaId + " porque tiene recetas asociadas.");

        dietaRepository.deleteById(dietaId);
        log.info("Termina el proceso de borrar la dieta con id = {0}.", dietaId);
    }

}