package co.edu.uniandes.dse.recetasmundiales.services;

import java.util.List;
import java.util.Optional;

import javax.transaction.Transactional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import co.edu.uniandes.dse.recetasmundiales.entities.CulturaEntity;
import co.edu.uniandes.dse.recetasmundiales.entities.PaisEntity;
import co.edu.uniandes.dse.recetasmundiales.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.recetasmundiales.exceptions.IllegalOperationException;
import co.edu.uniandes.dse.recetasmundiales.repositories.CulturaRepository;
import co.edu.uniandes.dse.recetasmundiales.repositories.PaisRepository;
import lombok.extern.slf4j.Slf4j;


@Slf4j
@Service
public class PaisCulturaService {
    @Autowired
	private CulturaRepository culturaRepository;

	@Autowired
	private PaisRepository paisRepository;
    
	/**
	 * Obtiene una colección de instancias de CulturaEntity asociadas a una instancia
	 * de Pais
	 *
	 * @param paisId Identificador de la instancia de Pais
	 * @return Colección de instancias de CulturaEntity asociadas a la instancia de
	 *         Pais
	 */
    @Transactional
	public List<CulturaEntity> getCulturas(Long paisId) throws EntityNotFoundException {
		log.info("Inicia proceso de consultar las culturas del pais", paisId);
		Optional<PaisEntity> paisEntity = paisRepository.findById(paisId);
        if (paisEntity.isEmpty())
                throw new EntityNotFoundException("Country not found");
        log.info("Termina proceso de consultar las culturas del pais", paisId);
		return paisEntity.get().getCulturas();
	}

	/**
	 * Obtiene una instancia de CulturaEntity asociada a una instancia de Pais
	 *
	 * @param paisId Identificador de la instancia de Pais
	 * @param culturaId  Identificador de la instancia de Cultura
	 * @return La entidad de cultura del pais
	 */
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
