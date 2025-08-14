package crea.fin.ec.models;

import java.sql.Date;

public class NivelRiesgoCredito {
	
	private Date fechaEnvio;
	private String identificacion;
	private int numeroCredito;
	private int codigoSocio;
	private int numeroCelular;
	private String nombres;
	private String email;
	private int diasMoraActual;
	private double valorVencido;
	private String descripcionEstado;
	private String canalActual;
	private String fechaCuota;
	private double valorCuota;
	private String textoEnvio;
	private int diaAnticipacion;
	private String nivelRiesgo;
	
	public Date getFechaEnvio() {
		return fechaEnvio;
	}
	public void setFechaEnvio(Date fechaEnvio) {
		this.fechaEnvio = fechaEnvio;
	}
	
	
	
	public String getIdentificacion() {
		return identificacion;
	}
	public void setIdentificacion(String identificacion) {
		this.identificacion = identificacion;
	}
	public int getNumeroCredito() {
		return numeroCredito;
	}
	public void setNumeroCredito(int numeroCredito) {
		this.numeroCredito = numeroCredito;
	}
	public int getCodigoSocio() {
		return codigoSocio;
	}
	public void setCodigoSocio(int codigoSocio) {
		this.codigoSocio = codigoSocio;
	}
	public int getNumeroCelular() {
		return numeroCelular;
	}
	public void setNumeroCelular(int numeroCelular) {
		this.numeroCelular = numeroCelular;
	}
	public String getNombres() {
		return nombres;
	}
	public void setNombres(String nombres) {
		this.nombres = nombres;
	}
	public String getEmail() {
		return email;
	}
	public void setEmail(String email) {
		this.email = email;
	}
	public int getDiasMoraActual() {
		return diasMoraActual;
	}
	public void setDiasMoraActual(int diasMoraActual) {
		this.diasMoraActual = diasMoraActual;
	}
	public double getValorVencido() {
		return valorVencido;
	}
	public void setValorVencido(double valorVencido) {
		this.valorVencido = valorVencido;
	}
	public String getDescripcionEstado() {
		return descripcionEstado;
	}
	public void setDescripcionEstado(String descripcionEstado) {
		this.descripcionEstado = descripcionEstado;
	}
	public String getCanalActual() {
		return canalActual;
	}
	public void setCanalActual(String canalActual) {
		this.canalActual = canalActual;
	}
	
	public String getFechaCuota() {
		return fechaCuota;
	}
	public void setFechaCuota(String fechaCuota) {
		this.fechaCuota = fechaCuota;
	}
	public double getValorCuota() {
		return valorCuota;
	}
	public void setValorCuota(double valorCuota) {
		this.valorCuota = valorCuota;
	}
	public int getDiaAnticipacion() {
		return diaAnticipacion;
	}
	public void setDiaAnticipacion(int diaAnticipacion) {
		this.diaAnticipacion = diaAnticipacion;
	}
	public String getNivelRiesgo() {
		return nivelRiesgo;
	}
	public void setNivelRiesgo(String nivelRiesgo) {
		this.nivelRiesgo = nivelRiesgo;
	}
	public String getTextoEnvio() {
		return textoEnvio;
	}
	public void setTextoEnvio(String textoEnvio) {
		this.textoEnvio = textoEnvio;
	}
	
	
	

}
