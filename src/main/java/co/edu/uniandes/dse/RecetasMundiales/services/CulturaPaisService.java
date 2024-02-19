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
public class CulturaPaisService {
    
    @Autowired
	private CulturaRepository culturaRepository;

	@Autowired
	private PaisRepository paisRepository;


    @Transactional
	public PaisEntity addPais(Long paisId, Long culturaId) throws EntityNotFoundException {
		log.info("Inicia proceso de asociarle un pais a la cultura", culturaId);
		Optional<PaisEntity> paisEntity = paisRepository.findById(paisId);
        if (paisEntity.isEmpty())
                throw new EntityNotFoundException("Country not found");

        Optional<CulturaEntity> culturaEntity = culturaRepository.findById(culturaId);
        if (culturaEntity.isEmpty())
                throw new EntityNotFoundException("Culture not found");

		culturaEntity.get().getPaises().add(paisEntity.get());
		log.info("Termina proceso de asociarle un pais a la cultura", culturaId);
		return paisEntity.get();
	}

    @Transactional
	public List<PaisEntity> getPaises(Long culturaId) throws EntityNotFoundException {
		log.info("Inicia proceso de consultar todos los paises de la cultura", culturaId);
		Optional<CulturaEntity> culturaEntity = culturaRepository.findById(culturaId);
        if (culturaEntity.isEmpty())
                throw new EntityNotFoundException("Culture not found");
        log.info("Termina proceso de consultar todos los paises de la cultura", culturaId);
		return culturaEntity.get().getPaises();
	}

    @Transactional
	public PaisEntity getPais(Long paisId, Long culturaId)
			throws EntityNotFoundException, IllegalOperationException {
		log.info("Inicia proceso de consultar un pais de la cultura", culturaId);
        Optional<CulturaEntity> culturaEntity = culturaRepository.findById(culturaId);
		Optional<PaisEntity> paisEntity = paisRepository.findById(paisId);

		if (culturaEntity.isEmpty())
                throw new EntityNotFoundException("Culture not found");

        if (paisEntity.isEmpty())
                throw new EntityNotFoundException("Country not found");

		if (!culturaEntity.get().getPaises().contains(paisEntity.get()))
			throw new IllegalOperationException("The country is not associated to the culture");
        log.info("Termina proceso de consultar un pais de la cultura", culturaId);
		return paisEntity.get();
	}

    @Transactional
	public List<PaisEntity> replacePaises(Long culturaId, List<PaisEntity> list) throws EntityNotFoundException {
		log.info("Inicia proceso de reemplazar los paises de la cultura", culturaId);
		Optional<CulturaEntity> culturaEntity = culturaRepository.findById(culturaId);
        if (culturaEntity.isEmpty())
                throw new EntityNotFoundException("Culture not found");

		for (PaisEntity pais : list) {
			Optional<PaisEntity> paisEntity = paisRepository.findById(pais.getId());
            if (paisEntity.isEmpty())
                throw new EntityNotFoundException("Country not found");

            if (!culturaEntity.get().getPaises().contains(paisEntity.get()))
				culturaEntity.get().getPaises().add(paisEntity.get());
		}
		log.info("Termina proceso de reemplazar los paises de la cultura", culturaId);
		return getPaises(culturaId);
	}

    @Transactional
	public void removePais(Long paisId, Long culturaId) throws EntityNotFoundException {
		log.info("Inicia proceso de borrar un pais de la cultura", culturaId);
		Optional<CulturaEntity> culturaEntity = culturaRepository.findById(culturaId);
		Optional<PaisEntity> paisEntity = paisRepository.findById(paisId);

		if (culturaEntity.isEmpty())
                throw new EntityNotFoundException("Culture not found");

        if (paisEntity.isEmpty())
                throw new EntityNotFoundException("Country not found");

		culturaEntity.get().getPaises().remove(paisEntity.get());

		log.info("Termina proceso de borrar un pais de la cultura", culturaId);
	}




}

