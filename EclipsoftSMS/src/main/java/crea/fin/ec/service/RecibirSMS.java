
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
 *         &lt;element name="parXML" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="parRecibido" type="{http://secure.eclipsoft.com/wsSMSEmpresarial/wscSMSEmp}clsRecibido" minOccurs="0"/>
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
    "parXML",
    "parRecibido"
})
@XmlRootElement(name = "RecibirSMS")
public class RecibirSMS {

    protected String parXML;
    protected ClsRecibido parRecibido;

    /**
     * Obtiene el valor de la propiedad parXML.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getParXML() {
        return parXML;
    }

    /**
     * Define el valor de la propiedad parXML.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setParXML(String value) {
        this.parXML = value;
    }

    /**
     * Obtiene el valor de la propiedad parRecibido.
     * 
     * @return
     *     possible object is
     *     {@link ClsRecibido }
     *     
     */
    public ClsRecibido getParRecibido() {
        return parRecibido;
    }

    /**
     * Define el valor de la propiedad parRecibido.
     * 
     * @param value
     *     allowed object is
     *     {@link ClsRecibido }
     *     
     */
    public void setParRecibido(ClsRecibido value) {
        this.parRecibido = value;
    }

}
