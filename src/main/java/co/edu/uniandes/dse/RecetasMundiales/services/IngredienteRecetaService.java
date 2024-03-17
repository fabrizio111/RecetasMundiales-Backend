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
public class IngredienteRecetaService {

    @Autowired
    private RecetaRepository recetaRepository;

    @Autowired
    private IngredienteRepository ingredienteRepository;

    @Transactional
    public List<RecetaEntity> getRecetas(Long ingredienteId) throws EntityNotFoundException {
        log.info("Inicia el proceso de consultar todas las recetas del ingrediente con id = {0}", ingredienteId);
        Optional<IngredienteEntity> ingredienteEntity = ingredienteRepository.findById(ingredienteId);
        if (ingredienteEntity.isEmpty()) {
            throw new EntityNotFoundException(ErrorMessage.INGREDIENTE_NO_ENCONTRADO);
        }

        log.info("Termina proceso de consultar todos las recetas del ingrediente con id = {0}", ingredienteId);
        return ingredienteEntity.get().getRecetas();
    }

    @Transactional
    public RecetaEntity getReceta(Long ingredienteId, Long recetaId)
            throws EntityNotFoundException, IllegalOperationException {
        log.info("Inicia proceso de consultar la receta con id = {0} del ingrediente con id = " + ingredienteId);
        Optional<IngredienteEntity> ingredienteEntity = ingredienteRepository.findById(ingredienteId);
        Optional<RecetaEntity> recetaEntity = recetaRepository.findById(recetaId);

        if (ingredienteEntity.isEmpty()) {
            throw new EntityNotFoundException(ErrorMessage.INGREDIENTE_NO_ENCONTRADO);
        }
        if (recetaEntity.isEmpty()) {
            throw new EntityNotFoundException(ErrorMessage.RECETA_NO_ENCONTRADA);
        }
        log.info("Termina el proceso de consultar la receta con id = {0} del ingrediente con id = " + ingredienteId);
        if (!recetaEntity.get().getIngredientes().contains(ingredienteEntity.get())) {
            throw new IllegalOperationException("La receta no está asociada al ingrediente");
        }

        return recetaEntity.get();
    }
}
