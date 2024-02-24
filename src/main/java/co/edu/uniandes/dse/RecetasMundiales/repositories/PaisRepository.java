package co.edu.uniandes.dse.RecetasMundiales.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import co.edu.uniandes.dse.RecetasMundiales.entities.PaisEntity;


/**
 *
 * @author Miguel Vega
 */

@Repository
public interface PaisRepository extends JpaRepository <PaisEntity, Long>{
    List<PaisEntity> findByNombre(String nombre);
}
