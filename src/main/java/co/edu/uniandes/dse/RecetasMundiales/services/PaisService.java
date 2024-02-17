package co.edu.uniandes.dse.RecetasMundiales.services;

import java.util.List;

import javax.transaction.Transactional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import lombok.extern.slf4j.Slf4j;
import co.edu.uniandes.dse.RecetasMundiales.repositories.PaisRepository;
import co.edu.uniandes.dse.RecetasMundiales.entities.CulturaEntity;
import co.edu.uniandes.dse.RecetasMundiales.entities.PaisEntity;
import co.edu.uniandes.dse.RecetasMundiales.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.RecetasMundiales.exceptions.IllegalOperationException;
import co.edu.uniandes.dse.RecetasMundiales.repositories.CulturaRepository;

@Slf4j
@Service
public class PaisService {
    
    @Autowired
    PaisRepository PaisRepository;

    @Autowired
    CulturaRepository CulturaRepository;

    @Transactional
    public PaisEntity createPais(PaisEntity paisEntity) throws EntityNotFoundException, IllegalOperationException {
        log.info("Inicia proceso de creación del pais");
        if (paisEntity.getNombre() == null)
                throw new IllegalOperationException("Name is not valid");
        if (paisEntity.getUrlFoto() == null)
                throw new IllegalOperationException("Photo URL is not valid");
        if (!PaisRepository.findByPais(paisEntity.getNombre()).isEmpty())
                throw new IllegalOperationException("Country already exists");
        log.info("Finaliza proceso de creación del pais");
        return PaisRepository.save(paisEntity);
    }

    @Transactional
    public List<PaisEntity> getPaises() {
        log.info("Inicia proceso de consultar todos los libros");
        return PaisRepository.findAll();
    }

    @Transactional
    public PaisEntity getPais(String pais) throws EntityNotFoundException {
        log.info("Inicia proceso de consultar el pais", pais);
        PaisEntity paisEntity = (PaisEntity) PaisRepository.findByPais(pais);
        if (paisEntity == null)
                throw new EntityNotFoundException("Country not found");
        log.info("Termina proceso de consultar el pais", pais);
        return paisEntity;
    }

    @Transactional
    public PaisEntity updatePais(PaisEntity Pais, String url)
                        throws EntityNotFoundException, IllegalOperationException {
        log.info("Inicia proceso de actualizar el pais", Pais.getNombre());
        PaisEntity paisEntity = (PaisEntity) PaisRepository.findByPais(Pais.getNombre());
        if (paisEntity == null)
                throw new EntityNotFoundException("Country not found");
        paisEntity.setUrlFoto(url);
        log.info("Termina proceso de actualizar el el pais", Pais.getNombre());
        return PaisRepository.save(paisEntity);
    }

    @Transactional
    public void deletePais(String pais) throws EntityNotFoundException, IllegalOperationException {
        log.info("Inicia proceso de borrar el pais", pais);
        PaisEntity paisEntity = (PaisEntity) PaisRepository.findByPais(pais);
        if (paisEntity == null)
                throw new EntityNotFoundException("Country not found");

        List<CulturaEntity> culturas = paisEntity.getCulturas();

        if (!culturas.isEmpty())
                throw new IllegalOperationException("Unable to delete the country because it has associated cultures");

        PaisRepository.delete(paisEntity);
        log.info("Termina proceso de borrar el pais", pais);
}

}
