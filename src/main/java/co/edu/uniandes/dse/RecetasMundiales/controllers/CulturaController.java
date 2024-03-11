package co.edu.uniandes.dse.RecetasMundiales.controllers;

import java.util.List;

import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import co.edu.uniandes.dse.RecetasMundiales.dto.CulturaDTO;
import co.edu.uniandes.dse.RecetasMundiales.dto.CulturaDetailDTO;
import co.edu.uniandes.dse.RecetasMundiales.entities.CulturaEntity;
import co.edu.uniandes.dse.RecetasMundiales.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.RecetasMundiales.exceptions.IllegalOperationException;
import co.edu.uniandes.dse.RecetasMundiales.services.CulturaService;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;


@RestController
@RequestMapping("/culturas")
public class CulturaController {
    @Autowired 
    private CulturaService culturaService; 

    @Autowired
    private ModelMapper modelMapper; 
    
    /**
	 * Find all service method controller  
	 *
	 * @return Mapped DTOs instances list  from DB to the client
	 */
    @GetMapping
    @ResponseStatus(code = HttpStatus.OK)
    public List<CulturaDetailDTO> findAll(){
        List<CulturaEntity> culturas = culturaService.getCulturas(); 
        return modelMapper.map(culturas, new TypeToken<List<CulturaDetailDTO>>(){
        }.getType());
    }


    /**
	 * Find one service method controller  
	 * 
     * @param id of the Entity instance to fetch 
	 * @return Mapped DTO instance attributes from DB to the client
	 */
    @GetMapping(value = "/{id}")
    @ResponseStatus(code = HttpStatus.OK)
    public CulturaDetailDTO findOne(@PathVariable("id") Long id)throws EntityNotFoundException{
        CulturaEntity culturaEntity = culturaService.getCultura(id);
        return modelMapper.map(culturaEntity, CulturaDetailDTO.class); 
    }

    /**
	 * Create service method controller  
	 *
     * @param Entity DTO with the instance attributes 
	 * @return Mapped DTO instance entity from DB to the client
	 */
    public CulturaDTO create(@RequestBody CulturaDTO culturaDTO) throws IllegalOperationException, EntityNotFoundException{
        CulturaEntity culturaEntity = culturaService.createCultura(modelMapper.map(culturaDTO, CulturaEntity.class));
        return modelMapper.map(culturaEntity, CulturaDTO.class); 
    }

    /**
	 * Update service method controller  
	 *
     * @param id path variable of the target entity instance to update from DB
	 * @return Mapped DTO instance entity from DB to the client
	 */
    @PutMapping(value = "/{id}")
    @ResponseStatus(code = HttpStatus.OK)
    public CulturaDTO update(@PathVariable("id") Long id, @RequestBody CulturaDTO culturaDTO ) throws EntityNotFoundException, IllegalOperationException{
        CulturaEntity culturaEntity = culturaService.updateCultura(id, modelMapper.map(culturaDTO, CulturaEntity.class));
        return modelMapper.map(culturaEntity, CulturaDTO.class); 
    }


    /**
	 * Delete service method controller  
	 * @param id pathVariable of the target entity instance to delete from DB 
	 */
    @DeleteMapping(value = "/{id}")
    @ResponseStatus(code = HttpStatus.NO_CONTENT)
    public void delete(@PathVariable("id") Long id) throws EntityNotFoundException, IllegalOperationException{
        culturaService.deleteCulture(id);
    }
    

}
