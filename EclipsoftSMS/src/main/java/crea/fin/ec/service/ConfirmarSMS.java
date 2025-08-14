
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
 *         &lt;element name="parError" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="parDescripcion" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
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
    "parError",
    "parDescripcion"
})
@XmlRootElement(name = "ConfirmarSMS")
public class ConfirmarSMS {

    protected String parError;
    protected String parDescripcion;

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

    /**
     * Obtiene el valor de la propiedad parDescripcion.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getParDescripcion() {
        return parDescripcion;
    }

    /**
     * Define el valor de la propiedad parDescripcion.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setParDescripcion(String value) {
        this.parDescripcion = value;
    }

}
