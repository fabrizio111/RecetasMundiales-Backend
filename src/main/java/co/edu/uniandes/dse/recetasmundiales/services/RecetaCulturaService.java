package co.edu.uniandes.dse.recetasmundiales.services;

import java.util.List;
import java.util.Optional;
import javax.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import co.edu.uniandes.dse.recetasmundiales.entities.CulturaEntity;
import co.edu.uniandes.dse.recetasmundiales.entities.RecetaEntity;
import co.edu.uniandes.dse.recetasmundiales.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.recetasmundiales.exceptions.ErrorMessage;
import co.edu.uniandes.dse.recetasmundiales.exceptions.IllegalOperationException;
import co.edu.uniandes.dse.recetasmundiales.repositories.CulturaRepository;
import co.edu.uniandes.dse.recetasmundiales.repositories.RecetaRepository;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class RecetaCulturaService {

    @Autowired
    RecetaRepository recetaRepository;

    @Autowired
    CulturaRepository culturaRepository;

    // Adds a Recipe to a Culture
    @Transactional
    public RecetaEntity addReceta(Long recetaId, Long culturaId) throws EntityNotFoundException {
        log.info("Inicia proceso de asociar una receta a la cultura con id = " + culturaId);
        Optional<RecetaEntity> recetaEntity = recetaRepository.findById(recetaId);
        if (recetaEntity.isEmpty()) {
            throw new EntityNotFoundException("Recipe is not found");
        }
        Optional<CulturaEntity> culturaEntity = culturaRepository.findById(culturaId);
        if (culturaEntity.isEmpty()) {
            throw new EntityNotFoundException("Culture is not found");
        }
        culturaEntity.get().getRecetas().add(recetaEntity.get());
        log.info("Termina proceso de asociar una receta a la cultura con id = {0}", culturaId);
        return recetaEntity.get();
    }

    /**
     * Adds a culture to a recipe.
     *
     * @param recetaId  The ID of the recipe to which the culture will be added
     * @param culturaId The ID of the culture to be added
     * @return The updated CulturaEntity associated with the recipe
     * @throws EntityNotFoundException If either the recipe or the culture is not
     *                                 found
     */
    @Transactional
    public CulturaEntity addCultura(Long recetaId, Long culturaId) throws EntityNotFoundException {
        log.info("Inicia proceso de asociar una cultura a la receta con id = " + recetaId);
        Optional<RecetaEntity> recetaEntity = recetaRepository.findById(recetaId);
        if (recetaEntity.isEmpty()) {
            throw new EntityNotFoundException("Recipe is not found");
        }
        Optional<CulturaEntity> culturaEntity = culturaRepository.findById(culturaId);
        if (culturaEntity.isEmpty()) {
            throw new EntityNotFoundException("Culture is not found");
        }
        recetaEntity.get().getCulturas().add(culturaEntity.get());
        log.info("Termina proceso de asociar una cultura a la receta con id = {}", recetaId);
        return culturaEntity.get();
    }

    // Consultar todas las culturas de una receta
    @Transactional
    public List<CulturaEntity> getCulturas(Long recetaId) throws EntityNotFoundException {
        log.info("Inicia proceso de consultar todas las culturas de la receta con id = {0}", recetaId);
        Optional<RecetaEntity> recetaEntity = recetaRepository.findById(recetaId);
        if (recetaEntity.isEmpty()) {
            throw new EntityNotFoundException("Recipe is not found");
        }
        log.info("Termina proceso de consultar todas culturas de la receta con id = {0}", recetaId);
        return recetaEntity.get().getCulturas();
    }

    // Consultar una cultura específica de una receta
    @Transactional
    public CulturaEntity getCultura(Long culturaId, Long recetaId)
            throws EntityNotFoundException, IllegalOperationException {
        log.info("Inicia proceso de consultar una receta de la cultura con id = {0}", culturaId);

        Optional<CulturaEntity> culturaEntity = culturaRepository.findById(culturaId);
        if (culturaEntity.isEmpty()) {
            throw new EntityNotFoundException("Cultura is not found");
        }

        Optional<RecetaEntity> recetaEntity = recetaRepository.findById(recetaId);
        if (recetaEntity.isEmpty()) {
            throw new EntityNotFoundException(ErrorMessage.RECETA_NO_ENCONTRADA);
        }

        if (!recetaEntity.get().getCulturas().contains(culturaEntity.get())) {
            throw new IllegalOperationException(
                    "La cultura con id = " + culturaId + " no está asociada a la receta con id = " + recetaId);
        }

        log.info("Termina proceso de consultar la cultura con id = {0} de la receta con id = " + culturaId, recetaId);
        return culturaEntity.get();
    }

    // Reemplazar las culturas de una receta.
    @Transactional
    public List<CulturaEntity> replaceCulturas(Long recetaId, List<CulturaEntity> list) throws EntityNotFoundException {
        log.info("Inicia proceso de reemplazar las culturas de la receta con id = {0}", recetaId);
        Optional<RecetaEntity> recetaEntity = recetaRepository.findById(recetaId);
        if (recetaEntity.isEmpty()) {
            throw new EntityNotFoundException("Receta not found");
        }

        for (CulturaEntity cultura : list) {
            Optional<CulturaEntity> culturaEntity = culturaRepository.findById(cultura.getId());
            if (culturaEntity.isEmpty()) {
                throw new EntityNotFoundException("Cultura not found");
            }

            if (!recetaEntity.get().getCulturas().contains(culturaEntity.get())) {
                recetaEntity.get().getCulturas().add(culturaEntity.get());
            }
        }
        log.info("Termina proceso de reemplazar las culturas de la receta con id = {0}", recetaId);
        return getCulturas(recetaId);
    }

    // Detach cultura de una receta
    @Transactional
    public void removeCultura(Long recetaId, Long culturaId) throws EntityNotFoundException {
        log.info("Inicia proceso de borrar una cultura de la receta con id = {0}", recetaId);
        Optional<RecetaEntity> recetaEntity = recetaRepository.findById(recetaId);
        if (recetaEntity.isEmpty()) {
            throw new EntityNotFoundException("Receta not found");
        }

        Optional<CulturaEntity> culturaEntity = culturaRepository.findById(culturaId);
        if (culturaEntity.isEmpty()) {
            throw new EntityNotFoundException("Cultura not found");
        }

        culturaEntity.get().getRecetas().remove(recetaEntity.get());
        recetaEntity.get().getCulturas().remove(culturaEntity.get());
        log.info("Finaliza proceso de detach cultura de la receta con id = {0}, de la receta con id" + culturaId,
                recetaId);
    }
}