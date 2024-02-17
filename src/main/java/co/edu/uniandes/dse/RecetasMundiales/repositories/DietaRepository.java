package co.edu.uniandes.dse.RecetasMundiales.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import co.edu.uniandes.dse.RecetasMundiales.entities.DietaEntity;

/**
 *
 * @author Miguel Ariza
 */

@Repository
public interface DietaRepository extends JpaRepository<DietaEntity, Long> {
    List<DietaEntity> findByTipo(DietaEntity.TipoDieta tipo);

}