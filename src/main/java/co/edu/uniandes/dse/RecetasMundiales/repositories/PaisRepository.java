package co.edu.uniandes.dse.RecetasMundiales.repositories;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import co.edu.uniandes.dse.RecetasMundiales.entities.PaisEntity;
import co.edu.uniandes.dse.RecetasMundiales.entities.RecetaEntity;

/**
 *
 * @author Miguel Vega
 */

@Repository
public interface PaisRepository extends JpaRepository <PaisEntity, Long>{

}
