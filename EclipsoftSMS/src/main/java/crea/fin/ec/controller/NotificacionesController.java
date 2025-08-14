package crea.fin.ec.controller;


import com.fasterxml.jackson.core.JsonProcessingException;
import crea.fin.ec.consumo.EclipsoftService;
import crea.fin.ec.consumo.NotificacionesService;
import crea.fin.ec.consumo.ReadFile;
//import crea.fin.ec.models.smsEnvio;
import org.jboss.logging.Logger;
import org.json.JSONObject;

import javax.inject.Inject;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import java.io.IOException;
import java.net.URISyntaxException;
import java.text.ParseException;
import java.util.List;

@Path("/Consulta")
public class NotificacionesController {

    private static final Logger LOG = Logger.getLogger(NotificacionesController.class);

    @Inject
    EclipsoftService equifaxService;

    @Inject
    NotificacionesService notificacionesService;

    @GET
    @Path("/envio24h")
    @Produces(MediaType.TEXT_PLAIN)
    public String envio24h() {
        equifaxService.envioSMSMasivos24h();

        return "SMS Enviados";
    }

    @GET
    @Path("/envio72h")
    @Produces(MediaType.TEXT_PLAIN)
    public String envio72h() {
        equifaxService.envioSMSMasivos72h();

        return "SMS Enviados";
    }

    @GET
    @Path("/envioMailPreventivo")
    @Produces(MediaType.TEXT_PLAIN)
    public String envioMailPreventivo() {
        equifaxService.envioCorreoMasivosPreventivo();

        return "SMS Enviados";
    }

    /////////////////////////////////////////////////COBRANZAS//////////////////////////////////////////////////////

    @GET
    @Path("/campanasCobranzasSMS")
    @Produces(MediaType.TEXT_PLAIN)
    public String campanasCobranzasSMS() {
        equifaxService.campanasCobranzasSMS();

        return "SMS Enviados";
    }

    @GET
    @Path("/campanasCobranzasMail")
    @Produces(MediaType.TEXT_PLAIN)
    public String campanasCobranzasMail() {
        equifaxService.campanasCobranzasMail();

        return "SMS Enviados";
    }

    @GET
    @Path("/campanasSaldosSMSMail")
    @Produces(MediaType.TEXT_PLAIN)
    public String campanasSaldosSMSMail() {
        equifaxService.campanasSaldosSMSMail();

        return "SMS Enviados";
    }

    @GET
    @Path("/campanasTCSMS")
    @Produces(MediaType.TEXT_PLAIN)
    public String campanasTCSMS() {
        equifaxService.campanasTCSMS();

        return "SMS Enviados";
    }

    @GET
    @Path("/campanasTCMail")
    @Produces(MediaType.TEXT_PLAIN)
    public String campanasTCMail() {
        equifaxService.campanasTCMail();

        return "SMS Enviados";
    }

    ////////////////////////////////////////////////EXPIRA PIN TC////////////////////////////////////////////////////////////////

    @GET
    @Path("/tcPinExpiration")
    @Produces(MediaType.TEXT_PLAIN)
    public String tcPinExpiration() throws JsonProcessingException {
        String resp = equifaxService.tcPinExpiration();

        return resp;
    }

    ////////////////////////////////////////////////SMS MASIVO ARCHIVO///////////////////////////////////////////////////////////////

    @POST
    @Path("/sendSMSFile")
    @Produces(MediaType.TEXT_PLAIN)
    public String sendSMSFile(String data) throws IOException, ParseException {
        JSONObject jsonData = new JSONObject(data);
        LOG.info(data);
        //JSONObject htmlFields=  jsonData.getJSONObject("campos_documento");
        String resp = equifaxService.smsFile(jsonData);


        return resp;
    }

    ////////////////////////////////////////////////NOTIFICACIONES PREVENTIVAS Y MORA TC////////////////////////////////////////////////////////////////

