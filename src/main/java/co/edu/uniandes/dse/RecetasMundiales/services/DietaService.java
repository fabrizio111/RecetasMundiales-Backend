package co.edu.uniandes.dse.RecetasMundiales.services;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import co.edu.uniandes.dse.RecetasMundiales.entities.DietaEntity;
import co.edu.uniandes.dse.RecetasMundiales.entities.RecetaEntity;
import co.edu.uniandes.dse.RecetasMundiales.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.RecetasMundiales.exceptions.IllegalOperationException;
import co.edu.uniandes.dse.RecetasMundiales.repositories.DietaRepository;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class DietaService {
    @Autowired
    DietaRepository dietaRepository;

    /**
	 * Verifica que el atributo de tipo String no sea nulo ni vacío
	 *
	 * @param atributo a verificar
	 * @return true si el atributo es valido.
	 */
    private boolean validateStringAttribute(String atributo) {
		return !(atributo == null || atributo.isEmpty());
	}

    /**
	 * Guardar una nueva dieta en la persistencia.
	 *
	 * @param dietaEntity La entidad de tipo dieta de la nueva dieta a persistir.
	 * @return La entidad luego de persistirla
	 * @throws IllegalOperationException Si el tipo es nulo,  la descripción es nula o vacía,
	 *                                   la URL de la foto es nula o vacía
     *                                   o ya existe una dieta con el mismo tipo.
	 */
    @Transactional
    public DietaEntity createDieta (DietaEntity dietaEntity) throws IllegalOperationException{
        log.info("Inicia proceso de creación de la dieta");

        if (dietaEntity.getTipo() == null)
            throw new IllegalOperationException("Tipo de dieta no es válido");

        if (!validateStringAttribute(dietaEntity.getDescripcion()))
            throw new IllegalOperationException("Descripción de la dieta no es válida");

        if (!validateStringAttribute(dietaEntity.getUrlFoto()))
            throw new IllegalOperationException("URL de la foto de la dieta no es válida");

        if (!dietaRepository.findByTipo(dietaEntity.getTipo()).isEmpty())
            throw new IllegalOperationException("Ya existe una dieta con el mismo tipo");

        log.info("Termina proceso de creación de la dieta");
        return dietaRepository.save(dietaEntity);
    }

    /**
	 * Obtener todas las dietas existentes en la base de datos.
	 *
	 * @return una lista de dietas.
	 */
    @Transactional
    public List<DietaEntity> getDietas() {
            log.info("Inicia proceso de consultar todas las dietas");
            return dietaRepository.findAll();
    }

    /**
	 * Obtener una dieta por medio de su id.
	 *
	 * @param dietaId: id de la dieta para ser buscada.
	 * @return la dieta solicitada por medio de su id.
     * @throws EntityNotFoundException si la dieta no existe.
	 */
    @Transactional
    public DietaEntity getDieta(Long dietaId) throws EntityNotFoundException {
        log.info("Inicia proceso de consultar la dieta con id = {0}", dietaId);
        Optional<DietaEntity> dietaEntity = dietaRepository.findById(dietaId);
        if (dietaEntity.isEmpty())
                throw new EntityNotFoundException("No se encontró la dieta con id = " + dietaId);
        log.info("Termina proceso de consultar la dieta con id = {0}", dietaId);
        return dietaEntity.get();
    }

    /**
	 * Actualizar una dieta.
	 *
	 * @param dietaId: id de la dieta para buscarla en la base de
	 *                        datos.
	 * @param dieta:   dieta con los cambios para ser actualizada.
	 * @return la dieta con los cambios actualizados en la base de datos.
     * @throws EntityNotFoundException si la dieta no existe.
     * @throws IllegalOperationException si el tipo es nulo,  la descripción es nula o vacía o
     *                                  la URL de la foto es nula o vacía
	 */
    @Transactional
    public DietaEntity updateDieta(Long dietaId, DietaEntity dieta)
                        throws EntityNotFoundException, IllegalOperationException {
        log.info("Inicia proceso de actualizar la dieta con id = {0}", dietaId);
        Optional<DietaEntity> dietaEntity = dietaRepository.findById(dietaId);
        if (dietaEntity.isEmpty())
                throw new EntityNotFoundException("No se encontró la dieta con id = " + dietaId);

        if (dieta.getTipo() == null)
                throw new IllegalOperationException("Tipo de dieta no es válido");

        if (!validateStringAttribute(dieta.getDescripcion()))
                throw new IllegalOperationException("Descripción de la dieta no es válida");

        if (!validateStringAttribute(dieta.getUrlFoto()))
                throw new IllegalOperationException("URL de la foto de la dieta no es válida");

        dieta.setId(dietaId);
        log.info("Termina proceso de actualizar la dieta con id = {0}", dietaId);
        return dietaRepository.save(dieta);
    }

    /**
	 * Borrar un dieta
	 *
	 * @param dietaId: id de la dieta a borrar
     * @throws IllegalOperationException si la dieta tiene recetas asociadas.
	 * @throws EntityNotFoundException si la dieta no existe.
	 */
    @Transactional
    public void deleteDieta(Long dietaId) throws EntityNotFoundException, IllegalOperationException {
        log.info("Inicia proceso de borrar la dieta con id = {0}", dietaId);
        Optional<DietaEntity> dietaEntity = dietaRepository.findById(dietaId);
        if (dietaEntity.isEmpty())
                throw new EntityNotFoundException("No se encontró la dieta con id = " + dietaId);

        List<RecetaEntity> recetas = dietaEntity.get().getRecetas();

        if (!recetas.isEmpty())
                throw new IllegalOperationException("No se puede borrar la dieta con id = " + dietaId + " porque tiene recetas asociadas");

        dietaRepository.deleteById(dietaId);
        log.info("Termina proceso de borrar la dieta con id = {0}", dietaId);
    }

}