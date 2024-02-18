package co.edu.uniandes.dse.RecetasMundiales.services;

import java.util.List;
import java.util.Optional;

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
    PaisRepository paisRepository;

    @Autowired
    CulturaRepository CulturaRepository;

    @Transactional
    public PaisEntity createPais(PaisEntity paisEntity) throws EntityNotFoundException, IllegalOperationException {
        log.info("Inicia proceso de creación del pais");
        if (paisEntity.getNombre() == null)
                throw new IllegalOperationException("Name is not valid");
        if (paisEntity.getUrlFoto() == null)
                throw new IllegalOperationException("Photo URL is not valid");
        if (!paisRepository.findByNombre(paisEntity.getNombre()).isEmpty())
                throw new IllegalOperationException("Country already exists");
        log.info("Finaliza proceso de creación del pais");
        return paisRepository.save(paisEntity);
    }

    @Transactional
    public List<PaisEntity> getPaises() {
        log.info("Inicia proceso de consultar todos los libros");
        return paisRepository.findAll();
    }

    @Transactional
	public PaisEntity getPais(Long paisId) throws EntityNotFoundException {
		log.info("Inicia proceso de consultar el pais con id = {0}", paisId);
        Optional<PaisEntity> pais = paisRepository.findById(paisId);
		if (pais.isEmpty())
			throw new EntityNotFoundException("country not found");
		log.info("Termina proceso de consultar el pais con id = {0}", paisId);
		return pais.get();
	}

    @Transactional
    public PaisEntity updatePais(PaisEntity pais, String url)
                        throws EntityNotFoundException, IllegalOperationException {
        log.info("Inicia proceso de actualizar el pais", pais.getNombre());
        PaisEntity paisEntity = (PaisEntity) paisRepository.findByNombre(pais.getNombre());
        if (paisEntity == null)
                throw new EntityNotFoundException("Country not found");
        paisEntity.setUrlFoto(url);
        log.info("Termina proceso de actualizar el el pais", pais.getNombre());
        return paisRepository.save(paisEntity);
    }

    @Transactional
    public void deletePais(Long paisId) throws EntityNotFoundException, IllegalOperationException {
        log.info("Inicia proceso de borrar el pais", paisId);
        Optional<PaisEntity> paisEntity = paisRepository.findById(paisId);
        if (paisEntity.isEmpty()){
                throw new EntityNotFoundException("Country not found");
        }
        PaisEntity pais = paisEntity.get();

        List<CulturaEntity> culturas = pais.getCulturas();

        if (!culturas.isEmpty())
                throw new IllegalOperationException("Unable to delete the country because it has associated cultures");

        paisRepository.delete(pais);
        log.info("Termina proceso de borrar el pais", paisId);
}

}
