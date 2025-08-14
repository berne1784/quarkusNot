package ec.fin.crea.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.math.BigInteger;
import java.sql.Timestamp;
import java.util.Date;

@Entity
@Table(name = "AUDI_CORREOS", schema = "COOPCREA", catalog = "")
@Data
public class AudiCorreosEntity {
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Id
    @Column(name = "ID_CORREO")
    private BigInteger idCorreo;
    @Basic
    @Column(name = "MAIL_DESTINO")
    private String mailDestino;
    @Basic
    @Column(name = "ASUNTO")
    private String asunto;
    @Basic
    @Column(name = "TITULO")
    private String titulo;
    @Basic
    @Column(name = "REQUEST")
    private String request;
    @Basic
    @Column(name = "CODIGO_CANAL")
    private BigInteger codigoCanal;
    @Basic
    @Column(name = "ESTADO")
    private int estado;
    @Basic
    @Column(name = "RESPONSE")
    private String response;
    @Basic
    @Column(name = "FECHA_SISTEMA")
    private Date fechaSistema;
    @Basic
    @Column(name = "FECHA_ACTUALIZACION")
    private Date fechaActualizacion;
    @Basic
    @Column(name = "TERMINAL")
    private String terminal;
    @Basic
    @Column(name = "ID_DOPPLER")
    private String idDoppler;


}
