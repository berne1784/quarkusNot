package crea.fin.ec.consumo;

import com.arjuna.ats.internal.jdbc.drivers.modifiers.list;
import com.fasterxml.jackson.core.JsonProcessingException;
import crea.fin.ec.models.*;
import crea.fin.ec.repositories.CoopcreaRepository;
import crea.fin.ec.service.*;
import crea.fin.ec.webClient.WebClient;
import io.quarkus.logging.Log;

import org.eclipse.microprofile.config.inject.ConfigProperty;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

import java.io.IOException;
import java.math.BigDecimal;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import org.jboss.logging.Logger;
import org.json.JSONArray;
import org.json.JSONObject;

import com.fasterxml.jackson.databind.ObjectMapper;


@ApplicationScoped
public class EclipsoftService {

    private static final Logger LOG = Logger.getLogger(EclipsoftService.class);
    String secuenciaGerenal = "";
    @ConfigProperty(name = "clavehd5")
    String clavehd5;

    @ConfigProperty(name = "servicioEC")
    String servicioEC;

    @ConfigProperty(name = "emisorEC")
    String emisorEC;

    @ConfigProperty(name = "loginEC")
    String loginEC;

    @ConfigProperty(name = "pwdEC")
    String pwdEC;

    @ConfigProperty(name = "nombreEjecuta")
    String nombreEjecuta;

    @Inject
    CoopcreaRepository coopcreaRepository;
    
    @ConfigProperty(name = "urlWebClienteMS")
    String urlMicroMS;

    @ConfigProperty(name = "nombreEnvioEmail")
    String nombreEnvioEmail;

    @ConfigProperty(name = "asuntoEnvioEmail")
    String asuntoEnvioEmail;

    @ConfigProperty(name = "remitenteEnvioEmail")
    String remitenteEnvioEmail;

    @ConfigProperty(name = "codigoAppWeb")
    String codigoAppWeb;

    @ConfigProperty(name = "htmlPath")
    String htmlPath;

    @ConfigProperty(name = "htmlName")
    String htmlName;

    @ConfigProperty(name = "textoSMSPinTC")
    String textoSMSPinTC;

    @Inject
    WebClient webcliente;

    @Inject
    ReadFile readFile;
    
    @ConfigProperty(name = "urlWebClienteNotificaciones")
    String urlWebClienteNotificaciones;
    
    @ConfigProperty(name = "remitenteEnvioEmailTC")
    String remitenteEnvioEmailTC;
    
    @ConfigProperty(name = "nombreEmailTCPrev")
    String nombreEmailTCPrev;
    
    @ConfigProperty(name = "codigoAppWebTC")
    String codigoAppWebTC;
    
    @ConfigProperty(name = "notiEmailCreditoVencido")
    String notiEmailCreditoVencido;
    
    @ConfigProperty(name = "notiEmailCreditoPreventivo")
    String notiEmailCreditoPreventivo;
    
    @ConfigProperty(name = "htmlPathTC")
    String htmlPathTC;
    
    @ConfigProperty(name = "remitenteEnvioEmailCreditos")
    String remitenteEnvioEmailCreditos;

    public String consumeSMSMasivos(List<smsEnvio> batch)
    {
        String secuencia = coopcreaRepository.getSecuencia();

        LocalDate fechaActual = LocalDate.now();
        DateTimeFormatter formateador = DateTimeFormatter.ofPattern("MM/dd/yyyy");
        Date fechaSQL = Date.valueOf(fechaActual);

        String fechaFormateada = fechaActual.format(formateador);

        WscSMSEmp service = new WscSMSEmp();

        WscSMSEmpSoap port = service.getWscSMSEmpSoap();

        ClsEmisor emisor=new ClsEmisor();
        emisor.setEmServicio(servicioEC);
        emisor.setEmEmisor(emisorEC);
        emisor.setEmLogin(loginEC);
        emisor.setEmPwd(pwdEC);
        emisor.setEmReferencia(secuencia);
        emisor.setEmFechaEnv(fechaFormateada);
        emisor.setEmHoraEnv("00:00");
        emisor.setEmNombrePC(nombreEjecuta);
        emisor.setEmKey(generateMD5Hash(secuencia));
        emisor.setEmLimite(0);
        emisor.setEmTotalMes(0);

        ArrayOfClsMensaje arrayMensaje =  new ArrayOfClsMensaje();

        for(smsEnvio sms : batch )
        {
            ClsMensaje mensaje = new ClsMensaje();
            mensaje.setMeMensaje(sms.getTexto());
            mensaje.setMeDestinatario(sms.getCelular());

            arrayMensaje.getClsMensaje().add(mensaje);
        }


        ClsResEnviar result = port.enviarBulkSMS(emisor,arrayMensaje);

        JSONObject json = new JSONObject(result.getReErrores().getSErrores());
        LOG.info("Respuesta del consumo WS: " + json);

        int numErrores = result.getReNumErrores();

        LOG.info("Numero de errores en el envio:" + numErrores);

        Log.info("***secuencia: "+secuencia+"***secuenciaGerenal:"+secuenciaGerenal);
        coopcreaRepository.setCabeceraSMS(2, fechaSQL,numErrores,secuencia,"Masivo Creditos "+ fechaFormateada, secuenciaGerenal);

        for(smsEnvio audi : batch )
        {
            coopcreaRepository.setDetalleSMS(audi.getCodigoSocio(), audi.getCelular(), secuencia,audi.getTexto(), audi.numero_credito, audi.monto, audi.getFecha(), audi.refinanciado);
        }
        if(numErrores>0)
        {
            for(int i = 0; i< numErrores; i++)
            {
                for(smsEnvio audi : batch ){

                    if (result.getReErrores().getSErrores().get(i).getReDestinatario().equals(audi.getCelular()))
                    {
                        coopcreaRepository.setErroresSMS(audi.getCodigoSocio(),audi.getCelular(),secuencia,audi.getTexto(),result.getReErrores().getSErrores().get(i).getReError(),
                                audi.numero_credito, audi.monto);
                        break;
                    }
                }
            }
        }

        return null;
    }

    public void envioSMSMasivos72h(){



        LocalDate fechaActual = LocalDate.now();


        //LocalDate fechaActual = LocalDate.parse("2023-06-20");
        LOG.info("Fecha actual para realizar envio: " + fechaActual);
        Date fechaSQL = Date.valueOf(fechaActual);

        DateTimeFormatter formateador = DateTimeFormatter.ofPattern("yyyy/MM/dd");
        String fechaFormateada = fechaActual.format(formateador);

        // Determinar el día de la semana actual
        DayOfWeek diaSemanaActual = fechaActual.getDayOfWeek();

        // Determinar la fecha de corte de pago
        LocalDate fechaCortePago;

        //Fechas para mandar en script de varios dias
        LocalDate fechaInicio;
        LocalDate fechaFin;

        //Lista con los datos del reporte
        List<smsEnvio> smsList = null;

        //Verificar si es fin de semana o feriado
        int existe = coopcreaRepository.getFinFeriado(fechaFormateada);

        if(existe==0)
        {
            //No es fin de semana ni feriado
            int enviomas = coopcreaRepository.getFechaUltimaLaboral(fechaFormateada);

            secuenciaGerenal = coopcreaRepository.getSecuenciaGeneral();
            LOG.info("Envio con secuencia general: " + secuenciaGerenal);

            if(enviomas>1)
            {
                //Tiene feriado la fecha que sigue
                LOG.info("Es una fecha ultima laboral, por ello se tiene que mandar rango de fechas para realizar envio");

                fechaInicio = fechaActual.plusDays(3);
                fechaFin = fechaInicio.plusDays(enviomas);

                String fechaInicioF = fechaInicio.format(formateador);
                String fechaFinalF = fechaFin.format(formateador);
                LOG.info("Fechas que se va a mandar: " + fechaInicioF + " " + fechaFinalF);

                coopcreaRepository.setMensajesErrorFechas(fechaInicioF, fechaFinalF, secuenciaGerenal);
                LOG.info("Se manda a  guardar numeros incorrectos ");

                smsList = coopcreaRepository.getAuditoriaCreditosFechas(fechaInicioF, fechaFinalF);
            }
            else
            {
                LOG.info("Es un dia normal sin tener el siguiente feriado");
                fechaInicio = fechaActual.plusDays(3);
                String fechaEnvio = fechaInicio.format(formateador);
                LOG.info("Fecha que se va a mandar: " + fechaEnvio);

                coopcreaRepository.setMensajesError(fechaEnvio, secuenciaGerenal);
                LOG.info("Se manda a  guardar numeros incorrectos ");

                smsList = coopcreaRepository.getAuditoriaCreditos(fechaEnvio);
            }

            coopcreaRepository.setGeneralSMS(2, fechaSQL,secuenciaGerenal,"Masivo Creditos "+ fechaFormateada, "72");

            int numPeticiones = 0;

            int batchSize = 20;

            List<smsEnvio> batch = new ArrayList<>(batchSize);

            for (smsEnvio sms : smsList) {
                batch.add(sms);

                if (batch.size() == 20) {
                    numPeticiones++;
                    LOG.info("Se manda batch #"+numPeticiones);
                    consumeSMSMasivos(batch); // Enviar el lote de SMS
                    batch.clear();
                }
            }

            if (!batch.isEmpty()) {
                numPeticiones++;
                LOG.info("Se manda batch #"+numPeticiones);
                consumeSMSMasivos(batch); // Enviar el último lote de SMS restante
            }
        }
    }
    public void envioSMSMasivos24h(){

        LocalDate fechaActual = LocalDate.now();
        //LocalDate fechaActual = LocalDate.parse("2023-06-23");

        LOG.info("Fecha actual para realizar envio: " + fechaActual);
        
        Date fechaSQL = Date.valueOf(fechaActual);

        DateTimeFormatter formateador = DateTimeFormatter.ofPattern("yyyy/MM/dd");
        String fechaFormateada = fechaActual.format(formateador);

        //Fechas para mandar en script de varios dias
        LocalDate fechaInicio;
        LocalDate fechaFin;

        //Lista con los datos del reporte
        List<smsEnvio> smsList = null;

        //Verificar si es fin de semana o feriado
        int existe = coopcreaRepository.getFinFeriado(fechaFormateada);

        if(existe==0)
        {
            //No es fin de semana ni feriado fecha actual
            int enviomas = coopcreaRepository.getFechaUltimaLaboral(fechaFormateada);

            secuenciaGerenal = coopcreaRepository.getSecuenciaGeneral();
            LOG.info("Envio con secuencia general: " + secuenciaGerenal);

            if(enviomas>1)
            {
                //Tiene feriado la fecha que sigue
                LOG.info("Es una fecha ultima laboral, por ello se tiene que mandar rango de fechas para realizar envio");

                fechaInicio = fechaActual.plusDays(1);
                fechaFin = fechaInicio.plusDays(1);

                String fechaInicioF = fechaInicio.format(formateador);
                String fechaFinalF = fechaFin.format(formateador);
                LOG.info("Fechas que se va a mandar: " + fechaInicioF + " " + fechaFinalF);

                coopcreaRepository.setMensajesErrorFechas(fechaInicioF, fechaFinalF, secuenciaGerenal);
                LOG.info("Se manda a  guardar numeros incorrectos ");

                smsList = coopcreaRepository.getAuditoriaCreditosFechas(fechaInicioF, fechaFinalF);
            }
            else
            {
                LOG.info("Es un dia normal sin tener el siguiente feriado");

                fechaInicio = fechaActual.plusDays(1);
                String fechaEnvio = fechaInicio.format(formateador);
                LOG.info("Fecha que se va a mandar: " + fechaEnvio);

                coopcreaRepository.setMensajesError(fechaEnvio, secuenciaGerenal);
                LOG.info("Se manda a  guardar numeros incorrectos ");

                smsList = coopcreaRepository.getAuditoriaCreditos(fechaEnvio);
            }

            coopcreaRepository.setGeneralSMS(2, fechaSQL,secuenciaGerenal,"Masivo Creditos "+ fechaFormateada, "24");

            int numPeticiones = 0;
            int batchSize = 20;

            List<smsEnvio> batch = new ArrayList<>(batchSize);

            for (smsEnvio sms : smsList) {
                batch.add(sms);

                if (batch.size() == 20) {
                    numPeticiones++;
                    LOG.info("Se manda batch #"+numPeticiones);
                    consumeSMSMasivos(batch);
                    batch.clear();
                }
            }

            if (!batch.isEmpty()) {
                numPeticiones++;
                LOG.info("Se manda batch #"+numPeticiones);
                consumeSMSMasivos(batch);
            }
        }
        else {
            LOG.info("No manda ningun mensaje, fin de semanana o feriado");
        }
    }

