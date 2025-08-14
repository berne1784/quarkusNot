
package crea.fin.ec.service;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlType;


/**
 * <p>Clase Java para SErrores complex type.
 * 
 * <p>El siguiente fragmento de esquema especifica el contenido que se espera que haya en esta clase.
 * 
 * <pre>
 * &lt;complexType name="SErrores">
 *   &lt;complexContent>
 *     &lt;restriction base="{http://www.w3.org/2001/XMLSchema}anyType">
 *       &lt;sequence>
 *         &lt;element name="reDestinatario" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="reError" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *       &lt;/sequence>
 *     &lt;/restriction>
 *   &lt;/complexContent>
 * &lt;/complexType>
 * </pre>
 * 
 * 
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "SErrores", propOrder = {
    "reDestinatario",
    "reError"
})
public class SErrores {

    protected String reDestinatario;
    protected String reError;

    /**
     * Obtiene el valor de la propiedad reDestinatario.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getReDestinatario() {
        return reDestinatario;
    }

    /**
     * Define el valor de la propiedad reDestinatario.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setReDestinatario(String value) {
        this.reDestinatario = value;
    }

    /**
     * Obtiene el valor de la propiedad reError.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getReError() {
        return reError;
    }

    /**
     * Define el valor de la propiedad reError.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setReError(String value) {
        this.reError = value;
    }

}
