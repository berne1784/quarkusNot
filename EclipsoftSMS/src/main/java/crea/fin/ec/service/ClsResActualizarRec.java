
package crea.fin.ec.service;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlType;


/**
 * <p>Clase Java para clsResActualizarRec complex type.
 * 
 * <p>El siguiente fragmento de esquema especifica el contenido que se espera que haya en esta clase.
 * 
 * <pre>
 * &lt;complexType name="clsResActualizarRec">
 *   &lt;complexContent>
 *     &lt;restriction base="{http://www.w3.org/2001/XMLSchema}anyType">
 *       &lt;sequence>
 *         &lt;element name="coConsultado" type="{http://www.w3.org/2001/XMLSchema}boolean"/>
 *         &lt;element name="coDescripcion" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *       &lt;/sequence>
 *     &lt;/restriction>
 *   &lt;/complexContent>
 * &lt;/complexType>
 * </pre>
 * 
 * 
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "clsResActualizarRec", propOrder = {
    "coConsultado",
    "coDescripcion"
})
public class ClsResActualizarRec {

    protected boolean coConsultado;
    protected String coDescripcion;

    /**
     * Obtiene el valor de la propiedad coConsultado.
     * 
     */
    public boolean isCoConsultado() {
        return coConsultado;
    }

    /**
     * Define el valor de la propiedad coConsultado.
     * 
     */
    public void setCoConsultado(boolean value) {
        this.coConsultado = value;
    }

    /**
     * Obtiene el valor de la propiedad coDescripcion.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getCoDescripcion() {
        return coDescripcion;
    }

    /**
     * Define el valor de la propiedad coDescripcion.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setCoDescripcion(String value) {
        this.coDescripcion = value;
    }

}
