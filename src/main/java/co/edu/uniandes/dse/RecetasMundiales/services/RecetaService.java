package co.edu.uniandes.dse.RecetasMundiales.services;

import java.util.Optional;
import java.util.List;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import co.edu.uniandes.dse.RecetasMundiales.entities.RecetaEntity;
import co.edu.uniandes.dse.RecetasMundiales.entities.UsuarioEntity;
import co.edu.uniandes.dse.RecetasMundiales.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.RecetasMundiales.exceptions.IllegalOperationException;
import co.edu.uniandes.dse.RecetasMundiales.repositories.RecetaRepository;
import co.edu.uniandes.dse.RecetasMundiales.repositories.UsuarioRepository;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class RecetaService {
    
    @Autowired
    RecetaRepository recetaRepository;

    @Autowired
    UsuarioRepository usuarioRepository;

    @Transactional
    public RecetaEntity createReceta(RecetaEntity recetaEntity) throws EntityNotFoundException, IllegalOperationException {
        log.info("Inicia proceso de creación de la receta");

        if (recetaEntity.getFotos() == null || recetaEntity.getFotos().size() < 0) {
            throw new IllegalOperationException("Fotos is not valid");
        }

        if (recetaEntity.getIngredientes() == null || recetaEntity.getIngredientes().size() < 0) {
            throw new IllegalOperationException("Ingredientes is not valid");
        }

        if (recetaEntity.getCulturas() == null || recetaEntity.getCulturas().size() < 0) {
            throw new IllegalOperationException("Culturas is not valid");
        }

        if (recetaEntity.getDieta() == null) {
            throw new IllegalOperationException("Dieta is not valid");
        }

        if (recetaEntity.getUsuario() == null) {
            throw new IllegalOperationException("Usuario is not valid");
        }

        Optional<UsuarioEntity> usuarioEntity = usuarioRepository.findById(recetaEntity.getUsuario().getId());
        if (usuarioEntity.isEmpty()) {
            throw new IllegalOperationException("Usuario is not valid");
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
        
        recetaEntity.setUsuario(usuarioEntity.get());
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
            throw new EntityNotFoundException("Receta not found"); 
        }
        log.info("Termina el proceso de consultar la receta con id = {0}", recetaEntity);
        return recetaEntity.get();
    }

    @Transactional
    public RecetaEntity updateReceta(Long recetaId, RecetaEntity receta) throws EntityNotFoundException, IllegalOperationException {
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
