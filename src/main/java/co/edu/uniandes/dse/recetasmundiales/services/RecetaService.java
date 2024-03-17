package co.edu.uniandes.dse.recetasmundiales.services;

import java.util.Optional;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import co.edu.uniandes.dse.recetasmundiales.entities.CulturaEntity;
import co.edu.uniandes.dse.recetasmundiales.entities.IngredienteEntity;
import co.edu.uniandes.dse.recetasmundiales.entities.RecetaEntity;
import co.edu.uniandes.dse.recetasmundiales.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.recetasmundiales.exceptions.ErrorMessage;
import co.edu.uniandes.dse.recetasmundiales.exceptions.IllegalOperationException;
import co.edu.uniandes.dse.recetasmundiales.repositories.CulturaRepository;
import co.edu.uniandes.dse.recetasmundiales.repositories.IngredienteRepository;
import co.edu.uniandes.dse.recetasmundiales.repositories.RecetaRepository;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class RecetaService {

    @Autowired
    RecetaRepository recetaRepository;

    @Autowired
    IngredienteRepository ingredienteRepository;

    @Autowired
    CulturaRepository culturaRepository;

    @Transactional
    public RecetaEntity createReceta(RecetaEntity recetaEntity)
            throws IllegalOperationException {
        log.info("Inicia proceso de creación de la receta");

        if (recetaEntity.getIngredientes() == null) {
            throw new IllegalOperationException("Ingredientes is not valid");
        }

        List<IngredienteEntity> ingredientesEntities = recetaEntity.getIngredientes();
        for (IngredienteEntity ingredienteEntity : ingredientesEntities) {
            Optional<IngredienteEntity> ingrediente = ingredienteRepository.findById(ingredienteEntity.getId());
            if (ingrediente.isEmpty()) {
                throw new IllegalOperationException("Ingrediente is not valid");
            }
        }

        if (recetaEntity.getCulturas() == null) {
            throw new IllegalOperationException("Culturas is not valid");
        }

<<<<<<< HEAD
        if (recetaEntity.getUsuario() == null) {
            throw new IllegalOperationException("Usuario is not valid2");
        }

        Optional<UsuarioEntity> usuarioEntity = usuarioRepository.findById(recetaEntity.getUsuario().getId());
        if (usuarioEntity.isEmpty()) {
            throw new IllegalOperationException("Usuario is not valid3");
=======
        List<CulturaEntity> culturaEntities = recetaEntity.getCulturas();
        for (CulturaEntity culturaEntity : culturaEntities) {
            Optional<CulturaEntity> cultura = culturaRepository.findById(culturaEntity.getId());
            if (cultura.isEmpty()) {
                throw new IllegalOperationException("Cultura is not valid");
            }
>>>>>>> master
        }

        if (recetaEntity.getNombre() == null || recetaEntity.getNombre().isEmpty()) {
            throw new IllegalOperationException("Nombre is not valid");
        }

        if (recetaEntity.getDescripcion() == null || recetaEntity.getDescripcion().isEmpty()) {
            throw new IllegalOperationException("Descripcion is not valid");
        }

        if (recetaEntity.getProcesoPreparacion() == null || recetaEntity.getProcesoPreparacion().isEmpty()) {
            throw new IllegalOperationException("ProcesoPreparacion is not valid");
        }

        log.info("Termina el proceso de creación de receta");
        return recetaRepository.save(recetaEntity);
    }

    @Transactional
    public List<RecetaEntity> getRecetas() {
        log.info("Inicia el proceso de consultar todas las recetas");
        return recetaRepository.findAll();
    }

    @Transactional
    public RecetaEntity getReceta(Long recetaId) throws EntityNotFoundException {
        log.info("Inicia proceso de consultar la receta con id = {0}", recetaId);
        Optional<RecetaEntity> recetaEntity = recetaRepository.findById(recetaId);
        if (recetaEntity.isEmpty()) {
            throw new EntityNotFoundException(ErrorMessage.RECETA_NO_ENCONTRADA);
        }
        log.info("Termina el proceso de consultar la receta con id = {0}", recetaEntity);
        return recetaEntity.get();
    }

    @Transactional
    public RecetaEntity updateReceta(Long recetaId, RecetaEntity receta)
            throws EntityNotFoundException, IllegalOperationException {
        log.info("Inicia proceso de actualizar la receta con id = {0}", recetaId);
        Optional<RecetaEntity> recetaEntity = recetaRepository.findById(recetaId);
        if (recetaEntity.isEmpty()) {
            throw new EntityNotFoundException("Receta not found");
        }

        receta.setId(recetaId);
        log.info("Termina proceso de actualizar la receta con id = {0}", recetaId);
        return recetaRepository.save(receta);
    }

    @Transactional
    public void deleteReceta(Long recetaId) throws EntityNotFoundException, IllegalOperationException {
        log.info("Inicia proceso de borrar la receta con id = {0}", recetaId);
        Optional<RecetaEntity> recetaEntity = recetaRepository.findById(recetaId);
        if (recetaEntity.isEmpty()) {
            throw new EntityNotFoundException("Receta not found");
        }

        recetaRepository.deleteById(recetaId);
        log.info("Termina proceso de borrar el libro con id = {0}", recetaId);
    }
}
