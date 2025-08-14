
package crea.fin.ec.service;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlType;


/**
 * <p>Clase Java para clsEmisor complex type.
 * 
 * <p>El siguiente fragmento de esquema especifica el contenido que se espera que haya en esta clase.
 * 
 * <pre>
 * &lt;complexType name="clsEmisor">
 *   &lt;complexContent>
 *     &lt;restriction base="{http://www.w3.org/2001/XMLSchema}anyType">
 *       &lt;sequence>
 *         &lt;element name="emServicio" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="emEmisor" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="emLogin" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="emPwd" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="emReferencia" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="emFechaEnv" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="emHoraEnv" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="emNombrePC" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="emKey" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="emLimite" type="{http://www.w3.org/2001/XMLSchema}int"/>
 *         &lt;element name="emTotalMes" type="{http://www.w3.org/2001/XMLSchema}int"/>
 *       &lt;/sequence>
 *     &lt;/restriction>
 *   &lt;/complexContent>
 * &lt;/complexType>
 * </pre>
 * 
 * 
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "clsEmisor", propOrder = {
    "emServicio",
    "emEmisor",
    "emLogin",
    "emPwd",
    "emReferencia",
    "emFechaEnv",
    "emHoraEnv",
    "emNombrePC",
    "emKey",
    "emLimite",
    "emTotalMes"
})
public class ClsEmisor {

    protected String emServicio;
    protected String emEmisor;
    protected String emLogin;
    protected String emPwd;
    protected String emReferencia;
    protected String emFechaEnv;
    protected String emHoraEnv;
    protected String emNombrePC;
    protected String emKey;
    protected int emLimite;
    protected int emTotalMes;

    /**
     * Obtiene el valor de la propiedad emServicio.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getEmServicio() {
        return emServicio;
    }

    /**
     * Define el valor de la propiedad emServicio.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setEmServicio(String value) {
        this.emServicio = value;
    }

    /**
     * Obtiene el valor de la propiedad emEmisor.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getEmEmisor() {
        return emEmisor;
    }

    /**
     * Define el valor de la propiedad emEmisor.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setEmEmisor(String value) {
        this.emEmisor = value;
    }

    /**
     * Obtiene el valor de la propiedad emLogin.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getEmLogin() {
        return emLogin;
    }

    /**
     * Define el valor de la propiedad emLogin.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setEmLogin(String value) {
        this.emLogin = value;
    }

    /**
     * Obtiene el valor de la propiedad emPwd.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getEmPwd() {
        return emPwd;
    }

    /**
     * Define el valor de la propiedad emPwd.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setEmPwd(String value) {
        this.emPwd = value;
    }

    /**
     * Obtiene el valor de la propiedad emReferencia.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getEmReferencia() {
        return emReferencia;
    }

    /**
     * Define el valor de la propiedad emReferencia.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setEmReferencia(String value) {
        this.emReferencia = value;
    }

    /**
     * Obtiene el valor de la propiedad emFechaEnv.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getEmFechaEnv() {
        return emFechaEnv;
    }

    /**
     * Define el valor de la propiedad emFechaEnv.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setEmFechaEnv(String value) {
        this.emFechaEnv = value;
    }

    /**
     * Obtiene el valor de la propiedad emHoraEnv.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getEmHoraEnv() {
        return emHoraEnv;
    }

    /**
     * Define el valor de la propiedad emHoraEnv.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setEmHoraEnv(String value) {
        this.emHoraEnv = value;
    }

    /**
     * Obtiene el valor de la propiedad emNombrePC.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getEmNombrePC() {
        return emNombrePC;
    }

    /**
     * Define el valor de la propiedad emNombrePC.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setEmNombrePC(String value) {
        this.emNombrePC = value;
    }

    /**
     * Obtiene el valor de la propiedad emKey.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getEmKey() {
        return emKey;
    }

    /**
     * Define el valor de la propiedad emKey.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setEmKey(String value) {
        this.emKey = value;
    }

    /**
     * Obtiene el valor de la propiedad emLimite.
     * 
     */
    public int getEmLimite() {
        return emLimite;
    }

    /**
     * Define el valor de la propiedad emLimite.
     * 
     */
    public void setEmLimite(int value) {
        this.emLimite = value;
    }

    /**
     * Obtiene el valor de la propiedad emTotalMes.
     * 
     */
    public int getEmTotalMes() {
        return emTotalMes;
    }

    /**
     * Define el valor de la propiedad emTotalMes.
     * 
     */
    public void setEmTotalMes(int value) {
        this.emTotalMes = value;
    }

}
