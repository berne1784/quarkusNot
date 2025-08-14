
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
 *         &lt;element name="ReglasCorreoResult" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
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
    "reglasCorreoResult",
    "parError"
})
@XmlRootElement(name = "ReglasCorreoResponse")
public class ReglasCorreoResponse {

    @XmlElement(name = "ReglasCorreoResult")
    protected String reglasCorreoResult;
    protected String parError;

    /**
     * Obtiene el valor de la propiedad reglasCorreoResult.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getReglasCorreoResult() {
        return reglasCorreoResult;
    }

    /**
     * Define el valor de la propiedad reglasCorreoResult.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setReglasCorreoResult(String value) {
        this.reglasCorreoResult = value;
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
