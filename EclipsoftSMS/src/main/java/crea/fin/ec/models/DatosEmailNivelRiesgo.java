package crea.fin.ec.models;

import java.math.BigDecimal;
import java.util.Date;

public class DatosEmailNivelRiesgo {

public DatosEmailNivelRiesgo() {
		
	}
	
	private String direccionCorreo;
	private BigDecimal total;
	private Date fechaPago;
	private String nombres;
	private int numeroCredito;
	private String numeroCelular;
	private int codigoSocio;
	private String refinanciado;
	private String tipoCredito; //PRE-Preventivo, VEN-Vencido
	private int tiempohoras; //24-horas, 72-horas
	
	
	public String getDireccionCorreo() {
		return direccionCorreo;
	}
	
	public void setDireccionCorreo(String direccionCorreo) {
		this.direccionCorreo = direccionCorreo;
	}

	public String getNombres() {
		return nombres;
	}
	
	public void setNombres(String nombres) {
		this.nombres = nombres;
	}

	public BigDecimal getTotal() {
		return total;
	}

	public void setTotal(BigDecimal total) {
		this.total = total;
	}

	public Date getFechaPago() {
		return fechaPago;
	}

	public void setFechaPago(Date fechaPago) {
		this.fechaPago = fechaPago;
	}

	public int getNumeroCredito() {
		return numeroCredito;
	}

	public void setNumeroCredito(int numeroCredito) {
		this.numeroCredito = numeroCredito;
	}

	public String getNumeroCelular() {
		return numeroCelular;
	}

	public void setNumeroCelular(String numeroCelular) {
		this.numeroCelular = numeroCelular;
	}

	public int getCodigoSocio() {
		return codigoSocio;
	}

	public void setCodigoSocio(int codigoSocio) {
		this.codigoSocio = codigoSocio;
	}

	public String getRefinanciado() {
		return refinanciado;
	}

	public void setRefinanciado(String refinanciado) {
		this.refinanciado = refinanciado;
	}

	public String getTipoCredito() {
		return tipoCredito;
	}

	public void setTipoCredito(String tipoCredito) {
		this.tipoCredito = tipoCredito;
	}

	public int getTiempohoras() {
		return tiempohoras;
	}

	public void setTiempohoras(int tiempohoras) {
		this.tiempohoras = tiempohoras;
	}
}
