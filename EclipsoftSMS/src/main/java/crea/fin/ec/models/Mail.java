package crea.fin.ec.models;

import java.sql.Date;

public class Mail {

	String asunto;
	String mensaje;
	String from_mail;
	Date to_mail;
	String imagen_encabezado;
	String titulo;	
	String adjunto;
	
	public String getAsunto() {
		return asunto;
	}
	public void setAsunto(String asunto) {
		this.asunto = asunto;
	}
	public String getMensaje() {
		return mensaje;
	}
	public void setMensaje(String mensaje) {
		this.mensaje = mensaje;
	}
	public String getFrom_mail() {
		return from_mail;
	}
	public void setFrom_mail(String from_mail) {
		this.from_mail = from_mail;
	}
	public Date getTo_mail() {
		return to_mail;
	}
	public void setTo_mail(Date to_mail) {
		this.to_mail = to_mail;
	}
	public String getImagen_encabezado() {
		return imagen_encabezado;
	}
	public void setImagen_encabezado(String imagen_encabezado) {
		this.imagen_encabezado = imagen_encabezado;
	}
	public String getTitulo() {
		return titulo;
	}
	public void setTitulo(String titulo) {
		this.titulo = titulo;
	}
	public String getAdjunto() {
		return adjunto;
	}
	public void setAdjunto(String adjunto) {
		this.adjunto = adjunto;
	}
	
	
}
