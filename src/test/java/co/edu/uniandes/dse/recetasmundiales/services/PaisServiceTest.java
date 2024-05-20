package co.edu.uniandes.dse.recetasmundiales.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import javax.transaction.Transactional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import co.edu.uniandes.dse.recetasmundiales.entities.CulturaEntity;
import co.edu.uniandes.dse.recetasmundiales.entities.PaisEntity;
import co.edu.uniandes.dse.recetasmundiales.exceptions.IllegalOperationException;
import uk.co.jemos.podam.api.PodamFactory;
import uk.co.jemos.podam.api.PodamFactoryImpl;

@ExtendWith(SpringExtension.class)
@DataJpaTest
@Transactional
@Import(PaisService.class)
public class PaisServiceTest {
        @Autowired
        private PaisService paisService;

        @Autowired
        private TestEntityManager entityManager;

        private PodamFactory factory = new PodamFactoryImpl();

        private List<PaisEntity> paisList = new ArrayList<>();

        @BeforeEach
        void setUp() {
                clearData();
                insertData();
        }

        //revisar
        private void clearData() {
            entityManager.getEntityManager().createQuery("delete from PaisEntity").executeUpdate();
            entityManager.getEntityManager().createQuery("delete from CulturaEntity").executeUpdate();
        }

        private void insertData() {
            for (int i = 0; i < 3; i++) {
                PaisEntity paisEntity = factory.manufacturePojo(PaisEntity.class);
                entityManager.persist(paisEntity);
                paisList.add(paisEntity);
            }
        }

        /**
         * Prueba para crear un Pais.
         * @throws IllegalOperationException 
         */
        @Test
	    void testCreatePais() throws co.edu.uniandes.dse.recetasmundiales.exceptions.IllegalOperationException {
		PaisEntity newEntity = factory.manufacturePojo(PaisEntity.class);

		String pais = "Colombia";
		newEntity.setNombre(pais);
        String url = "www.googleimages.com";
        newEntity.setUrlFoto(url);
		PaisEntity result = paisService.createPais(newEntity);
		assertNotNull(result);

		PaisEntity entity = entityManager.find(PaisEntity.class, result.getId());

		assertEquals(newEntity.getId(), entity.getId());
		assertEquals(newEntity.getNombre(), entity.getNombre());
		assertEquals(newEntity.getUrlFoto(), entity.getUrlFoto());
	    }

        /**
         * Prueba para crear un Pais que ya existe.
         * @throws IllegalOperationException 
         */
        @Test
	    void testCreatePaisExistente() throws co.edu.uniandes.dse.recetasmundiales.exceptions.IllegalOperationException {
            PaisEntity existingEntity = factory.manufacturePojo(PaisEntity.class);
            String pais = "Colombia";
            existingEntity.setNombre(pais);
            String url = "www.googleimages.com";
            existingEntity.setUrlFoto(url);
            entityManager.persist(existingEntity);
        
            // Intentar crear la misma entidad nuevamente
            PaisEntity result = null;
            try {
                result = paisService.createPais(existingEntity);
            } catch (IllegalOperationException e) {
                // Asegurarse de que se lanzó la excepción adecuada si la entidad ya existe
                // Aquí podrías añadir más aserciones según tus requerimientos
                assertTrue(e.getMessage().contains("already exists"));
            }
        
            // Verificar que el resultado es null, ya que no se pudo crear la entidad nuevamente
            assertNull(result);
	    }

        /**
         * Prueba para crear un Pais con nombre invalido.
         * @throws IllegalOperationException 
         */
        @Test
	    void testCreatePaisInvalidNombre() {
		assertThrows(IllegalOperationException.class, ()->{
			PaisEntity newEntity = factory.manufacturePojo(PaisEntity.class);
            String nombre = null;
			newEntity.setNombre(nombre);
            String url = "www.googleimages.com";
            newEntity.setUrlFoto(url);
			paisService.createPais(newEntity);
		});
	    }

        /**
         * Prueba para crear un Pais con una URL invalida.
         * @throws IllegalOperationException 
         */
        @Test
        void testCreatePaisInvalidUrl() {
        assertThrows(IllegalOperationException.class, ()->{
            PaisEntity newEntity = factory.manufacturePojo(PaisEntity.class);
            String nombre = "Colombia";
            newEntity.setNombre(nombre);
            String url = null;
            newEntity.setUrlFoto(url);
            paisService.createPais(newEntity);
        });
        }

        /**
         * Prueba para crear un Pais con el nombre vacio.
         * @throws IllegalOperationException 
         */
        @Test
        void testCreatePaisEmptyNombre() {
        assertThrows(IllegalOperationException.class, ()->{
            PaisEntity newEntity = factory.manufacturePojo(PaisEntity.class);
            String nombre = "";
            newEntity.setNombre(nombre);
            String url = "www.googleimages.com";
            newEntity.setUrlFoto(url);
            paisService.createPais(newEntity);
        });
        }

