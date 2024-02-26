package co.edu.uniandes.dse.RecetasMundiales.services;

import java.util.List;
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
public class FotoService {

    @Autowired
    FotoRepository fotoRepository;

    @Autowired
    RecetaRepository recetaRepository;

    @Transactional
    public FotoEntity createFoto(FotoEntity fotoEntity) throws IllegalOperationException {
        log.info("Inicia proceso de creación de la foto");

        if (fotoEntity.getUrl() == null || fotoEntity.getUrl().isEmpty()) {
            throw new IllegalOperationException("URL is not valid");
        }

        Optional<RecetaEntity> recetaEntity = recetaRepository.findById(fotoEntity.getReceta().getId());
        if (recetaEntity.isEmpty()) {
            throw new IllegalOperationException("Receta is not valid");
        }

        fotoEntity.setReceta(recetaEntity.get());
        log.info("Termina proceso de creación de la foto");
        return fotoRepository.save(fotoEntity);
    }

    @Transactional
    public List<FotoEntity> getFotos() {
        log.info("Inicia proceso de consultar todos las fotos");
        return fotoRepository.findAll();
    }

    @Transactional
    public FotoEntity getFoto(Long fotoId) throws EntityNotFoundException {
        log.info("Inicia proceso de consultar la foto con id = {0}", fotoId);
        Optional<FotoEntity> fotoEntity = fotoRepository.findById(fotoId);
        if (fotoEntity.isEmpty()) {
            throw new EntityNotFoundException("Foto not found");
        }
        log.info("Termina proceso de consultar la foto con id = {0}", fotoId);
        return fotoEntity.get();
    }

    @Transactional
    public FotoEntity updateFoto(Long fotoId, FotoEntity foto)
            throws EntityNotFoundException, IllegalOperationException {
        log.info("Inicia proceso de actualizar la foto con id = {0}", fotoId);
        Optional<FotoEntity> fotoEntity = fotoRepository.findById(fotoId);
        if (fotoEntity.isEmpty()) {
            throw new EntityNotFoundException("Foto not found");
        }

        foto.setId(fotoId);
        log.info("Termina proceso de actualizar la foto con id = {0}", fotoId);
        return fotoRepository.save(foto);
    }

    @Transactional
    public void deleteFoto(Long fotoId) throws EntityNotFoundException, IllegalOperationException {
        log.info("Inicial el proceso de actualizar la foto con id = {0}", fotoId);
        Optional<FotoEntity> fotoEntity = fotoRepository.findById(fotoId);
        if (fotoEntity.isEmpty()) {
            throw new EntityNotFoundException("Foto not found");
        }

        Optional<RecetaEntity> recetaEntity = recetaRepository.findById(fotoEntity.get().getReceta().getId());
        if (recetaEntity.isEmpty()) {
            throw new EntityNotFoundException("Receta not found");
        }

        if (!recetaEntity.get().getFotos().isEmpty()) {
            throw new IllegalOperationException("Receta is not valid");
        }

        fotoRepository.deleteById(fotoId);
        log.info("Termina proceso de borrar la foto con id = {0}", fotoId);
    }
}
