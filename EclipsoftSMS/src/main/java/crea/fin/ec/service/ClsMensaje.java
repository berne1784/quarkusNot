
package crea.fin.ec.service;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlType;


/**
 * <p>Clase Java para clsMensaje complex type.
 * 
 * <p>El siguiente fragmento de esquema especifica el contenido que se espera que haya en esta clase.
 * 
 * <pre>
 * &lt;complexType name="clsMensaje">
 *   &lt;complexContent>
 *     &lt;restriction base="{http://www.w3.org/2001/XMLSchema}anyType">
 *       &lt;sequence>
 *         &lt;element name="meDestinatario" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="meMensaje" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *       &lt;/sequence>
 *     &lt;/restriction>
 *   &lt;/complexContent>
 * &lt;/complexType>
 * </pre>
 * 
 * 
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "clsMensaje", propOrder = {
    "meDestinatario",
    "meMensaje"
})
public class ClsMensaje {

    protected String meDestinatario;
    protected String meMensaje;

    /**
     * Obtiene el valor de la propiedad meDestinatario.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getMeDestinatario() {
        return meDestinatario;
    }

    /**
     * Define el valor de la propiedad meDestinatario.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setMeDestinatario(String value) {
        this.meDestinatario = value;
    }

    /**
     * Obtiene el valor de la propiedad meMensaje.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getMeMensaje() {
        return meMensaje;
    }

    /**
     * Define el valor de la propiedad meMensaje.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setMeMensaje(String value) {
        this.meMensaje = value;
    }

}
