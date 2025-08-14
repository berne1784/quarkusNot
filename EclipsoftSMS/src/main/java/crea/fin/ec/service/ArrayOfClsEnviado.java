
package crea.fin.ec.service;

import java.util.ArrayList;
import java.util.List;
import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlType;


/**
 * <p>Clase Java para ArrayOfClsEnviado complex type.
 * 
 * <p>El siguiente fragmento de esquema especifica el contenido que se espera que haya en esta clase.
 * 
 * <pre>
 * &lt;complexType name="ArrayOfClsEnviado">
 *   &lt;complexContent>
 *     &lt;restriction base="{http://www.w3.org/2001/XMLSchema}anyType">
 *       &lt;sequence>
 *         &lt;element name="clsEnviado" type="{http://secure.eclipsoft.com/wsSMSEmpresarial/wscSMSEmp}clsEnviado" maxOccurs="unbounded" minOccurs="0"/>
 *       &lt;/sequence>
 *     &lt;/restriction>
 *   &lt;/complexContent>
 * &lt;/complexType>
 * </pre>
 * 
 * 
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "ArrayOfClsEnviado", propOrder = {
    "clsEnviado"
})
public class ArrayOfClsEnviado {

    @XmlElement(nillable = true)
    protected List<ClsEnviado> clsEnviado;

    /**
     * Gets the value of the clsEnviado property.
     * 
     * <p>
     * This accessor method returns a reference to the live list,
     * not a snapshot. Therefore any modification you make to the
     * returned list will be present inside the JAXB object.
     * This is why there is not a <CODE>set</CODE> method for the clsEnviado property.
     * 
     * <p>
     * For example, to add a new item, do as follows:
     * <pre>
     *    getClsEnviado().add(newItem);
     * </pre>
     * 
     * 
     * <p>
     * Objects of the following type(s) are allowed in the list
     * {@link ClsEnviado }
     * 
     * 
     */
    public List<ClsEnviado> getClsEnviado() {
        if (clsEnviado == null) {
            clsEnviado = new ArrayList<ClsEnviado>();
        }
        return this.clsEnviado;
    }

}
