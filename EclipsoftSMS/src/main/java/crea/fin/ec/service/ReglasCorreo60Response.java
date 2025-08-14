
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
 *         &lt;element name="ReglasCorreo60Result" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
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
    "reglasCorreo60Result"
})
@XmlRootElement(name = "ReglasCorreo60Response")
public class ReglasCorreo60Response {

    @XmlElement(name = "ReglasCorreo60Result")
    protected String reglasCorreo60Result;

    /**
     * Obtiene el valor de la propiedad reglasCorreo60Result.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getReglasCorreo60Result() {
        return reglasCorreo60Result;
    }

    /**
     * Define el valor de la propiedad reglasCorreo60Result.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setReglasCorreo60Result(String value) {
        this.reglasCorreo60Result = value;
    }

}
