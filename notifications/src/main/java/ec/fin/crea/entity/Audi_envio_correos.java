package ec.fin.crea.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.util.Date;

@Entity
@Table(name="AUDI_ENVIO_CORREOS" , schema="COOPCREA")
@Data
public class Audi_envio_correos {

    @Id
    @Column(name="MAIL_DESTINO", nullable=false)
    private String mail_destino;

    @Column(name="ASUNTO")
    private String asunto;

    @Column(name="TITULO")
    private String titulo;

    @Column(name="CUERPO")
    private String cuerpo;

    @Column(name="CODIGO_APP_WEB")
    private Long codigo_app_web;

    @Column(name="FECHA_SISTEMA")
    private Date fecha_sistema;

}
