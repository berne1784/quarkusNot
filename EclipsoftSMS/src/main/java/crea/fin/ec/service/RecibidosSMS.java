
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
 *         &lt;element name="parShortcode" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="parRecibidosXML" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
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
    "parShortcode",
    "parRecibidosXML"
})
@XmlRootElement(name = "RecibidosSMS")
public class RecibidosSMS {

    protected ClsEmisor parEmisor;
    protected String parShortcode;
    protected String parRecibidosXML;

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
     * Obtiene el valor de la propiedad parShortcode.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getParShortcode() {
        return parShortcode;
    }

    /**
     * Define el valor de la propiedad parShortcode.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setParShortcode(String value) {
        this.parShortcode = value;
    }

    /**
     * Obtiene el valor de la propiedad parRecibidosXML.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getParRecibidosXML() {
        return parRecibidosXML;
    }

    /**
     * Define el valor de la propiedad parRecibidosXML.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setParRecibidosXML(String value) {
        this.parRecibidosXML = value;
    }

}
