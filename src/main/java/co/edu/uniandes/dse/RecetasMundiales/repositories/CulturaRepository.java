package co.edu.uniandes.dse.RecetasMundiales.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import co.edu.uniandes.dse.RecetasMundiales.entities.CulturaEntity;

/**
 *
 * @author Manuel Santiago Prieto 
 */

@Repository
public interface CulturaRepository extends JpaRepository<CulturaEntity, Long> {

}
