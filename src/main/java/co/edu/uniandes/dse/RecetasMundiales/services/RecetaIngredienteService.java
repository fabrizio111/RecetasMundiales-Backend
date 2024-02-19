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
import co.edu.uniandes.dse.RecetasMundiales.repositories.RecetaRepository;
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
            throw new EntityNotFoundException("Receta not found");
        }

        if (ingredienteEntity.isEmpty()) {
            throw new EntityNotFoundException("Ingrediente not found");
        }

        recetaEntity.get().getIngredientes().add(ingredienteEntity.get());
        log.info("Termina proceso de asociarle un ingrediente a la receta con id = {0}", ingredienteId);
        return ingredienteEntity.get();
    }

    @Transactional
    public List<IngredienteEntity> getIngredientes(Long recetaId) throws EntityNotFoundException {
        log.info("Inicia proceso de consultar todos los ingredientes de la receta con id = {0}", recetaId);
        Optional<RecetaEntity> recetaEntity = recetaRepository.findById(recetaId);
        if (recetaEntity.isEmpty()) {
            throw new EntityNotFoundException("Receta not found");
        }

        log.info("Termina proceso de consultar todos los ingredientes de la receta con id = {0}", recetaId);
        return recetaEntity.get().getIngredientes();
    }

    @Transactional
    public IngredienteEntity getIngrediente(Long recetaId, Long ingredienteId) throws EntityNotFoundException, IllegalOperationException {
        log.info("Inicia proceso de consultar el ingrediente con id = {0} de la receta con id = " + recetaId, ingredienteId);
        Optional<RecetaEntity> recetaEntity = recetaRepository.findById(recetaId);
        Optional<IngredienteEntity> ingredienteEntity = ingredienteRepository.findById(ingredienteId);

        if (recetaEntity.isEmpty()) {
            throw new EntityNotFoundException("Receta not found");
        }
        if (ingredienteEntity.isEmpty()) {
            throw new EntityNotFoundException("Ingrediente not found");
        }

        log.info("Termina proceso de consultar el ingrediente con id = {0} de la receta con id " + recetaId, ingredienteId);
        if (!ingredienteEntity.get().getRecetas().contains(recetaEntity.get())) {
            throw new IllegalOperationException("El ingrediente no está asociado a la receta");
        }
        
        return ingredienteEntity.get();
    }

    @Transactional
    public List<IngredienteEntity> replaceIngredientes(Long recetaId, List<IngredienteEntity> list) throws EntityNotFoundException {
        log.info("Inicia proceso de reemplazar los ingredientes de la receta con id = {0}", recetaId);
        Optional<RecetaEntity> recetaEntity = recetaRepository.findById(recetaId);
        if (recetaEntity.isEmpty()) {
            throw new EntityNotFoundException("Receta not found");
        }

        for (IngredienteEntity ingrediente : list) {
            Optional<IngredienteEntity> ingredienteEntity = ingredienteRepository.findById(ingrediente.getId());
            if (ingredienteEntity.isPresent()) {
                throw new EntityNotFoundException("Ingrediente not found");
            }

            if (!recetaEntity.get().getIngredientes().contains(ingredienteEntity.get())) {
                recetaEntity.get().getIngredientes().add(ingredienteEntity.get());
            }
        }
        log.info("Termina proceso de reemplazar los ingredientes de al receta con id = {0}", recetaId);
        return getIngredientes(recetaId);
    }

    @Transactional
    public void removeIngrediente(Long recetaId, Long ingredienteId) throws EntityNotFoundException {
        log.info("Inicia proceso de borrar un ingrediente de la receta con id = {0}", recetaId);
        Optional<RecetaEntity> recetaEntity = recetaRepository.findById(recetaId);
        if (recetaEntity.isEmpty()) {
            throw new EntityNotFoundException("Receta not found");
        }
        
        Optional<IngredienteEntity> ingredienteEntity = ingredienteRepository.findById(ingredienteId);
        if (ingredienteEntity.isEmpty()) {
            throw new EntityNotFoundException("Ingrediente not found");
        }

        ingredienteEntity.get().getRecetas().remove(recetaEntity.get());
        recetaEntity.get().getIngredientes().remove(ingredienteEntity.get());
        log.info("Finaliza proceso de borrar un ingrediente de la receta con id = {0}", recetaId);
    }
}
