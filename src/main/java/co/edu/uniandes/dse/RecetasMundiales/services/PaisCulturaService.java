package co.edu.uniandes.dse.RecetasMundiales.services;

import java.util.List;
import java.util.Optional;

import javax.persistence.EntityNotFoundException;
import javax.transaction.Transactional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import co.edu.uniandes.dse.RecetasMundiales.entities.CulturaEntity;
import co.edu.uniandes.dse.RecetasMundiales.entities.PaisEntity;
import co.edu.uniandes.dse.RecetasMundiales.exceptions.IllegalOperationException;
import co.edu.uniandes.dse.RecetasMundiales.repositories.CulturaRepository;
import co.edu.uniandes.dse.RecetasMundiales.repositories.PaisRepository;
import lombok.extern.slf4j.Slf4j;


@Slf4j
@Service
public class PaisCulturaService {
    @Autowired
	private CulturaRepository culturaRepository;

	@Autowired
	private PaisRepository paisRepository;
    
    @Transactional
	public List<CulturaEntity> getCulturas(Long paisId) throws EntityNotFoundException {
		log.info("Inicia proceso de consultar las culturas del pais", paisId);
		Optional<PaisEntity> paisEntity = paisRepository.findById(paisId);
        if (paisEntity.isEmpty())
                throw new EntityNotFoundException("Country not found");
        log.info("Termina proceso de consultar las culturas del pais", paisId);
		return paisEntity.get().getCulturas();
	}

    @Transactional
	public CulturaEntity getCultura(Long paisId, Long culturaId)
			throws EntityNotFoundException, IllegalOperationException {
		log.info("Inicia proceso de consultar una cultura del pais", paisId);
        Optional<CulturaEntity> culturaEntity = culturaRepository.findById(culturaId);
		Optional<PaisEntity> paisEntity = paisRepository.findById(paisId);

		if (culturaEntity.isEmpty())
                throw new EntityNotFoundException("Culture not found");

        if (paisEntity.isEmpty())
                throw new EntityNotFoundException("Country not found");

		if (!culturaEntity.get().getPaises().contains(paisEntity.get()))
			throw new IllegalOperationException("The culture is not associated to the country");
            log.info("Termina proceso de consultar una cultura del pais", paisId);
		return culturaEntity.get();
	}
}
