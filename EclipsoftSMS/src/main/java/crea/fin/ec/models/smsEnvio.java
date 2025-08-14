package crea.fin.ec.models;

import java.math.BigDecimal;
import java.sql.Date;

public class smsEnvio {

        public int numero_credito;
        public String celular;
        public Date fecha;
        public String texto;
        public int codigoSocio;

    public String getRefinanciado() {
        return refinanciado;
    }

    public void setRefinanciado(String refinanciado) {
        this.refinanciado = refinanciado;
    }

    public String refinanciado;
    public BigDecimal monto;



    public BigDecimal getMonto() {
        return monto;
    }

    public void setMonto(BigDecimal monto) {
        this.monto = monto;
    }



    public int getCodigoSocio() {
        return codigoSocio;
    }

    public void setCodigoSocio(int codigoSocio) {
        this.codigoSocio = codigoSocio;
    }



        public int getNumero_credito() {
            return numero_credito;
        }

        public void setNumero_credito(int numero_credito) {
            this.numero_credito = numero_credito;
        }

        public String getCelular() {
            return celular;
        }

        public void setCelular(String celular) {
            this.celular = celular;
        }

        public Date getFecha() {
            return fecha;
        }

        public void setFecha(Date fecha) {
            this.fecha = fecha;
        }

        public String getTexto() {
            return texto;
        }

        public void setTexto(String texto) {
            this.texto = texto;
        }

}

