package co.edu.uniandes.dse.recetasmundiales.controllers;

import java.util.List;

import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import co.edu.uniandes.dse.recetasmundiales.dto.CulturaDTO;
import co.edu.uniandes.dse.recetasmundiales.dto.CulturaDetailDTO;
import co.edu.uniandes.dse.recetasmundiales.entities.CulturaEntity;
import co.edu.uniandes.dse.recetasmundiales.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.recetasmundiales.exceptions.IllegalOperationException;
import co.edu.uniandes.dse.recetasmundiales.services.CulturaService;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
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
     * Retrieves all cultural entities and maps them to DTOs for the client.
     *
     * @return List<CulturaDetailDTO> - A list of DTO instances representing
     *         cultural entities.
     */
    @GetMapping
    @ResponseStatus(code = HttpStatus.OK)
    public List<CulturaDetailDTO> findAll(@RequestParam(required = false) String filtro) {
        List<CulturaEntity> culturas;
        if (filtro != null && !filtro.isEmpty()) {
            culturas = culturaService.findCulturasByFilter(filtro);
        } else {
            culturas = culturaService.getCulturas();
        }
        return modelMapper.map(culturas, new TypeToken<List<CulturaDetailDTO>>() {}.getType());
    
    }

    /**
     * Retrieves a single cultural entity by its ID and maps it to a DTO for the
     * client.
     *
     * @param id The ID of the cultural entity to fetch.
     * @return CulturaDetailDTO - A DTO representing the cultural entity.
     * @throws EntityNotFoundException If the cultural entity with the provided ID
     *                                 is not found.
     */
    @GetMapping(value = "/{id}")
    @ResponseStatus(code = HttpStatus.OK)
    public CulturaDetailDTO findOne(@PathVariable("id") Long id) throws EntityNotFoundException {
        CulturaEntity culturaEntity = culturaService.getCultura(id);
        return modelMapper.map(culturaEntity, CulturaDetailDTO.class);
    }

    /**
     * Creates a new cultural entity based on the provided DTO attributes.
     *
     * @param culturaDTO The DTO containing the attributes of the cultural entity to
     *                   create.
     * @return CulturaDTO - A DTO representing the created cultural entity.
     * @throws IllegalOperationException If the operation is not permitted.
     * @throws EntityNotFoundException   If related entities are not found.
     */
    @PostMapping
    @ResponseStatus(code = HttpStatus.CREATED)
    public CulturaDTO create(@RequestBody CulturaDTO culturaDTO)
            throws IllegalOperationException, EntityNotFoundException {
        CulturaEntity culturaEntity = culturaService.createCultura(modelMapper.map(culturaDTO, CulturaEntity.class));
        return modelMapper.map(culturaEntity, CulturaDTO.class);
    }

    /**
     * Updates an existing cultural entity with the provided ID and DTO attributes.
     *
     * @param id         The ID of the cultural entity to update.
     * @param culturaDTO The DTO containing the updated attributes of the cultural
     *                   entity.
     * @return CulturaDTO - A DTO representing the updated cultural entity.
     * @throws EntityNotFoundException   If the cultural entity with the provided ID
     *                                   is not found.
     * @throws IllegalOperationException If the operation is not permitted.
     */
    @PutMapping(value = "/{id}")
    @ResponseStatus(code = HttpStatus.OK)
    public CulturaDTO update(@PathVariable("id") Long id, @RequestBody CulturaDTO culturaDTO)
            throws EntityNotFoundException, IllegalOperationException {
        CulturaEntity culturaEntity = culturaService.updateCultura(id,
                modelMapper.map(culturaDTO, CulturaEntity.class));
        return modelMapper.map(culturaEntity, CulturaDTO.class);
    }

    /**
     * Deletes a cultural entity with the provided ID.
     *
     * @param id The ID of the cultural entity to delete.
     * @throws EntityNotFoundException   If the cultural entity with the provided ID
     *                                   is not found.
     * @throws IllegalOperationException If the operation is not permitted.
     */
    @DeleteMapping(value = "/{id}")
    @ResponseStatus(code = HttpStatus.NO_CONTENT)
    public void delete(@PathVariable("id") Long id) throws EntityNotFoundException, IllegalOperationException {
        culturaService.deleteCulture(id);
    }

}
