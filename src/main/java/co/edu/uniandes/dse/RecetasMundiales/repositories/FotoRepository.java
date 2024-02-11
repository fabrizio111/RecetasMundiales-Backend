package co.edu.uniandes.dse.RecetasMundiales.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import co.edu.uniandes.dse.RecetasMundiales.entities.FotoEntity;

@Repository
public interface FotoRepository extends JpaRepository<FotoEntity, Long> {
    
}
