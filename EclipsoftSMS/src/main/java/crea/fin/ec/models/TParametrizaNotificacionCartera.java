package crea.fin.ec.models;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

import javax.persistence.*;


@Entity
@Table(name="T_PARAMETRIZA_NOTIFICACION_CARTERA", schema = "COOPCREA")
@NamedQuery(name="TParametrizaNotificacionCartera.findAll", query="SELECT t FROM TParametrizaNotificacionCartera t")
public class TParametrizaNotificacionCartera implements Serializable {
	private static final long serialVersionUID = 1L;

	//@Id
	//@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "SEQ_PARAM_NOTIFICA_CARTERA")
	//@SequenceGenerator(name = "SEQ_PARAM_NOTIFICA_CARTERA", sequenceName = "COOPCREA.SEQ_PARAM_NOTIFICA_CARTERA", allocationSize = 1)
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name="ID_NOTIFICA")
	private long idNotifica;

	@Column(name="DESCRIPCION_MENSAJE_SMS_MAIL")
	private String descripcionMensajeSmsMail;

	private String destinatario;

	private String estado;

	@Temporal(TemporalType.DATE)
	@Column(name="FECHA_MODIFICA")
	private Date fechaModifica;

	@Column(name="NIVEL_RIESGO")
	private String nivelRiesgo;

	@Column(name="NUMERO_DIAS")
	private BigDecimal numeroDias;

	@Column(name="PERIOCIDAD_ENVIO")
	private String periocidadEnvio;

	@Column(name="TIPO_RIESGO")
	private String tipoRiesgo;

	@Column(name="USUARIO_MODIFICA")
	private String usuarioModifica;

	public TParametrizaNotificacionCartera() {
	}

	public long getIdNotifica() {
		return this.idNotifica;
	}

	public void setIdNotifica(long idNotifica) {
		this.idNotifica = idNotifica;
	}

	public String getDescripcionMensajeSmsMail() {
		return this.descripcionMensajeSmsMail;
	}

	public void setDescripcionMensajeSmsMail(String descripcionMensajeSmsMail) {
		this.descripcionMensajeSmsMail = descripcionMensajeSmsMail;
	}

	public String getDestinatario() {
		return this.destinatario;
	}

	public void setDestinatario(String destinatario) {
		this.destinatario = destinatario;
	}

	public String getEstado() {
		return this.estado;
	}

	public void setEstado(String estado) {
		this.estado = estado;
	}

	public Date getFechaModifica() {
		return this.fechaModifica;
	}

	public void setFechaModifica(Date fechaModifica) {
		this.fechaModifica = fechaModifica;
	}

	public String getNivelRiesgo() {
		return this.nivelRiesgo;
	}

	public void setNivelRiesgo(String nivelRiesgo) {
		this.nivelRiesgo = nivelRiesgo;
	}

	public BigDecimal getNumeroDias() {
		return this.numeroDias;
	}

	public void setNumeroDias(BigDecimal numeroDias) {
		this.numeroDias = numeroDias;
	}

	public String getPeriocidadEnvio() {
		return this.periocidadEnvio;
	}

	public void setPeriocidadEnvio(String periocidadEnvio) {
		this.periocidadEnvio = periocidadEnvio;
	}

	public String getTipoRiesgo() {
		return this.tipoRiesgo;
	}

	public void setTipoRiesgo(String tipoRiesgo) {
		this.tipoRiesgo = tipoRiesgo;
	}

	public String getUsuarioModifica() {
		return this.usuarioModifica;
	}

	public void setUsuarioModifica(String usuarioModifica) {
		this.usuarioModifica = usuarioModifica;
	}

}