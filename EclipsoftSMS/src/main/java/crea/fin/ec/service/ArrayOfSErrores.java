
package crea.fin.ec.service;

import java.util.ArrayList;
import java.util.List;
import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlType;


/**
 * <p>Clase Java para ArrayOfSErrores complex type.
 * 
 * <p>El siguiente fragmento de esquema especifica el contenido que se espera que haya en esta clase.
 * 
 * <pre>
 * &lt;complexType name="ArrayOfSErrores">
 *   &lt;complexContent>
 *     &lt;restriction base="{http://www.w3.org/2001/XMLSchema}anyType">
 *       &lt;sequence>
 *         &lt;element name="SErrores" type="{http://secure.eclipsoft.com/wsSMSEmpresarial/wscSMSEmp}SErrores" maxOccurs="unbounded" minOccurs="0"/>
 *       &lt;/sequence>
 *     &lt;/restriction>
 *   &lt;/complexContent>
 * &lt;/complexType>
 * </pre>
 * 
 * 
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "ArrayOfSErrores", propOrder = {
    "sErrores"
})
public class ArrayOfSErrores {

    @XmlElement(name = "SErrores")
    protected List<SErrores> sErrores;

    /**
     * Gets the value of the sErrores property.
     * 
     * <p>
     * This accessor method returns a reference to the live list,
     * not a snapshot. Therefore any modification you make to the
     * returned list will be present inside the JAXB object.
     * This is why there is not a <CODE>set</CODE> method for the sErrores property.
     * 
     * <p>
     * For example, to add a new item, do as follows:
     * <pre>
     *    getSErrores().add(newItem);
     * </pre>
     * 
     * 
     * <p>
     * Objects of the following type(s) are allowed in the list
     * {@link SErrores }
     * 
     * 
     */
    public List<SErrores> getSErrores() {
        if (sErrores == null) {
            sErrores = new ArrayList<SErrores>();
        }
        return this.sErrores;
    }

}
