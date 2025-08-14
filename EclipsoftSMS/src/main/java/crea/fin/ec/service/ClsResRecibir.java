
package crea.fin.ec.service;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlType;


/**
 * <p>Clase Java para clsResRecibir complex type.
 * 
 * <p>El siguiente fragmento de esquema especifica el contenido que se espera que haya en esta clase.
 * 
 * <pre>
 * &lt;complexType name="clsResRecibir">
 *   &lt;complexContent>
 *     &lt;restriction base="{http://www.w3.org/2001/XMLSchema}anyType">
 *       &lt;sequence>
 *         &lt;element name="reRecibido" type="{http://www.w3.org/2001/XMLSchema}boolean"/>
 *         &lt;element name="reDescripcion" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *       &lt;/sequence>
 *     &lt;/restriction>
 *   &lt;/complexContent>
 * &lt;/complexType>
 * </pre>
 * 
 * 
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "clsResRecibir", propOrder = {
    "reRecibido",
    "reDescripcion"
})
public class ClsResRecibir {

    protected boolean reRecibido;
    protected String reDescripcion;

    /**
     * Obtiene el valor de la propiedad reRecibido.
     * 
     */
    public boolean isReRecibido() {
        return reRecibido;
    }

    /**
     * Define el valor de la propiedad reRecibido.
     * 
     */
    public void setReRecibido(boolean value) {
        this.reRecibido = value;
    }

    /**
     * Obtiene el valor de la propiedad reDescripcion.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getReDescripcion() {
        return reDescripcion;
    }

    /**
     * Define el valor de la propiedad reDescripcion.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setReDescripcion(String value) {
        this.reDescripcion = value;
    }

}
