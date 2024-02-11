package co.edu.uniandes.dse.RecetasMundiales.repositories;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import co.edu.uniandes.dse.RecetasMundiales.entities.DietaEntity;

@Repository
public interface DietaRepository extends JpaRepository<DietaEntity, Long> {
    List<DietaEntity> findByDiet(String tipo);
}
