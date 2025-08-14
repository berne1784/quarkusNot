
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
 *         &lt;element name="ConfirmacionSMSResult" type="{http://secure.eclipsoft.com/wsSMSEmpresarial/wscSMSEmp}clsResActualizarRec" minOccurs="0"/>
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
    "confirmacionSMSResult"
})
@XmlRootElement(name = "ConfirmacionSMSResponse")
public class ConfirmacionSMSResponse {

    @XmlElement(name = "ConfirmacionSMSResult")
    protected ClsResActualizarRec confirmacionSMSResult;

    /**
     * Obtiene el valor de la propiedad confirmacionSMSResult.
     * 
     * @return
     *     possible object is
     *     {@link ClsResActualizarRec }
     *     
     */
    public ClsResActualizarRec getConfirmacionSMSResult() {
        return confirmacionSMSResult;
    }

    /**
     * Define el valor de la propiedad confirmacionSMSResult.
     * 
     * @param value
     *     allowed object is
     *     {@link ClsResActualizarRec }
     *     
     */
    public void setConfirmacionSMSResult(ClsResActualizarRec value) {
        this.confirmacionSMSResult = value;
    }

}
