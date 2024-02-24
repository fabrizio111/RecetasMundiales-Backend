package co.edu.uniandes.dse.RecetasMundiales.services;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import co.edu.uniandes.dse.RecetasMundiales.entities.FotoEntity;
import co.edu.uniandes.dse.RecetasMundiales.entities.RecetaEntity;
import co.edu.uniandes.dse.RecetasMundiales.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.RecetasMundiales.exceptions.IllegalOperationException;
import co.edu.uniandes.dse.RecetasMundiales.repositories.FotoRepository;
import co.edu.uniandes.dse.RecetasMundiales.repositories.RecetaRepository;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class FotoRecetaService {

    @Autowired
    private RecetaRepository recetaRepository;

    @Autowired
    private FotoRepository fotoRepository;

    @Transactional
    public RecetaEntity addReceta(Long fotoId, Long recetaId) throws EntityNotFoundException {
        log.info("Inisia proceso de asociarle una receta a la foto con id = {0}", recetaId);
        Optional<FotoEntity> fotoEntity = fotoRepository.findById(fotoId);
        Optional<RecetaEntity> recetaEntity = recetaRepository.findById(recetaId);

        if (fotoEntity.isEmpty()) {
            throw new EntityNotFoundException("Foto not found");
        }

        if (recetaEntity.isEmpty()) {
            throw new EntityNotFoundException("Receta not found");
        }
        fotoEntity.get().setReceta(recetaEntity.get());
        log.info("Termina proceso de asociarle una receta a la foto con id = {0}", fotoId);
        return recetaEntity.get();
    }

    @Transactional
    public RecetaEntity getReceta(Long fotoId, Long recetaId)
            throws EntityNotFoundException, IllegalOperationException {
        log.info("Inicia el proceso de consultar una receta de una foto con id = {0}", fotoId);
        Optional<RecetaEntity> recetaEntity = recetaRepository.findById(recetaId);
        Optional<FotoEntity> fotoEntity = fotoRepository.findById(fotoId);

        if (recetaEntity.isEmpty()) {
            throw new EntityNotFoundException("Receta not found");
        }

        if (fotoEntity.isEmpty()) {
            throw new EntityNotFoundException("Foto not found");
        }
        log.info("Termina el proceso de consultar una receta de la foto con id = {0}", fotoId);
        if (!(fotoEntity.get().getReceta() == recetaEntity.get())) {
            throw new IllegalOperationException("La receta no está asociada a la foto");
        }
        return recetaEntity.get();
    }

    @Transactional
    public FotoEntity replaceReceta(Long fotoId, Long recetaId) throws EntityNotFoundException {
        log.info("Inicia proceso de actualizar foto con id = {0}", fotoId);
        Optional<FotoEntity> fotoEntity = fotoRepository.findById(fotoId);
        if (fotoEntity.isEmpty()) {
            throw new EntityNotFoundException("Foto not found");
        }

        Optional<RecetaEntity> recetaEntity = recetaRepository.findById(recetaId);
        if (recetaEntity.isEmpty()) {
            throw new EntityNotFoundException("Receta not found");
        }

        fotoEntity.get().setReceta(recetaEntity.get());
        log.info("Termina proceso de actualizar foto con id = {0}", fotoId);

        return fotoEntity.get();
    }

    @Transactional
    public void removeReceta(Long fotoId) throws EntityNotFoundException {
        log.info("Inicia proceso de borrar la receta de la foto con id = {0}", fotoId);
        Optional<FotoEntity> fotoEntity = fotoRepository.findById(fotoId);
        Optional<RecetaEntity> recetaEntity = recetaRepository.findById(fotoEntity.get().getReceta().getId());
        if (fotoEntity.isEmpty()) {
            throw new EntityNotFoundException("Foto not found");
        }

        if (recetaEntity.isEmpty()) {
            throw new EntityNotFoundException("Receta not found");
        }

        fotoEntity.get().setReceta(null);
        log.info("Termina proceso de borrar la receta de la foto con id = {0}", fotoId);
    }

}
