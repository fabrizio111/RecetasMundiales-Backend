package co.edu.uniandes.dse.recetasmundiales.services;

import java.util.List;
import java.util.Optional;

import javax.transaction.Transactional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.Sort;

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
public class PaisService {
    
    @Autowired
    PaisRepository PaisRepository;

    @Autowired
    CulturaRepository CulturaRepository;

    /**
	 * Se encarga de crear un Pais en la base de datos.
	 *
	 * @param paisEntity Objeto de PaisEntity con los datos nuevos
	 * @return Objeto de PaisEntity con los datos nuevos y su ID.
	 * @throws IllegalOperationException 
	 */
    @Transactional
    public PaisEntity createPais(PaisEntity paisEntity) throws IllegalOperationException {
        log.info("Inicia proceso de creación del pais");
        if (paisEntity.getNombre() == null || paisEntity.getNombre().isEmpty())
                throw new IllegalOperationException("Name is not valid");
        if (paisEntity.getUrlFoto() == null || paisEntity.getUrlFoto().isEmpty())
                throw new IllegalOperationException("Photo URL is not valid");
        if (!PaisRepository.findByNombre(paisEntity.getNombre()).isEmpty())
                throw new IllegalOperationException("Country already exists");
        log.info("Finaliza proceso de creación del pais");
        return PaisRepository.save(paisEntity);
    }

    /**
	 * Obtiene la lista de los registros de Pais.
	 *
	 * @return Colección de objetos de PaisEntity.
	 */
    @Transactional
    public List<PaisEntity> getPaises() {
        log.info("Inicia proceso de consultar todos los paises");
        Sort sort = Sort.by("nombre").ascending();
        return PaisRepository.findAll(sort);
    }


    /**
	 * Obtiene los datos de una instancia de Pais a partir de su ID.
	 *
	 * @param paisId Identificador de la instancia a consultar
	 * @return Instancia de PaisEntity con los datos del Author consultado.
	 */
    @Transactional
    public PaisEntity getPais(Long paisId) throws EntityNotFoundException {
        log.info("Inicia proceso de consultar el pais", paisId);
        Optional<PaisEntity> paisEntity = PaisRepository.findById(paisId);
        if (paisEntity.isEmpty())
                throw new EntityNotFoundException(ErrorMessage.PAIS_NO_ENCONTRADO);
        log.info("Termina proceso de consultar el pais", paisId);
        return paisEntity.get();
    }

    /**
	 * Actualiza la información de una instancia de Pais.
	 *
	 * @param paisId Identificador de la instancia a actualizar
	 * @param Pais Instancia de PaisEntity con los nuevos datos.
	 * @return Instancia de PaisEntity con los datos actualizados.
	 */
    @Transactional
    public PaisEntity updatePais(Long paisId, PaisEntity Pais)
                        throws EntityNotFoundException, IllegalOperationException {
        log.info("Inicia proceso de actualizar el pais", paisId);
        Optional<PaisEntity> paisEntity = PaisRepository.findById(paisId);
        if (paisEntity.isEmpty())
                throw new EntityNotFoundException(ErrorMessage.PAIS_NO_ENCONTRADO);
        Pais.setId(paisId);
        log.info("Termina proceso de actualizar el el pais", paisId);
        return PaisRepository.save(Pais);
    }

    /**
	 * Elimina una instancia de Pais de la base de datos.
	 *
	 * @param paisId Identificador de la instancia a eliminar.
	 * @throws IllegalOperationException si el pais tiene culturas asociadas.
	 */
    @Transactional
    public void deletePais(Long paisId) throws EntityNotFoundException, IllegalOperationException {
        log.info("Inicia proceso de borrar el pais", paisId);
        Optional<PaisEntity> paisEntity = PaisRepository.findById(paisId);
        if (paisEntity.isEmpty())
                throw new EntityNotFoundException(ErrorMessage.PAIS_NO_ENCONTRADO);

        List<CulturaEntity> culturas = paisEntity.get().getCulturas();

        if (!culturas.isEmpty())
                throw new IllegalOperationException("Unable to delete the country because it has associated cultures");

        PaisRepository.deleteById(paisId);
        log.info("Termina proceso de borrar el pais", paisId);
}

}