        /**
         * Prueba para crear un Pais con URL vacia.
         * @throws IllegalOperationException 
         */
        @Test
        void testCreatePaisEmptyUrl() {
        assertThrows(IllegalOperationException.class, ()->{
            PaisEntity newEntity = factory.manufacturePojo(PaisEntity.class);
            String nombre = "Colombia";
            newEntity.setNombre(nombre);
            String url = "";
            newEntity.setUrlFoto(url);
            paisService.createPais(newEntity);
        });
        }

        /**
         * Prueba para consultar la lista de Paises.
         */
        @Test
        void testGetPaises() {
            List<PaisEntity> paisesList = paisService.getPaises();
            assertEquals(paisList.size(), paisesList.size());

            for (PaisEntity paisEntity : paisesList) {
                boolean found = false;
                for (PaisEntity storedEntity : paisList) {
                    if (paisEntity.getId().equals(storedEntity.getId())) {
                        found = true;
                    }
                }
                assertTrue(found);
            }
        }

        /**
         * Prueba para consultar Paises ordenados.
         */
        @Test
        void testGetPaisesOrdenAscendente() {
            List<PaisEntity> paisesList = paisService.getPaises();

            assertEquals(paisList.size(), paisesList.size());
    
            for (int i = 0; i < paisesList.size() - 1; i++) {
                String nombreActual = paisesList.get(i).getNombre();
                String nombreSiguiente = paisesList.get(i + 1).getNombre();
                assertTrue(nombreActual.compareTo(nombreSiguiente) <= 0);
            }
        }
        /**
         * Prueba para consultar un Pais.
         */
        @Test
	    void testGetPais() throws co.edu.uniandes.dse.recetasmundiales.exceptions.EntityNotFoundException {
		PaisEntity paisEntity = paisList.get(0);

		PaisEntity resultEntity = paisService.getPais(paisEntity.getId());
		assertNotNull(resultEntity);

		assertEquals(paisEntity.getId(), resultEntity.getId());
		assertEquals(paisEntity.getNombre(), resultEntity.getNombre());
		assertEquals(paisEntity.getUrlFoto(), resultEntity.getUrlFoto());
	    }

        /**
         * Prueba para consultar un Pais invalido.
         */
        @Test
	    void testGetInvalidPais() {
		assertThrows(co.edu.uniandes.dse.recetasmundiales.exceptions.EntityNotFoundException.class, ()->{
			paisService.getPais(0L);
		});
	    }

        /**
         * Prueba para actualizar un Pais.
         */
        @Test
	    void testUpdatePais() throws co.edu.uniandes.dse.recetasmundiales.exceptions.EntityNotFoundException,
        co.edu.uniandes.dse.recetasmundiales.exceptions.IllegalOperationException {
		PaisEntity paisEntity = paisList.get(0);
		PaisEntity pojoEntity = factory.manufacturePojo(PaisEntity.class);

		pojoEntity.setId(paisEntity.getId());

		paisService.updatePais(paisEntity.getId(), pojoEntity);

		PaisEntity response = entityManager.find(PaisEntity.class, paisEntity.getId());

		assertEquals(pojoEntity.getId(), response.getId());
		assertEquals(pojoEntity.getNombre(), response.getNombre());
		assertEquals(pojoEntity.getUrlFoto(), response.getUrlFoto());
	    }

        /**
         * Prueba para actualizar un Pais invalido.
         */
        @Test
	    void testUpdateInvalidPais()  {
		assertThrows(co.edu.uniandes.dse.recetasmundiales.exceptions.EntityNotFoundException.class, ()->{
			PaisEntity pojoEntity = factory.manufacturePojo(PaisEntity.class);
			paisService.updatePais(0L, pojoEntity);	
		});
	    }

        /**
         * Prueba para eliminar un Pais.
         */
        @Test
	    void testDeletePais() throws co.edu.uniandes.dse.recetasmundiales.exceptions.EntityNotFoundException,
        IllegalOperationException {
		PaisEntity paisEntity = paisList.get(0);
		paisService.deletePais(paisEntity.getId());
		PaisEntity deleted = entityManager.find(PaisEntity.class, paisEntity.getId());
		assertNull(deleted);
	    }

        /**
         * Prueba para eliminar un Pais invalido.
         */
        @Test
	    void testDeleteInvalidPais() {
		assertThrows(co.edu.uniandes.dse.recetasmundiales.exceptions.EntityNotFoundException.class, ()->{
			paisService.deletePais(0L);
		});
	    }

        /**
         * Prueba para eliminar un Pais asociado a una Cultura
         *
         */
        @Test
        void testDeleteAuthorWithBooks() {
            assertThrows(IllegalOperationException.class, () -> {
                PaisEntity paisEntity = paisList.get(2);
                
                CulturaEntity culturaEntity = factory.manufacturePojo(CulturaEntity.class);
                culturaEntity.getPaises().add(paisEntity);
                entityManager.persist(culturaEntity);
                paisEntity.getCulturas().add(culturaEntity);
                
                paisService.deletePais(paisList.get(2).getId());
            });
        }








        
}
