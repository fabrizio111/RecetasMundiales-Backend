package co.edu.uniandes.dse.recetasmundiales.controllers;

import java.util.List;

import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import co.edu.uniandes.dse.recetasmundiales.dto.RecetaDTO;
import co.edu.uniandes.dse.recetasmundiales.dto.RecetaDetailDTO;
import co.edu.uniandes.dse.recetasmundiales.entities.RecetaEntity;
import co.edu.uniandes.dse.recetasmundiales.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.recetasmundiales.exceptions.IllegalOperationException;
import co.edu.uniandes.dse.recetasmundiales.services.RecetaService;

@RestController
@RequestMapping("/recetas")
public class RecetaController {

    @Autowired
    private RecetaService recetaService;

    @Autowired
    private ModelMapper modelMapper;

    @GetMapping
    @ResponseStatus(code = HttpStatus.OK)
    public List<RecetaDetailDTO> findAll() {
        List<RecetaEntity> recetas = recetaService.getRecetas();
        return modelMapper.map(recetas, new TypeToken<List<RecetaDetailDTO>>() {
        }.getType());
    }

    @GetMapping(value = "/{id}")
    @ResponseStatus(code = HttpStatus.OK)
    public RecetaDetailDTO findOne(@PathVariable("id") Long id) throws EntityNotFoundException {
        RecetaEntity recetaEntity = recetaService.getReceta(id);
        return modelMapper.map(recetaEntity, RecetaDetailDTO.class);
    }

    @GetMapping(value = "/filter")
    @ResponseStatus(code = HttpStatus.OK)
    public List<RecetaDetailDTO> findByIngrediente(@RequestParam("ingredient") String ingredient) {
        List<RecetaEntity> recetas = recetaService.getRecetasByIngrediente(ingredient);
        return modelMapper.map(recetas, new TypeToken<List<RecetaDetailDTO>>() {}.getType());
    }

    @PostMapping
    @ResponseStatus(code = HttpStatus.CREATED)
    public RecetaDTO create(@RequestBody RecetaDetailDTO recetaDTO)
            throws IllegalOperationException {
        RecetaEntity recetaEntity = recetaService.createReceta(modelMapper.map(recetaDTO, RecetaEntity.class));
        return modelMapper.map(recetaEntity, RecetaDTO.class);
    }

    @PutMapping(value = "/{id}")
    @ResponseStatus(code = HttpStatus.OK)
    public RecetaDTO update(@PathVariable("id") Long id, @RequestBody RecetaDTO recetaDTO)
            throws EntityNotFoundException, IllegalOperationException {
        RecetaEntity recetaEntity = recetaService.updateReceta(id, modelMapper.map(recetaDTO, RecetaEntity.class));
        return modelMapper.map(recetaEntity, RecetaDTO.class);
    }

    @DeleteMapping(value = "/{id}")
    @ResponseStatus(code = HttpStatus.NO_CONTENT)
    public void delete(@PathVariable("id") Long id) throws EntityNotFoundException, IllegalOperationException {
        recetaService.deleteReceta(id);
    }
}