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
public class RecetaFotoService {
    
    @Autowired
    private FotoRepository fotoRepository;

    @Autowired
    private RecetaRepository recetaRepository;

    @Transactional
    public FotoEntity getFoto(Long recetaId, Long fotoId) throws EntityNotFoundException, IllegalOperationException {
        log.info("Inicia proceso de consultar la foto con id = {0} de la receta con id = " + recetaId, fotoId);
        Optional<RecetaEntity> recetaEntity = recetaRepository.findById(recetaId);
        Optional<FotoEntity> fotoEntity = fotoRepository.findById(fotoId);

        if (recetaEntity.isEmpty()) {
            throw new EntityNotFoundException("Receta not found");
        }

        if (fotoEntity.isEmpty()) {
            throw new EntityNotFoundException("Foto not found");
        }

        if (fotoEntity.get().getReceta() != recetaEntity.get()) {
            throw new IllegalOperationException("La foto no está asociada a la receta");
        }
        
        log.info("Termina proceso de consultar la foto con id = {0} de la receta con id = " + recetaId, fotoId);
        

        return fotoEntity.get();
    }
}
