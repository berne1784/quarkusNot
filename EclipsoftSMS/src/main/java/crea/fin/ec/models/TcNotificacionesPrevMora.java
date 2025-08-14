package crea.fin.ec.models;

import lombok.Data;

import javax.persistence.*;
import java.io.Serializable;
import java.math.BigInteger;
import java.util.Date;

@Data
@Entity
@Table(name = "TC_NOTIFICACIONES_PREV_MORA", schema = "COOPCREA")
public class TcNotificacionesPrevMora  {


    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_NOTIFICACION", nullable = false)
    private BigInteger idNotificacion;

    @Column(name = "FECHA_ENVIO", nullable = false)
    private Date fechaEnvio;

    @Column(name = "IDENTIFICACION", nullable = false)
    private String identificacion;

    @Column(name = "NOMBRE", nullable = false)
    private String nombre;

    @Column(name = "CANAL_ENVIO", nullable = false)
    private String canalEnvio;

    @Column(name = "TIPO_NOTIFICACION", nullable = false)
    private String tipoNotificacion;

    @Column(name = "EMAIL")
    private String email;

    @Column(name = "CELULAR")
    private String celular;

    @Column(name = "DIAS_MORA")
    private String diasMora;

    @Column(name = "ESTADO_NOTIFICACION")
    private String estaodNotificacion;

}
