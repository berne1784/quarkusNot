
package crea.fin.ec.service;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlType;


/**
 * <p>Clase Java para clsResEnviar complex type.
 * 
 * <p>El siguiente fragmento de esquema especifica el contenido que se espera que haya en esta clase.
 * 
 * <pre>
 * &lt;complexType name="clsResEnviar">
 *   &lt;complexContent>
 *     &lt;restriction base="{http://www.w3.org/2001/XMLSchema}anyType">
 *       &lt;sequence>
 *         &lt;element name="reNumErrores" type="{http://www.w3.org/2001/XMLSchema}int"/>
 *         &lt;element name="reErrores" type="{http://secure.eclipsoft.com/wsSMSEmpresarial/wscSMSEmp}ArrayOfSErrores" minOccurs="0"/>
 *       &lt;/sequence>
 *     &lt;/restriction>
 *   &lt;/complexContent>
 * &lt;/complexType>
 * </pre>
 * 
 * 
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "clsResEnviar", propOrder = {
    "reNumErrores",
    "reErrores"
})
public class ClsResEnviar {

    protected int reNumErrores;
    protected ArrayOfSErrores reErrores;

    /**
     * Obtiene el valor de la propiedad reNumErrores.
     * 
     */
    public int getReNumErrores() {
        return reNumErrores;
    }

    /**
     * Define el valor de la propiedad reNumErrores.
     * 
     */
    public void setReNumErrores(int value) {
        this.reNumErrores = value;
    }

    /**
     * Obtiene el valor de la propiedad reErrores.
     * 
     * @return
     *     possible object is
     *     {@link ArrayOfSErrores }
     *     
     */
    public ArrayOfSErrores getReErrores() {
        return reErrores;
    }

    /**
     * Define el valor de la propiedad reErrores.
     * 
     * @param value
     *     allowed object is
     *     {@link ArrayOfSErrores }
     *     
     */
    public void setReErrores(ArrayOfSErrores value) {
        this.reErrores = value;
    }

}
