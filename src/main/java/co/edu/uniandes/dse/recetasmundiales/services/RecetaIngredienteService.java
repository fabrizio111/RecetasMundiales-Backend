package co.edu.uniandes.dse.recetasmundiales.services;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import co.edu.uniandes.dse.recetasmundiales.entities.IngredienteEntity;
import co.edu.uniandes.dse.recetasmundiales.entities.RecetaEntity;
import co.edu.uniandes.dse.recetasmundiales.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.recetasmundiales.exceptions.ErrorMessage;
import co.edu.uniandes.dse.recetasmundiales.exceptions.IllegalOperationException;
import co.edu.uniandes.dse.recetasmundiales.repositories.IngredienteRepository;
import co.edu.uniandes.dse.recetasmundiales.repositories.RecetaRepository;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class RecetaIngredienteService {

    @Autowired
    private RecetaRepository recetaRepository;

    @Autowired
    private IngredienteRepository ingredienteRepository;

    @Transactional
    public IngredienteEntity addIngrediente(Long recetaId, Long ingredienteId) throws EntityNotFoundException {
        log.info("Inicia el proceso de asociarle un ingrediente a la receta con id = {0}", recetaId);
        Optional<RecetaEntity> recetaEntity = recetaRepository.findById(recetaId);
        Optional<IngredienteEntity> ingredienteEntity = ingredienteRepository.findById(ingredienteId);

        if (recetaEntity.isEmpty()) {
            throw new EntityNotFoundException(ErrorMessage.RECETA_NO_ENCONTRADA);
        }

        if (ingredienteEntity.isEmpty()) {
            throw new EntityNotFoundException(ErrorMessage.INGREDIENTE_NO_ENCONTRADO);
        }

        ingredienteEntity.get().getRecetas().add(recetaEntity.get());
        recetaEntity.get().getIngredientes().add(ingredienteEntity.get());
        log.info("Termina proceso de asociarle un ingrediente a la receta con id = {0}", ingredienteId);
        return ingredienteEntity.get();
    }

    @Transactional
    public List<IngredienteEntity> replaceIngredientes(Long recetaId, List<IngredienteEntity> ingredientes)
            throws EntityNotFoundException {
        log.info("Inicia proceso de reemplazar los ingredientes asociados a la receta con id = {0}", recetaId);
        Optional<RecetaEntity> recetaEntity = recetaRepository.findById(recetaId);
        if (recetaEntity.isEmpty()) {
            throw new EntityNotFoundException(ErrorMessage.RECETA_NO_ENCONTRADA);
        }

        for (IngredienteEntity ingrediente : ingredientes) {
            Optional<IngredienteEntity> ingredienteEntity = ingredienteRepository.findById(ingrediente.getId());
            if (ingredienteEntity.isEmpty()) {
                throw new EntityNotFoundException(ErrorMessage.INGREDIENTE_NO_ENCONTRADO);
            }

            if (!ingredienteEntity.get().getRecetas().contains(recetaEntity.get())) {
                ingredienteEntity.get().getRecetas().add(recetaEntity.get());
            }
        }
        log.info("Finaliza proceso de reemplazar los ingredientes asociados a la receta con id = {0}", recetaId);
        recetaEntity.get().setIngredientes(ingredientes);
        return recetaEntity.get().getIngredientes();
    }

    @Transactional
    public List<IngredienteEntity> getIngredientes(Long recetaId) throws EntityNotFoundException {
        log.info("Inicia proceso de consultar todos los ingredientes de la receta con id = {0}", recetaId);
        Optional<RecetaEntity> recetaEntity = recetaRepository.findById(recetaId);
        if (recetaEntity.isEmpty()) {
            throw new EntityNotFoundException(ErrorMessage.RECETA_NO_ENCONTRADA);
        }

        log.info("Termina proceso de consultar todos los ingredientes de la receta con id = {0}", recetaId);
        return recetaEntity.get().getIngredientes();
    }

    @Transactional
    public IngredienteEntity getIngrediente(Long recetaId, Long ingredienteId)
            throws EntityNotFoundException, IllegalOperationException {
        log.info("Inicia proceso de consultar el ingrediente con id = {0} de la receta con id = " + recetaId,
                ingredienteId);
        Optional<RecetaEntity> recetaEntity = recetaRepository.findById(recetaId);
        Optional<IngredienteEntity> ingredienteEntity = ingredienteRepository.findById(ingredienteId);

        if (recetaEntity.isEmpty()) {
            throw new EntityNotFoundException(ErrorMessage.RECETA_NO_ENCONTRADA);
        }
        if (ingredienteEntity.isEmpty()) {
            throw new EntityNotFoundException(ErrorMessage.INGREDIENTE_NO_ENCONTRADO);
        }

        log.info("Termina proceso de consultar el ingrediente con id = {0} de la receta con id " + recetaId,
                ingredienteId);
        if (!ingredienteEntity.get().getRecetas().contains(recetaEntity.get())) {
            throw new IllegalOperationException("El ingrediente no está asociado a la receta");
        }

        return ingredienteEntity.get();
    }

    @Transactional
    public void removeIngrediente(Long recetaId, Long ingredienteId) throws EntityNotFoundException {
        log.info("Inicia proceso de borrar un ingrediente de la receta con id = {0}", recetaId);
        Optional<RecetaEntity> recetaEntity = recetaRepository.findById(recetaId);
        if (recetaEntity.isEmpty()) {
            throw new EntityNotFoundException(ErrorMessage.RECETA_NO_ENCONTRADA);
        }

        Optional<IngredienteEntity> ingredienteEntity = ingredienteRepository.findById(ingredienteId);
        if (ingredienteEntity.isEmpty()) {
            throw new EntityNotFoundException(ErrorMessage.INGREDIENTE_NO_ENCONTRADO);
        }

        ingredienteEntity.get().getRecetas().remove(recetaEntity.get());
        recetaEntity.get().getIngredientes().remove(ingredienteEntity.get());
        log.info("Finaliza proceso de borrar un ingrediente de la receta con id = {0}", recetaId);
    }
}
