
package crea.fin.ec.service;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlType;


/**
 * <p>Clase Java para clsEnviado complex type.
 * 
 * <p>El siguiente fragmento de esquema especifica el contenido que se espera que haya en esta clase.
 * 
 * <pre>
 * &lt;complexType name="clsEnviado">
 *   &lt;complexContent>
 *     &lt;restriction base="{http://www.w3.org/2001/XMLSchema}anyType">
 *       &lt;sequence>
 *         &lt;element name="enCodigo" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="enTelefono" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="enEstado" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="enObservacion" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="enOperadora" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *       &lt;/sequence>
 *     &lt;/restriction>
 *   &lt;/complexContent>
 * &lt;/complexType>
 * </pre>
 * 
 * 
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "clsEnviado", propOrder = {
    "enCodigo",
    "enTelefono",
    "enEstado",
    "enObservacion",
    "enOperadora"
})
public class ClsEnviado {

    protected String enCodigo;
    protected String enTelefono;
    protected String enEstado;
    protected String enObservacion;
    protected String enOperadora;

    /**
     * Obtiene el valor de la propiedad enCodigo.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getEnCodigo() {
        return enCodigo;
    }

    /**
     * Define el valor de la propiedad enCodigo.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setEnCodigo(String value) {
        this.enCodigo = value;
    }

    /**
     * Obtiene el valor de la propiedad enTelefono.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getEnTelefono() {
        return enTelefono;
    }

    /**
     * Define el valor de la propiedad enTelefono.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setEnTelefono(String value) {
        this.enTelefono = value;
    }

    /**
     * Obtiene el valor de la propiedad enEstado.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getEnEstado() {
        return enEstado;
    }

    /**
     * Define el valor de la propiedad enEstado.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setEnEstado(String value) {
        this.enEstado = value;
    }

    /**
     * Obtiene el valor de la propiedad enObservacion.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getEnObservacion() {
        return enObservacion;
    }

    /**
     * Define el valor de la propiedad enObservacion.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setEnObservacion(String value) {
        this.enObservacion = value;
    }

    /**
     * Obtiene el valor de la propiedad enOperadora.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getEnOperadora() {
        return enOperadora;
    }

    /**
     * Define el valor de la propiedad enOperadora.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setEnOperadora(String value) {
        this.enOperadora = value;
    }

}
