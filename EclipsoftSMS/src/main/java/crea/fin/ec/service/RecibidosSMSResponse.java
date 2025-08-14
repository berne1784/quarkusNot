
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
 *         &lt;element name="RecibidosSMSResult" type="{http://secure.eclipsoft.com/wsSMSEmpresarial/wscSMSEmp}clsResConsultarSMS_Rec" minOccurs="0"/>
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
    "recibidosSMSResult",
    "parRecibidosXML"
})
@XmlRootElement(name = "RecibidosSMSResponse")
public class RecibidosSMSResponse {

    @XmlElement(name = "RecibidosSMSResult")
    protected ClsResConsultarSMSRec recibidosSMSResult;
    protected String parRecibidosXML;

    /**
     * Obtiene el valor de la propiedad recibidosSMSResult.
     * 
     * @return
     *     possible object is
     *     {@link ClsResConsultarSMSRec }
     *     
     */
    public ClsResConsultarSMSRec getRecibidosSMSResult() {
        return recibidosSMSResult;
    }

    /**
     * Define el valor de la propiedad recibidosSMSResult.
     * 
     * @param value
     *     allowed object is
     *     {@link ClsResConsultarSMSRec }
     *     
     */
    public void setRecibidosSMSResult(ClsResConsultarSMSRec value) {
        this.recibidosSMSResult = value;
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
