
package crea.fin.ec.service;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlType;


/**
 * <p>Clase Java para clsRecibido complex type.
 * 
 * <p>El siguiente fragmento de esquema especifica el contenido que se espera que haya en esta clase.
 * 
 * <pre>
 * &lt;complexType name="clsRecibido">
 *   &lt;complexContent>
 *     &lt;restriction base="{http://www.w3.org/2001/XMLSchema}anyType">
 *       &lt;sequence>
 *         &lt;element name="reCodigo" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="reTelefono" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="reMensaje" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="reFechaRec" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="reHoraRec" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="reObservacion" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="reEstado" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="reEmisor" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="reOperadora" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="reShortCode" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *       &lt;/sequence>
 *     &lt;/restriction>
 *   &lt;/complexContent>
 * &lt;/complexType>
 * </pre>
 * 
 * 
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "clsRecibido", propOrder = {
    "reCodigo",
    "reTelefono",
    "reMensaje",
    "reFechaRec",
    "reHoraRec",
    "reObservacion",
    "reEstado",
    "reEmisor",
    "reOperadora",
    "reShortCode"
})
public class ClsRecibido {

    protected String reCodigo;
    protected String reTelefono;
    protected String reMensaje;
    protected String reFechaRec;
    protected String reHoraRec;
    protected String reObservacion;
    protected String reEstado;
    protected String reEmisor;
    protected String reOperadora;
    protected String reShortCode;

    /**
     * Obtiene el valor de la propiedad reCodigo.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getReCodigo() {
        return reCodigo;
    }

    /**
     * Define el valor de la propiedad reCodigo.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setReCodigo(String value) {
        this.reCodigo = value;
    }

    /**
     * Obtiene el valor de la propiedad reTelefono.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getReTelefono() {
        return reTelefono;
    }

    /**
     * Define el valor de la propiedad reTelefono.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setReTelefono(String value) {
        this.reTelefono = value;
    }

    /**
     * Obtiene el valor de la propiedad reMensaje.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getReMensaje() {
        return reMensaje;
    }

    /**
     * Define el valor de la propiedad reMensaje.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setReMensaje(String value) {
        this.reMensaje = value;
    }

    /**
     * Obtiene el valor de la propiedad reFechaRec.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getReFechaRec() {
        return reFechaRec;
    }

    /**
     * Define el valor de la propiedad reFechaRec.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setReFechaRec(String value) {
        this.reFechaRec = value;
    }

    /**
     * Obtiene el valor de la propiedad reHoraRec.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getReHoraRec() {
        return reHoraRec;
    }

    /**
     * Define el valor de la propiedad reHoraRec.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setReHoraRec(String value) {
        this.reHoraRec = value;
    }

    /**
     * Obtiene el valor de la propiedad reObservacion.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getReObservacion() {
        return reObservacion;
    }

    /**
     * Define el valor de la propiedad reObservacion.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setReObservacion(String value) {
        this.reObservacion = value;
    }

    /**
     * Obtiene el valor de la propiedad reEstado.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getReEstado() {
        return reEstado;
    }

    /**
     * Define el valor de la propiedad reEstado.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setReEstado(String value) {
        this.reEstado = value;
    }

    /**
     * Obtiene el valor de la propiedad reEmisor.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getReEmisor() {
        return reEmisor;
    }

    /**
     * Define el valor de la propiedad reEmisor.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setReEmisor(String value) {
        this.reEmisor = value;
    }

    /**
     * Obtiene el valor de la propiedad reOperadora.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getReOperadora() {
        return reOperadora;
    }

    /**
     * Define el valor de la propiedad reOperadora.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setReOperadora(String value) {
        this.reOperadora = value;
    }

    /**
     * Obtiene el valor de la propiedad reShortCode.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getReShortCode() {
        return reShortCode;
    }

    /**
     * Define el valor de la propiedad reShortCode.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setReShortCode(String value) {
        this.reShortCode = value;
    }

}
