package ec.fin.crea.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.math.BigInteger;
import java.sql.Timestamp;

@Entity
@Table(name = "PLANTILLA_CORREO", schema = "COOPCREA", catalog = "")
@Data
public class PlantillaCorreoEntity {
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Id
    @Column(name = "ID_PLANTILLA")
    private BigInteger idPlantilla;
    @Basic
    @Column(name = "TITULO")
    private String titulo;
    @Basic
    @Column(name = "ASUNTO")
    private String asunto;
    @Basic
    @Column(name = "MAIL_REMITENTE")
    private String mailRemitente;
    @Basic
    @Column(name = "PLANTILLA")
    private String plantilla;
    @Basic
    @Column(name = "FECHA_SISTEMA")
    private Timestamp fechaSistema;


}
