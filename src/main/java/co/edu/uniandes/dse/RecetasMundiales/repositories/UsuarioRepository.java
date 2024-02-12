package co.edu.uniandes.dse.RecetasMundiales.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import co.edu.uniandes.dse.RecetasMundiales.entities.UsuarioEntity;

/**
 * Entidad genérica de la que heredan todas las entidades. Contiene la
 * referencia al atributo id
 *
 * @author Andrés Gómez 
 */

@Repository
public interface UsuarioRepository extends JpaRepository <UsuarioEntity, Long>{
}
