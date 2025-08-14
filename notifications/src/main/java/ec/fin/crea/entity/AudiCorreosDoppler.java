package ec.fin.crea.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.math.BigInteger;
import java.util.Date;

@Getter
@Setter
@Entity
@Table(name = "AUDI_CORREOS_DOPPLER", schema = "COOPCREA")
public class AudiCorreosDoppler {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_AUDI_CORREOS_DOPPLER", nullable = false)
    private BigInteger id;

    @NotNull
    @Column(name = "FECHA_SISTEMA", nullable = false)
    private Date fechaSistema;

    @Size(max = 100)
    @Column(name = "ACCOUNT_NAME", length = 100)
    private String accountName;

    @NotNull
    @Column(name = "EVENT_TYPE", nullable = false)
    private BigInteger eventType;

    @Size(max = 100)
    @NotNull
    @Column(name = "EVENT_DATE", nullable = false)
    private String eventDate;

    @Size(max = 100)
    @Column(name = "FAILURE", length = 100)
    private String failure;

    @Size(max = 255)
    @Column(name = "FAILUREMESSAGE")
    private String failuremessage;

    @Size(max = 255)
    @NotNull
    @Column(name = "DELIVERY_MESSAGE_ID", nullable = false)
    private String deliveryMessageId;

    @Size(max = 100)
    @Column(name = "DELIVERY_DATE")
    private String deliveryDate;

    @Column(name = "DELIVERY_OPENS")
    private BigInteger deliveryOpens;

    @Column(name = "DELIVERY_CLICKS")
    private BigInteger deliveryClicks;

    @Column(name = "DELIVERY_STATUS")
    private BigInteger deliveryStatus;

    @Size(max = 255)
    @NotNull
    @Column(name = "DELIVERY_SENDER_ADDRESS", nullable = false)
    private String deliverySenderAddress;

    @Size(max = 255)
    @NotNull
    @Column(name = "DELIVERY_RECIPIENT_ADDRESS", nullable = false)
    private String deliveryRecipientAddress;

    @Size(max = 255)
    @Column(name = "DELIVERY_SUBJECT")
    private String deliverySubject;

}