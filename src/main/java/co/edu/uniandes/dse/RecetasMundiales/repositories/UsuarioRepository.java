package co.edu.uniandes.dse.recetasmundiales.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import co.edu.uniandes.dse.recetasmundiales.entities.UsuarioEntity;


/**
 *
 * @author Andrés Gómez 
 */

@Repository
public interface UsuarioRepository extends JpaRepository<UsuarioEntity, Long> {
    List<UsuarioEntity> findByLogin(String login);
}
