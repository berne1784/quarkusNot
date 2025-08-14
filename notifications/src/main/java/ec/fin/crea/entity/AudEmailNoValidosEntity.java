package ec.fin.crea.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "AUD_EMAIL_NO_VALIDOS", schema = "COOPCREA", catalog = "")
@Data
public class AudEmailNoValidosEntity {
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Id
    @Column(name = "AEMA_SECUENCIA")
    private long aemaSecuencia;
    @Basic
    @Column(name = "AEMA_EMAIL")
    private String aemaEmail;
    @Basic
    @Column(name = "AEMA_TIPO_ERROR")
    private String aemaTipoError;



}
