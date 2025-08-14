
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
    "parEmisor",
    "parEnviados"
})
@XmlRootElement(name = "ConsultarSMS")
public class ConsultarSMS {

    protected ClsEmisor parEmisor;
    protected ArrayOfClsEnviado parEnviados;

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
