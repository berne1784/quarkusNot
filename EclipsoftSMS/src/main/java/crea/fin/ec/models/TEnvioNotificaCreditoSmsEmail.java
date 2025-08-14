package crea.fin.ec.models;

import java.io.Serializable;
import javax.persistence.*;
import java.math.BigDecimal;
import java.util.Date;


/**
 * The persistent class for the T_ENVIO_NOTIFICA_CREDITO_SMS_EMAIL database table.
 * 
 */
@Entity
@Table(name="T_ENVIO_NOTIFICA_CREDITO_SMS_EMAIL", schema = "COOPCREA" )
@NamedQuery(name="TEnvioNotificaCreditoSmsEmail.findAll", query="SELECT t FROM TEnvioNotificaCreditoSmsEmail t")
public class TEnvioNotificaCreditoSmsEmail implements Serializable {
	private static final long serialVersionUID = 1L;
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name="ID_SECUENCIA")
	private long idSecuencia;

	@Column(name="CANAL_ENVIO")
	private String canalEnvio;

	private String celular;

	@Column(name="CODIGO_ERROR_MAIL")
	private BigDecimal codigoErrorMail;

	@Column(name="CODIGO_SOCIO")
	private BigDecimal codigoSocio;

	@Column(name="DETALLE_ERROR_MAIL")
	private String detalleErrorMail;

	@Column(name="DIAS_MORA")
	private BigDecimal diasMora;

	private String email;

	@Column(name="ESTADO_NOTFICACION")
	private String estadoNotficacion;

	@Temporal(TemporalType.DATE)
	@Column(name="FECHA_CUOTA")
	private Date fechaCuota;

	@Temporal(TemporalType.DATE)
	@Column(name="FECHA_ENVIO")
	private Date fechaEnvio;

	@Column(name="ID_RESPUESTA_EMAIL")
	private String idRespuestaEmail;

	private String identificacion;

	@Column(name="NIVEL_RIESGO")
	private String nivelRiesgo;

	@Column(name="NOMBRES_SOCIO")
	private String nombresSocio;

	@Column(name="NRO_DIA_PREVIO")
	private BigDecimal nroDiaPrevio;

	@Column(name="NUMERO_CREDITO")
	private BigDecimal numeroCredito;

	@Column(name="TIPO_NOTIFICACION")
	private String tipoNotificacion;

	@Column(name="VALOR_CUOTA")
	private BigDecimal valorCuota;
	
	@Column(name="TEXTO_ENVIO")
	private String textoEnvio;

	public TEnvioNotificaCreditoSmsEmail() {
	}

	public long getIdSecuencia() {
		return this.idSecuencia;
	}

	public void setIdSecuencia(long idSecuencia) {
		this.idSecuencia = idSecuencia;
	}

	public String getCanalEnvio() {
		return this.canalEnvio;
	}

	public void setCanalEnvio(String canalEnvio) {
		this.canalEnvio = canalEnvio;
	}

	public String getCelular() {
		return this.celular;
	}

	public void setCelular(String celular) {
		this.celular = celular;
	}

	public BigDecimal getCodigoErrorMail() {
		return this.codigoErrorMail;
	}

	public void setCodigoErrorMail(BigDecimal codigoErrorMail) {
		this.codigoErrorMail = codigoErrorMail;
	}

	public BigDecimal getCodigoSocio() {
		return this.codigoSocio;
	}

	public void setCodigoSocio(BigDecimal codigoSocio) {
		this.codigoSocio = codigoSocio;
	}

	public String getDetalleErrorMail() {
		return this.detalleErrorMail;
	}

	public void setDetalleErrorMail(String detalleErrorMail) {
		this.detalleErrorMail = detalleErrorMail;
	}

	public BigDecimal getDiasMora() {
		return this.diasMora;
	}

	public void setDiasMora(BigDecimal diasMora) {
		this.diasMora = diasMora;
	}

	public String getEmail() {
		return this.email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getEstadoNotficacion() {
		return this.estadoNotficacion;
	}

	public void setEstadoNotficacion(String estadoNotficacion) {
		this.estadoNotficacion = estadoNotficacion;
	}

	public Date getFechaCuota() {
		return this.fechaCuota;
	}

	public void setFechaCuota(Date fechaCuota) {
		this.fechaCuota = fechaCuota;
	}

	public Date getFechaEnvio() {
		return this.fechaEnvio;
	}

	public void setFechaEnvio(Date fechaEnvio) {
		this.fechaEnvio = fechaEnvio;
	}

	public String getIdRespuestaEmail() {
		return this.idRespuestaEmail;
	}

	public void setIdRespuestaEmail(String idRespuestaEmail) {
		this.idRespuestaEmail = idRespuestaEmail;
	}

	public String getIdentificacion() {
		return this.identificacion;
	}

	public void setIdentificacion(String identificacion) {
		this.identificacion = identificacion;
	}

	public String getNivelRiesgo() {
		return this.nivelRiesgo;
	}

	public void setNivelRiesgo(String nivelRiesgo) {
		this.nivelRiesgo = nivelRiesgo;
	}

	public String getNombresSocio() {
		return this.nombresSocio;
	}

	public void setNombresSocio(String nombresSocio) {
		this.nombresSocio = nombresSocio;
	}

	public BigDecimal getNroDiaPrevio() {
		return this.nroDiaPrevio;
	}

	public void setNroDiaPrevio(BigDecimal nroDiaPrevio) {
		this.nroDiaPrevio = nroDiaPrevio;
	}

	public BigDecimal getNumeroCredito() {
		return this.numeroCredito;
	}

	public void setNumeroCredito(BigDecimal numeroCredito) {
		this.numeroCredito = numeroCredito;
	}

	public String getTipoNotificacion() {
		return this.tipoNotificacion;
	}

	public void setTipoNotificacion(String tipoNotificacion) {
		this.tipoNotificacion = tipoNotificacion;
	}

	public BigDecimal getValorCuota() {
		return this.valorCuota;
	}

	public void setValorCuota(BigDecimal valorCuota) {
		this.valorCuota = valorCuota;
	}

	public String getTextoEnvio() {
		return textoEnvio;
	}

	public void setTextoEnvio(String textoEnvio) {
		this.textoEnvio = textoEnvio;
	}	
	

}