package co.edu.uniandes.dse.RecetasMundiales.entities;

import javax.persistence.Entity;

import lombok.Data;

@Data
@Entity
public class FotoEntity extends BaseEntity{

    private String url;

    
}
