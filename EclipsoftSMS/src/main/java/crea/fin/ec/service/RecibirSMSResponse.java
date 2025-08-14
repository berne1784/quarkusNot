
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
 *         &lt;element name="RecibirSMSResult" type="{http://secure.eclipsoft.com/wsSMSEmpresarial/wscSMSEmp}clsResRecibir" minOccurs="0"/>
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
    "recibirSMSResult",
    "parRecibido"
})
@XmlRootElement(name = "RecibirSMSResponse")
public class RecibirSMSResponse {

    @XmlElement(name = "RecibirSMSResult")
    protected ClsResRecibir recibirSMSResult;
    protected ClsRecibido parRecibido;

    /**
     * Obtiene el valor de la propiedad recibirSMSResult.
     * 
     * @return
     *     possible object is
     *     {@link ClsResRecibir }
     *     
     */
    public ClsResRecibir getRecibirSMSResult() {
        return recibirSMSResult;
    }

    /**
     * Define el valor de la propiedad recibirSMSResult.
     * 
     * @param value
     *     allowed object is
     *     {@link ClsResRecibir }
     *     
     */
    public void setRecibirSMSResult(ClsResRecibir value) {
        this.recibirSMSResult = value;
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