    @GET
    @Path("/tcNotiMasivo")
    @Produces(MediaType.TEXT_PLAIN)
    public String tcNotiMasivo() throws IOException, ParseException, URISyntaxException {
        String resp = notificacionesService.sendNotiTcSMSPrev();
        //String resp = notificacionesService.sendNotiTcMailPrev();
        //String resp = notificacionesService.sendNotiTcSMSMora();
        //String resp = notificacionesService.sendNotiTcMailMora();

        return resp;
    }
    @GET
    @Path("/tcNotiMasivo1")
    @Produces(MediaType.TEXT_PLAIN)
    public String tcNotiMasivo1() throws IOException, ParseException, URISyntaxException {
        //String resp = notificacionesService.sendNotiTcSMSPrev();
        String resp = notificacionesService.sendNotiTcMailPrev();
        //String resp = notificacionesService.sendNotiTcSMSMora();
        //String resp = notificacionesService.sendNotiTcMailMora();

        return resp;
    }
    @GET
    @Path("/tcNotiMasivo2")
    @Produces(MediaType.TEXT_PLAIN)
    public String tcNotiMasivo2() throws IOException, ParseException, URISyntaxException {
        //String resp = notificacionesService.sendNotiTcSMSPrev();
        //String resp = notificacionesService.sendNotiTcMailPrev();
        String resp = notificacionesService.sendNotiTcSMSMora();
        //String resp = notificacionesService.sendNotiTcMailMora();

        return resp;
    }

    @GET
    @Path("/tcNotiMasivo3")
    @Produces(MediaType.TEXT_PLAIN)
    public String tcNotiMasivo3() throws IOException, ParseException, URISyntaxException {
        //String resp = notificacionesService.sendNotiTcSMSPrev();
        //String resp = notificacionesService.sendNotiTcMailPrev();
        //String resp = notificacionesService.sendNotiTcSMSMora();
        String resp = notificacionesService.sendNotiTcMailMora();

        return resp;
    }
    @GET
    @Path("/tcNotiMasivo0")
    @Produces(MediaType.TEXT_PLAIN)
    public String tcNotiMasivo0() throws IOException, ParseException, URISyntaxException {
        String resp = notificacionesService.sendNotiTcSMSPrevFP();


        return resp;
    }
    
    ///////////////////////// 	COBRANZAS DE CREDITO SEGUN NIVEL DE RIESGO	///////////////////////	
    
    @GET
    @Path("/envioPreventivoNivelRiesgoSMS")
    @Produces(MediaType.TEXT_PLAIN)
    public String envioPreventivoNivelRiesgoSMS() {
        equifaxService.envioPreventivoNivelRiesgoSMS();

        return "SMS Enviados PreventivoNivelRiesgoSMS";
    }
    
    @GET
    @Path("/envioPreventivoNivelRiesgoEMAIL")
    @Produces(MediaType.TEXT_PLAIN)
    public String envioPreventivoNivelRiesgoEMAIL() {
        equifaxService.envioPreventivoNivelRiesgoEMAIL();

        return "EMAIL  Enviados PreventivosNivelRiesgoEMAIL";
    }
    
    @GET
    @Path("/envioVencidoNivelRiesgoSMS")
    @Produces(MediaType.TEXT_PLAIN)
    public String envioVencidoNivelRiesgoSMS() {
        equifaxService.envioVencidoNivelRiesgoSMS();

        return "SMS VENCIDOS NivelRiesgoSMS";
    }
    
    //RENOMBRAR EL METOODO
    @GET
    @Path("/envioVencidoEMAIL")
    @Produces(MediaType.TEXT_PLAIN)
    public String envioVencidoEMAIL() {
        equifaxService.envioVencidoEMAIL();

        return "EMAIL VENCIDOS EMAIL ";
    }
    /*
    @GET
    @Path("/envioVencidoNoJuridcoSMS")
    @Produces(MediaType.TEXT_PLAIN)
    public String envioVencidoNoJuridicoSMS() {
        equifaxService.envioVencidoNoJuridcoSMS();

        return "SMS VENCDIOS No Jurídicos Enviados";
    }
*/

}
