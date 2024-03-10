package co.edu.uniandes.dse.RecetasMundiales.controllers;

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
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import co.edu.uniandes.dse.RecetasMundiales.dto.FotoDTO;
import co.edu.uniandes.dse.RecetasMundiales.entities.FotoEntity;
import co.edu.uniandes.dse.RecetasMundiales.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.RecetasMundiales.exceptions.IllegalOperationException;
import co.edu.uniandes.dse.RecetasMundiales.services.FotoService;

@RestController
@RequestMapping("/recetas")
public class FotoController {

    @Autowired
    private FotoService fotoService;

    @Autowired
    private ModelMapper modelMapper;

    @PostMapping(value = "/{recetaId}/fotos")
    @ResponseStatus(code = HttpStatus.CREATED)
    public FotoDTO createFoto(@PathVariable("recetaId") Long recetaId, @RequestBody FotoDTO foto)
            throws EntityNotFoundException, IllegalOperationException {
        FotoEntity fotoEntity = modelMapper.map(foto, FotoEntity.class);
        FotoEntity newFoto = fotoService.createFoto(recetaId, fotoEntity);
        return modelMapper.map(newFoto, FotoDTO.class);
    }

    @GetMapping(value = "/{recetaId}/fotos")
    @ResponseStatus(code = HttpStatus.OK)
    public List<FotoDTO> getFotos(@PathVariable("recetaId") Long recetaId) throws EntityNotFoundException {
        List<FotoEntity> fotos = fotoService.getFotos(recetaId);
        return modelMapper.map(fotos, new TypeToken<List<FotoDTO>>() {
        }.getType());
    }

    @GetMapping(value = "/{recetaId}/fotos/{fotoId}")
    @ResponseStatus(code = HttpStatus.OK)
    public FotoDTO getFoto(@PathVariable("recetaId") Long recetaId, @PathVariable("fotoId") Long fotoId)
            throws EntityNotFoundException {
        FotoEntity entity = fotoService.getFoto(recetaId, fotoId);
        return modelMapper.map(entity, FotoDTO.class);
    }

    @PutMapping(value = "/{recetaId}/fotos/{fotoId}")
    @ResponseStatus(code = HttpStatus.OK)
    public FotoDTO updateFoto(@PathVariable("recetaId") Long recetaId, @PathVariable("fotoId") Long fotoId,
            @RequestBody FotoDTO foto) throws EntityNotFoundException {
        FotoEntity fotoEntity = modelMapper.map(foto, FotoEntity.class);
        FotoEntity newEntity = fotoService.updateFoto(recetaId, fotoId, fotoEntity);
        return modelMapper.map(newEntity, FotoDTO.class);
    }

    @DeleteMapping(value = "/{recetaId}/fotos/{fotoId}")
    @ResponseStatus(code = HttpStatus.NO_CONTENT)
    public void deleteFoto(@PathVariable("recetaId") Long recetaId, @PathVariable("fotoId") Long fotoId)
            throws EntityNotFoundException {
        fotoService.deleteFoto(recetaId, fotoId);
    }

}
