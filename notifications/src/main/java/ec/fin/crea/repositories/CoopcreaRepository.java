package ec.fin.crea.repositories;


import ec.fin.crea.entity.*;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.jboss.logging.Logger;

import java.math.BigInteger;

@Slf4j
@ApplicationScoped
public class CoopcreaRepository {

//    @Inject
//    @Named("snap_desa")
//    AgroalDataSource dataSource;

    @Inject
    EntityManager em;

    private static final Logger LOG = Logger.getLogger(CoopcreaRepository.class);

    @Transactional
    public Long saveAudiEnvioCorreos(Audi_envio_correos data) {
        Long id = 0L;
        try {
            LOG.info("ENTRO GUARDAR AUDITORIA EMAIL");
            em.persist(data);
            id = data.getCodigo_app_web();

            return id;

        } catch (Exception e) {
            e.printStackTrace();
            return id;
        }

        }

    @Transactional
    public BigInteger saveAudiCorreos(AudiCorreosEntity data) {
        BigInteger id = new BigInteger("0");
        try {
            LOG.info("ENTRO GUARDAR AUDITORIA EMAIL");
            em.persist(data);
            id = data.getIdCorreo();

            return id;

        } catch (Exception e) {
            LOG.info(e.getMessage());
            e.printStackTrace();
            return id;
        }

    }

    @Transactional
    public AudEmailNoValidosEntity getEmailNoValidos(String email ) {
        try {

            String sql = "SELECT * FROM COOPCREA.AUD_EMAIL_NO_VALIDOS WHERE AEMA_EMAIL = "+"'"+email+"'" ;


            AudEmailNoValidosEntity ListResponse = (AudEmailNoValidosEntity) em.createNativeQuery(sql, AudEmailNoValidosEntity.class).getSingleResult();

            return ListResponse;
        } catch (Exception e) {
            LOG.info(e.getMessage());
            //e.printStackTrace();
            return null;
        }
    }

    @Transactional
    public PlantillaCorreoEntity getPlantillaCorreo(int id ) {
        try {

            String sql = "SELECT * FROM COOPCREA.PLANTILLA_CORREO WHERE ID_PLANTILLA = "+id;


            PlantillaCorreoEntity ListResponse = (PlantillaCorreoEntity) em.createNativeQuery(sql, PlantillaCorreoEntity.class).getSingleResult();
            return ListResponse;
        } catch (Exception e) {
            LOG.info("error consulta plantilla");
            LOG.info(e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    @Transactional
    public BigInteger saveAudiCorreosDoppler(AudiCorreosDoppler data) {
        BigInteger id = new BigInteger("0");
        try {
            LOG.info("ENTRO GUARDAR AUDITORIA EMAIL");
            em.persist(data);
            id = data.getId();

            return id;

        } catch (Exception e) {
            LOG.info(e.getMessage());
            e.printStackTrace();
            return id;
        }

    }


}
