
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
 *         &lt;element name="parEmisor" type="{http://secure.eclipsoft.com/wsSMSEmpresarial/wscSMSEmp}clsEmisor" minOccurs="0"/>
 *         &lt;element name="parDestinatarios" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="parMensaje" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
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
    "parEmisor",
    "parDestinatarios",
    "parMensaje"
})
@XmlRootElement(name = "EnviarSMS")
public class EnviarSMS {

    protected ClsEmisor parEmisor;
    protected String parDestinatarios;
    protected String parMensaje;

    /**
     * Obtiene el valor de la propiedad parEmisor.
     * 
     * @return
     *     possible object is
     *     {@link ClsEmisor }
     *     
     */
    public ClsEmisor getParEmisor() {
        return parEmisor;
    }

    /**
     * Define el valor de la propiedad parEmisor.
     * 
     * @param value
     *     allowed object is
     *     {@link ClsEmisor }
     *     
     */
    public void setParEmisor(ClsEmisor value) {
        this.parEmisor = value;
    }

    /**
     * Obtiene el valor de la propiedad parDestinatarios.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getParDestinatarios() {
        return parDestinatarios;
    }

    /**
     * Define el valor de la propiedad parDestinatarios.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setParDestinatarios(String value) {
        this.parDestinatarios = value;
    }

    /**
     * Obtiene el valor de la propiedad parMensaje.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getParMensaje() {
        return parMensaje;
    }

    /**
     * Define el valor de la propiedad parMensaje.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setParMensaje(String value) {
        this.parMensaje = value;
    }

}
