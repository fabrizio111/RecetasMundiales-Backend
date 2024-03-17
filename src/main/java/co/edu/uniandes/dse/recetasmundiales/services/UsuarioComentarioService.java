package co.edu.uniandes.dse.recetasmundiales.services;

import java.util.List;
import java.util.Optional;

import javax.transaction.Transactional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import co.edu.uniandes.dse.recetasmundiales.entities.ComentarioEntity;
import co.edu.uniandes.dse.recetasmundiales.entities.UsuarioEntity;
import co.edu.uniandes.dse.recetasmundiales.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.recetasmundiales.exceptions.IllegalOperationException;
import co.edu.uniandes.dse.recetasmundiales.repositories.ComentarioRepository;
import co.edu.uniandes.dse.recetasmundiales.repositories.UsuarioRepository;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class UsuarioComentarioService {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private ComentarioRepository comentarioRepository;

    //Consultar todos los comentarios de un usuario.
    @Transactional
    public List<ComentarioEntity> getComentarios(Long usuarioId) throws EntityNotFoundException{
        log.info("Inicia proceso de consultar todos los comentarios de el usuario con id = {0}", usuarioId);
        Optional<UsuarioEntity> usuarioEntity = usuarioRepository.findById(usuarioId);
        if(usuarioEntity.isEmpty())
            throw new EntityNotFoundException("Usuario is not found");
        log.info("Termina proceso de consultar todos los comentarios de el usuario con id = {0}", usuarioId);
        return usuarioEntity.get().getComentarios();
    }

    
    //Consultar un comentario específico de un usuario.
    @Transactional
    public ComentarioEntity getComentario(Long usuarioId, Long comentarioId) throws EntityNotFoundException, IllegalOperationException {
        log.info("Inicia proceso de consultar un comentario de el usuario con id = {0}", usuarioId);
        Optional<UsuarioEntity> usuarioEntity = usuarioRepository.findById(usuarioId);
        Optional<ComentarioEntity> comentarioEntity = comentarioRepository.findById(comentarioId);

        if (comentarioEntity.isEmpty())
            throw new EntityNotFoundException("Comentario is not found");

        if (usuarioEntity.isEmpty())
            throw new EntityNotFoundException("Usuario is not found");

        log.info("Termina proceso de consultar un comentario de el usuario con id = {0}", usuarioId);
        if(usuarioEntity.get().getComentarios().contains(comentarioEntity.get()))
            return comentarioEntity.get();
        else
            throw new IllegalOperationException("Las entidades solicitadas no tienen una relación entre sí");
    }
    
}
