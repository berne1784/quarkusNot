package crea.fin.ec.models;

import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

public class RespuestaMailMasivo {
	@JsonProperty("RespEmail")
	private String RespEmail;
	
	@JsonProperty("ContenidoEmail")
	private List<ContenidoEmail> ContenidoEmail;
	
	public String getRespEmail() {
		return RespEmail;
	}
	public void setRespEmail(String respEmail) {
		RespEmail = respEmail;
	}
	public List<ContenidoEmail> getContenidoEmail() {
		return ContenidoEmail;
	}
	public void setContenidoEmail(List<ContenidoEmail> contenidoEmail) {
		ContenidoEmail = contenidoEmail;
	}
	
}