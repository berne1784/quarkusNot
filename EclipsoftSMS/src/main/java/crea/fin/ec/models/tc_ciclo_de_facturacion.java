package crea.fin.ec.models;

import lombok.Data;

import javax.persistence.*;
import java.util.Date;


@Entity
@Table(name="Tc_ciclo_facturacion",schema = "COOPCREA")
@Data
public class tc_ciclo_de_facturacion {

    @Id
    @GeneratedValue(strategy= GenerationType.IDENTITY)
    @Column(name="Tcic_Id", unique=true, nullable=false)
    private Long id;
    @Column(name = "Tcic_FechaRegistro")
    private Date fecharegistro;

    @Column(name = "Tcic_AnioCierre")
    private String añocierre;

    @Column(name = "Tcic_MesCierre")
    private String mescierre;

    @Column(name = "Tcic_DiaCorte")
    private String diacorte;

    @Column(name = "Tcic_FechaCorte")
    private Date fechadecorte;

    @Column(name = "Tcic_ProximoPago")
    private Date proximopago;

    @Column(name = "Tcic_DiasGracia")
    private String diasdegracia;

    @Column(name = "Tcic_EnvioEstadosCuenta")
    private String envioestadoscuenta;

    @Column(name = "Tcic_Observacion")
    private String observacion;



}