    public String generateMD5Hash(String secuencia) {
        try {

            LOG.info("Se genera la clave MD5");
            String generateMD5 = clavehd5 + secuencia;

            MessageDigest md = MessageDigest.getInstance("MD5");

            byte[] inputBytes = generateMD5.getBytes();

            byte[] hashBytes = md.digest(inputBytes);

            StringBuilder sb = new StringBuilder();
            for (byte hashByte : hashBytes) {
                sb.append(String.format("%02x", hashByte));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            e.printStackTrace();
            return null;
        }
    }
    
    public void envioCorreoMasivosPreventivo(){
    	LocalDate fechaActual = LocalDate.now();
        webcliente = new WebClient();

        LOG.info("Fecha actual para realizar envio: " + fechaActual);
        Date fechaSQL = Date.valueOf(fechaActual);

        DateTimeFormatter formateador = DateTimeFormatter.ofPattern("yyyy/MM/dd");
        String fechaFormateada = fechaActual.format(formateador);

        // Determinar el día de la semana actual
        DayOfWeek diaSemanaActual = fechaActual.getDayOfWeek();

        // Determinar la fecha de corte de pago
        LocalDate fechaCortePago;

        //Fechas para mandar en script de varios dias
        LocalDate fechaInicio72;
        LocalDate fechaFin72;

        LocalDate fechaInicio24;
        LocalDate fechaFin24;

        //List<datosEmailContacto> smsListFinal = null;
        //Lista con los datos del reporte de 72 horas
        List<datosEmailContacto> smsList72 = new ArrayList<>();

        //Lista con los datos del reporte de 24 horas
        List<datosEmailContacto> smsList24 = new ArrayList<>();

        //Verificar si es fin de semana o feriado
        
        int existe = coopcreaRepository.getFinFeriado(fechaFormateada);
        
        LOG.info("FECHA FORMATEADA Y SELECCIONADA: "+fechaFormateada+"---EXISTE:"+existe);
        if(existe==0)
        {
            //No es fin de semana ni feriado
            int enviomas = coopcreaRepository.getFechaUltimaLaboral(fechaFormateada);

            secuenciaGerenal = coopcreaRepository.getSecuenciaGeneralEmail();
            LOG.info("Envio con secuencia general: " + secuenciaGerenal);

            if(enviomas>1)
            {
                //Tiene feriado la fecha que sigue
                LOG.info("Es una fecha ultima laboral, por ello se tiene que mandar rango de fechas para realizar envio");

                fechaInicio72 = fechaActual.plusDays(3);
                fechaFin72 = fechaInicio72.plusDays(enviomas);

                String fechaInicioF72 = fechaInicio72.format(formateador);
                String fechaFinalF72 = fechaFin72.format(formateador);
                LOG.info("Fechas que se va a mandar: " + fechaInicioF72 + " " + fechaFinalF72);                

                coopcreaRepository.setMensajesErrorFechasEmail(fechaInicioF72, fechaFinalF72, secuenciaGerenal);
                LOG.info("Se manda a  guardar numeros y emails de 72 horas incorrectos ");

                smsList72 = coopcreaRepository.getDatosParaEnvioNotificacion(fechaInicioF72, fechaFinalF72);
                LOG.info("size lstEmailContacto72horas:  "+smsList72.size());
                /*******************************************************************************************************/
                
                fechaInicio24 = fechaActual.plusDays(1);
                fechaFin24 = fechaInicio24.plusDays(enviomas);
                
                String fechaInicioF24 = fechaInicio24.format(formateador);
                String fechaFinalF24 = fechaFin24.format(formateador);
                LOG.info("Fechas que se va a mandar: " + fechaInicioF24 + " " + fechaFinalF24);                

                coopcreaRepository.setMensajesErrorFechasEmail(fechaInicioF24, fechaFinalF24, secuenciaGerenal);
                LOG.info("Se manda a  guardar numeros y emaisl de 24 horas incorrectos ");

                smsList24 = coopcreaRepository.getDatosParaEnvioNotificacion(fechaInicioF24, fechaFinalF24);
                LOG.info("size lstEmailContacto24horas:  "+smsList24.size());
                
            }
            else
            {
                LOG.info("Es un dia normal sin tener el siguiente feriado");
                fechaInicio72 = fechaActual.plusDays(3);
                String fechaEnvio72 = fechaInicio72.format(formateador);
                LOG.info("Fecha que se va a mandar: " + fechaEnvio72);

                coopcreaRepository.setMensajesErrorEmail(fechaEnvio72, secuenciaGerenal);
                LOG.info("Se manda a  guardar email incorrectos con 72 horas ");

                smsList72  = coopcreaRepository.getDatosParaEnvioNotificacionFecha(fechaEnvio72);
                
                LOG.info("Es un dia normal sin tener el siguiente feriado");
                fechaInicio24 = fechaActual.plusDays(1);
                String fechaEnvio24 = fechaInicio24.format(formateador);
                LOG.info("Fecha que se va a mandar: " + fechaEnvio24);

                coopcreaRepository.setMensajesErrorEmail(fechaEnvio24, secuenciaGerenal);
                LOG.info("Se manda a  guardar email incorrectos con 24 horas");

                smsList24  = coopcreaRepository.getDatosParaEnvioNotificacionFecha(fechaEnvio24);
            }
            LOG.info("size de smsList24: " + smsList24.size());
            LOG.info("size de smsList72: " + smsList72.size());

            coopcreaRepository.setGeneralEmail(2, fechaSQL,secuenciaGerenal,"Masivo Creditos Correo"+ fechaFormateada, "72");
            
            coopcreaRepository.setGeneralEmail(2, fechaSQL,secuenciaGerenal,"Masivo Creditos Correo"+ fechaFormateada, "24");

            int numPeticiones = 0;

            int batchSize = 20;
            
            //smsListFinal = new ArrayList<>();
            /*
            smsList24.get(0).setCodigoSocio(263624);
            smsList24.get(0).setDireccionCorreo("bcuzco@crea.fin.ec");
            smsList24.get(0).setNombres("BernardoCuzco Pruebas Sistemas");
            smsList24.get(0).setNumeroCelular("0984153391");
            smsList24.get(0).setTotal(BigDecimal.ZERO);
            smsList24.get(0).setRefinanciado("N");
            smsListFinal.add(smsList24.get(0));
            */
            
            
            
            //smsListFinal.addAll(smsList24);
            //smsListFinal.addAll(smsList72);
            
            /*
            smsListFinal.add(smsList24.get(0));
            smsListFinal.add(smsList72.get(0));
            
            smsListFinal.add(smsList24.get(1));
            smsListFinal.add(smsList72.get(1));
            
            smsListFinal.add(smsList24.get(2));
            smsListFinal.add(smsList72.get(2));
            
            smsListFinal.add(smsList24.get(3));
            smsListFinal.add(smsList72.get(3));*/
            
            //LOG.info("**** size de smsListFinal: " + smsListFinal.size());
            //List<datosEmailContacto> batch = new ArrayList<>(batchSize);
            String [] respuestaSW = null;
            ObjectMapper mapper = new ObjectMapper();
            
            try {
            	for (datosEmailContacto objeto : smsList24) {
            		
            		objeto.setTipoCredito("PRE");
            		objeto.setTiempohoras(24);            		
            		respuestaSW = prepararJsonEmail(objeto).split("-----");
                	
                	LOG.info("DETALLE DE respuestaSW: "+respuestaSW[0]+"Body: "+respuestaSW[1]);
                	LOG.info("NUMERO_CREDITO: "+objeto.getNumeroCredito());
                	
                	
                	if(respuestaSW[0].contains("500") || respuestaSW[0].contains("ERROR")) 
                    {
                    	LOG.info("Entra a EEEEERRRRORRRR 500 #");
                    	RespuestaErrorMasivo respuestaError = mapper.readValue(respuestaSW[1], RespuestaErrorMasivo.class);
                    	coopcreaRepository.setErrorEnvioEmail(objeto, "500",respuestaError.getDetails());            	                	
                    }
                	
                	if(respuestaSW[0].contains("200")) 
                    {
                		if (respuestaSW[1].length()<200) {
                			LOG.info("Entra a INFO 200 CON MENSAJES");
                        	RespuestaMailMasivo respuestaMail = mapper.readValue(respuestaSW[1], RespuestaMailMasivo.class);
                        	
                        	System.out.println("********RespEmail: " + respuestaMail.getRespEmail());
                        	for(ContenidoEmail contEmail : respuestaMail.getContenidoEmail()) { 
                        		coopcreaRepository.setErrorEnvioEmail(objeto, "200", contEmail.getError()!=null ?contEmail.getError() : "");
                        	}
                		}else {
                        	LOG.info("Entra a INFO 200 SIN MENSAJES");
                        	coopcreaRepository.setErrorEnvioEmail(objeto, "200", "");
                        }                    	           	                	
                    }
            	}
            	
            	for (datosEmailContacto objeto : smsList72) {
            		
            		objeto.setTipoCredito("PRE");
            		objeto.setTiempohoras(72);
            		respuestaSW = prepararJsonEmail(objeto).split("-----");
                	
                	LOG.info("DETALLE DE respuestaSW: "+respuestaSW[0]+"Body: "+respuestaSW[1]);
                	LOG.info("NUMERO_CREDITO: "+objeto.getNumeroCredito());
                	
                	
                	if(respuestaSW[0].contains("500") || respuestaSW[0].contains("ERROR")) 
                    {
                    	LOG.info("Entra a EEEEERRRRORRRR 500 #");
                    	RespuestaErrorMasivo respuestaError = mapper.readValue(respuestaSW[1], RespuestaErrorMasivo.class);
                    	coopcreaRepository.setErrorEnvioEmail(objeto, "500",respuestaError.getDetails());            	                	
                    }
                	
                	if(respuestaSW[0].contains("200")) 
                    {
                		if (respuestaSW[1].length()<200) {
                			LOG.info("Entra a INFO 200 CON MENSAJES");
                        	RespuestaMailMasivo respuestaMail = mapper.readValue(respuestaSW[1], RespuestaMailMasivo.class);
                        	
                        	System.out.println("********RespEmail: " + respuestaMail.getRespEmail());
                        	for(ContenidoEmail contEmail : respuestaMail.getContenidoEmail()) { 
                        		coopcreaRepository.setErrorEnvioEmail(objeto, "200", contEmail.getError()!=null ?contEmail.getError() : "");
                        	}
                		}else {
                        	LOG.info("Entra a INFO 200 SIN MENSAJES");
                        	coopcreaRepository.setErrorEnvioEmail(objeto, "200", "");
                        }                    	           	                	
                    }
            	}
            	
            	
            }catch(Exception e) {
            	e.printStackTrace();
            }
        }
        
        
        
        /////////////////////////////// REINTENGO DE NOTIFICACIONES CON ERROR
        
//        if(existe==0)
//        {
//            //No es fin de semana ni feriado
//            int enviomas = coopcreaRepository.getFechaUltimaLaboral(fechaFormateada);
//
//            secuenciaGerenal = coopcreaRepository.getSecuenciaGeneralEmail();
//            LOG.info("Envio con secuencia general: " + secuenciaGerenal);
//
//            if(enviomas>1)
//            {
//                //Tiene feriado la fecha que sigue
//                LOG.info("Es una fecha ultima laboral, por ello se tiene que mandar rango de fechas para realizar envio");
//
//                fechaInicio72 = fechaActual.plusDays(3);
//                fechaFin72 = fechaInicio72.plusDays(enviomas);
//
//                String fechaInicioF72 = fechaInicio72.format(formateador);
//                String fechaFinalF72 = fechaFin72.format(formateador);
//                LOG.info("REINTENTO: Fechas que se va a mandar: " + fechaInicioF72 + " " + fechaFinalF72);
//                
//                smsList72 = coopcreaRepository.getDatosParaEnvioNotificacion(fechaInicioF72, fechaFinalF72);
//                LOG.info("size lstEmailContacto72horas:  "+smsList72.size());
//                /*******************************************************************************************************/
//                
//                fechaInicio24 = fechaActual.plusDays(1);
//                fechaFin24 = fechaInicio24.plusDays(enviomas);
//                
//                String fechaInicioF24 = fechaInicio24.format(formateador);
//                String fechaFinalF24 = fechaFin24.format(formateador);
//                LOG.info("Fechas que se va a mandar: " + fechaInicioF24 + " " + fechaFinalF24);                
//
//                smsList24 = coopcreaRepository.getDatosParaEnvioNotificacion(fechaInicioF24, fechaFinalF24);
//                LOG.info("size lstEmailContacto24horas:  "+smsList24.size());
//                
//            }
//            else
//            {
//                LOG.info("Es un dia normal sin tener el siguiente feriado");
//                fechaInicio72 = fechaActual.plusDays(3);
//                String fechaEnvio72 = fechaInicio72.format(formateador);
//                LOG.info("Fecha que se va a mandar: " + fechaEnvio72);
//
//                coopcreaRepository.setMensajesErrorEmail(fechaEnvio72, secuenciaGerenal);
//                LOG.info("Se manda a  guardar email incorrectos con 72 horas ");
//
//                smsList72  = coopcreaRepository.getDatosParaEnvioNotificacionFecha(fechaEnvio72);
//                
//                LOG.info("Es un dia normal sin tener el siguiente feriado");
//                fechaInicio24 = fechaActual.plusDays(1);
//                String fechaEnvio24 = fechaInicio24.format(formateador);
//                LOG.info("Fecha que se va a mandar: " + fechaEnvio24);
//
//                coopcreaRepository.setMensajesErrorEmail(fechaEnvio24, secuenciaGerenal);
//                LOG.info("Se manda a  guardar email incorrectos con 24 horas");
//
//                smsList24  = coopcreaRepository.getDatosParaEnvioNotificacionFecha(fechaEnvio24);
//            }
//            LOG.info("size de smsList24: " + smsList24.size());
//            LOG.info("size de smsList72: " + smsList72.size());
//
//            coopcreaRepository.setGeneralEmail(2, fechaSQL,secuenciaGerenal,"Masivo Creditos Correo"+ fechaFormateada, "72");
//            
//            coopcreaRepository.setGeneralEmail(2, fechaSQL,secuenciaGerenal,"Masivo Creditos Correo"+ fechaFormateada, "24");
//
//            int numPeticiones = 0;
//
//            int batchSize = 20;
//            
//            smsListFinal = new ArrayList<>();
//            /*smsList24.get(0).setCodigoSocio(263624);
//            smsList24.get(0).setDireccionCorreo("bcuzco@crea.fin.ec");
//            smsList24.get(0).setNombres("BernardoCuzco Pruebas Sistemas");
//            smsList24.get(0).setNumeroCelular("0984153391");
//            smsList24.get(0).setTotal(BigDecimal.ZERO);
//            smsList24.get(0).setRefinanciado("N");
//            smsListFinal.add(smsList24.get(0));
//            */
//            smsListFinal.addAll(smsList24);
//            smsListFinal.addAll(smsList72);
//            
//            /*
//            smsListFinal.add(smsList24.get(0));
//            smsListFinal.add(smsList72.get(0));
//            
//            smsListFinal.add(smsList24.get(1));
//            smsListFinal.add(smsList72.get(1));
//            
//            smsListFinal.add(smsList24.get(2));
//            smsListFinal.add(smsList72.get(2));
//            
//            smsListFinal.add(smsList24.get(3));
//            smsListFinal.add(smsList72.get(3));*/
//            
//            LOG.info("**** size de smsListFinal: " + smsListFinal.size());
//            List<datosEmailContacto> batch = new ArrayList<>(batchSize);
//            String [] respuestaSW = null;
//            ObjectMapper mapper = new ObjectMapper();
//            
//            try {
//            	for (datosEmailContacto objeto : smsListFinal) {
//            		respuestaSW = prepararJsonEmail(objeto).split("-----");
//                	
//                	LOG.info("DETALLE DE respuestaSW: "+respuestaSW[0]+"Body: "+respuestaSW[1]);
//                	LOG.info("NUMERO_CREDITO: "+objeto.getNumeroCredito());
//                	
//                	
//                	if(respuestaSW[0].contains("500")) 
//                    {
//                    	LOG.info("Entra a EEEEERRRRORRRR 500 #");
//                    	RespuestaErrorMasivo respuestaError = mapper.readValue(respuestaSW[1], RespuestaErrorMasivo.class);
//                    	coopcreaRepository.setErrorEnvioEmail(objeto, "500",respuestaError.getDetails());            	                	
//                    }
//                	
//                	if(respuestaSW[0].contains("200") && respuestaSW[1].length()<200) 
//                    {
//                    	LOG.info("Entra a ERROR 200");
//                    	RespuestaMailMasivo respuestaMail = mapper.readValue(respuestaSW[1], RespuestaMailMasivo.class);
//                    	
//                    	System.out.println("********RespEmail: " + respuestaMail.getRespEmail());
//                    	for(ContenidoEmail contEmail : respuestaMail.getContenidoEmail()) {
//                    		//coopcreaRepository.setErrorEnvioEmail(objeto, "200",respuestaMail.getContenidoEmail().get(0).getError()); 
//                    		coopcreaRepository.setErrorEnvioEmail(objeto, "200", contEmail.getError()!=null ?contEmail.getError() : "");
//                    	}
//                    	
//                    	           	                	
//                    }else {
//                    	LOG.info("Entra a INFO 200");
//                    	coopcreaRepository.setErrorEnvioEmail(objeto, "200", "");
//                    	//RespuestaMailMasivo respuestaMail = mapper.readValue(respuestaSW[1], RespuestaMailMasivo.class);
//                    	//LOG.info("Entra a INFOROMACION------ 200"+respuestaMail.getContenidoEmail().get(0).getRecipients().get(0).getEmail());
//                    }
//                    
//                    if(respuestaSW[0].contains("ERROR")) 
//                    {
//                    	LOG.info("Entra a EERRRR #");
//                    	RespuestaErrorMasivo respuestaError = mapper.readValue(respuestaSW[1], RespuestaErrorMasivo.class);
//                    	coopcreaRepository.setErrorEnvioEmail(objeto, "500",respuestaError.getDetails());
//                    }
//                    
//                    //LOG.info("Envio de correo Normal: "+respuestaSW[1]);
//            	}
//            	
//            	
//            }catch(Exception e) {
//            	e.printStackTrace();
//            }
//            
//            reenvioCorreoPorError();
//            
//        }
    }
    
    public String prepararJsonEmail(datosEmailContacto mail/*List<datosEmailContacto> batch*/) {
    	String jsonEnvio = "";
    	String respuestaMicro = "";
    	try {
    		//for(datosEmailContacto mail : batch )
    		//{
    			jsonEnvio = "{ "
        				+ "    \"headerEmail\":{ "
        				+ "        \"subject\": \"Notificación Preventiva de Pago\", "
        				+ "        \"from_email\": \"notificaciones@crea.fin.ec\", "
        				+ "        \"from_name\":\"COOPERATIVA CREA\", "
        				+ "        \"codigo_app_web\":99, "
        				+ "        \"recipients\":[ "
        				+ "            { "
        				+ "                \"email\":\""+mail.getDireccionCorreo()+"\" "
        				+ "            } "
        				+ "        ], "
        				+ "        \"attachments\":[ "        				
        				+ "        ] "
        				+ "    }, "
        				+ "    \"htmlEmail\":{ "
        				+ "        \"htmlPath\": \"/home/sendEmail/html/\", "
        				+ "        \"htmlName\":\"NotificacionNivelRiesgo.html\", "
        				+ "        \"htmlFields\":{ "
        				+ "            \"name\":\""+mail.getNombres()+"\", "
        				+ "            \"nrocredito\":\""+String.valueOf(mail.getNumeroCredito())+"\", "
        				+ "            \"total\":\""+mail.getTotal().toString()+"\", "
        				+ "            \"fechapago\":\""+mail.getFechaPago()+"\" "
        				+ "         } "
        				+ "    }    "
        				+ "}";
    			respuestaMicro = webcliente.postServices(urlMicroMS, jsonEnvio);
    		//}   		
    		
    	}catch(Exception e) {
    		respuestaMicro =  null;
    		e.printStackTrace();
    	}
    	
    	return respuestaMicro;
    }
    
    private String reenvioCorreoPorError() {
    	
    	return "";
    }
    
    /////////////////////////////////////////////////COBRANZAS//////////////////////////////////////////////////////
    
    public void campanasCobranzasSMS() {
    	preventivoSMS30();
    	preventivoSMS_15_29();
    	preventivoSMS_5_14();
    	vencidoSMS30();
    	vencidoSMS_15_29();
    	vencidoSMS_5_14();
    }
    
    public void campanasCobranzasMail() {
    	preventivoMail30();
    	preventivoMail_15_29();
    	preventivoMail_5_14();
    	vencidoMail30();
    	vencidoMail_15_29();
    	vencidoMail_5_14();
    }
    
    public void campanasSaldosSMSMail() {
    	saldosSMS();
    	saldosMail();
    }
    
    public void campanasTCSMS() {
    	vencidoTCSMS25();
    	vencidoTCSMS_15_24();
    	vencidoTCSMS_5_14();
    }
    
    public void campanasTCMail() {
    	vencidoTCMail25();
    	vencidoTCMail_15_24();
    	vencidoTCMail_5_14();
    }
    
    public void preventivoSMS30(){

        LocalDate fechaActual = LocalDate.now();
        //LocalDate fechaActual = LocalDate.parse("2023-06-20");
        LOG.info("Fecha actual envio preventivo 30: " + fechaActual);
        Date fechaSQL = Date.valueOf(fechaActual);
        DateTimeFormatter formateador = DateTimeFormatter.ofPattern("yyyy/MM/dd");
        String fechaFormateada = fechaActual.format(formateador);
        //Fechas para mandar en script de varios dias
        LocalDate fechaInicio3;
        LocalDate fechaInicio5;
        //Lista con los datos del reporte
        List<smsEnvio> smsList = null;
        secuenciaGerenal = coopcreaRepository.getSecuenciaGeneral();
        LOG.info("Envio con secuencia general: " + secuenciaGerenal);

        fechaInicio3 = fechaActual.plusDays(2);
        String fechaEnvio3 = fechaInicio3.format(formateador);
        LOG.info("Fecha3 que se va a mandar: " + fechaEnvio3);
        
        fechaInicio5 = fechaActual.plusDays(5);
        String fechaEnvio5 = fechaInicio5.format(formateador);
        LOG.info("Fecha5 que se va a mandar: " + fechaEnvio5);

        //Query para obtener los creditos
        smsList = coopcreaRepository.getCreditos30(fechaFormateada, fechaEnvio3, fechaEnvio5);
        LOG.info("# Registros: "+ smsList .size());

        coopcreaRepository.setGeneralSMS(2, fechaSQL,secuenciaGerenal,"Masivo Creditos "+ fechaFormateada, "0-3-5");

        int numPeticiones = 0;
        int batchSize = 20;
        List<smsEnvio> batch = new ArrayList<>(batchSize);

        for (smsEnvio sms : smsList) {
        	LOG.info("Texto: "+ sms.getTexto());
        	batch.add(sms);
            if (batch.size() == 20) {
                numPeticiones++;
                LOG.info("Se manda batch #"+numPeticiones);
                consumeSMSMasivos(batch); // Enviar el lote de SMS
                batch.clear();
            }
        }
        if (!batch.isEmpty()) {
            numPeticiones++;
            LOG.info("Se manda batch #"+numPeticiones);
            consumeSMSMasivos(batch); // Enviar el último lote de SMS restante
        }
    }
    
    public void preventivoSMS_15_29(){

        LocalDate fechaActual = LocalDate.now();
        //LocalDate fechaActual = LocalDate.parse("2023-06-20");
        LOG.info("Fecha actual envio preventivo 30: " + fechaActual);
        Date fechaSQL = Date.valueOf(fechaActual);
        DateTimeFormatter formateador = DateTimeFormatter.ofPattern("yyyy/MM/dd");
        String fechaFormateada = fechaActual.format(formateador);
        //Fechas para mandar en script de varios dias
        LocalDate fechaInicio3;
        LocalDate fechaInicio5;
        //Lista con los datos del reporte
        List<smsEnvio> smsList = null;
        secuenciaGerenal = coopcreaRepository.getSecuenciaGeneral();
        LOG.info("Envio con secuencia general: " + secuenciaGerenal);

        fechaInicio3 = fechaActual.plusDays(2);
        String fechaEnvio3 = fechaInicio3.format(formateador);
        LOG.info("Fecha3 que se va a mandar: " + fechaEnvio3);
        
        //Query para obtener los creditos
        //smsList = coopcreaRepository.getCreditos_15_29(fechaFormateada, fechaEnvio3);
        smsList = coopcreaRepository.getCreditos_15_29(fechaEnvio3);
        LOG.info("# Registros: "+ smsList .size());

        coopcreaRepository.setGeneralSMS(2, fechaSQL,secuenciaGerenal,"Masivo Creditos "+ fechaFormateada, "0-3");

        int numPeticiones = 0;
        int batchSize = 20;
        List<smsEnvio> batch = new ArrayList<>(batchSize);

        for (smsEnvio sms : smsList) {
        	LOG.info("Texto: "+ sms.getTexto());
        	batch.add(sms);
            if (batch.size() == 20) {
                numPeticiones++;
                LOG.info("Se manda batch #"+numPeticiones);
                consumeSMSMasivos(batch); // Enviar el lote de SMS
                batch.clear();
            }
        }
        if (!batch.isEmpty()) {
            numPeticiones++;
            LOG.info("Se manda batch #"+numPeticiones);
            consumeSMSMasivos(batch); // Enviar el último lote de SMS restante
        }
    }
    
    public void preventivoSMS_5_14(){

        LocalDate fechaActual = LocalDate.now();
        //LocalDate fechaActual = LocalDate.parse("2023-06-20");
        LOG.info("Fecha actual envio preventivo 30: " + fechaActual);
        Date fechaSQL = Date.valueOf(fechaActual);
        DateTimeFormatter formateador = DateTimeFormatter.ofPattern("yyyy/MM/dd");
        String fechaFormateada = fechaActual.format(formateador);
        //Fechas para mandar en script de varios dias
        LocalDate fechaInicio3;
        LocalDate fechaInicio5;
        //Lista con los datos del reporte
        List<smsEnvio> smsList = null;
        secuenciaGerenal = coopcreaRepository.getSecuenciaGeneral();
        LOG.info("Envio con secuencia general: " + secuenciaGerenal);

        fechaInicio3 = fechaActual.plusDays(2);
        String fechaEnvio3 = fechaInicio3.format(formateador);
        LOG.info("Fecha3 que se va a mandar: " + fechaEnvio3);
        
        fechaInicio5 = fechaActual.plusDays(5);
        String fechaEnvio5 = fechaInicio5.format(formateador);
        LOG.info("Fecha5 que se va a mandar: " + fechaEnvio5);

        //Query para obtener los creditos
        smsList = coopcreaRepository.getCreditos_5_14(fechaEnvio3);
        LOG.info("# Registros: "+ smsList .size());

        coopcreaRepository.setGeneralSMS(2, fechaSQL,secuenciaGerenal,"Masivo Creditos "+ fechaFormateada, "0-3-5");

        int numPeticiones = 0;
        int batchSize = 20;
        List<smsEnvio> batch = new ArrayList<>(batchSize);

        for (smsEnvio sms : smsList) {
        	LOG.info("Texto: "+ sms.getTexto());
        	batch.add(sms);
            if (batch.size() == 20) {
                numPeticiones++;
                LOG.info("Se manda batch #"+numPeticiones);
                consumeSMSMasivos(batch); // Enviar el lote de SMS
                batch.clear();
            }
        }
        if (!batch.isEmpty()) {
            numPeticiones++;
            LOG.info("Se manda batch #"+numPeticiones);
            consumeSMSMasivos(batch); // Enviar el último lote de SMS restante
        }
    }
    
    public void vencidoSMS30(){

        LocalDate fechaActual = LocalDate.now();
        //LocalDate fechaActual = LocalDate.parse("2023-06-20");
        LOG.info("Fecha actual envio preventivo 30: " + fechaActual);
        Date fechaSQL = Date.valueOf(fechaActual);
        DateTimeFormatter formateador = DateTimeFormatter.ofPattern("yyyy/MM/dd");
        String fechaFormateada = fechaActual.format(formateador);
        //Fechas para mandar en script de varios dias
        //Lista con los datos del reporte
        List<smsEnvio> smsList = null;
        secuenciaGerenal = coopcreaRepository.getSecuenciaGeneral();
        LOG.info("Envio con secuencia general: " + secuenciaGerenal);


        //Query para obtener los creditos
        smsList = coopcreaRepository.getCreditos30Ven();
        LOG.info("# Registros: "+ smsList .size());

        coopcreaRepository.setGeneralSMS(2, fechaSQL,secuenciaGerenal,"Masivo Creditos "+ fechaFormateada, "todos");

        int numPeticiones = 0;
        int batchSize = 20;
        List<smsEnvio> batch = new ArrayList<>(batchSize);

        for (smsEnvio sms : smsList) {
        	LOG.info("Texto: "+ sms.getTexto());
        	batch.add(sms);
            if (batch.size() == 20) {
                numPeticiones++;
                LOG.info("Se manda batch #"+numPeticiones);
                consumeSMSMasivos(batch); // Enviar el lote de SMS
                batch.clear();
            }
        }
        if (!batch.isEmpty()) {
            numPeticiones++;
            LOG.info("Se manda batch #"+numPeticiones);
            consumeSMSMasivos(batch); // Enviar el último lote de SMS restante
        }
    }
    
    public void vencidoSMS_15_29(){

        LocalDate fechaActual = LocalDate.now();
        //LocalDate fechaActual = LocalDate.parse("2023-06-20");
        LOG.info("Fecha actual envio preventivo 30: " + fechaActual);
        
        // Determinar el día de la semana actual
        DayOfWeek diaSemanaActual = fechaActual.getDayOfWeek();
        LOG.info("Día de la semana: " + diaSemanaActual);
        if (diaSemanaActual.toString().compareTo("TUESDAY") == 0 || diaSemanaActual.toString().compareTo("THURSDAY") == 0 || diaSemanaActual.toString().compareTo("SATURDAY") == 0) {
        
	        Date fechaSQL = Date.valueOf(fechaActual);
	        DateTimeFormatter formateador = DateTimeFormatter.ofPattern("yyyy/MM/dd");
	        String fechaFormateada = fechaActual.format(formateador);
	
	        //Lista con los datos del reporte
	        List<smsEnvio> smsList = null;
	        secuenciaGerenal = coopcreaRepository.getSecuenciaGeneral();
	        LOG.info("Envio con secuencia general: " + secuenciaGerenal);
	
	
	        //Query para obtener los creditos
	        smsList = coopcreaRepository.getCreditos_15_29_Ven();
	        LOG.info("# Registros: "+ smsList .size());
	
	        coopcreaRepository.setGeneralSMS(2, fechaSQL,secuenciaGerenal,"Masivo Creditos "+ fechaFormateada, "0-3-5");
	
	        int numPeticiones = 0;
	        int batchSize = 20;
	        List<smsEnvio> batch = new ArrayList<>(batchSize);
	
	        for (smsEnvio sms : smsList) {
	        	LOG.info("Texto: "+ sms.getTexto());
	        	LOG.info("Celular: "+ sms.getCelular());
	        	batch.add(sms);
	            if (batch.size() == 20) {
	                numPeticiones++;
	                LOG.info("Se manda batch #"+numPeticiones);
	                consumeSMSMasivos(batch); // Enviar el lote de SMS
	                batch.clear();
	            }
	        }
	        if (!batch.isEmpty()) {
	            numPeticiones++;
	            LOG.info("Se manda batch #"+numPeticiones);
	            consumeSMSMasivos(batch); // Enviar el último lote de SMS restante
	        }
        }
    }
    
    public void vencidoSMS_5_14(){

        LocalDate fechaActual = LocalDate.now();
        //LocalDate fechaActual = LocalDate.parse("2023-06-20");
        LOG.info("Fecha actual envio preventivo 30: " + fechaActual);
        
        // Determinar el día de la semana actual
        DayOfWeek diaSemanaActual = fechaActual.getDayOfWeek();
        LOG.info("Día de la semana: " + diaSemanaActual);
        if (diaSemanaActual.toString().compareTo("WEDNESDAY") == 0 || diaSemanaActual.toString().compareTo("SATURDAY") == 0) {
        	
	        Date fechaSQL = Date.valueOf(fechaActual);
	        DateTimeFormatter formateador = DateTimeFormatter.ofPattern("yyyy/MM/dd");
	        String fechaFormateada = fechaActual.format(formateador);
	        
	        //Lista con los datos del reporte
	        List<smsEnvio> smsList = null;
	        secuenciaGerenal = coopcreaRepository.getSecuenciaGeneral();
	        LOG.info("Envio con secuencia general: " + secuenciaGerenal);
	
	        
	
	        //Query para obtener los creditos
	        smsList = coopcreaRepository.getCreditos_5_14_Ven();
	        LOG.info("# Registros: "+ smsList .size());
	
	        coopcreaRepository.setGeneralSMS(2, fechaSQL,secuenciaGerenal,"Masivo Creditos "+ fechaFormateada, "0-3-5");
	
	        int numPeticiones = 0;
	        int batchSize = 20;
	        List<smsEnvio> batch = new ArrayList<>(batchSize);
	
	        for (smsEnvio sms : smsList) {
	        	LOG.info("Texto: "+ sms.getTexto());
	        	batch.add(sms);
	            if (batch.size() == 20) {
	                numPeticiones++;
	                LOG.info("Se manda batch #"+numPeticiones);
	                consumeSMSMasivos(batch); // Enviar el lote de SMS
	                batch.clear();
	            }
	        }
	        if (!batch.isEmpty()) {
	            numPeticiones++;
	            LOG.info("Se manda batch #"+numPeticiones);
	            consumeSMSMasivos(batch); // Enviar el último lote de SMS restante
	        }
        }
    }
    
    public void preventivoMail30(){
    	LocalDate fechaActual = LocalDate.now();
        webcliente = new WebClient();

        LOG.info("Fecha actual para realizar envio: " + fechaActual);
        Date fechaSQL = Date.valueOf(fechaActual);

        DateTimeFormatter formateador = DateTimeFormatter.ofPattern("yyyy/MM/dd");
        String fechaFormateada = fechaActual.format(formateador);

      //Fechas para mandar en script de varios dias
        LocalDate fechaInicio7;
        LocalDate fechaInicio4;
        LocalDate fechaInicio2;

        fechaInicio7 = fechaActual.plusDays(7);
        String fechaEnvio7 = fechaInicio7.format(formateador);
        LOG.info("Fecha7 que se va a mandar: " + fechaEnvio7);
        
        fechaInicio4 = fechaActual.plusDays(4);
        String fechaEnvio4 = fechaInicio4.format(formateador);
        LOG.info("Fecha4 que se va a mandar: " + fechaEnvio4);
        
        fechaInicio2 = fechaActual.plusDays(2);
        String fechaEnvio2 = fechaInicio2.format(formateador);
        LOG.info("Fecha2 que se va a mandar: " + fechaEnvio2);
        
        //Lista con los datos del reporte de 72 horas
        List<datosEmailContacto> mailList = new ArrayList<>();

        //No es fin de semana ni feriado
        int enviomas = coopcreaRepository.getFechaUltimaLaboral(fechaFormateada);

        secuenciaGerenal = coopcreaRepository.getSecuenciaGeneralEmail();
        LOG.info("Envio con secuencia general: " + secuenciaGerenal);

        ///////////////////Query para obtener los creditos
        mailList  = coopcreaRepository.getCreditosMail30(fechaEnvio7, fechaEnvio4, fechaEnvio2);
        LOG.info("size de mailList: " + mailList.size());

        coopcreaRepository.setGeneralEmail(2, fechaSQL,secuenciaGerenal,"Masivo Creditos Correo"+ fechaFormateada, "7-4-2");
        
        int batchSize = 20;
        
        LOG.info("**** size de smsListFinal: " + mailList.size());
        List<datosEmailContacto> batch = new ArrayList<>(batchSize);
        String [] respuestaSW = null;
        ObjectMapper mapper = new ObjectMapper();
        
        try {
        	for (datosEmailContacto objeto : mailList) {
        		
        		LOG.info("NUMERO_CREDITO: "+objeto.getNumeroCredito());
        		LOG.info("CORREO: "+objeto.getDireccionCorreo());
        		LOG.info("NOMBRES: "+objeto.getNombres());
        		objeto.setTipoCredito("PRE");
        		objeto.setTiempohoras(30);
        		
        		respuestaSW = prepararJsonEmailPrev(objeto).split("-----");
            	
            	LOG.info("DETALLE DE respuestaSW: "+respuestaSW[0]+"Body: "+respuestaSW[1]);
            	
            	if(respuestaSW[0].contains("500") || respuestaSW[0].contains("ERROR")) 
                {
                	LOG.info("Entra a EEEEERRRRORRRR 500 #");
                	RespuestaErrorMasivo respuestaError = mapper.readValue(respuestaSW[1], RespuestaErrorMasivo.class);
                	coopcreaRepository.setErrorEnvioEmail(objeto, "500",respuestaError.getDetails());            	                	
                }
            	
            	if(respuestaSW[0].contains("200")) 
                {
            		if (respuestaSW[1].length()<200) {
            			LOG.info("Entra a INFO 200 CON MENSAJES");
                    	RespuestaMailMasivo respuestaMail = mapper.readValue(respuestaSW[1], RespuestaMailMasivo.class);
                    	
                    	System.out.println("********RespEmail: " + respuestaMail.getRespEmail());
                    	for(ContenidoEmail contEmail : respuestaMail.getContenidoEmail()) { 
                    		coopcreaRepository.setErrorEnvioEmail(objeto, "200", contEmail.getError()!=null ?contEmail.getError() : "");
                    	}
            		}else {
                    	LOG.info("Entra a INFO 200 SIN MENSAJES");
                    	coopcreaRepository.setErrorEnvioEmail(objeto, "200", "");
                    }                    	           	                	
                }
        	}
        	
        	
        }catch(Exception e) {
        	e.printStackTrace();
        }
    }
    
    public void preventivoMail_15_29(){
    	LocalDate fechaActual = LocalDate.now();
        webcliente = new WebClient();

        LOG.info("Fecha actual para realizar envio: " + fechaActual);
        Date fechaSQL = Date.valueOf(fechaActual);

        DateTimeFormatter formateador = DateTimeFormatter.ofPattern("yyyy/MM/dd");
        String fechaFormateada = fechaActual.format(formateador);

      //Fechas para mandar en script de varios dias
        
        LocalDate fechaInicio4;
        
        fechaInicio4 = fechaActual.plusDays(3);
        String fechaEnvio4 = fechaInicio4.format(formateador);
        LOG.info("Fecha4 que se va a mandar: " + fechaEnvio4);
        
        
        //Lista con los datos del reporte de 72 horas
        List<datosEmailContacto> mailList = new ArrayList<>();

        //No es fin de semana ni feriado
        int enviomas = coopcreaRepository.getFechaUltimaLaboral(fechaFormateada);

        secuenciaGerenal = coopcreaRepository.getSecuenciaGeneralEmail();
        LOG.info("Envio con secuencia general: " + secuenciaGerenal);

        //Query para obtener los creditos
        mailList  = coopcreaRepository.getCreditosMail_15_29(fechaEnvio4);
        LOG.info("size de mailList: " + mailList.size());

        coopcreaRepository.setGeneralEmail(2, fechaSQL,secuenciaGerenal,"Masivo Creditos Correo"+ fechaFormateada, "7-4-2");
        
        int batchSize = 20;
        
        LOG.info("**** size de smsListFinal: " + mailList.size());
        List<datosEmailContacto> batch = new ArrayList<>(batchSize);
        String [] respuestaSW = null;
        ObjectMapper mapper = new ObjectMapper();
        
        try {
        	for (datosEmailContacto objeto : mailList) {
        		
        		LOG.info("NUMERO_CREDITO: "+objeto.getNumeroCredito());
        		LOG.info("CORREO: "+objeto.getDireccionCorreo());
        		LOG.info("NOMBRES: "+objeto.getNombres());
        		objeto.setTipoCredito("PRE");
        		objeto.setTiempohoras(15);
        		
        		respuestaSW = prepararJsonEmailPrev(objeto).split("-----");
            	
            	LOG.info("DETALLE DE respuestaSW: "+respuestaSW[0]+"Body: "+respuestaSW[1]);
            	
            	if(respuestaSW[0].contains("500") || respuestaSW[0].contains("ERROR")) 
                {
                	LOG.info("Entra a EEEEERRRRORRRR 500 #");
                	RespuestaErrorMasivo respuestaError = mapper.readValue(respuestaSW[1], RespuestaErrorMasivo.class);
                	coopcreaRepository.setErrorEnvioEmail(objeto, "500",respuestaError.getDetails());            	                	
                }
            	
            	if(respuestaSW[0].contains("200")) 
                {
            		if (respuestaSW[1].length()<200) {
            			LOG.info("Entra a INFO 200 CON MENSAJES");
                    	RespuestaMailMasivo respuestaMail = mapper.readValue(respuestaSW[1], RespuestaMailMasivo.class);
                    	
                    	System.out.println("********RespEmail: " + respuestaMail.getRespEmail());
                    	for(ContenidoEmail contEmail : respuestaMail.getContenidoEmail()) { 
                    		coopcreaRepository.setErrorEnvioEmail(objeto, "200", contEmail.getError()!=null ?contEmail.getError() : "");
                    	}
            		}else {
                    	LOG.info("Entra a INFO 200 SIN MENSAJES");
                    	coopcreaRepository.setErrorEnvioEmail(objeto, "200", "");
                    }                    	           	                	
                }
        	}
        	
        	
        }catch(Exception e) {
        	e.printStackTrace();
        }
    }
    
    public void preventivoMail_5_14(){
    	LocalDate fechaActual = LocalDate.now();
        webcliente = new WebClient();

        LOG.info("Fecha actual para realizar envio: " + fechaActual);
        Date fechaSQL = Date.valueOf(fechaActual);

        DateTimeFormatter formateador = DateTimeFormatter.ofPattern("yyyy/MM/dd");
        String fechaFormateada = fechaActual.format(formateador);

      //Fechas para mandar en script de varios dias
        LocalDate fechaInicio1;

        fechaInicio1 = fechaActual.plusDays(1);
        String fechaEnvio1 = fechaInicio1.format(formateador);
        LOG.info("Fecha1 que se va a mandar: " + fechaEnvio1);
        
        //Lista con los datos del reporte de 72 horas
        List<datosEmailContacto> mailList = new ArrayList<>();

        secuenciaGerenal = coopcreaRepository.getSecuenciaGeneralEmail();
        LOG.info("Envio con secuencia general: " + secuenciaGerenal);

        ///////////////Query para obtener los creditos
        mailList  = coopcreaRepository.getCreditosMail_5_14(fechaEnvio1);
        LOG.info("size de mailList: " + mailList.size());

        coopcreaRepository.setGeneralEmail(2, fechaSQL,secuenciaGerenal,"Masivo Creditos Correo"+ fechaFormateada, "7-4-2");
        
        int batchSize = 20;
        
        LOG.info("**** size de smsListFinal: " + mailList.size());
        List<datosEmailContacto> batch = new ArrayList<>(batchSize);
        String [] respuestaSW = null;
        ObjectMapper mapper = new ObjectMapper();
        
        try {
        	for (datosEmailContacto objeto : mailList) {
        		
        		LOG.info("NUMERO_CREDITO: "+objeto.getNumeroCredito());
        		LOG.info("CORREO: "+objeto.getDireccionCorreo());
        		LOG.info("NOMBRES: "+objeto.getNombres());
        		objeto.setTipoCredito("PRE");
        		objeto.setTiempohoras(5);
        		
        		respuestaSW = prepararJsonEmailPrev(objeto).split("-----");
            	
            	LOG.info("DETALLE DE respuestaSW: "+respuestaSW[0]+"Body: "+respuestaSW[1]);
            	
            	if(respuestaSW[0].contains("500") || respuestaSW[0].contains("ERROR")) 
                {
                	LOG.info("Entra a EEEEERRRRORRRR 500 #");
                	RespuestaErrorMasivo respuestaError = mapper.readValue(respuestaSW[1], RespuestaErrorMasivo.class);
                	coopcreaRepository.setErrorEnvioEmail(objeto, "500",respuestaError.getDetails());            	                	
                }
            	
            	if(respuestaSW[0].contains("200")) 
                {
            		if (respuestaSW[1].length()<200) {
            			LOG.info("Entra a INFO 200 CON MENSAJES");
                    	RespuestaMailMasivo respuestaMail = mapper.readValue(respuestaSW[1], RespuestaMailMasivo.class);
                    	
                    	System.out.println("********RespEmail: " + respuestaMail.getRespEmail());
                    	for(ContenidoEmail contEmail : respuestaMail.getContenidoEmail()) { 
                    		coopcreaRepository.setErrorEnvioEmail(objeto, "200", contEmail.getError()!=null ?contEmail.getError() : "");
                    	}
            		}else {
                    	LOG.info("Entra a INFO 200 SIN MENSAJES");
                    	coopcreaRepository.setErrorEnvioEmail(objeto, "200", "");
                    }                    	           	                	
                }
        	}
        	
        	
        }catch(Exception e) {
        	e.printStackTrace();
        }
    }
    
    public void vencidoMail30(){
    	LocalDate fechaActual = LocalDate.now();
        webcliente = new WebClient();

        LOG.info("Fecha actual para realizar envio: " + fechaActual);
        Date fechaSQL = Date.valueOf(fechaActual);

        DateTimeFormatter formateador = DateTimeFormatter.ofPattern("yyyy/MM/dd");
        String fechaFormateada = fechaActual.format(formateador);

        //Lista con los datos del reporte de 72 horas
        List<datosEmailContacto> mailList = new ArrayList<>();

        secuenciaGerenal = coopcreaRepository.getSecuenciaGeneralEmail();
        LOG.info("Envio con secuencia general: " + secuenciaGerenal);

        //Query para obtener los creditos
        mailList  = coopcreaRepository.getCreditosMail30Ven();
        LOG.info("size de mailList: " + mailList.size());

        coopcreaRepository.setGeneralEmail(2, fechaSQL,secuenciaGerenal,"Masivo Creditos Correo"+ fechaFormateada, "7-4-2");
        
        int batchSize = 20;
        
        LOG.info("**** size de smsListFinal: " + mailList.size());
        List<datosEmailContacto> batch = new ArrayList<>(batchSize);
        String [] respuestaSW = null;
        ObjectMapper mapper = new ObjectMapper();
        
        try {
        	for (datosEmailContacto objeto : mailList) {
        		
        		LOG.info("NUMERO_CREDITO: "+objeto.getNumeroCredito());
        		LOG.info("CORREO: "+objeto.getDireccionCorreo());
        		LOG.info("NOMBRES: "+objeto.getNombres());
        		objeto.setTipoCredito("VEN");
        		objeto.setTiempohoras(30);
        		
        		respuestaSW = prepararJsonEmailPrev(objeto).split("-----");
            	
            	LOG.info("DETALLE DE respuestaSW: "+respuestaSW[0]+"Body: "+respuestaSW[1]);
            	
            	if(respuestaSW[0].contains("500") || respuestaSW[0].contains("ERROR")) 
                {
                	LOG.info("Entra a EEEEERRRRORRRR 500 #");
                	RespuestaErrorMasivo respuestaError = mapper.readValue(respuestaSW[1], RespuestaErrorMasivo.class);
                	coopcreaRepository.setErrorEnvioEmail(objeto, "500",respuestaError.getDetails());            	                	
                }
            	
            	if(respuestaSW[0].contains("200")) 
                {
            		if (respuestaSW[1].length()<200) {
            			LOG.info("Entra a INFO 200 CON MENSAJES");
                    	RespuestaMailMasivo respuestaMail = mapper.readValue(respuestaSW[1], RespuestaMailMasivo.class);
                    	
                    	System.out.println("********RespEmail: " + respuestaMail.getRespEmail());
                    	for(ContenidoEmail contEmail : respuestaMail.getContenidoEmail()) { 
                    		coopcreaRepository.setErrorEnvioEmail(objeto, "200", contEmail.getError()!=null ?contEmail.getError() : "");
                    	}
            		}else {
                    	LOG.info("Entra a INFO 200 SIN MENSAJES");
                    	coopcreaRepository.setErrorEnvioEmail(objeto, "200", "");
                    }                    	           	                	
                }
        	}
        	
        	
        }catch(Exception e) {
        	e.printStackTrace();
        }
    }
    
    public void vencidoMail_15_29(){
    	LocalDate fechaActual = LocalDate.now();
        webcliente = new WebClient();

        LOG.info("Fecha actual para realizar envio: " + fechaActual);
        Date fechaSQL = Date.valueOf(fechaActual);

        DateTimeFormatter formateador = DateTimeFormatter.ofPattern("yyyy/MM/dd");
        String fechaFormateada = fechaActual.format(formateador);

        // Determinar el día de la semana actual
        DayOfWeek diaSemanaActual = fechaActual.getDayOfWeek();
        LOG.info("Día de la semana: " + diaSemanaActual);
        if (diaSemanaActual.toString().compareTo("MONDAY") == 0 || diaSemanaActual.toString().compareTo("FRIDAY") == 0) {
        
	        List<datosEmailContacto> mailList = new ArrayList<>();
	
	        //No es fin de semana ni feriado
	        int enviomas = coopcreaRepository.getFechaUltimaLaboral(fechaFormateada);
	
	        secuenciaGerenal = coopcreaRepository.getSecuenciaGeneralEmail();
	        LOG.info("Envio con secuencia general: " + secuenciaGerenal);
	
	        //////////Query para obtener los creditos
	        mailList  = coopcreaRepository.getCreditosMail_15_29_Ven();
	        LOG.info("size de mailList: " + mailList.size());
	
	        coopcreaRepository.setGeneralEmail(2, fechaSQL,secuenciaGerenal,"Masivo Creditos Correo"+ fechaFormateada, "7-4-2");
	        
	        int batchSize = 20;
	        
	        LOG.info("**** size de smsListFinal: " + mailList.size());
	        List<datosEmailContacto> batch = new ArrayList<>(batchSize);
	        String [] respuestaSW = null;
	        ObjectMapper mapper = new ObjectMapper();
	        
	        try {
	        	for (datosEmailContacto objeto : mailList) {
	        		
	        		LOG.info("NUMERO_CREDITO: "+objeto.getNumeroCredito());
	        		LOG.info("CORREO: "+objeto.getDireccionCorreo());
	        		LOG.info("NOMBRES: "+objeto.getNombres());
	        		objeto.setTipoCredito("VEN");
	        		objeto.setTiempohoras(15);
	        		
	        		respuestaSW = prepararJsonEmailPrev(objeto).split("-----");
	            	
	            	LOG.info("DETALLE DE respuestaSW: "+respuestaSW[0]+"Body: "+respuestaSW[1]);
	            	
	            	if(respuestaSW[0].contains("500") || respuestaSW[0].contains("ERROR")) 
	                {
	                	LOG.info("Entra a EEEEERRRRORRRR 500 #");
	                	RespuestaErrorMasivo respuestaError = mapper.readValue(respuestaSW[1], RespuestaErrorMasivo.class);
	                	coopcreaRepository.setErrorEnvioEmail(objeto, "500",respuestaError.getDetails());            	                	
	                }
	            	
	            	if(respuestaSW[0].contains("200")) 
	                {
	            		if (respuestaSW[1].length()<200) {
	            			LOG.info("Entra a INFO 200 CON MENSAJES");
	                    	RespuestaMailMasivo respuestaMail = mapper.readValue(respuestaSW[1], RespuestaMailMasivo.class);
	                    	
	                    	System.out.println("********RespEmail: " + respuestaMail.getRespEmail());
	                    	for(ContenidoEmail contEmail : respuestaMail.getContenidoEmail()) { 
	                    		coopcreaRepository.setErrorEnvioEmail(objeto, "200", contEmail.getError()!=null ?contEmail.getError() : "");
	                    	}
	            		}else {
	                    	LOG.info("Entra a INFO 200 SIN MENSAJES");
	                    	coopcreaRepository.setErrorEnvioEmail(objeto, "200", "");
	                    }                    	           	                	
	                }
	        	}
	        	
	        	
	        }catch(Exception e) {
	        	e.printStackTrace();
	        }
        }
    }
    
    public void vencidoMail_5_14(){
    	LocalDate fechaActual = LocalDate.now();
        webcliente = new WebClient();

        LOG.info("Fecha actual para realizar envio: " + fechaActual);
        Date fechaSQL = Date.valueOf(fechaActual);

        DateTimeFormatter formateador = DateTimeFormatter.ofPattern("yyyy/MM/dd");
        String fechaFormateada = fechaActual.format(formateador);

        // Determinar el día de la semana actual
        DayOfWeek diaSemanaActual = fechaActual.getDayOfWeek();
        LOG.info("Día de la semana: " + diaSemanaActual);
        if (diaSemanaActual.toString().compareTo("MONDAY") == 0) {
        	
	        //Lista con los datos del reporte de 72 horas
	        List<datosEmailContacto> mailList = new ArrayList<>();
	
	        //No es fin de semana ni feriado
	        int enviomas = coopcreaRepository.getFechaUltimaLaboral(fechaFormateada);
	
	        secuenciaGerenal = coopcreaRepository.getSecuenciaGeneralEmail();
	        LOG.info("Envio con secuencia general: " + secuenciaGerenal);
	
	        ////////Query para obtener los creditos
	        mailList  = coopcreaRepository.getCreditosMail_5_14_Ven();
	        LOG.info("size de mailList: " + mailList.size());
	
	        coopcreaRepository.setGeneralEmail(2, fechaSQL,secuenciaGerenal,"Masivo Creditos Correo"+ fechaFormateada, "7-4-2");
	        
	        int batchSize = 20;
	        
	        LOG.info("**** size de smsListFinal: " + mailList.size());
	        List<datosEmailContacto> batch = new ArrayList<>(batchSize);
	        String [] respuestaSW = null;
	        ObjectMapper mapper = new ObjectMapper();
	        
	        try {
	        	for (datosEmailContacto objeto : mailList) {
	        		
	        		LOG.info("NUMERO_CREDITO: "+objeto.getNumeroCredito());
	        		LOG.info("CORREO: "+objeto.getDireccionCorreo());
	        		LOG.info("NOMBRES: "+objeto.getNombres());
	        		objeto.setTipoCredito("VEN");
	        		objeto.setTiempohoras(5);
	        		
	        		respuestaSW = prepararJsonEmailPrev(objeto).split("-----");
	            	
	            	LOG.info("DETALLE DE respuestaSW: "+respuestaSW[0]+"Body: "+respuestaSW[1]);
	            	
	            	if(respuestaSW[0].contains("500") || respuestaSW[0].contains("ERROR")) 
	                {
	                	LOG.info("Entra a EEEEERRRRORRRR 500 #");
	                	RespuestaErrorMasivo respuestaError = mapper.readValue(respuestaSW[1], RespuestaErrorMasivo.class);
	                	coopcreaRepository.setErrorEnvioEmail(objeto, "500",respuestaError.getDetails());            	                	
	                }
	            	
	            	if(respuestaSW[0].contains("200")) 
	                {
	            		if (respuestaSW[1].length()<200) {
	            			LOG.info("Entra a INFO 200 CON MENSAJES");
	                    	RespuestaMailMasivo respuestaMail = mapper.readValue(respuestaSW[1], RespuestaMailMasivo.class);
	                    	
	                    	System.out.println("********RespEmail: " + respuestaMail.getRespEmail());
	                    	for(ContenidoEmail contEmail : respuestaMail.getContenidoEmail()) { 
	                    		coopcreaRepository.setErrorEnvioEmail(objeto, "200", contEmail.getError()!=null ?contEmail.getError() : "");
	                    	}
	            		}else {
	                    	LOG.info("Entra a INFO 200 SIN MENSAJES");
	                    	coopcreaRepository.setErrorEnvioEmail(objeto, "200", "");
	                    }                    	           	                	
	                }
	        	}
	        	
	        	
	        }catch(Exception e) {
	        	e.printStackTrace();
	        }
        }
	}
    
    public String prepararJsonEmailPrev(datosEmailContacto mail) {
    	String jsonEnvio = "";
    	String respuestaMicro = "";
    	try {
			jsonEnvio = "{ "
    				+ "    \"headerEmail\":{ "
    				+ "        \"subject\": \"Notificación Preventiva de Pago\", "
    				+ "        \"from_email\": \"notificaciones@crea.fin.ec\", "
    				+ "        \"from_name\":\"COOPERATIVA CREA\", "
    				+ "        \"codigo_app_web\":99, "
    				+ "        \"recipients\":[ "
    				+ "            { "
    				+ "                \"email\":\""+mail.getDireccionCorreo()+"\" "
    				+ "            } "
    				+ "        ], "
    				+ "        \"attachments\":[ "        				
    				+ "        ] "
    				+ "    }, "
    				+ "    \"htmlEmail\":{ "
    				+ "        \"htmlPath\": \"/home/sendEmail/html/\", "
    				+ "        \"htmlName\":\"NotificacionPrev.html\", "
    				+ "        \"htmlFields\":{ "
    				+ "            \"name\":\""+mail.getNombres()+"\", "
    				+ "            \"total\":\""+mail.getTotal().toString()+"\", "
    				+ "            \"fechapago\":\""+mail.getFechaPago()+"\" "
    				+ "         } "
    				+ "    }    "
    				+ "}";
			respuestaMicro = webcliente.postServices(urlMicroMS, jsonEnvio);
    	}catch(Exception e) {
    		respuestaMicro =  null;
    		e.printStackTrace();
    	}
    	
    	return respuestaMicro;
    }
    
    public String prepararJsonEmailVenc(datosEmailContacto mail) {
    	String jsonEnvio = "";
    	String respuestaMicro = "";
    	try {
			jsonEnvio = "{ "
    				+ "    \"headerEmail\":{ "
    				+ "        \"subject\": \"Notificación Vencimiento} de Pago\", "
    				+ "        \"from_email\": \"notificaciones@crea.fin.ec\", "
    				+ "        \"from_name\":\"COOPERATIVA CREA\", "
    				+ "        \"codigo_app_web\":99, "
    				+ "        \"recipients\":[ "
    				+ "            { "
    				+ "                \"email\":\""+mail.getDireccionCorreo()+"\" "
    				+ "            } "
    				+ "        ], "
    				+ "        \"attachments\":[ "        				
    				+ "        ] "
    				+ "    }, "
    				+ "    \"htmlEmail\":{ "
    				+ "        \"htmlPath\": \"/home/sendEmail/html/\", "
    				+ "        \"htmlName\":\"NotificacionVenc.html\", "
    				+ "        \"htmlFields\":{ "
    				+ "            \"name\":\""+mail.getNombres()+"\", "
    				+ "            \"total\":\""+mail.getTotal().toString()+"\", "
    				+ "            \"fechapago\":\""+mail.getFechaPago()+"\" "
    				+ "         } "
    				+ "    }    "
    				+ "}";
			respuestaMicro = webcliente.postServices(urlMicroMS, jsonEnvio);
    	}catch(Exception e) {
    		respuestaMicro =  null;
    		e.printStackTrace();
    	}
    	
    	return respuestaMicro;
    }
    
    public String prepararJsonTCEmailPrev(datosEmailContacto mail) {
    	String jsonEnvio = "";
    	String respuestaMicro = "";
    	try {
			jsonEnvio = "{ "
    				+ "    \"headerEmail\":{ "
    				+ "        \"subject\": \"Notificación Preventiva de Pago\", "
    				+ "        \"from_email\": \"notificaciones@crea.fin.ec\", "
    				+ "        \"from_name\":\"COOPERATIVA CREA\", "
    				+ "        \"codigo_app_web\":99, "
    				+ "        \"recipients\":[ "
    				+ "            { "
    				+ "                \"email\":\""+mail.getDireccionCorreo()+"\" "
    				+ "            } "
    				+ "        ], "
    				+ "        \"attachments\":[ "        				
    				+ "        ] "
    				+ "    }, "
    				+ "    \"htmlEmail\":{ "
    				+ "        \"htmlPath\": \"/home/sendEmail/html/\", "
    				+ "        \"htmlName\":\"NotificacionTCPrev.html\", "
    				+ "        \"htmlFields\":{ "
    				+ "            \"name\":\""+mail.getNombres()+"\", "
    				+ "            \"total\":\""+mail.getTotal().toString()+"\", "
    				+ "            \"fechapago\":\""+mail.getFechaPago()+"\" "
    				+ "         } "
    				+ "    }    "
    				+ "}";
			respuestaMicro = webcliente.postServices(urlMicroMS, jsonEnvio);
    	}catch(Exception e) {
    		respuestaMicro =  null;
    		e.printStackTrace();
    	}
    	
    	return respuestaMicro;
    }
    
    public String prepararJsonTCEmailVenc(datosEmailContacto mail) {
    	String jsonEnvio = "";
    	String respuestaMicro = "";
    	try {
			jsonEnvio = "{ "
    				+ "    \"headerEmail\":{ "
    				+ "        \"subject\": \"Notificación Vencimiento de Pago\", "
    				+ "        \"from_email\": \"notificaciones@crea.fin.ec\", "
    				+ "        \"from_name\":\"COOPERATIVA CREA\", "
    				+ "        \"codigo_app_web\":99, "
    				+ "        \"recipients\":[ "
    				+ "            { "
    				+ "                \"email\":\""+mail.getDireccionCorreo()+"\" "
    				+ "            } "
    				+ "        ], "
    				+ "        \"attachments\":[ "        				
    				+ "        ] "
    				+ "    }, "
    				+ "    \"htmlEmail\":{ "
    				+ "        \"htmlPath\": \"/home/sendEmail/html/\", "
    				+ "        \"htmlName\":\"NotificacionTCVenc.html\", "
    				+ "        \"htmlFields\":{ "
    				+ "            \"name\":\""+mail.getNombres()+"\", "
    				+ "            \"total\":\""+mail.getTotal().toString()+"\", "
    				+ "            \"fechapago\":\""+mail.getFechaPago()+"\" "
    				+ "         } "
    				+ "    }    "
    				+ "}";
			respuestaMicro = webcliente.postServices(urlMicroMS, jsonEnvio);
    	}catch(Exception e) {
    		respuestaMicro =  null;
    		e.printStackTrace();
    	}
    	
    	return respuestaMicro;
    }
    
    public void saldosSMS(){

    	 LocalDate fechaActual = LocalDate.now();
         LOG.info("Fecha actual Saldos: " + fechaActual);
         Date fechaSQL = Date.valueOf(fechaActual);
         DateTimeFormatter formateador = DateTimeFormatter.ofPattern("yyyy/MM/dd");
         String fechaFormateada = fechaActual.format(formateador);
        //Lista con los datos del reporte
        List<smsEnvio> smsList = null;
        secuenciaGerenal = coopcreaRepository.getSecuenciaGeneral();
        LOG.info("Envio con secuencia general: " + secuenciaGerenal);

        //Query para obtener los creditos
        smsList = coopcreaRepository.getSaldos();
        LOG.info("# Registros: "+ smsList .size());

        coopcreaRepository.setGeneralSMS(2, fechaSQL,secuenciaGerenal,"Masivo Creditos "+ fechaFormateada, "saldos");

        int numPeticiones = 0;
        int batchSize = 20;
        List<smsEnvio> batch = new ArrayList<>(batchSize);

        for (smsEnvio sms : smsList) {
        	LOG.info("Texto: "+ sms.getTexto());
        	batch.add(sms);
            if (batch.size() == 20) {
                numPeticiones++;
                LOG.info("Se manda batch #"+numPeticiones);
                consumeSMSMasivos(batch); // Enviar el lote de SMS
                batch.clear();
            }
        }
        if (!batch.isEmpty()) {
            numPeticiones++;
            LOG.info("Se manda batch #"+numPeticiones);
            consumeSMSMasivos(batch); // Enviar el último lote de SMS restante
        }
    }
    
    public void saldosMail(){
    	LocalDate fechaActual = LocalDate.now();
        webcliente = new WebClient();

        LOG.info("Fecha actual para realizar envio: " + fechaActual);
        Date fechaSQL = Date.valueOf(fechaActual);

        DateTimeFormatter formateador = DateTimeFormatter.ofPattern("yyyy/MM/dd");
        String fechaFormateada = fechaActual.format(formateador);

        // Determinar el día de la semana actual
        DayOfWeek diaSemanaActual = fechaActual.getDayOfWeek();
        LOG.info("Día de la semana: " + diaSemanaActual);
        if (diaSemanaActual.toString().compareTo("SUNDAY") != 0) {
        	
	        //Lista con los datos del reporte de 72 horas
	        List<datosEmailContacto> mailList = new ArrayList<>();
	
	        //No es fin de semana ni feriado
	        int enviomas = coopcreaRepository.getFechaUltimaLaboral(fechaFormateada);
	
	        secuenciaGerenal = coopcreaRepository.getSecuenciaGeneralEmail();
	        LOG.info("Envio con secuencia general: " + secuenciaGerenal);
	
	        ////////Query para obtener los creditos
	        mailList  = coopcreaRepository.getSaldosMail();
	        LOG.info("size de mailList: " + mailList.size());
	
	        coopcreaRepository.setGeneralEmail(2, fechaSQL,secuenciaGerenal,"Masivo Creditos Correo"+ fechaFormateada, "7-4-2");
	        
	        int batchSize = 20;
	        
	        LOG.info("**** size de smsListFinal: " + mailList.size());
	        List<datosEmailContacto> batch = new ArrayList<>(batchSize);
	        String [] respuestaSW = null;
	        ObjectMapper mapper = new ObjectMapper();
	        
	        try {
	        	for (datosEmailContacto objeto : mailList) {
	        		
	        		LOG.info("NUMERO_CREDITO: "+objeto.getNumeroCredito());
	        		LOG.info("CORREO: "+objeto.getDireccionCorreo());
	        		LOG.info("NOMBRES: "+objeto.getNombres());
	        		objeto.setTipoCredito("SAL");
	        		objeto.setTiempohoras(0);
	        		
	        		respuestaSW = prepararJsonEmailPrev(objeto).split("-----");
	            	
	            	LOG.info("DETALLE DE respuestaSW: "+respuestaSW[0]+"Body: "+respuestaSW[1]);
	            	
	            	if(respuestaSW[0].contains("500") || respuestaSW[0].contains("ERROR")) 
	                {
	                	LOG.info("Entra a EEEEERRRRORRRR 500 #");
	                	RespuestaErrorMasivo respuestaError = mapper.readValue(respuestaSW[1], RespuestaErrorMasivo.class);
	                	coopcreaRepository.setErrorEnvioEmail(objeto, "500",respuestaError.getDetails());            	                	
	                }
	            	
	            	if(respuestaSW[0].contains("200")) 
	                {
	            		if (respuestaSW[1].length()<200) {
	            			LOG.info("Entra a INFO 200 CON MENSAJES");
	                    	RespuestaMailMasivo respuestaMail = mapper.readValue(respuestaSW[1], RespuestaMailMasivo.class);
	                    	
	                    	System.out.println("********RespEmail: " + respuestaMail.getRespEmail());
	                    	for(ContenidoEmail contEmail : respuestaMail.getContenidoEmail()) { 
	                    		coopcreaRepository.setErrorEnvioEmail(objeto, "200", contEmail.getError()!=null ?contEmail.getError() : "");
	                    	}
	            		}else {
	                    	LOG.info("Entra a INFO 200 SIN MENSAJES");
	                    	coopcreaRepository.setErrorEnvioEmail(objeto, "200", "");
	                    }                    	           	                	
	                }
	        	}
	        	
	        	
	        }catch(Exception e) {
	        	e.printStackTrace();
	        }
        }
	}
    
    public void vencidoTCSMS25(){

        LocalDate fechaActual = LocalDate.now();
        LOG.info("Fecha actual envio vencido TC 25: " + fechaActual);
        Date fechaSQL = Date.valueOf(fechaActual);
        DateTimeFormatter formateador = DateTimeFormatter.ofPattern("yyyy/MM/dd");
        String fechaFormateada = fechaActual.format(formateador);
        //Fechas para mandar en script de varios dias
        //Lista con los datos del reporte
        List<smsEnvio> smsList = null;
        secuenciaGerenal = coopcreaRepository.getSecuenciaGeneral();
        LOG.info("Envio con secuencia general: " + secuenciaGerenal);

        //Query para obtener los creditos
        smsList = coopcreaRepository.getTC25Ven();
        LOG.info("# Registros: "+ smsList .size());

        coopcreaRepository.setGeneralSMS(5, fechaSQL,secuenciaGerenal,"Masivo TC"+ fechaFormateada, "TC25");

        int numPeticiones = 0;
        int batchSize = 20;
        List<smsEnvio> batch = new ArrayList<>(batchSize);

        for (smsEnvio sms : smsList) {
        	LOG.info("Texto: "+ sms.getTexto());
        	batch.add(sms);
            if (batch.size() == 20) {
                numPeticiones++;
                LOG.info("Se manda batch #"+numPeticiones);
                consumeSMSMasivos(batch); // Enviar el lote de SMS
                batch.clear();
            }
        }
        if (!batch.isEmpty()) {
            numPeticiones++;
            LOG.info("Se manda batch #"+numPeticiones);
            consumeSMSMasivos(batch); // Enviar el último lote de SMS restante
        }
    }
    
    public void vencidoTCSMS_15_24(){

        LocalDate fechaActual = LocalDate.now();
        //LocalDate fechaActual = LocalDate.parse("2023-06-20");
        LOG.info("Fecha actual TC envio vencido 15-24: " + fechaActual);
        
        // Determinar el día de la semana actual
        DayOfWeek diaSemanaActual = fechaActual.getDayOfWeek();
        LOG.info("Día de la semana: " + diaSemanaActual);
        if (diaSemanaActual.toString().compareTo("TUESDAY") == 0 || diaSemanaActual.toString().compareTo("THURSDAY") == 0 || diaSemanaActual.toString().compareTo("SATURDAY") == 0) {
        
	        Date fechaSQL = Date.valueOf(fechaActual);
	        DateTimeFormatter formateador = DateTimeFormatter.ofPattern("yyyy/MM/dd");
	        String fechaFormateada = fechaActual.format(formateador);
	
	        //Lista con los datos del reporte
	        List<smsEnvio> smsList = null;
	        secuenciaGerenal = coopcreaRepository.getSecuenciaGeneral();
	        LOG.info("Envio con secuencia general: " + secuenciaGerenal);
	
	
	        //Query para obtener los creditos
	        smsList = coopcreaRepository.getTC_15_24_Ven();
	        LOG.info("# Registros: "+ smsList .size());
	
	        coopcreaRepository.setGeneralSMS(5, fechaSQL,secuenciaGerenal,"Masivo Creditos "+ fechaFormateada, "TC15-24");
	
	        int numPeticiones = 0;
	        int batchSize = 20;
	        List<smsEnvio> batch = new ArrayList<>(batchSize);
	
	        for (smsEnvio sms : smsList) {
	        	LOG.info("Texto: "+ sms.getTexto());
	        	LOG.info("Celular: "+ sms.getCelular());
	        	batch.add(sms);
	            if (batch.size() == 20) {
	                numPeticiones++;
	                LOG.info("Se manda batch #"+numPeticiones);
	                consumeSMSMasivos(batch); // Enviar el lote de SMS
	                batch.clear();
	            }
	        }
	        if (!batch.isEmpty()) {
	            numPeticiones++;
	            LOG.info("Se manda batch #"+numPeticiones);
	            consumeSMSMasivos(batch); // Enviar el último lote de SMS restante
	        }
        }
    }
    
    public void vencidoTCSMS_5_14(){

        LocalDate fechaActual = LocalDate.now();
        //LocalDate fechaActual = LocalDate.parse("2023-06-20");
        LOG.info("Fecha actual TC vencido 5-14: " + fechaActual);
        
        // Determinar el día de la semana actual
        DayOfWeek diaSemanaActual = fechaActual.getDayOfWeek();
        LOG.info("Día de la semana: " + diaSemanaActual);
        if (diaSemanaActual.toString().compareTo("WEDNESDAY") == 0 || diaSemanaActual.toString().compareTo("SATURDAY") == 0) {
        	
	        Date fechaSQL = Date.valueOf(fechaActual);
	        DateTimeFormatter formateador = DateTimeFormatter.ofPattern("yyyy/MM/dd");
	        String fechaFormateada = fechaActual.format(formateador);
	        
	        //Lista con los datos del reporte
	        List<smsEnvio> smsList = null;
	        secuenciaGerenal = coopcreaRepository.getSecuenciaGeneral();
	        LOG.info("Envio con secuencia general: " + secuenciaGerenal);

	        //Query para obtener los creditos
	        smsList = coopcreaRepository.getTC_5_14_Ven();
	        LOG.info("# Registros: "+ smsList .size());
	
	        coopcreaRepository.setGeneralSMS(2, fechaSQL,secuenciaGerenal,"Masivo Creditos "+ fechaFormateada, "0-3-5");
	
	        int numPeticiones = 0;
	        int batchSize = 20;
	        List<smsEnvio> batch = new ArrayList<>(batchSize);
	
	        for (smsEnvio sms : smsList) {
	        	LOG.info("Texto: "+ sms.getTexto());
	        	batch.add(sms);
	            if (batch.size() == 20) {
	                numPeticiones++;
	                LOG.info("Se manda batch #"+numPeticiones);
	                consumeSMSMasivos(batch); // Enviar el lote de SMS
	                batch.clear();
	            }
	        }
	        if (!batch.isEmpty()) {
	            numPeticiones++;
	            LOG.info("Se manda batch #"+numPeticiones);
	            consumeSMSMasivos(batch); // Enviar el último lote de SMS restante
	        }
        }
    }
    
    public void vencidoTCMail25(){
    	LocalDate fechaActual = LocalDate.now();
        webcliente = new WebClient();

        LOG.info("Fecha actual TC25 para vencido envio: " + fechaActual);
        Date fechaSQL = Date.valueOf(fechaActual);

        DateTimeFormatter formateador = DateTimeFormatter.ofPattern("yyyy/MM/dd");
        String fechaFormateada = fechaActual.format(formateador);

        //Lista con los datos del reporte de 72 horas
        List<datosEmailContacto> mailList = new ArrayList<>();

        secuenciaGerenal = coopcreaRepository.getSecuenciaGeneralEmail();
        LOG.info("Envio con secuencia general: " + secuenciaGerenal);

        //Query para obtener los creditos
        mailList  = coopcreaRepository.getTCMail25Ven();
        LOG.info("size de mailList: " + mailList.size());

        coopcreaRepository.setGeneralEmail(5, fechaSQL,secuenciaGerenal,"Masivo TC Correo"+ fechaFormateada, "TC25");
        
        int batchSize = 20;
        
        LOG.info("**** size de smsListFinal: " + mailList.size());
        List<datosEmailContacto> batch = new ArrayList<>(batchSize);
        String [] respuestaSW = null;
        ObjectMapper mapper = new ObjectMapper();
        
        try {
        	for (datosEmailContacto objeto : mailList) {
        		
        		LOG.info("NUMERO_CREDITO: "+objeto.getNumeroCredito());
        		LOG.info("CORREO: "+objeto.getDireccionCorreo());
        		LOG.info("NOMBRES: "+objeto.getNombres());
        		LOG.info("TOTAL: "+objeto.getTotal());
        		LOG.info("FECHA: "+objeto.getFechaPago());
        		objeto.setTipoCredito("VEN");
        		objeto.setTiempohoras(30);
        		
        		respuestaSW = prepararJsonTCEmailPrev(objeto).split("-----");
            	
            	LOG.info("DETALLE DE respuestaSW: "+respuestaSW[0]+"Body: "+respuestaSW[1]);
            	
            	if(respuestaSW[0].contains("500") || respuestaSW[0].contains("ERROR")) 
                {
                	LOG.info("Entra a EEEEERRRRORRRR 500 #");
                	RespuestaErrorMasivo respuestaError = mapper.readValue(respuestaSW[1], RespuestaErrorMasivo.class);
                	coopcreaRepository.setErrorEnvioEmail(objeto, "500",respuestaError.getDetails());            	                	
                }
            	
            	if(respuestaSW[0].contains("200")) 
                {
            		if (respuestaSW[1].length()<200) {
            			LOG.info("Entra a INFO 200 CON MENSAJES");
                    	RespuestaMailMasivo respuestaMail = mapper.readValue(respuestaSW[1], RespuestaMailMasivo.class);
                    	
                    	System.out.println("********RespEmail: " + respuestaMail.getRespEmail());
                    	for(ContenidoEmail contEmail : respuestaMail.getContenidoEmail()) { 
                    		coopcreaRepository.setErrorEnvioEmail(objeto, "200", contEmail.getError()!=null ?contEmail.getError() : "");
                    	}
            		}else {
                    	LOG.info("Entra a INFO 200 SIN MENSAJES");
                    	coopcreaRepository.setErrorEnvioEmail(objeto, "200", "");
                    }                    	           	                	
                }
        	}
        	
        	
        }catch(Exception e) {
        	e.printStackTrace();
        }
    }
    
    public void vencidoTCMail_15_24(){
    	LocalDate fechaActual = LocalDate.now();
        webcliente = new WebClient();

        LOG.info("Fecha actual TC 15-24 para vencido envio: " + fechaActual);
        Date fechaSQL = Date.valueOf(fechaActual);

        DateTimeFormatter formateador = DateTimeFormatter.ofPattern("yyyy/MM/dd");
        String fechaFormateada = fechaActual.format(formateador);

        // Determinar el día de la semana actual
        DayOfWeek diaSemanaActual = fechaActual.getDayOfWeek();
        LOG.info("Día de la semana: " + diaSemanaActual);
        if (diaSemanaActual.toString().compareTo("MONDAY") == 0 || diaSemanaActual.toString().compareTo("FRIDAY") == 0) {
        
	        List<datosEmailContacto> mailList = new ArrayList<>();
	
	        //No es fin de semana ni feriado
	        int enviomas = coopcreaRepository.getFechaUltimaLaboral(fechaFormateada);
	
	        secuenciaGerenal = coopcreaRepository.getSecuenciaGeneralEmail();
	        LOG.info("Envio con secuencia general: " + secuenciaGerenal);
	
	        //////////Query para obtener los creditos
	        mailList  = coopcreaRepository.getTCMail_15_24_Ven();
	        LOG.info("size de mailList: " + mailList.size());
	
	        coopcreaRepository.setGeneralEmail(5, fechaSQL,secuenciaGerenal,"Masivo TC Correo"+ fechaFormateada, "TC15-24");
	        
	        int batchSize = 20;
	        
	        LOG.info("**** size de smsListFinal: " + mailList.size());
	        List<datosEmailContacto> batch = new ArrayList<>(batchSize);
	        String [] respuestaSW = null;
	        ObjectMapper mapper = new ObjectMapper();
	        
	        try {
	        	for (datosEmailContacto objeto : mailList) {
	        		
	        		LOG.info("NUMERO_CREDITO: "+objeto.getNumeroCredito());
	        		LOG.info("CORREO: "+objeto.getDireccionCorreo());
	        		LOG.info("NOMBRES: "+objeto.getNombres());
	        		objeto.setTipoCredito("VEN");
	        		objeto.setTiempohoras(15);
	        		
	        		respuestaSW = prepararJsonEmailPrev(objeto).split("-----");
	            	
	            	LOG.info("DETALLE DE respuestaSW: "+respuestaSW[0]+"Body: "+respuestaSW[1]);
	            	
	            	if(respuestaSW[0].contains("500") || respuestaSW[0].contains("ERROR")) 
	                {
	                	LOG.info("Entra a EEEEERRRRORRRR 500 #");
	                	RespuestaErrorMasivo respuestaError = mapper.readValue(respuestaSW[1], RespuestaErrorMasivo.class);
	                	coopcreaRepository.setErrorEnvioEmail(objeto, "500",respuestaError.getDetails());            	                	
	                }
	            	
	            	if(respuestaSW[0].contains("200")) 
	                {
	            		if (respuestaSW[1].length()<200) {
	            			LOG.info("Entra a INFO 200 CON MENSAJES");
	                    	RespuestaMailMasivo respuestaMail = mapper.readValue(respuestaSW[1], RespuestaMailMasivo.class);
	                    	
	                    	System.out.println("********RespEmail: " + respuestaMail.getRespEmail());
	                    	for(ContenidoEmail contEmail : respuestaMail.getContenidoEmail()) { 
	                    		coopcreaRepository.setErrorEnvioEmail(objeto, "200", contEmail.getError()!=null ?contEmail.getError() : "");
	                    	}
	            		}else {
	                    	LOG.info("Entra a INFO 200 SIN MENSAJES");
	                    	coopcreaRepository.setErrorEnvioEmail(objeto, "200", "");
	                    }                    	           	                	
	                }
	        	}
	        	
	        	
	        }catch(Exception e) {
	        	e.printStackTrace();
	        }
        }
    }
    
    public void vencidoTCMail_5_14(){
    	LocalDate fechaActual = LocalDate.now();
        webcliente = new WebClient();

        LOG.info("Fecha actual TC 5-14 para vencido envio: " + fechaActual);
        Date fechaSQL = Date.valueOf(fechaActual);

        DateTimeFormatter formateador = DateTimeFormatter.ofPattern("yyyy/MM/dd");
        String fechaFormateada = fechaActual.format(formateador);

        // Determinar el día de la semana actual
        DayOfWeek diaSemanaActual = fechaActual.getDayOfWeek();
        LOG.info("Día de la semana: " + diaSemanaActual);
        if (diaSemanaActual.toString().compareTo("MONDAY") == 0) {
        	
	        //Lista con los datos del reporte de 72 horas
	        List<datosEmailContacto> mailList = new ArrayList<>();
	
	        //No es fin de semana ni feriado
	        int enviomas = coopcreaRepository.getFechaUltimaLaboral(fechaFormateada);
	
	        secuenciaGerenal = coopcreaRepository.getSecuenciaGeneralEmail();
	        LOG.info("Envio con secuencia general: " + secuenciaGerenal);
	
	        ////////Query para obtener los creditos
	        mailList  = coopcreaRepository.getTCMail_5_14_Ven();
	        LOG.info("size de mailList: " + mailList.size());
	
	        coopcreaRepository.setGeneralEmail(5, fechaSQL,secuenciaGerenal,"Masivo TC Correo"+ fechaFormateada, "TC5-14");
	        
	        int batchSize = 20;
	        
	        LOG.info("**** size de smsListFinal: " + mailList.size());
	        List<datosEmailContacto> batch = new ArrayList<>(batchSize);
	        String [] respuestaSW = null;
	        ObjectMapper mapper = new ObjectMapper();
	        
	        try {
	        	for (datosEmailContacto objeto : mailList) {
	        		
	        		LOG.info("NUMERO_CREDITO: "+objeto.getNumeroCredito());
	        		LOG.info("CORREO: "+objeto.getDireccionCorreo());
	        		LOG.info("NOMBRES: "+objeto.getNombres());
	        		objeto.setTipoCredito("VEN");
	        		objeto.setTiempohoras(5);
	        		
	        		respuestaSW = prepararJsonEmailPrev(objeto).split("-----");
	            	
	            	LOG.info("DETALLE DE respuestaSW: "+respuestaSW[0]+"Body: "+respuestaSW[1]);
	            	
	            	if(respuestaSW[0].contains("500") || respuestaSW[0].contains("ERROR")) 
	                {
	                	LOG.info("Entra a EEEEERRRRORRRR 500 #");
	                	RespuestaErrorMasivo respuestaError = mapper.readValue(respuestaSW[1], RespuestaErrorMasivo.class);
	                	coopcreaRepository.setErrorEnvioEmail(objeto, "500",respuestaError.getDetails());            	                	
	                }
	            	
	            	if(respuestaSW[0].contains("200")) 
	                {
	            		if (respuestaSW[1].length()<200) {
	            			LOG.info("Entra a INFO 200 CON MENSAJES");
	                    	RespuestaMailMasivo respuestaMail = mapper.readValue(respuestaSW[1], RespuestaMailMasivo.class);
	                    	
	                    	System.out.println("********RespEmail: " + respuestaMail.getRespEmail());
	                    	for(ContenidoEmail contEmail : respuestaMail.getContenidoEmail()) { 
	                    		coopcreaRepository.setErrorEnvioEmail(objeto, "200", contEmail.getError()!=null ?contEmail.getError() : "");
	                    	}
	            		}else {
	                    	LOG.info("Entra a INFO 200 SIN MENSAJES");
	                    	coopcreaRepository.setErrorEnvioEmail(objeto, "200", "");
	                    }                    	           	                	
	                }
	        	}
	        	
	        	
	        }catch(Exception e) {
	        	e.printStackTrace();
	        }
        }
	}
    
    ////////////////////////////////////////////////////////////////////////////////////////////////////////////////

    public String tcPinExpiration() throws JsonProcessingException {
        ObjectMapper mapper = new ObjectMapper();
        LocalDate fechaActual = LocalDate.now();
        //LocalDate fechaActual1 = LocalDate.now();
        //LocalDate fechaActual = fechaActual1.minusDays(1);
        DateTimeFormatter formateador = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        //Date fechaSQL = Date.valueOf(fechaActual);
        String fechaFormateada = fechaActual.format(formateador);

//        JSONObject resp=new JSONObject();
//        resp.getInt()

        List<JSONObject> lista=coopcreaRepository.getTCPinExpiration(fechaFormateada);
        LOG.info(lista);
        LOG.info(lista);
        int ok=0;
        int error=0;
        if(lista.size()>0){
            for (int i = 0; i < lista.size(); i++) {
            //for (int i = 0; i < 1; i++) {
                Integer id=lista.get(i).getInt("TTC_ID");
                Integer cta=lista.get(i).getInt("TTC_CUENTA");
                String tc=lista.get(i).getString("TTC_TARJETA");
                String identificacion=lista.get(i).getString("TTC_IDENTIFICACION");
                String numero=lista.get(i).getString("NUMERO");
                //String numero="0992883555";
                String correo=lista.get(i).getString("CORREO_ELECTRONICO");
                //String correo="despinoza@crea.fin.ec";
                String nombre=lista.get(i).getString("TTC_NOMBRECLIENTE");
                String estado="S";
                String notificacion="NOTIFICACION CADUCIDAD PIN ENVIADA";

                BodyEmail body =new BodyEmail();

                BodyEmail.HeaderEmail header=new BodyEmail.HeaderEmail();
                header.setSubject(asuntoEnvioEmail);
                header.setFrom_name(nombreEnvioEmail);
                header.setFrom_email(remitenteEnvioEmail);
                header.setCodigo_app_web(Integer.parseInt(codigoAppWeb));

                BodyEmail.Recipient recipient=new BodyEmail.Recipient();
                recipient.setEmail(correo);
                ArrayList<BodyEmail.Recipient> listrecipient=new ArrayList<>();
                listrecipient.add(recipient);

                BodyEmail.Attachment attachment=new BodyEmail.Attachment();
                ArrayList<BodyEmail.Attachment> listattachment=new ArrayList<>();
                //listattachment.add(attachment);

                header.setRecipients(listrecipient);
                header.setAttachments(listattachment);

                BodyEmail.HtmlEmail htmlEmail=new BodyEmail.HtmlEmail();
                htmlEmail.setHtmlPath(htmlPath);
                htmlEmail.setHtmlName(htmlName);
                JSONObject htmlFields=new JSONObject();
                htmlFields.put("name", nombre);
                htmlEmail.setHtmlFields(htmlFields);

                body.setHeaderEmail(header);
                body.setHtmlEmail(htmlEmail);

                JSONObject jsonEnvio=new JSONObject(body);
                LOG.info(jsonEnvio);
                LOG.info(urlMicroMS);
                LOG.info( jsonEnvio.toString());

                String resp= webcliente.postServices(urlMicroMS, jsonEnvio.toString());
                //LOG.info(resp);
                String [] respuestaSW=resp.split("-----");

                if(respuestaSW[0].contains("500") || respuestaSW[0].contains("ERROR"))
                {
                    error++;
                    LOG.info("Entra a EEEEERRRRORRRR 500 #");
                    LOG.info(resp);
                    LOG.info(respuestaSW[1]);

                    estado="N";
                    notificacion=respuestaSW[1];
                    coopcreaRepository.updateTCPinExpiration(id,cta,tc,identificacion,fechaFormateada, estado, notificacion);
                }

                if(respuestaSW[0].contains("200"))
                {
                    ok++;
                    LOG.info("Entra Envío OK");
                    coopcreaRepository.updateTCPinExpiration(id,cta,tc,identificacion,fechaFormateada, estado, notificacion);

                }
                sendSMS(textoSMSPinTC, numero);

            }
        }
        String rp="NÚMERO DE REGISTROS ENVIADOS: "+ok+" ,NÚMERPO DE REGISTROS ERROR: "+error;
        return rp;
    }

    public int sendSMS(String texto, String cel)
    {
        String secuencia = coopcreaRepository.getSecuencia();

        LocalDate fechaActual = LocalDate.now();
        DateTimeFormatter formateador = DateTimeFormatter.ofPattern("MM/dd/yyyy");
        Date fechaSQL = Date.valueOf(fechaActual);

        String fechaFormateada = fechaActual.format(formateador);

        WscSMSEmp service = new WscSMSEmp();

        WscSMSEmpSoap port = service.getWscSMSEmpSoap();

        ClsEmisor emisor=new ClsEmisor();
        emisor.setEmServicio(servicioEC);
        emisor.setEmEmisor(emisorEC);
        emisor.setEmLogin(loginEC);
        emisor.setEmPwd(pwdEC);
        emisor.setEmReferencia(secuencia);
        emisor.setEmFechaEnv(fechaFormateada);
        emisor.setEmHoraEnv("00:00");
        emisor.setEmNombrePC(nombreEjecuta);
        emisor.setEmKey(generateMD5Hash(secuencia));
        emisor.setEmLimite(0);
        emisor.setEmTotalMes(0);

        ArrayOfClsMensaje arrayMensaje =  new ArrayOfClsMensaje();

            ClsMensaje mensaje = new ClsMensaje();
            mensaje.setMeMensaje(texto);
            mensaje.setMeDestinatario(cel);
            arrayMensaje.getClsMensaje().add(mensaje);


        ClsResEnviar result = port.enviarBulkSMS(emisor,arrayMensaje);

        JSONObject json = new JSONObject(result.getReErrores().getSErrores());
        LOG.info("Respuesta del consumo WS: " + json);

        int numErrores = result.getReNumErrores();
        //int numErrores = 0;
        LOG.info("Numero de errores en el envio:" + numErrores);


        return numErrores;
    }


    public String smsFile(JSONObject jsonData) throws IOException, ParseException {
        List<smsEnvio> resp= readFile.read(jsonData);
        LOG.info(resp.get(0).getTexto());

        secuenciaGerenal = coopcreaRepository.getSecuenciaGeneral();

        LocalDate fechaActual = LocalDate.now();
        Date fechaSQL = Date.valueOf(fechaActual);
        DateTimeFormatter formateador = DateTimeFormatter.ofPattern("yyyy/MM/dd");
        String fechaFormateada = fechaActual.format(formateador);
        String asunto =jsonData.getJSONObject("mensaje").getString("asunto");
        coopcreaRepository.setGeneralSMS(2, fechaSQL,secuenciaGerenal,asunto, "1");
        int numPeticiones = 0;

        int batchSize = 20;

        List<smsEnvio> batch = new ArrayList<>(batchSize);

        for (smsEnvio sms : resp) {
            batch.add(sms);

            if (batch.size() == 20) {
                numPeticiones++;
                LOG.info("Se manda batch #"+numPeticiones);
                serviceSMSMasivos(batch, asunto); // Enviar el lote de SMS
                batch.clear();
            }
        }

        if (!batch.isEmpty()) {
            numPeticiones++;
            LOG.info("Se manda batch #"+numPeticiones);
            serviceSMSMasivos(batch, asunto); // Enviar el último lote de SMS restante
        }

        String rp="NÚMERO DE SMS ENVIADOS: "+resp.size()+", NÚMERO DE SECUENCIA: "+secuenciaGerenal;

        return rp;
    }


    public String serviceSMSMasivos(List<smsEnvio> batch, String asunto)
    {
        String secuencia = coopcreaRepository.getSecuencia();

        LocalDate fechaActual = LocalDate.now();
        DateTimeFormatter formateador = DateTimeFormatter.ofPattern("MM/dd/yyyy");
        Date fechaSQL = Date.valueOf(fechaActual);

        String fechaFormateada = fechaActual.format(formateador);

        WscSMSEmp service = new WscSMSEmp();

        WscSMSEmpSoap port = service.getWscSMSEmpSoap();

        ClsEmisor emisor=new ClsEmisor();
        emisor.setEmServicio(servicioEC);
        emisor.setEmEmisor(emisorEC);
        emisor.setEmLogin(loginEC);
        emisor.setEmPwd(pwdEC);
        emisor.setEmReferencia(secuencia);
        emisor.setEmFechaEnv(fechaFormateada);
        emisor.setEmHoraEnv("00:00");
        emisor.setEmNombrePC(nombreEjecuta);
        emisor.setEmKey(generateMD5Hash(secuencia));
        emisor.setEmLimite(0);
        emisor.setEmTotalMes(0);

        ArrayOfClsMensaje arrayMensaje =  new ArrayOfClsMensaje();

        for(smsEnvio sms : batch )
        {
            ClsMensaje mensaje = new ClsMensaje();
            mensaje.setMeMensaje(sms.getTexto());
            mensaje.setMeDestinatario(sms.getCelular());

            arrayMensaje.getClsMensaje().add(mensaje);
        }

        ClsResEnviar result = port.enviarBulkSMS(emisor,arrayMensaje);

        JSONObject json = new JSONObject(result.getReErrores().getSErrores());
        LOG.info("Respuesta del consumo WS: " + json);

        int numErrores = result.getReNumErrores();
        LOG.info("Numero de errores en el envio:" + numErrores);



        coopcreaRepository.setCabeceraSMS(2, fechaSQL,numErrores,secuencia,asunto, secuenciaGerenal);

        for(smsEnvio audi : batch )
        {
            coopcreaRepository.setDetalleSMS(audi.getCodigoSocio(), audi.getCelular(), secuencia,audi.getTexto(), audi.numero_credito, audi.monto, audi.getFecha(), audi.refinanciado);
        }
        if(numErrores>0)
        {
            for(int i = 0; i< numErrores; i++)
            {
                for(smsEnvio audi : batch ){

                    if (result.getReErrores().getSErrores().get(i).getReDestinatario().equals(audi.getCelular()))
                    {
                        coopcreaRepository.setErroresSMS(audi.getCodigoSocio(),audi.getCelular(),secuencia,audi.getTexto(),result.getReErrores().getSErrores().get(i).getReError(),
                                audi.numero_credito, audi.monto);
                        break;
                    }
                }
            }
        }

        return null;
    }
    
    public void envioPreventivoNivelRiesgoSMS(){
    	    	
    	List<TEnvioNotificaCreditoSmsEmail>  listaCredito = new ArrayList<>();    	
        // Convertir la cadena a un objeto Date        
        LocalDate fechaActual = LocalDate.now();
        int numPeticiones = 0;
        int batchSize = 20;
        List<smsEnvio> batch = new ArrayList<>(batchSize);
        String leyenda = "";
        
        try {
        	List<TParametrizaNotificacionCartera> listaNivelRiesgo = coopcreaRepository.getDataNivelRiesgoCredito("SMS","PRE","NO");
	        Date fechaSQL = Date.valueOf(fechaActual);
	
	        DateTimeFormatter formateador = DateTimeFormatter.ofPattern("yyyy/MM/dd");
	        String fechaFormateada = fechaActual.format(formateador);
	
	        //Verificar si es fin de semana o feriado
	        int existe = coopcreaRepository.getFinFeriado(fechaFormateada);
	        LOG.info("Verificar si es fin de semana o feriado: 0-DiaNormal, 1-Feriado o Fin de Semana: ->" + existe);        
	        SimpleDateFormat formato = new SimpleDateFormat("yyyy-MM-dd");
	        
	        if(existe==0)
	        {            
	            //LOG.info("Envio con secuencia general: " + secuenciaGerenal);
	            for (TParametrizaNotificacionCartera objNivelRiesgo : listaNivelRiesgo) {
	        		String fechaPreventiva = fechaActual.plusDays(objNivelRiesgo.getNumeroDias().intValue()).format(formateador);            		
	        		listaCredito = coopcreaRepository.getDataCreditoPreventivos(fechaPreventiva, 
							objNivelRiesgo.getNivelRiesgo(), 
							objNivelRiesgo.getNumeroDias().toString(),
							objNivelRiesgo.getDescripcionMensajeSmsMail(),
							"SMS","PREVENTIVO");
	        		
	        		String secGerenal = coopcreaRepository.getSecuenciaGeneral();	        		
	        		
	        		LOG.info("************************************");
        			LOG.info("secGerenal: "+secGerenal+", Tam listaCredito:"+listaCredito.size()+", PREVENTIVO --- NIVELRIESGO: "+objNivelRiesgo.getNivelRiesgo()+", #DIAS: "+objNivelRiesgo.getNumeroDias().toString());
        			LOG.info("************************************");
	        		
	        		if(listaCredito.size()>0) 
	        		{
	        			coopcreaRepository.setGeneralSMS(2, fechaSQL,secGerenal,"Masivo Creditos "+ fechaFormateada, objNivelRiesgo.getNivelRiesgo().length()>=10 ? objNivelRiesgo.getNivelRiesgo().substring(0, 9) : objNivelRiesgo.getNivelRiesgo().toString());
	        			for(TEnvioNotificaCreditoSmsEmail data : listaCredito) {
		        			
		        			leyenda = objNivelRiesgo.getDescripcionMensajeSmsMail()
	            					.replace("creNro", data.getNumeroCredito().toString())
	            					.replace("creValor", data.getValorCuota().toString())
	            					.replace("creFecha", formato.format(data.getFechaCuota()));
		        			
		        			smsEnvio modelosms = new smsEnvio();
		                    modelosms.setCelular(String.valueOf(data.getCelular()));
		                    Date fechaProceso = new java.sql.Date(data.getFechaEnvio().getTime());
		                    modelosms.setFecha(fechaProceso);
		                    modelosms.setCodigoSocio(data.getCodigoSocio().intValue());
		                    modelosms.setTexto(leyenda);
		                    modelosms.setMonto(new BigDecimal(data.getValorCuota().toString()));
		                    modelosms.setRefinanciado(String.valueOf(listaCredito.size()));
		                    modelosms.setNumero_credito(data.getNumeroCredito().intValue());
		                    batch.add(modelosms);
		                    	                    
		                    Log.info("***celular:"+modelosms.getCelular()+"*** TEXTO SMS: "+modelosms.getTexto());
		                    
		                    consumeSMSSinBatch(modelosms, secGerenal);
		                    
		                    TEnvioNotificaCreditoSmsEmail datos = new TEnvioNotificaCreditoSmsEmail();
		                    
		                    datos.setFechaEnvio(data.getFechaEnvio());
		                    datos.setIdentificacion(data.getIdentificacion());
		                    datos.setNombresSocio(data.getNombresSocio());
		                    datos.setCanalEnvio(data.getCanalEnvio());
		                    datos.setTipoNotificacion(data.getTipoNotificacion());
		                    datos.setEmail(data.getEmail());
		                    datos.setCelular(data.getCelular());
		                    datos.setDiasMora(data.getDiasMora());
		                    datos.setEstadoNotficacion(data.getEstadoNotficacion());
		                    datos.setNumeroCredito(data.getNumeroCredito());
		                    datos.setCodigoSocio(data.getCodigoSocio());
		                    datos.setValorCuota(data.getValorCuota());
		                    datos.setNivelRiesgo(data.getNivelRiesgo());
		                    datos.setNroDiaPrevio(data.getNroDiaPrevio());
		                    datos.setTextoEnvio(leyenda);
		                    
		                    coopcreaRepository.saveCreditoNotificacionesPrevVencidoSMS(datos);	                    
		        		}
	        		}else {
	        			LOG.info("************************************");
	        			LOG.info("NO EXISTE REGISTROS PARA ESTE secGerenal: "+secGerenal+", Tam listaCredito:"+listaCredito.size()+", PREVENTIVO --- NIVELRIESGO: "+objNivelRiesgo.getNivelRiesgo()+", #DIAS: "+objNivelRiesgo.getNumeroDias().toString());
	        			LOG.info("************************************");
	        		}
				}
	        }
        else {
            LOG.info("No manda ningun mensaje, fin de semanana o feriado");
        }
        
        }catch(Exception o) {
        	Log.info(o.getMessage());
        }
    }
    
    /////////////////	PREVENTIVOS POR EMAIL			//////////////////////////////
    
    public void envioPreventivoNivelRiesgoEMAIL(){
    	LocalDate fechaActual = LocalDate.now();
        webcliente = new WebClient();

        List<TParametrizaNotificacionCartera> listaNivelRiesgo = coopcreaRepository.getDataNivelRiesgoCredito("EMAIL","PRE","NO");
    	List<TEnvioNotificaCreditoSmsEmail>  listaCredito = new ArrayList<>(); 
    	
        DateTimeFormatter formateador = DateTimeFormatter.ofPattern("yyyy/MM/dd");
        String fechaFormateada = fechaActual.format(formateador);
        String leyenda = "";

        //Verificar si es fin de semana o feriado 
        
        int existe = coopcreaRepository.getFinFeriado(fechaFormateada);

        LOG.info("***SIZE-listaNivelRiesgo: "+listaNivelRiesgo.size());
        LOG.info("***SIZE-getFinFeriado: "+existe);
        SimpleDateFormat formato = new SimpleDateFormat("yyyy-MM-dd");
        if(existe==0)
        {            
        	try {
            		
            	for (TParametrizaNotificacionCartera objNivelRiesgo : listaNivelRiesgo) {
            		String fechaPreventiva = fechaActual.plusDays(objNivelRiesgo.getNumeroDias().intValue()).format(formateador);
            		
            		listaCredito = coopcreaRepository.getDataCreditoPreventivos(fechaPreventiva, 
							objNivelRiesgo.getNivelRiesgo(), 
							objNivelRiesgo.getNumeroDias().toString(),
							objNivelRiesgo.getDescripcionMensajeSmsMail(),
							"EMAIL","PREVENTIVO");            		
            		LOG.info("NivelRiesgo: "+objNivelRiesgo.getNumeroDias()+"***"+objNivelRiesgo.getNivelRiesgo());
            		LOG.info("TAMAÑO DE LISTA A ENVIAR: "+listaCredito.size() + ", registros");
            		 
            		for(TEnvioNotificaCreditoSmsEmail data : listaCredito) {	
            			Log.info("");
                        TEnvioNotificaCreditoSmsEmail datos = new TEnvioNotificaCreditoSmsEmail();
                        
                        leyenda = objNivelRiesgo.getDescripcionMensajeSmsMail()
            					.replace("creNro", data.getNumeroCredito().toString())
            					.replace("creValor", data.getValorCuota().toString())
            					.replace("creFecha", formato.format(data.getFechaCuota()));
                        
                        datos.setFechaEnvio(data.getFechaEnvio());
                        datos.setIdentificacion(data.getIdentificacion());
                        datos.setNombresSocio(data.getNombresSocio());
                        datos.setCanalEnvio(data.getCanalEnvio());
                        datos.setTipoNotificacion(data.getTipoNotificacion());
                        datos.setEmail(data.getEmail());
                        //datos.setEmail("jpelaez@crea.fin.ec");
                        datos.setCelular(data.getCelular());
                        datos.setDiasMora(data.getDiasMora());
                        datos.setEstadoNotficacion(data.getEstadoNotficacion());
                        datos.setNumeroCredito(data.getNumeroCredito());
                        datos.setCodigoSocio(data.getCodigoSocio());
                        datos.setValorCuota(data.getValorCuota());
                        datos.setNivelRiesgo(data.getNivelRiesgo());
                        datos.setNroDiaPrevio(data.getNroDiaPrevio());
                        datos.setFechaCuota(data.getFechaCuota());
                        datos.setTextoEnvio(leyenda);                        
                        
                        LOG.info("***ANTES DE LINEA setUsar_plantilla: ");
                      //ENVÍO EMAIL NOTIFICACION
                        BodyApiNotificaciones bodyNotificaciones = new BodyApiNotificaciones();
                        bodyNotificaciones.setUsar_plantilla(false);
                        bodyNotificaciones.setCodigo_canal(Integer.parseInt(codigoAppWebTC));
                        bodyNotificaciones.setTerminal("MICROSERVICIO EMAIL MASIVO PREVENTIVO CON NIVEL RIESGO");
                        BodyApiNotificaciones.EmailDestino emailDestino = new BodyApiNotificaciones.EmailDestino();
                        emailDestino.setEmail(datos.getEmail());
                        ArrayList<BodyApiNotificaciones.EmailDestino> arrayEmailDestino = new ArrayList<>();
                        arrayEmailDestino.add(emailDestino);
                        bodyNotificaciones.setEmail_destino(arrayEmailDestino);
                        ArrayList<BodyApiNotificaciones.Attachment> arrayAttachment = new ArrayList<>();
                        bodyNotificaciones.setAttachments(arrayAttachment);
                        bodyNotificaciones.setAsunto("PAGO DE CRÉDITO");
                        bodyNotificaciones.setEmail_remitente("creacreditos@crea.fin.ec");
                        bodyNotificaciones.setTitulo(nombreEmailTCPrev);

                        //String file=htmlPathTC+notiEmailCreditoPreventivo;
                        String file="/home/smsMasivoCreditos/html/"+notiEmailCreditoPreventivo;
                        String documentContent=readFile.readDocument(file);	                            
                        LOG.info("***RUTA PLANTILLA: "+file);
                        JSONObject fileFields=  new JSONObject();
                        fileFields.put("name", datos.getNombresSocio());
                        fileFields.put("leyenda", datos.getTextoEnvio());
                        
                        String replaceContent=readFile.fillDocumentFields(fileFields, documentContent);

                        bodyNotificaciones.setHtml(replaceContent);

                        JSONObject jsonEnvio = new JSONObject(bodyNotificaciones);
                        
                        
                    	if(datos.getValorCuota()== BigDecimal.ZERO) {
                    		LOG.info("INGRESA A VALORES EN CERO CREDITO: "+datos.getNumeroCredito()+", SOCIO: "+datos.getCodigoSocio());     
                    		datos.setEmail("bcuzco@crea.fin.ec");
                    		 String estadoNoti, id;
	                        String resp = webcliente.postServicesNotificaciones(urlWebClienteNotificaciones , jsonEnvio.toString());
	                        estadoNoti=resp;
	                        LOG.info("CEROOOOOOOOOOO DETALLE DE respuestaSW: "+resp);                 
	                        
	                        
	                        if(resp!=null){
	                            JSONObject jsonResp = new JSONObject(resp);
	                            if(jsonResp.has("success")){
	                                if(jsonResp.getBoolean("success")){ 		                                	   
	                                    estadoNoti="OK"; 		                                    
	                                    datos.setEstadoNotficacion(estadoNoti); 		                                    
	                                    datos.setIdRespuestaEmail(jsonResp.getString("id"));
	                                   LOG.info("****INGRESA IF CERO: ");                
	                                } else{ 		                                	   
	                                	estadoNoti="ERROR"; 		                                	    
	                                	datos.setEstadoNotficacion(estadoNoti); 		                                	       
	                                	datos.setDetalleErrorMail(jsonResp.getString("message"));
	                                	LOG.info("****INGRESA ELSE CERO: ");        
	                                }
	                            }
	                        }
	                        
                    		
                    	}else {                        
	                        String estadoNoti, id;
	                        String resp = webcliente.postServicesNotificaciones(urlWebClienteNotificaciones , jsonEnvio.toString());
	                        estadoNoti=resp;
	                        LOG.info("DETALLE DE respuestaSW: "+resp);                 
	                        
	                        
	                        if(resp!=null){
	                            JSONObject jsonResp = new JSONObject(resp);
	                            if(jsonResp.has("success")){
	                                if(jsonResp.getBoolean("success")){		                                	   
	                                    estadoNoti="OK";		                                    
	                                    datos.setEstadoNotficacion(estadoNoti);		                                    
	                                    datos.setIdRespuestaEmail(jsonResp.getString("id"));	                                    
	                                       
	                                } else{		                                	
	                                	estadoNoti="ERROR";
	                                	datos.setEstadoNotficacion(estadoNoti);
	                                	datos.setDetalleErrorMail(jsonResp.getString("message"));
	                                	LOG.info("DETALLE DE else 4: ");          
	                                }
	                            }
	                        }	 
	                        LOG.info("***save CORREO Preventivo: "+datos.getEmail());
	                        coopcreaRepository.saveCreditoNotificacionesPrevVencido(datos);
	                        //return;
                    	}
            		}
    			}
    		}catch(Exception e) {
    			LOG.error(e);
    			LOG.info("Exception ENVIO EMAIL: "+e.getMessage());
            }	
                     
        }
    }
    
    public void envioVencidoNivelRiesgoSMS(){
    	LOG.info("**************entra envioNotificacion VENCIDO: " );
    	
        
        try {
        	
    		List<TEnvioNotificaCreditoSmsEmail>  listaCredito = new ArrayList<>();
        	SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd");
            // Convertir la cadena a un objeto Date
        	
            LocalDate fechaActual = LocalDate.now();

            int numPeticiones = 0;
            int batchSize = 20;
            List<smsEnvio> batch = new ArrayList<>(batchSize);            
            
            List<TParametrizaNotificacionCartera> listaNivelRiesgo = coopcreaRepository.getDataNivelRiesgoCredito("SMS","VEN","NO");
            LOG.info("************Fecha actual para realizar envio: " + fechaActual+"tamaño Lista NivelRiesgo: "+listaNivelRiesgo.size());
            
        	Date fechaSQL = Date.valueOf(fechaActual);
	        DateTimeFormatter formateador = DateTimeFormatter.ofPattern("yyyy/MM/dd");
	        String fechaFormateada = fechaActual.format(formateador);
	        DayOfWeek diaSemanaActual = fechaActual.getDayOfWeek();
	
	        //Verificar si es fin de semana o feriado// 0--> EXISTE, 1->SABADO, DOMINGO Y FERIADO. 
	        int existe = coopcreaRepository.getFinFeriado(fechaFormateada);
	        
	        if(existe==0)
	        {           		        		
                for (TParametrizaNotificacionCartera objNivelRiesgo : listaNivelRiesgo) {
            		String fechaPreventiva = fechaActual.plusDays(objNivelRiesgo.getNumeroDias().intValue()).format(formateador);  
            		
            		String secGerenal = coopcreaRepository.getSecuenciaGeneral();
            		
            		if ((diaSemanaActual.toString().compareTo("TUESDAY") == 0 || diaSemanaActual.toString().compareTo("THURSDAY") == 0) &&
            				objNivelRiesgo.getNumeroDias().toString().equals("20") && 
            				(objNivelRiesgo.getNivelRiesgo().equals("NO REGISTRAN RIESGO") ||
    						 objNivelRiesgo.getNivelRiesgo().equals("MUY BAJO") ||
    						 objNivelRiesgo.getNivelRiesgo().equals("BAJO"))) {
            			
            			listaCredito = new ArrayList<>();
            			listaCredito = coopcreaRepository.getDataCreditoVencidosSMS(fechaPreventiva, 
    							objNivelRiesgo.getNivelRiesgo(), 
    							objNivelRiesgo.getNumeroDias().toString(),
    							objNivelRiesgo.getDescripcionMensajeSmsMail(),
    							"SMS","VENCIDO");
            			LOG.info("************************************");
            			LOG.info("secGerenal: "+secGerenal+", Tam listaCredito:"+listaCredito.size()+", DIASEMANA: "+diaSemanaActual+", NIVELRIESGO: "+objNivelRiesgo.getNivelRiesgo()+", #DIAS: "+objNivelRiesgo.getNumeroDias().toString());
            			LOG.info("************************************");
            			
            			if(listaCredito.size()>0) 
            			{
            				coopcreaRepository.setGeneralSMS(2, fechaSQL,secGerenal,"Masivo Creditos "+ fechaFormateada, "VENCIDO");
            				for (TEnvioNotificaCreditoSmsEmail data : listaCredito) 
                			{
                				String leyenda = "";
                				try {
        	            			Log.info("INICIOOOOOOOOO TEnvioNotificaCreditoSmsEmail: TUESDAY 20 BAJO"+data.getCelular()+"***"+data.getNroDiaPrevio());
        	            			smsEnvio modelosms = new smsEnvio();
        	                        modelosms.setCelular(String.valueOf(data.getCelular()));    	                        
        	                        Date fechaProceso = new java.sql.Date(data.getFechaEnvio().getTime());
        	                        modelosms.setFecha(fechaProceso);
        	                        modelosms.setCodigoSocio(data.getCodigoSocio().intValue());
        	                        
        	                        leyenda = objNivelRiesgo.getDescripcionMensajeSmsMail()
        	                        		.replace("creNro", data.getNumeroCredito().toString())
    										.replace("creDiaVen", data.getDiasMora().toString())
    										.replace("creValor", data.getValorCuota().toString());
        	                        modelosms.setTexto(leyenda);
        	                        modelosms.setMonto(new BigDecimal(data.getValorCuota().toString()));
        	                        modelosms.setNumero_credito(data.getNumeroCredito().intValue());
        	
        	                        Log.info("celular batch: "+modelosms.getCelular()+" **NroDias** "+objNivelRiesgo.getNumeroDias());
        	                        Log.info("texto envio: "+modelosms.getTexto());
        	                        batch.add(modelosms);
        	                        
        	                        consumeSMSSinBatch(modelosms, secGerenal);
                                
                                    Log.info("");
                                    TEnvioNotificaCreditoSmsEmail datos = new TEnvioNotificaCreditoSmsEmail();
                                    
                                    datos.setFechaEnvio(data.getFechaEnvio());
                                    datos.setIdentificacion(data.getIdentificacion());
                                    datos.setNombresSocio(data.getNombresSocio());
                                    datos.setCanalEnvio(data.getCanalEnvio());
                                    datos.setTipoNotificacion(data.getTipoNotificacion());
                                    datos.setEmail(data.getEmail());
                                    datos.setCelular(data.getCelular());
                                    datos.setDiasMora(data.getDiasMora());
                                    datos.setEstadoNotficacion(data.getEstadoNotficacion());
                                    datos.setNumeroCredito(data.getNumeroCredito());
                                    datos.setCodigoSocio(data.getCodigoSocio());
                                    datos.setValorCuota(data.getValorCuota());
                                    datos.setNivelRiesgo(data.getNivelRiesgo());
                                    datos.setNroDiaPrevio(data.getNroDiaPrevio());
                                    datos.setTextoEnvio(modelosms.getTexto());
                                    
                                    coopcreaRepository.saveCreditoNotificacionesPrevVencidoSMS(datos);		
                                
                    			}catch(Exception e1) {
                    				Log.info("***Exception try TUESDAY Y TRUSDAY: "+e1.getMessage());
                    			}            				
                			}
            				
            			}else 
            			{
                			LOG.info("************************************");
                			LOG.info("REGISTROS CERO -- secGerenal: "+secGerenal+", Tam listaCredito:"+listaCredito.size()+", DIASEMANA: "+diaSemanaActual+", NIVELRIESGO: "+objNivelRiesgo.getNivelRiesgo()+", #DIAS: "+objNivelRiesgo.getNumeroDias().toString());
                			LOG.info("************************************");            				
            			}
            			            			
            		}else if((diaSemanaActual.toString().compareTo("MONDAY") == 0 || 
            				  diaSemanaActual.toString().compareTo("WEDNESDAY") == 0  || 
            				  diaSemanaActual.toString().compareTo("FRIDAY") == 0) &&
            				  objNivelRiesgo.getNumeroDias().toString().equals("20") && 
            				(objNivelRiesgo.getNivelRiesgo().equals("MEDIO") ||    						 
    						 objNivelRiesgo.getNivelRiesgo().equals("ALTO"))) {
            			
            			listaCredito = new ArrayList<>();
            			listaCredito = coopcreaRepository.getDataCreditoVencidosSMS(fechaPreventiva, 
    							objNivelRiesgo.getNivelRiesgo(), 
    							objNivelRiesgo.getNumeroDias().toString(),
    							objNivelRiesgo.getDescripcionMensajeSmsMail(),
    							"SMS","VENCIDO");
            			
            			LOG.info("************************************");
            			LOG.info("secGerenal: "+secGerenal+", Tam listaCredito:"+listaCredito.size()+", DIASEMANA: "+diaSemanaActual+", NIVELRIESGO: "+objNivelRiesgo.getNivelRiesgo()+", #DIAS: "+objNivelRiesgo.getNumeroDias().toString());
            			LOG.info("************************************");
            			
            			if(listaCredito.size()>0) 
            			{
            				coopcreaRepository.setGeneralSMS(2, fechaSQL,secGerenal,"Masivo Creditos "+ fechaFormateada, "VENCIDO");
                			
                			for (TEnvioNotificaCreditoSmsEmail data : listaCredito) 
                			{
                				String leyenda = "";
                				try {
        	            			Log.info("INICIOOOOOOOOO TEnvioNotificaCreditoSmsEmail: MONDAY 20 "+data.getCelular()+"***"+data.getNroDiaPrevio());
        	            			smsEnvio modelosms = new smsEnvio();
        	                        modelosms.setCelular(String.valueOf(data.getCelular()));    	                        
        	                        Date fechaProceso = new java.sql.Date(data.getFechaEnvio().getTime());
        	                        modelosms.setFecha(fechaProceso); 
        	                        modelosms.setCodigoSocio(data.getCodigoSocio().intValue());
        	                        
        	                        leyenda = objNivelRiesgo.getDescripcionMensajeSmsMail()
        	                        		.replace("creNro", data.getNumeroCredito().toString())
        									.replace("creDiaVen", data.getDiasMora().toString())
        									.replace("creValor", data.getValorCuota().toString());
        	                        modelosms.setTexto(leyenda);
        	                        modelosms.setMonto(new BigDecimal(data.getValorCuota().toString()));
        	                        modelosms.setNumero_credito(data.getNumeroCredito().intValue());
        	                        
        	                        Log.info("celular batch: "+modelosms.getCelular()+" **NroDias** "+objNivelRiesgo.getNumeroDias());
        	                        Log.info("texto envio: "+modelosms.getTexto());
        	                        batch.add(modelosms);
        	                        
        	                        consumeSMSSinBatch(modelosms, secGerenal);
        	                        
                                    Log.info("");
                                    TEnvioNotificaCreditoSmsEmail datos = new TEnvioNotificaCreditoSmsEmail();
                                    
                                    datos.setFechaEnvio(data.getFechaEnvio());
                                    datos.setIdentificacion(data.getIdentificacion());
                                    datos.setNombresSocio(data.getNombresSocio());
                                    datos.setCanalEnvio(data.getCanalEnvio());
                                    datos.setTipoNotificacion(data.getTipoNotificacion());
                                    datos.setEmail(data.getEmail());
                                    datos.setCelular(data.getCelular());
                                    datos.setDiasMora(data.getDiasMora());
                                    datos.setEstadoNotficacion(data.getEstadoNotficacion());
                                    datos.setNumeroCredito(data.getNumeroCredito());
                                    datos.setCodigoSocio(data.getCodigoSocio());
                                    datos.setValorCuota(data.getValorCuota());
                                    datos.setNivelRiesgo(data.getNivelRiesgo());
                                    datos.setNroDiaPrevio(data.getNroDiaPrevio());
                                    datos.setTextoEnvio(modelosms.getTexto());
                                    
                                    coopcreaRepository.saveCreditoNotificacionesPrevVencidoSMS(datos);		
                                
                    			}catch(Exception e1) {
                    				Log.info("***Exception try TUESDAY, WEDNESDAY, FRIDAY: "+e1.getMessage());
                    			}            				
                			}
                			
            			}else 
            			{
                			LOG.info("************************************");
                			LOG.info("REGISTROS CERO -- secGerenal: "+secGerenal+", Tam listaCredito:"+listaCredito.size()+", DIASEMANA: "+diaSemanaActual+", NIVELRIESGO: "+objNivelRiesgo.getNivelRiesgo()+", #DIAS: "+objNivelRiesgo.getNumeroDias().toString());
                			LOG.info("************************************");            				
            			}
            			
            		}else 
            		{
            		
            		listaCredito = new ArrayList<>();
            			if (objNivelRiesgo.getNivelRiesgo().equals("BAJO")) 
            			{            				
            				if(objNivelRiesgo.getNumeroDias().toString().equals("1")) 
            				{
            					listaCredito = coopcreaRepository.getDataCreditoVencidosSMS(fechaPreventiva, 
            							"BAJO", 
            							"1",
            							objNivelRiesgo.getDescripcionMensajeSmsMail(),
            							"SMS","VENCIDO");
                				LOG.info("************************************");
                    			LOG.info("secGerenal: "+secGerenal+", Tam listaCredito:"+listaCredito.size()+", DIASEMANA: "+diaSemanaActual+", NIVELRIESGO: "+objNivelRiesgo.getNivelRiesgo()+", #DIAS: "+objNivelRiesgo.getNumeroDias().toString());
                    			LOG.info("************************************");
       
            					
            				}else if(objNivelRiesgo.getNumeroDias().toString().equals("4")) 
            				{
            					listaCredito = coopcreaRepository.getDataCreditoVencidosSMS(fechaPreventiva, 
            							"BAJO", 
            							"4",
            							objNivelRiesgo.getDescripcionMensajeSmsMail(),
            							"SMS","VENCIDO");
                				LOG.info("************************************");
                    			LOG.info("secGerenal: "+secGerenal+", Tam listaCredito:"+listaCredito.size()+", DIASEMANA: "+diaSemanaActual+", NIVELRIESGO: "+objNivelRiesgo.getNivelRiesgo()+", #DIAS: "+objNivelRiesgo.getNumeroDias().toString());
                    			LOG.info("************************************");
            					
            				}else if(objNivelRiesgo.getNumeroDias().toString().equals("10")) 
            				{
            					listaCredito = coopcreaRepository.getDataCreditoVencidosSMS(fechaPreventiva, 
            							"BAJO", 
            							"10",
            							objNivelRiesgo.getDescripcionMensajeSmsMail(),
            							"SMS","VENCIDO");
                				LOG.info("************************************");
                    			LOG.info("secGerenal: "+secGerenal+", Tam listaCredito:"+listaCredito.size()+", DIASEMANA: "+diaSemanaActual+", NIVELRIESGO: "+objNivelRiesgo.getNivelRiesgo()+", #DIAS: "+objNivelRiesgo.getNumeroDias().toString());
                    			LOG.info("************************************");
            					
            				}else if(objNivelRiesgo.getNumeroDias().toString().equals("14")) 
            				{
            					listaCredito = coopcreaRepository.getDataCreditoVencidosSMS(fechaPreventiva, 
            							"BAJO", 
            							"14",
            							objNivelRiesgo.getDescripcionMensajeSmsMail(),
            							"SMS","VENCIDO");
                				LOG.info("************************************");
                    			LOG.info("secGerenal: "+secGerenal+", Tam listaCredito:"+listaCredito.size()+", DIASEMANA: "+diaSemanaActual+", NIVELRIESGO: "+objNivelRiesgo.getNivelRiesgo()+", #DIAS: "+objNivelRiesgo.getNumeroDias().toString());
                    			LOG.info("************************************");
            				}
            			}else if (objNivelRiesgo.getNivelRiesgo().equals("MUY BAJO")) 
            			{
            				if(objNivelRiesgo.getNumeroDias().toString().equals("1")) 
            				{
            					listaCredito = coopcreaRepository.getDataCreditoVencidosSMS(fechaPreventiva, 
            							"MUY BAJO", 
            							"1",
            							objNivelRiesgo.getDescripcionMensajeSmsMail(),
            							"SMS","VENCIDO");
                				LOG.info("************************************");
                    			LOG.info("secGerenal: "+secGerenal+", Tam listaCredito:"+listaCredito.size()+", DIASEMANA: "+diaSemanaActual+", NIVELRIESGO: "+objNivelRiesgo.getNivelRiesgo()+", #DIAS: "+objNivelRiesgo.getNumeroDias().toString());
                    			LOG.info("************************************");
            					
            				}else if(objNivelRiesgo.getNumeroDias().toString().equals("4")) 
            				{
            					listaCredito = coopcreaRepository.getDataCreditoVencidosSMS(fechaPreventiva, 
            							"MUY BAJO", 
            							"4",
            							objNivelRiesgo.getDescripcionMensajeSmsMail(),
            							"SMS","VENCIDO");
                				LOG.info("************************************");
                    			LOG.info("secGerenal: "+secGerenal+", Tam listaCredito:"+listaCredito.size()+", DIASEMANA: "+diaSemanaActual+", NIVELRIESGO: "+objNivelRiesgo.getNivelRiesgo()+", #DIAS: "+objNivelRiesgo.getNumeroDias().toString());
                    			LOG.info("************************************");

            				}else if(objNivelRiesgo.getNumeroDias().toString().equals("10")) 
            				{
            					listaCredito = coopcreaRepository.getDataCreditoVencidosSMS(fechaPreventiva, 
            							"MUY BAJO", 
            							"10",
            							objNivelRiesgo.getDescripcionMensajeSmsMail(),
            							"SMS","VENCIDO");
                				LOG.info("************************************");
                    			LOG.info("secGerenal: "+secGerenal+", Tam listaCredito:"+listaCredito.size()+", DIASEMANA: "+diaSemanaActual+", NIVELRIESGO: "+objNivelRiesgo.getNivelRiesgo()+", #DIAS: "+objNivelRiesgo.getNumeroDias().toString());
                    			LOG.info("************************************");

            				}else if(objNivelRiesgo.getNumeroDias().toString().equals("14")) 
            				{
            					listaCredito = coopcreaRepository.getDataCreditoVencidosSMS(fechaPreventiva, 
            							"MUY BAJO", 
            							"14",
            							objNivelRiesgo.getDescripcionMensajeSmsMail(),
            							"SMS","VENCIDO");
                				LOG.info("************************************");
                    			LOG.info("secGerenal: "+secGerenal+", Tam listaCredito:"+listaCredito.size()+", DIASEMANA: "+diaSemanaActual+", NIVELRIESGO: "+objNivelRiesgo.getNivelRiesgo()+", #DIAS: "+objNivelRiesgo.getNumeroDias().toString());
                    			LOG.info("************************************");

            				}
            				
            			}else if (objNivelRiesgo.getNivelRiesgo().equals("NO REGISTRA RIESGO")) 
            			{
            				if(objNivelRiesgo.getNumeroDias().toString().equals("1")) 
            				{
            					listaCredito = coopcreaRepository.getDataCreditoVencidosSMS(fechaPreventiva, 
            							"NO REGISTRA RIESGO", 
            							"1",
            							objNivelRiesgo.getDescripcionMensajeSmsMail(),
            							"SMS","VENCIDO");
                				LOG.info("************************************");
                    			LOG.info("secGerenal: "+secGerenal+", Tam listaCredito:"+listaCredito.size()+", DIASEMANA: "+diaSemanaActual+", NIVELRIESGO: "+objNivelRiesgo.getNivelRiesgo()+", #DIAS: "+objNivelRiesgo.getNumeroDias().toString());
                    			LOG.info("************************************");
            					
            				}else if(objNivelRiesgo.getNumeroDias().toString().equals("4")) 
            				{
            					listaCredito = coopcreaRepository.getDataCreditoVencidosSMS(fechaPreventiva, 
            							"NO REGISTRA RIESGO", 
            							"4",
            							objNivelRiesgo.getDescripcionMensajeSmsMail(),
            							"SMS","VENCIDO");
                				LOG.info("************************************");
                    			LOG.info("secGerenal: "+secGerenal+", Tam listaCredito:"+listaCredito.size()+", DIASEMANA: "+diaSemanaActual+", NIVELRIESGO: "+objNivelRiesgo.getNivelRiesgo()+", #DIAS: "+objNivelRiesgo.getNumeroDias().toString());
                    			LOG.info("************************************");
            				}else if(objNivelRiesgo.getNumeroDias().toString().equals("10")) 
            				{
            					listaCredito = coopcreaRepository.getDataCreditoVencidosSMS(fechaPreventiva, 
            							"NO REGISTRA RIESGO", 
            							"10",
            							objNivelRiesgo.getDescripcionMensajeSmsMail(),
            							"SMS","VENCIDO");
                				LOG.info("************************************");
                    			LOG.info("secGerenal: "+secGerenal+", Tam listaCredito:"+listaCredito.size()+", DIASEMANA: "+diaSemanaActual+", NIVELRIESGO: "+objNivelRiesgo.getNivelRiesgo()+", #DIAS: "+objNivelRiesgo.getNumeroDias().toString());
                    			LOG.info("************************************");
            				}else if(objNivelRiesgo.getNumeroDias().toString().equals("14")) 
            				{
            					listaCredito = coopcreaRepository.getDataCreditoVencidosSMS(fechaPreventiva, 
            							"NO REGISTRA RIESGO", 
            							"14",
            							objNivelRiesgo.getDescripcionMensajeSmsMail(),
            							"SMS","VENCIDO");
                				LOG.info("************************************");
                    			LOG.info("secGerenal: "+secGerenal+", Tam listaCredito:"+listaCredito.size()+", DIASEMANA: "+diaSemanaActual+", NIVELRIESGO: "+objNivelRiesgo.getNivelRiesgo()+", #DIAS: "+objNivelRiesgo.getNumeroDias().toString());
                    			LOG.info("************************************");
            				}            				
            			}            			
            			if(listaCredito.size()>0) {
            				
            				coopcreaRepository.setGeneralSMS(2, fechaSQL,secGerenal,"Masivo Creditos "+ fechaFormateada, "VENCIDO");
                			
                			for (TEnvioNotificaCreditoSmsEmail data : listaCredito) 
                			{
                				String leyenda = "";
                				try {
        	            			Log.info("INICIOOOOOOOOO TEnvioNotificaCreditoSmsEmail DIAS 10, 14, 1 Y 4: "+data.getCelular()+"***"+data.getNroDiaPrevio());
        	            			smsEnvio modelosms = new smsEnvio();
        	                        modelosms.setCelular(String.valueOf(data.getCelular()));        	                        
        	                        Date fechaProceso = new java.sql.Date(data.getFechaEnvio().getTime());
        	                        modelosms.setFecha(fechaProceso);
        	                        modelosms.setCodigoSocio(data.getCodigoSocio().intValue());
        	                        
        	                        if (objNivelRiesgo.getNumeroDias().toString().equals("10") || 
        	               				 objNivelRiesgo.getNumeroDias().toString().equals("14")) {
        	                        	leyenda = objNivelRiesgo.getDescripcionMensajeSmsMail()
            	                        		.replace("creNro", data.getNumeroCredito().toString())    											
    											.replace("creDiaVen", data.getDiasMora().toString())
    											.replace("creValor", data.getValorCuota().toString());
            	                        
        	                        	
        	                        }else if (objNivelRiesgo.getNumeroDias().toString().equals("1") || 
        	               				 objNivelRiesgo.getNumeroDias().toString().equals("4")) {
        	                        	
        	                        	leyenda = objNivelRiesgo.getDescripcionMensajeSmsMail()
            	                        		.replace("ncreNro", data.getNumeroCredito().toString())
    											.replace("creDia", data.getDiasMora().toString())    											
    											.replace("creValor", data.getValorCuota().toString());
            	                        
        	                        	
        	                        }
        	                        modelosms.setTexto(leyenda);        	                        
        	                        modelosms.setMonto(new BigDecimal(data.getValorCuota().toString()));
        	                        modelosms.setNumero_credito(data.getNumeroCredito().intValue());
        	                        
        	                        Log.info("celular batch: "+modelosms.getCelular()+" **NroDias** "+objNivelRiesgo.getNumeroDias());
        	                        Log.info("texto envio: "+modelosms.getTexto());
        	                        batch.add(modelosms);
                    			    
        	                        consumeSMSSinBatch(modelosms, secGerenal);
                                
                                    Log.info("");
                                    TEnvioNotificaCreditoSmsEmail datos = new TEnvioNotificaCreditoSmsEmail();
                                    
                                    datos.setFechaEnvio(data.getFechaEnvio());
                                    datos.setIdentificacion(data.getIdentificacion());
                                    datos.setNombresSocio(data.getNombresSocio());
                                    datos.setCanalEnvio(data.getCanalEnvio());
                                    datos.setTipoNotificacion(data.getTipoNotificacion());
                                    datos.setEmail(data.getEmail());
                                    datos.setCelular(data.getCelular());
                                    datos.setDiasMora(data.getDiasMora());
                                    datos.setEstadoNotficacion(data.getEstadoNotficacion());
                                    datos.setNumeroCredito(data.getNumeroCredito());
                                    datos.setCodigoSocio(data.getCodigoSocio());
                                    datos.setValorCuota(data.getValorCuota());
                                    datos.setNivelRiesgo(data.getNivelRiesgo());
                                    datos.setNroDiaPrevio(data.getNroDiaPrevio());   
                                    datos.setTextoEnvio(modelosms.getTexto());

                                    coopcreaRepository.saveCreditoNotificacionesPrevVencidoSMS(datos);		
                                
                    			}catch(Exception e1) {
                    				Log.info("***Exception try DEMAS DIAS 10, 14, 1 Y 4: "+e1.getMessage());
                    			}            				
                			}
            			}else 
            			{
                			LOG.info("************************************");
                			LOG.info("REGISTROS CERO --- secGerenal: "+secGerenal+", Tam listaCredito:"+listaCredito.size()+", DIASEMANA: "+diaSemanaActual+", NIVELRIESGO: "+objNivelRiesgo.getNivelRiesgo()+", #DIAS: "+objNivelRiesgo.getNumeroDias().toString());
                			LOG.info("************************************");            				
            			}                  		
                	}		
            	}	
			}
	        else {
	            LOG.info("No manda ningun mensaje, fin de semanana o feriado");
	        }
        }catch(Exception o) {
        	LOG.info(o);
        	LOG.info(o.getMessage());
        }
    }
    
    
    
    /////////////////	VENCIDOS POR EMAIL SIN NIVEL RIESGO Y DIAS DE VENCIMIENTO		//////////////////////////////
    public void envioVencidoEMAIL(){
    	
    	List<TEnvioNotificaCreditoSmsEmail>  listaCredito = new ArrayList<>();
    	LocalDate fechaActual = LocalDate.now();
        webcliente = new WebClient();
    	
        LOG.info("Fecha actual para realizar envio envioVencidoEMAIL: " + fechaActual);
        DateTimeFormatter formateador = DateTimeFormatter.ofPattern("yyyy/MM/dd");
        String fechaFormateada = fechaActual.format(formateador);        
        
        // Determinar el día de la semana actual
        DayOfWeek diaSemanaActual = fechaActual.getDayOfWeek();//MANTENER ESTA LINEA
        //DayOfWeek diaSemanaActual = fechaActual.plusDays(1).getDayOfWeek();//BORRAR ESTA LINEA DE CODIGO
        
        try {
	        //Verificar si es fin de semana o feriado /////0--> es dia normal, 1-> dia sabado, domingo o feriado       
	        int existe = coopcreaRepository.getFinFeriado(fechaFormateada);
	        String leyenda = "";
	        
	        if(existe==0)
	        {
        		List<TParametrizaNotificacionCartera> listaNivelRiesgo = coopcreaRepository.getDataNivelRiesgoCredito("EMAIL","VEN","SI");
        		
        		//if (diaSemanaActual.toString().compareTo("TUESDAY") == 0 || diaSemanaActual.toString().compareTo("FRIDAY") == 0 ) {
        			listaCredito = coopcreaRepository.getDataCreditoVencidosEMAIL("EMAIL","VENCIDO");
        			
        			for(TEnvioNotificaCreditoSmsEmail data : listaCredito) {

            			TEnvioNotificaCreditoSmsEmail datos = new TEnvioNotificaCreditoSmsEmail();
                        datos.setFechaEnvio(data.getFechaEnvio());
                        datos.setIdentificacion(data.getIdentificacion());
                        datos.setNombresSocio(data.getNombresSocio());
                        datos.setCanalEnvio(data.getCanalEnvio());
                        datos.setTipoNotificacion(data.getTipoNotificacion());
                        datos.setEmail(data.getEmail());                        
                        datos.setCelular(data.getCelular());
                        datos.setDiasMora(data.getDiasMora());
                        datos.setEstadoNotficacion(data.getEstadoNotficacion());
                        datos.setNumeroCredito(data.getNumeroCredito());
                        datos.setCodigoSocio(data.getCodigoSocio());
                        datos.setValorCuota(data.getValorCuota()==null ? BigDecimal.ZERO : data.getValorCuota());
                        datos.setNivelRiesgo(data.getNivelRiesgo());
                        datos.setNroDiaPrevio(data.getNroDiaPrevio());
                        if(datos.getDiasMora().intValue()>=5) {
                        	Log.info("***	mas de 5 dias	*****");
                        	leyenda = listaNivelRiesgo.get(1).getDescripcionMensajeSmsMail().toString()
                            		.replace("creNrodias", datos.getDiasMora().toString())
                            		.replace("creValor",datos.getValorCuota().toString());
                            datos.setTextoEnvio(leyenda);
                        }else {
                        	Log.info("****	entre 1 y 4 dias	*****");
                        	leyenda = listaNivelRiesgo.get(0).getDescripcionMensajeSmsMail().toString()
                            		.replace("creNrodias", datos.getDiasMora().toString())
                            		.replace("creValor",datos.getValorCuota().toString());
                            datos.setTextoEnvio(leyenda);
                        }                                                
                        Log.info("***Envio-Notificacion-Vencido: "+datos.getIdentificacion()+",DiaMora: "+datos.getDiasMora()+"Valorcuota: "+datos.getValorCuota()+"Email: "+datos.getEmail());
                        	
                    	//ENVÍO EMAIL NOTIFICACION
                        BodyApiNotificaciones bodyNotificaciones = new BodyApiNotificaciones();
                        bodyNotificaciones.setUsar_plantilla(false);
                        bodyNotificaciones.setCodigo_canal(Integer.parseInt(codigoAppWebTC));
                        bodyNotificaciones.setTerminal("MICROSERVICIO EMAIL MASIVO VENCIDO SIN NIVEL RIESGO");
                        BodyApiNotificaciones.EmailDestino emailDestino = new BodyApiNotificaciones.EmailDestino();
                        emailDestino.setEmail(datos.getEmail());
                        ArrayList<BodyApiNotificaciones.EmailDestino> arrayEmailDestino = new ArrayList<>();
                        arrayEmailDestino.add(emailDestino);
                        bodyNotificaciones.setEmail_destino(arrayEmailDestino);
                        ArrayList<BodyApiNotificaciones.Attachment> arrayAttachment = new ArrayList<>();
                        bodyNotificaciones.setAttachments(arrayAttachment);
                        bodyNotificaciones.setAsunto("PAGO DE CRÉDITO");
                        bodyNotificaciones.setEmail_remitente("creacreditos@crea.fin.ec");                        
                        bodyNotificaciones.setTitulo(nombreEmailTCPrev);

                        //String file=htmlPathTC.trim()+notiEmailCreditoVencido.trim();
                        String file="/home/smsMasivoCreditos/html/"+notiEmailCreditoVencido.trim();
                        String documentContent=readFile.readDocument(file.trim());	                            

                        LOG.info("***ruta de envio HTML: "+file);
                        LOG.info("***");
                        JSONObject fileFields=  new JSONObject();
                        fileFields.put("name", datos.getNombresSocio());
                        fileFields.put("leyenda", datos.getTextoEnvio());

                        String replaceContent=readFile.fillDocumentFields(fileFields, documentContent);
                        bodyNotificaciones.setHtml(replaceContent);

                        JSONObject jsonEnvio = new JSONObject(bodyNotificaciones);

                        String estadoNoti, id;
                        String resp = webcliente.postServicesNotificaciones(urlWebClienteNotificaciones , jsonEnvio.toString());
                        estadoNoti=resp;
                        LOG.info("DETALLE DE respuestaSW: "+resp);                 
                        
                        if(resp!=null){
                            JSONObject jsonResp = new JSONObject(resp);
                            if(jsonResp.has("success")){
                                if(jsonResp.getBoolean("success")){
                                    estadoNoti="OK";
                                    datos.setEstadoNotficacion(estadoNoti);
                                    datos.setIdRespuestaEmail(jsonResp.getString("id"));
                                } else{                                        
                                    estadoNoti="ERROR";
                                	datos.setEstadoNotficacion(estadoNoti);                                	
                                	datos.setDetalleErrorMail(jsonResp.getString("message")); 
                                }
                            }
                        }
                        coopcreaRepository.saveCreditoNotificacionesPrevVencido(datos);
                        
                    }            			
    			//}else
        		//{
        		//	Log.info("ES OTRO DIA, NO SE ENVIA: "+diaSemanaActual.toString());
        		//}
	        }
		}catch(Exception e) {    			
			LOG.error(e);
			LOG.info("Exception ENVIO EMAIL VENCIDOS: "+e.getMessage());            	
        }
    }
  
    public String consumeSMSMasivosNivelRiesgo(List<smsEnvio> batch, String secGeneral)
    {
    	try {
        String secuencia = coopcreaRepository.getSecuencia();

        LocalDate fechaActual = LocalDate.now();
        DateTimeFormatter formateador = DateTimeFormatter.ofPattern("MM/dd/yyyy");
        Date fechaSQL = Date.valueOf(fechaActual);

        String fechaFormateada = fechaActual.format(formateador);

        WscSMSEmp service = new WscSMSEmp();

        WscSMSEmpSoap port = service.getWscSMSEmpSoap();

        ClsEmisor emisor=new ClsEmisor();
        emisor.setEmServicio(servicioEC);
        emisor.setEmEmisor(emisorEC);
        emisor.setEmLogin(loginEC);
        emisor.setEmPwd(pwdEC);
        emisor.setEmReferencia(secuencia);
        emisor.setEmFechaEnv(fechaFormateada);
        emisor.setEmHoraEnv("00:00");
        emisor.setEmNombrePC(nombreEjecuta);
        emisor.setEmKey(generateMD5Hash(secuencia));
        emisor.setEmLimite(0);
        emisor.setEmTotalMes(0);

        ArrayOfClsMensaje arrayMensaje =  new ArrayOfClsMensaje();

        for(smsEnvio sms : batch )
        {
            ClsMensaje mensaje = new ClsMensaje();
            mensaje.setMeMensaje(sms.getTexto());
            mensaje.setMeDestinatario(sms.getCelular());

            arrayMensaje.getClsMensaje().add(mensaje);
        }

        /////////////////////////		Descomentar este parte para subir a produccion.	///////////////////////// 
/*        ClsResEnviar result = port.enviarBulkSMS(emisor,arrayMensaje);

        JSONObject json = new JSONObject(result.getReErrores().getSErrores());
        LOG.info("Respuesta del consumo WS: " + json);

        int numErrores = result.getReNumErrores();
        //int numErrores = 0;
        LOG.info("Numero de errores en el envio:" + numErrores);
*/
        int numErrores = 0;
        ClsResEnviar result = null;
        if (result !=null) {
        	JSONObject json = new JSONObject(result.getReErrores().getSErrores());
            LOG.info("Respuesta del consumo WS: " + json);

            //int numErrores = result.getReNumErrores();
            //int numErrores = 0;
            LOG.info("Numero de errores en el envio:" + numErrores);
        }
        //Log.info("***secuencia: "+secuencia+"***secuenciaGerenal:"+secuenciaGerenal);
        coopcreaRepository.setCabeceraSMS(2, fechaSQL,numErrores,secuencia,"Masivo Creditos "+ fechaFormateada, secGeneral);

        for(smsEnvio audi : batch )
        {
            coopcreaRepository.setDetalleSMS(audi.getCodigoSocio(), audi.getCelular(), secuencia,audi.getTexto(), audi.numero_credito, audi.monto, audi.getFecha(), audi.refinanciado);
        }
        if(numErrores>0)
        {
            for(int i = 0; i< numErrores; i++)
            {
                for(smsEnvio audi : batch ){

                    if (result.getReErrores().getSErrores().get(i).getReDestinatario().equals(audi.getCelular()))
                    {
                        coopcreaRepository.setErroresSMS(audi.getCodigoSocio(),audi.getCelular(),secuencia,audi.getTexto(),result.getReErrores().getSErrores().get(i).getReError(),
                                audi.numero_credito, audi.monto);
                        break;
                    }
                }
            }
        }
    	}catch(Exception e) {
    		Log.info("Error metodo consumeSMSMasivosNivelRiesgo"+e);
    	}

        return null;
    }
    
    
    
    public String consumeSMSSinBatch(smsEnvio sms, String secGeneral)
    {
    	try {
        String secuencia = coopcreaRepository.getSecuencia();

        LocalDate fechaActual = LocalDate.now();
        DateTimeFormatter formateador = DateTimeFormatter.ofPattern("MM/dd/yyyy");
        Date fechaSQL = Date.valueOf(fechaActual);

        String fechaFormateada = fechaActual.format(formateador);

        WscSMSEmp service = new WscSMSEmp();

        WscSMSEmpSoap port = service.getWscSMSEmpSoap();

        ClsEmisor emisor=new ClsEmisor();
        emisor.setEmServicio(servicioEC);
        emisor.setEmEmisor(emisorEC);
        emisor.setEmLogin(loginEC);
        emisor.setEmPwd(pwdEC);
        emisor.setEmReferencia(secuencia);
        emisor.setEmFechaEnv(fechaFormateada);
        emisor.setEmHoraEnv("00:00");
        emisor.setEmNombrePC(nombreEjecuta);
        emisor.setEmKey(generateMD5Hash(secuencia));
        emisor.setEmLimite(0);
        emisor.setEmTotalMes(0);

        ArrayOfClsMensaje arrayMensaje =  new ArrayOfClsMensaje();
        
        ClsMensaje mensaje = new ClsMensaje();
        mensaje.setMeMensaje(sms.getTexto());
        mensaje.setMeDestinatario(sms.getCelular());

        arrayMensaje.getClsMensaje().add(mensaje);
        

        /////////////////////////		Descomentar este parte para subir a produccion.	///////////////////////// 
        ClsResEnviar result = port.enviarBulkSMS(emisor,arrayMensaje);

        JSONObject json = new JSONObject(result.getReErrores().getSErrores());
        LOG.info("Respuesta del consumo WS: " + json);

        int numErrores = result.getReNumErrores();
        LOG.info("Numero de errores en el envio:" + numErrores);

/*        int numErrores = 0;
        ClsResEnviar result = null;
        if (result !=null) {
        	JSONObject json = new JSONObject(result.getReErrores().getSErrores());
            LOG.info("Respuesta del consumo WS: " + json);

            //int numErrores = result.getReNumErrores();
            //int numErrores = 0;
            LOG.info("Numero de errores en el envio:" + numErrores);
        }
*/        //Log.info("***secuencia: "+secuencia+"***secuenciaGerenal:"+secuenciaGerenal);
        coopcreaRepository.setCabeceraSMS(2, fechaSQL,numErrores,secuencia,"Masivo Creditos "+ fechaFormateada, secGeneral);

        coopcreaRepository.setDetalleSMS(sms.getCodigoSocio(), sms.getCelular(), secuencia,sms.getTexto(), sms.numero_credito, sms.monto, sms.getFecha(), sms.refinanciado);
        
        if(numErrores>0)
        {
            for(int i = 0; i< numErrores; i++)
            {
            	if (result.getReErrores().getSErrores().get(i).getReDestinatario().equals(sms.getCelular()))
                {
                    coopcreaRepository.setErroresSMS(sms.getCodigoSocio(),sms.getCelular(),secuencia,sms.getTexto(),result.getReErrores().getSErrores().get(i).getReError(),
                    		sms.numero_credito, sms.monto);
                    break;
                }
                
            }
        }
    	}catch(Exception e) {
    		Log.info("Error metodo consumeSMSMasivosNivelRiesgo"+e);
    	}

        return null;
    }
}
