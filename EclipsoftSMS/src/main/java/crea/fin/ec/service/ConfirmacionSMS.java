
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
 *         &lt;element name="parCodigo" type="{http://www.w3.org/2001/XMLSchema}int"/>
 *         &lt;element name="parShortCode" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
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
    "parCodigo",
    "parShortCode"
})
@XmlRootElement(name = "ConfirmacionSMS")
public class ConfirmacionSMS {

    protected int parCodigo;
    protected String parShortCode;

    /**
     * Obtiene el valor de la propiedad parCodigo.
     * 
     */
    public int getParCodigo() {
        return parCodigo;
    }

    /**
     * Define el valor de la propiedad parCodigo.
     * 
     */
    public void setParCodigo(int value) {
        this.parCodigo = value;
    }

    /**
     * Obtiene el valor de la propiedad parShortCode.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getParShortCode() {
        return parShortCode;
    }

    /**
     * Define el valor de la propiedad parShortCode.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setParShortCode(String value) {
        this.parShortCode = value;
    }

}
