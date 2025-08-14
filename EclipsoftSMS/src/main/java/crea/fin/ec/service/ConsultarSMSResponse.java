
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
 *         &lt;element name="ConsultarSMSResult" type="{http://secure.eclipsoft.com/wsSMSEmpresarial/wscSMSEmp}clsResConsultar" minOccurs="0"/>
 *         &lt;element name="parEnviados" type="{http://secure.eclipsoft.com/wsSMSEmpresarial/wscSMSEmp}ArrayOfClsEnviado" minOccurs="0"/>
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
    "consultarSMSResult",
    "parEnviados"
})
@XmlRootElement(name = "ConsultarSMSResponse")
public class ConsultarSMSResponse {

    @XmlElement(name = "ConsultarSMSResult")
    protected ClsResConsultar consultarSMSResult;
    protected ArrayOfClsEnviado parEnviados;

    /**
     * Obtiene el valor de la propiedad consultarSMSResult.
     * 
     * @return
     *     possible object is
     *     {@link ClsResConsultar }
     *     
     */
    public ClsResConsultar getConsultarSMSResult() {
        return consultarSMSResult;
    }

    /**
     * Define el valor de la propiedad consultarSMSResult.
     * 
     * @param value
     *     allowed object is
     *     {@link ClsResConsultar }
     *     
     */
    public void setConsultarSMSResult(ClsResConsultar value) {
        this.consultarSMSResult = value;
    }

    /**
     * Obtiene el valor de la propiedad parEnviados.
     * 
     * @return
     *     possible object is
     *     {@link ArrayOfClsEnviado }
     *     
     */
    public ArrayOfClsEnviado getParEnviados() {
        return parEnviados;
    }

    /**
     * Define el valor de la propiedad parEnviados.
     * 
     * @param value
     *     allowed object is
     *     {@link ArrayOfClsEnviado }
     *     
     */
    public void setParEnviados(ArrayOfClsEnviado value) {
        this.parEnviados = value;
    }

}
