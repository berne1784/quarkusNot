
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
 *         &lt;element name="parMensajes" type="{http://secure.eclipsoft.com/wsSMSEmpresarial/wscSMSEmp}ArrayOfClsMensaje" minOccurs="0"/>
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
    "parMensajes"
})
@XmlRootElement(name = "EnviarBulkSMS")
public class EnviarBulkSMS {

    protected ClsEmisor parEmisor;
    protected ArrayOfClsMensaje parMensajes;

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
     * Obtiene el valor de la propiedad parMensajes.
     * 
     * @return
     *     possible object is
     *     {@link ArrayOfClsMensaje }
     *     
     */
    public ArrayOfClsMensaje getParMensajes() {
        return parMensajes;
    }

    /**
     * Define el valor de la propiedad parMensajes.
     * 
     * @param value
     *     allowed object is
     *     {@link ArrayOfClsMensaje }
     *     
     */
    public void setParMensajes(ArrayOfClsMensaje value) {
        this.parMensajes = value;
    }

}
