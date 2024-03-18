package co.edu.uniandes.dse.recetasmundiales.services;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import co.edu.uniandes.dse.recetasmundiales.entities.CulturaEntity;
import co.edu.uniandes.dse.recetasmundiales.entities.RecetaEntity;
import co.edu.uniandes.dse.recetasmundiales.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.recetasmundiales.exceptions.IllegalOperationException;
import co.edu.uniandes.dse.recetasmundiales.repositories.CulturaRepository;
import co.edu.uniandes.dse.recetasmundiales.repositories.RecetaRepository;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class CulturaRecetaService {

    @Autowired
    RecetaRepository recetaRepository;

    @Autowired
    CulturaRepository culturaRepository;

    //Consultar todas las recetas de una cultura
    @Transactional
    public List<RecetaEntity> getRecetas(Long culturaId) throws EntityNotFoundException{
        log.info("Inicia proceso de consultar todas las recetas de la cultura con id = {0}", culturaId);
        Optional<CulturaEntity> culturaEntity = culturaRepository.findById(culturaId);
        if(culturaEntity.isEmpty())
            throw new EntityNotFoundException("Cultura is not found");
        log.info("Termina proceso de consultar todas las recetas de la cultura con id = {0}", culturaId);
        return culturaEntity.get().getRecetas();
    }


    //Consultar un comentario específico de un usuario.
    //Consultar una receta especifica de una cultura
    @Transactional
    public RecetaEntity getReceta(Long culturaId, Long recetaId) throws EntityNotFoundException, IllegalOperationException {
        log.info("Inicia proceso de consultar una receta de la cultura con id = {0}", culturaId);
        Optional<CulturaEntity> culturaEntity = culturaRepository.findById(culturaId);
        Optional<RecetaEntity> recetaEntity = recetaRepository.findById(recetaId);

        if (recetaEntity.isEmpty())
            throw new EntityNotFoundException("Receta is not found");

        if (culturaEntity.isEmpty())
            throw new EntityNotFoundException("Usuario is not found");

        log.info("Termina proceso de consultar una receta de la cultura con id = {0}", culturaId);
            if(culturaEntity.get().getRecetas().contains(recetaEntity.get()))
            return recetaEntity.get();
        else
            throw new IllegalOperationException("Las entidades solicitadas no tienen una relación entre sí");
    }

}