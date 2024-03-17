package co.edu.uniandes.dse.recetasmundiales.services;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import co.edu.uniandes.dse.recetasmundiales.entities.FotoEntity;
import co.edu.uniandes.dse.recetasmundiales.entities.RecetaEntity;
import co.edu.uniandes.dse.recetasmundiales.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.recetasmundiales.exceptions.ErrorMessage;
import co.edu.uniandes.dse.recetasmundiales.exceptions.IllegalOperationException;
import co.edu.uniandes.dse.recetasmundiales.repositories.FotoRepository;
import co.edu.uniandes.dse.recetasmundiales.repositories.RecetaRepository;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class FotoService {

    @Autowired
    FotoRepository fotoRepository;

    @Autowired
    RecetaRepository recetaRepository;

    @Transactional
    public FotoEntity createFoto(Long recetaId, FotoEntity fotoEntity)
            throws EntityNotFoundException, IllegalOperationException {
        log.info("Inicia proceso de creación de la foto");
        Optional<RecetaEntity> recetaEntity = recetaRepository.findById(recetaId);

        if (recetaEntity.isEmpty()) {
            throw new EntityNotFoundException(ErrorMessage.RECETA_NO_ENCONTRADA);
        }

        if (fotoEntity.getUrl() == null || fotoEntity.getUrl().isEmpty()) {
            throw new IllegalOperationException("URL is not valid");
        }

        fotoEntity.setReceta(recetaEntity.get());
        log.info("Termina proceso de creación de la foto");
        return fotoRepository.save(fotoEntity);
    }

    @Transactional
    public List<FotoEntity> getFotos(Long recetaId) throws EntityNotFoundException {
        log.info("Inicia proceso de consultar todos las fotos asociadas a la receta con id = {0}", recetaId);
        Optional<RecetaEntity> recetaEntity = recetaRepository.findById(recetaId);
        if (recetaEntity.isEmpty()) {
            throw new EntityNotFoundException(ErrorMessage.RECETA_NO_ENCONTRADA);
        }
        log.info("Termina proceso de consultar las fotos asociadas a la receta con id = {0}", recetaId);
        return recetaEntity.get().getFotos();
    }

    @Transactional
    public FotoEntity getFoto(Long recetaId, Long fotoId) throws EntityNotFoundException {
        log.info("Inicia proceso de consultar la foto con id = {0} de la receta con id = " + recetaId, fotoId);
        Optional<RecetaEntity> recetaEntity = recetaRepository.findById(recetaId);
        if (recetaEntity.isEmpty()) {
            throw new EntityNotFoundException(ErrorMessage.RECETA_NO_ENCONTRADA);
        }

        Optional<FotoEntity> fotoEntity = fotoRepository.findById(fotoId);
        if (fotoEntity.isEmpty()) {
            throw new EntityNotFoundException(ErrorMessage.FOTO_NO_ENCONTRADA);
        }

        log.info("Termina proceso de consultar la foto con id = {0} de la receta con id = " + recetaId, fotoId);
        return fotoRepository.findByRecetaIdAndId(recetaId, fotoId);
    }

    @Transactional
    public FotoEntity updateFoto(Long recetaId, Long fotoId, FotoEntity foto)
            throws EntityNotFoundException {
        log.info("Inicia proceso de actualizar la foto con id = {0} de la receta con id = " + recetaId, fotoId);

        Optional<RecetaEntity> recetaEntity = recetaRepository.findById(recetaId);
        if (recetaEntity.isEmpty()) {
            throw new EntityNotFoundException(ErrorMessage.RECETA_NO_ENCONTRADA);
        }

        Optional<FotoEntity> fotoEntity = fotoRepository.findById(fotoId);
        if (fotoEntity.isEmpty()) {
            throw new EntityNotFoundException(ErrorMessage.FOTO_NO_ENCONTRADA);
        }
        foto.setId(fotoId);
        foto.setReceta(recetaEntity.get());
        log.info("Termina proceso de actualizar la foto con id = {0} de la receta con id = " + recetaId, fotoId);
        return fotoRepository.save(foto);
    }

    @Transactional
    public void deleteFoto(Long recetaId, Long fotoId) throws EntityNotFoundException {
        log.info("Inicial el proceso de actualizar la foto con id = {0} de la receta con id = " + recetaId, fotoId);

        Optional<RecetaEntity> recetaEntity = recetaRepository.findById(recetaId);
        if (recetaEntity.isEmpty()) {
            throw new EntityNotFoundException(ErrorMessage.RECETA_NO_ENCONTRADA);
        }

        FotoEntity foto = getFoto(recetaId, fotoId);
        if (foto == null) {
            throw new EntityNotFoundException(ErrorMessage.FOTO_NO_ENCONTRADA);
        }

        fotoRepository.deleteById(fotoId);
        log.info("Termina proceso de borrar la foto con id = {0} de la receta con id = " + recetaId, fotoId);
    }
}
