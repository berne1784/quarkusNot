
package crea.fin.ec.service;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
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
 *         &lt;element name="ConfirmarSMSResult" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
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
    "confirmarSMSResult"
})
@XmlRootElement(name = "ConfirmarSMSResponse")
public class ConfirmarSMSResponse {

    @XmlElement(name = "ConfirmarSMSResult")
    protected String confirmarSMSResult;

    /**
     * Obtiene el valor de la propiedad confirmarSMSResult.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getConfirmarSMSResult() {
        return confirmarSMSResult;
    }

    /**
     * Define el valor de la propiedad confirmarSMSResult.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setConfirmarSMSResult(String value) {
        this.confirmarSMSResult = value;
    }

}
