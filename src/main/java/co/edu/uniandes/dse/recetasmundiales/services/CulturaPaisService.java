package co.edu.uniandes.dse.recetasmundiales.services;

import java.util.List;
import java.util.Optional;

import javax.transaction.Transactional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import co.edu.uniandes.dse.recetasmundiales.entities.CulturaEntity;
import co.edu.uniandes.dse.recetasmundiales.entities.PaisEntity;
import co.edu.uniandes.dse.recetasmundiales.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.recetasmundiales.exceptions.ErrorMessage;
import co.edu.uniandes.dse.recetasmundiales.exceptions.IllegalOperationException;
import co.edu.uniandes.dse.recetasmundiales.repositories.CulturaRepository;
import co.edu.uniandes.dse.recetasmundiales.repositories.PaisRepository;
import lombok.extern.slf4j.Slf4j;


@Slf4j
@Service
public class CulturaPaisService {
    
    @Autowired
	private CulturaRepository culturaRepository;

	@Autowired
	private PaisRepository paisRepository;


	/**
	 * Asocia un pais existente a una cultura
	 *
	 * @param culturaId   Identificador de la instancia de Cultura
	 * @param paisId Identificador de la instancia de Pais
	 * @return Instancia de PaisEntity que fue asociada a Cultura
	 */
    @Transactional
	public PaisEntity addPais(Long culturaId, Long paisId) throws EntityNotFoundException {
		log.info("Inicia proceso de asociarle un pais a la cultura", culturaId);
		Optional<PaisEntity> paisEntity = paisRepository.findById(paisId);
        if (paisEntity.isEmpty())
                throw new EntityNotFoundException(ErrorMessage.PAIS_NO_ENCONTRADO);

        Optional<CulturaEntity> culturaEntity = culturaRepository.findById(culturaId);
        if (culturaEntity.isEmpty())
                throw new EntityNotFoundException(ErrorMessage.CULTURA_NO_ENCONTRADA);

		culturaEntity.get().getPaises().add(paisEntity.get());
		log.info("Termina proceso de asociarle un pais a la cultura", culturaId);
		return paisEntity.get();
	}

	/**
	 * Obtiene una colección de instancias de PaisEntity asociadas a una instancia
	 * de Cultura
	 *
	 * @param culturaId Identificador de la instancia de Cultura
	 * @return Colección de instancias de PaisEntity asociadas a la instancia de
	 *         Cultura
	 */
    @Transactional
	public List<PaisEntity> getPaises(Long culturaId) throws EntityNotFoundException {
		log.info("Inicia proceso de consultar todos los paises de la cultura", culturaId);
		Optional<CulturaEntity> culturaEntity = culturaRepository.findById(culturaId);
        if (culturaEntity.isEmpty())
                throw new EntityNotFoundException(ErrorMessage.CULTURA_NO_ENCONTRADA);
        log.info("Termina proceso de consultar todos los paises de la cultura", culturaId);
		return culturaEntity.get().getPaises();
	}

	/**
	 * Obtiene una instancia de PaisEntity asociada a una instancia de Cultura
	 *
	 * @param culturaId   Identificador de la instancia de Cultura
	 * @param paisId Identificador de la instancia de Pais
	 * @return La entidad del Pais asociada a la Cultura
	 */
    @Transactional
	public PaisEntity getPais(Long culturaId, Long paisId)
			throws EntityNotFoundException, IllegalOperationException {
		log.info("Inicia proceso de consultar un pais de la cultura", culturaId);
        Optional<CulturaEntity> culturaEntity = culturaRepository.findById(culturaId);
		Optional<PaisEntity> paisEntity = paisRepository.findById(paisId);

		if (culturaEntity.isEmpty())
                throw new EntityNotFoundException(ErrorMessage.CULTURA_NO_ENCONTRADA);

        if (paisEntity.isEmpty())
                throw new EntityNotFoundException(ErrorMessage.PAIS_NO_ENCONTRADO);

		if (!culturaEntity.get().getPaises().contains(paisEntity.get()))
				throw new IllegalOperationException("The country is not associated to the culture");
        log.info("Termina proceso de consultar un pais de la cultura", culturaId);
		return paisEntity.get();
	}

	/**
	 * Remplaza las instancias de Pais asociadas a una instancia de Cultura
	 *
	 * @param culturaId Identificador de la instancia de Cultura
	 * @param list    Colección de instancias de PaisEntity a asociar a instancia
	 *                de Cultura
	 * @return Nueva colección de PaisEntity asociada a la instancia de Cultura
	 */
    @Transactional
	public List<PaisEntity> replacePaises(Long culturaId, List<PaisEntity> list) throws EntityNotFoundException {
		log.info("Inicia proceso de reemplazar los paises de la cultura", culturaId);
		Optional<CulturaEntity> culturaEntity = culturaRepository.findById(culturaId);
        if (culturaEntity.isEmpty())
                throw new EntityNotFoundException(ErrorMessage.CULTURA_NO_ENCONTRADA);

		for (PaisEntity pais : list) {
			Optional<PaisEntity> paisEntity = paisRepository.findById(pais.getId());
            if (paisEntity.isEmpty())
                throw new EntityNotFoundException(ErrorMessage.PAIS_NO_ENCONTRADO);

            if (!culturaEntity.get().getPaises().contains(paisEntity.get())){
				culturaEntity.get().getPaises().add(paisEntity.get());}
		}
		log.info("Termina proceso de reemplazar los paises de la cultura", culturaId);
		return getPaises(culturaId);
	}

	/**
	 * Desasocia un Pais existente de una Cultura existente
	 *
	 * @param culturaId Identificador de la instancia de Cultura
	 * @param paisId Identificador de la instancia de Pais
	 */
    @Transactional
	public void removePais(Long culturaId, Long paisId) throws EntityNotFoundException {
		log.info("Inicia proceso de borrar un pais de la cultura", culturaId);
		Optional<CulturaEntity> culturaEntity = culturaRepository.findById(culturaId);
		Optional<PaisEntity> paisEntity = paisRepository.findById(paisId);

		if (culturaEntity.isEmpty())
                throw new EntityNotFoundException(ErrorMessage.CULTURA_NO_ENCONTRADA);

        if (paisEntity.isEmpty())
                throw new EntityNotFoundException(ErrorMessage.PAIS_NO_ENCONTRADO);

		culturaEntity.get().getPaises().remove(paisEntity.get());

		log.info("Termina proceso de borrar un pais de la cultura", culturaId);
	}




}

