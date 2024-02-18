package co.edu.uniandes.dse.RecetasMundiales.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import co.edu.uniandes.dse.RecetasMundiales.entities.UsuarioEntity;

/**
 *
 * @author Andrés Gómez 
 */

@Repository
public interface UsuarioRepository extends JpaRepository <UsuarioEntity, Long>{
}
