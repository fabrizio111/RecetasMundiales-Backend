package co.edu.uniandes.dse.recetasmundiales.services;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import co.edu.uniandes.dse.recetasmundiales.entities.CulturaEntity;
import co.edu.uniandes.dse.recetasmundiales.entities.PaisEntity;
import co.edu.uniandes.dse.recetasmundiales.entities.RecetaEntity;
import co.edu.uniandes.dse.recetasmundiales.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.recetasmundiales.exceptions.IllegalOperationException;
import co.edu.uniandes.dse.recetasmundiales.repositories.CulturaRepository;

import java.util.List;
import java.util.Optional;

import javax.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;


/**
 * Culture Service
 * 
 *
 * @author Juan Miguel Vega Caro 
 */

@Slf4j
@Service
public class CulturaService {
    
    @Autowired
    CulturaRepository repository; 

    ///////////////////////////////////////////////METHODS/////////////////////////////////////////////////
    /**
	 * Saves a new Culture
	 *
	 * @param culturaEntity new culture entity of type CulturaEntity .
	 * @return the entity after persisting it 
	 * @throws IllegalOperationException If the name of the culture is empty/null or invalid 
	 * @throws IllegalOperationException If the description of the culture is empty/null or invalid
     * @throws IllegalOperationException If the culture has a recipe/country associated with it 
	 */
    @Transactional
    public CulturaEntity createCultura(CulturaEntity culturaEntity ) throws EntityNotFoundException, IllegalOperationException{
        log.info("Inicia el proceso de creacion de la cultura"); 
        String errName = "El nombre de la cultura no es valido";
        String errDescription = "La descripción de la cultura no es valida"; 
        String errDuplicated = "Ya existe una cultura con ese nombre"; 
        String errUrl = "La Url de la foto de la cultura no es valida";

        if(!this.validateStringAttribute(culturaEntity.getNombre()) || culturaEntity.getNombre().isEmpty()){
            throw new IllegalOperationException(errName);
        }
        if(!this.validateStringAttribute(culturaEntity.getDescripcion()) || culturaEntity.getDescripcion().isEmpty()){
            throw new IllegalOperationException(errDescription); 
        }
        if(!this.validateStringAttribute(culturaEntity.getUrlFoto()) || culturaEntity.getUrlFoto().isEmpty()){
            throw new IllegalOperationException(errUrl); 
        }
        if (!repository.findByNombre(culturaEntity.getNombre()).isEmpty()) {
			throw new IllegalOperationException(errDuplicated);
		}

        log.info("Termina el proceso de creación de Cultura");
        return repository.save(culturaEntity);
    }


    /**
	 * Returns all the cultures from the database 
	 *
	 * @return returns all cultures of type Recipe 
	 */
	@Transactional
	public List<CulturaEntity> getCulturas() {
		log.info("Inicia proceso de consultar todas las culturas");
		return repository.findAll();
	}


    /**
	 * search a culture by ID 
	 *
	 * @param cultureId is the ID of the culture to search 
	 * @return Desired culture ID
	 * @throws EntityNotFoundException if the culture doesn't exist 
	 */
	@Transactional
	public CulturaEntity getCultura(Long culturaId) throws EntityNotFoundException {
		log.info("Inicia proceso de consultar la cultura con id = {0}", culturaId);
        Optional<CulturaEntity> culturaEntity = repository.findById(culturaId);
		if (culturaEntity.isEmpty())
            throw new EntityNotFoundException("No se encontró la cultura con id = " + culturaId);
		log.info("Termina proceso de consultar la cultura con id = {0}", culturaId);
		return culturaEntity.get();
	}


    /**
	 * Updates a culture. 
	 *
	 * @param cultureId target culture's ID
	 * @param cultura Culture with the updates to be made 
	 * @return The updated culture in the database
	 */
    @Transactional
    public CulturaEntity updateCultura(Long culturaId, CulturaEntity cultura) throws EntityNotFoundException, IllegalOperationException {
        String errName = "El nombre de la cultura no es valido";
        String errDescription = "La descripción de la cultura no es valida"; 
        String errNotfound = "No existe ninguna cultura con ese id"; 
        String errPhoto = "La foto de la cultura no es valida";

        log.info("Inicia proceso de actualizar la cultura con id = {0}", culturaId);
        Optional<CulturaEntity> culturaEntity = repository.findById(culturaId);
        if (culturaEntity.isEmpty())
                throw new EntityNotFoundException(errNotfound + culturaId);

        if (!validateStringAttribute(cultura.getNombre()))
                throw new IllegalOperationException(errName);

        if (!validateStringAttribute(cultura.getDescripcion()))
                throw new IllegalOperationException(errDescription);

        if (!validateStringAttribute(cultura.getUrlFoto()))
                throw new IllegalOperationException(errPhoto);

        cultura.setId(culturaId);
        log.info("Termina proceso de actualizar la cultura con id = {0}", culturaId);
        return repository.save(cultura);
    }


    /**
	 * Deletes a Culture
	 *
	 * @param culturaId target culture Id
     * @throws IllegalOperationException if there is a recipe associated to the culture
	 * @throws IllegalOperationException if there is a country associated to the culture
     * @throws EntityNotFoundException if the culture doens't exists
	 */
    @Transactional
    public void deleteCulture(Long culturaId) throws EntityNotFoundException, IllegalOperationException {
        String errNotfound = "No existe ninguna cultura con ese id"; 
        String errAssociatedRecipe = "Porque tiene recetas asociadas";
        String errAssociatedCountry = "Porque tiene paises asociadas"; 

        log.info("Inicia proceso de borrar la cultura con id = {0}", culturaId);
        Optional<CulturaEntity> culturaEntity = repository.findById(culturaId);
        if (culturaEntity.isEmpty())
                throw new EntityNotFoundException(errNotfound + culturaId);

        List<RecetaEntity> recetas = culturaEntity.get().getRecetas();
        List<PaisEntity> paises = culturaEntity.get().getPaises(); 

        if (!recetas.isEmpty())
                throw new IllegalOperationException("No se puede borrar la cultura con id = " + culturaId + errAssociatedRecipe);

        if (!paises.isEmpty())
                throw new IllegalOperationException("No se puede borrar la cultura con id = " + culturaId + errAssociatedCountry);

        repository.deleteById(culturaId);
        log.info("Termina proceso de borrar la dieta con id = {0}", culturaId);
    }


    /**
	 * Validates String Attribute 
	 *
	 * @param pAttribute to verify 
	 * @return true if the attribute is valid
	 */
    private boolean validateStringAttribute(String pAttribute) {
		return !(pAttribute == null || pAttribute.equals(""));
	}

    @Transactional
    public List<CulturaEntity> findCulturasByFilter(String filtroNombre) {
        log.info("Inicia proceso de consultar culturas con filtro");
        return repository.findByNombreContaining(filtroNombre);
}

}
