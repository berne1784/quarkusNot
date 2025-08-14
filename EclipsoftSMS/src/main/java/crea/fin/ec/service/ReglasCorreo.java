
package crea.fin.ec.service;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlType;


/**
 * <p>Clase Java para anonymous complex type.
 * 
 * <p>El siguiente fragmento de esquema especifica el contenido que se espera que haya en esta clase.
 * 
 * <pre>
 * &lt;complexType>
 *   &lt;complexContent>
 *     &lt;restriction base="{http://www.w3.org/2001/XMLSchema}anyType">
 *       &lt;sequence>
 *         &lt;element name="parOperacion" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="parServicio" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="parEmisor" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="parPwd" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="parTipo" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="parOrigen" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="parDestinatario" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="parKey" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="parError" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *       &lt;/sequence>
 *     &lt;/restriction>
 *   &lt;/complexContent>
 * &lt;/complexType>
 * </pre>
 * 
 * 
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "", propOrder = {
    "parOperacion",
    "parServicio",
    "parEmisor",
    "parPwd",
    "parTipo",
    "parOrigen",
    "parDestinatario",
    "parKey",
    "parError"
})
@XmlRootElement(name = "ReglasCorreo")
public class ReglasCorreo {

    protected String parOperacion;
    protected String parServicio;
    protected String parEmisor;
    protected String parPwd;
    protected String parTipo;
    protected String parOrigen;
    protected String parDestinatario;
    protected String parKey;
    protected String parError;

    /**
     * Obtiene el valor de la propiedad parOperacion.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getParOperacion() {
        return parOperacion;
    }

    /**
     * Define el valor de la propiedad parOperacion.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setParOperacion(String value) {
        this.parOperacion = value;
    }

    /**
     * Obtiene el valor de la propiedad parServicio.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getParServicio() {
        return parServicio;
    }

    /**
     * Define el valor de la propiedad parServicio.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setParServicio(String value) {
        this.parServicio = value;
    }

    /**
     * Obtiene el valor de la propiedad parEmisor.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getParEmisor() {
        return parEmisor;
    }

    /**
     * Define el valor de la propiedad parEmisor.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setParEmisor(String value) {
        this.parEmisor = value;
    }

    /**
     * Obtiene el valor de la propiedad parPwd.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getParPwd() {
        return parPwd;
    }

    /**
     * Define el valor de la propiedad parPwd.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setParPwd(String value) {
        this.parPwd = value;
    }

    /**
     * Obtiene el valor de la propiedad parTipo.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getParTipo() {
        return parTipo;
    }

    /**
     * Define el valor de la propiedad parTipo.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setParTipo(String value) {
        this.parTipo = value;
    }

    /**
     * Obtiene el valor de la propiedad parOrigen.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getParOrigen() {
        return parOrigen;
    }

    /**
     * Define el valor de la propiedad parOrigen.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setParOrigen(String value) {
        this.parOrigen = value;
    }

    /**
     * Obtiene el valor de la propiedad parDestinatario.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getParDestinatario() {
        return parDestinatario;
    }

    /**
     * Define el valor de la propiedad parDestinatario.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setParDestinatario(String value) {
        this.parDestinatario = value;
    }

    /**
     * Obtiene el valor de la propiedad parKey.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getParKey() {
        return parKey;
    }

    /**
     * Define el valor de la propiedad parKey.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setParKey(String value) {
        this.parKey = value;
    }

    /**
     * Obtiene el valor de la propiedad parError.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getParError() {
        return parError;
    }

    /**
     * Define el valor de la propiedad parError.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setParError(String value) {
        this.parError = value;
    }

}
