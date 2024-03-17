package co.edu.uniandes.dse.recetasmundiales.controllers;

import java.util.List;

import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import co.edu.uniandes.dse.recetasmundiales.dto.CulturaDetailDTO;
import co.edu.uniandes.dse.recetasmundiales.entities.CulturaEntity;
import co.edu.uniandes.dse.recetasmundiales.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.recetasmundiales.exceptions.IllegalOperationException;
import co.edu.uniandes.dse.recetasmundiales.services.PaisCulturaService;

@RestController
@RequestMapping("/paises")
public class PaisCulturaController {
    @Autowired
	private PaisCulturaService paisCulturaService;

	@Autowired
	private ModelMapper modelMapper;

	/**
	 * Busca y devuelve la cultura con el ID recibido en la URL, relativo a un pais.
	 *
	 * @param paisId El ID del pais del cual se busca la cultura
	 * @param bookId   El ID de la cultura que se busca
	 * @return {@link CulturaDetailDTO} - La cultura encontrada en el pais.
	 */
	@GetMapping(value = "/{paisId}/culturas/{culturaId}")
	@ResponseStatus(code = HttpStatus.OK)
	public CulturaDetailDTO getCultura(@PathVariable("paisId") Long paisId, @PathVariable("culturaId") Long culturaId)
			throws EntityNotFoundException, IllegalOperationException {
		CulturaEntity culturaEntity = paisCulturaService.getCultura(paisId, culturaId);
		return modelMapper.map(culturaEntity, CulturaDetailDTO.class);
	}

	/**
	 * Busca y devuelve todas las culturas que existen en un pais.
	 *
	 * @param paisId El ID del pais del cual se buscan las culturas
	 * @return JSONArray {@link CulturaDetailDTO} - Las culturas encontradas en el pais.
	 *         Si no hay ninguna retorna una lista vacía.
	 */
	@GetMapping(value = "/{paisId}/culturas")
	@ResponseStatus(code = HttpStatus.OK)
	public List<CulturaDetailDTO> getCulturas(@PathVariable("paisId") Long paisId) throws EntityNotFoundException {
		List<CulturaEntity> culturaEntity = paisCulturaService.getCulturas(paisId);
		return modelMapper.map(culturaEntity, new TypeToken<List<CulturaDetailDTO>>() {
		}.getType());
	}
}

