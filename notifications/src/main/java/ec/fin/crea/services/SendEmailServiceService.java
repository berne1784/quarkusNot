package ec.fin.crea.services;

import ec.fin.crea.entity.AudEmailNoValidosEntity;
import ec.fin.crea.entity.AudiCorreosEntity;
import ec.fin.crea.entity.PlantillaCorreoEntity;
import ec.fin.crea.model.BodyEmail;
import ec.fin.crea.model.ResponseGeneric;
import ec.fin.crea.repositories.CoopcreaRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import lombok.extern.slf4j.Slf4j;
import org.jboss.logging.Logger;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.math.BigInteger;
import java.net.URISyntaxException;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;

@Slf4j
@ApplicationScoped
public class SendEmailServiceService {

    @Inject
    HttpClienteService httpClienteService;

    @Inject
    CoopcreaRepository coopcreaRepository;


//    @Inject
//    CoopcreaRepository coopcreaRepository;



    private static final Logger LOG = Logger.getLogger(SendEmailServiceService.class);


    public String fillDocumentFields(JSONObject data, String html) throws URISyntaxException, IOException {
//        data=data.replace("[name]", nombre);
//        //System.out.println(data);
//        data=data.replace("[body]", cuerpo);
//        //System.out.println(data);

        Map<String, Object> sourceData = new HashMap<>();
        System.out.println("obtenemos la fuente de datos");
        for (Map.Entry<String, Object> object : data.toMap().entrySet()) {
            // Nombre del objeto
            System.out.println(object.getKey());
            System.out.println(object.getValue());
            //nombre = object.getKey();
            // Inicialmente el objeto es una lista que tiene un Map.
            //valores = getMap(object.getValue());
            //sourceData.put(object.getKey(),object.getValue());
            html=html.replace("["+object.getKey()+"]", object.getValue().toString());
        }

        return html;
    }

    public ResponseGeneric sendEmail(JSONObject data ) throws URISyntaxException, IOException, ParseException {
        JSONArray emails=data.getJSONArray("email_destino");
        //String errores;
        //JSONObject respSendEmail = new JSONObject();

        List<JSONObject> errores=new ArrayList<>();
        emails.forEach(item -> {
            JSONObject jsonObject = (JSONObject) item;
            String email = jsonObject.getString("email");
            AudEmailNoValidosEntity resp=coopcreaRepository.getEmailNoValidos(email);
            if(resp!=null){
                jsonObject.put("error",resp.getAemaTipoError());
                errores.add(jsonObject);
            }
        });
        LOG.info(errores);
        if(errores.size()>0){
//            respSendEmail.put("RespEmail","EERROR AUD_EMAIL_NO_VALIDOS");
//            respSendEmail.put("ContenidoEmail",errores);
//            return respSendEmail;
            ResponseGeneric<Integer> response =new ResponseGeneric<>(false,"ERROR AUD_EMAIL_NO_VALIDOS",1, null);
            return response;
        }
        BodyEmail bodyEmail=new BodyEmail();
        if(data.has("usar_plantilla")){
            if(!data.getBoolean("usar_plantilla")){
                if(!data.has("asunto") || !data.has("email_remitente") ||
                        !data.has("titulo") || !data.has("html")){
                    ResponseGeneric<Integer> response =new ResponseGeneric<>(false,"FALTAN CAMPOS OBLIGATORIOS",1, null);
                    return response;
                }else{
                    bodyEmail.setSubject(data.getString("asunto"));
                    bodyEmail.setFrom_email(data.getString("email_remitente"));
                    bodyEmail.setFrom_name(data.getString("titulo"));
                    bodyEmail.setRecipients(data.getJSONArray("email_destino"));
                    if(data.has("attachments")){
                        bodyEmail.setAttachments(data.getJSONArray("attachments"));
                    }

                    bodyEmail.setHtml(data.getString("html"));
                }

            }else{
                int id_plantilla=data.getInt("id_plantilla");
                PlantillaCorreoEntity respPlantilla=coopcreaRepository.getPlantillaCorreo(id_plantilla);
                LOG.info(respPlantilla.getPlantilla());
                JSONObject htmlFields=  data.getJSONObject("parametros_plantilla");
                String documentContent=respPlantilla.getPlantilla();
                String replaceContent=fillDocumentFields(htmlFields, documentContent);

                bodyEmail.setSubject(respPlantilla.getAsunto());
                bodyEmail.setFrom_email(respPlantilla.getMailRemitente());
                bodyEmail.setFrom_name(respPlantilla.getTitulo());
                bodyEmail.setRecipients(data.getJSONArray("email_destino"));
                if(data.has("attachments")){
                    bodyEmail.setAttachments(data.getJSONArray("attachments"));
                }
                bodyEmail.setHtml(replaceContent);
            }
        }else{
            int id_plantilla=data.getInt("id_plantilla");
            PlantillaCorreoEntity respPlantilla=coopcreaRepository.getPlantillaCorreo(id_plantilla);
            LOG.info(respPlantilla.getPlantilla());
            JSONObject htmlFields=  data.getJSONObject("parametros_plantilla");
            String documentContent=respPlantilla.getPlantilla();
            String replaceContent=fillDocumentFields(htmlFields, documentContent);
            bodyEmail.setSubject(respPlantilla.getAsunto());
            bodyEmail.setFrom_email(respPlantilla.getMailRemitente());
            bodyEmail.setFrom_name(respPlantilla.getTitulo());
            bodyEmail.setRecipients(data.getJSONArray("email_destino"));
            if(data.has("attachments")){
                bodyEmail.setAttachments(data.getJSONArray("attachments"));
            }
            bodyEmail.setHtml(replaceContent);
        }





//        List<BodyEmail.Myattachments> ListAttachments=new ArrayList<>();
//        BodyEmail.Myattachments Attachments = new BodyEmail.Myattachments();
//        Attachments.setFilename(nombrePdf+".pdf");
//        //String pdf="data:application/pdf;base64,"+document;
//        Attachments.setBase64_content(document);
//        //to.email="despinoza@crea.fin.ec";
//        ListAttachments.add(Attachments);
//
//        bodyEmail.setAttachments(ListAttachments);
        System.out.println(bodyEmail);
        JSONObject jsonObj = new JSONObject(bodyEmail);
        System.out.println(jsonObj);
        LOG.info(jsonObj);

        String resp= httpClienteService.postServiceEmail(String.valueOf(jsonObj));
        LOG.info(resp);
        Date fechaInicio = new Date();
        AudiCorreosEntity audit=new AudiCorreosEntity();
        audit.setAsunto(bodyEmail.getSubject());
        audit.setTitulo(bodyEmail.getFrom_name());
        audit.setCodigoCanal(data.getBigInteger("codigo_canal"));
        audit.setMailDestino(String.valueOf(data.getJSONArray("email_destino")));
        JSONObject bodyJSON=new JSONObject(bodyEmail);
        audit.setRequest(String.valueOf(bodyJSON));
        audit.setFechaSistema(fechaInicio);
        audit.setTerminal(data.getString("terminal"));



        if (resp == null) {
            audit.setEstado(0);
            audit.setResponse("ERROR AL ENVIAR EL MENSAJE");
//            respSendEmail.put("RespEmail","ERROR");
//            respSendEmail.put("ContenidoEmail",String.valueOf(jsonObj));
//            return respSendEmail;

            ResponseGeneric<Integer> response =new ResponseGeneric<>(false,"ERROR AUD_EMAIL_NO_VALIDOS",1,null);
            return response;
        }

        System.out.println(resp);
        JSONObject respObj = new JSONObject(resp);
        System.out.println(respObj);
        //System.out.println(respObj.get("message"));

        if(respObj.has("message")) {
            if (respObj.getString("message").equals("Message successfully created")) {
                System.out.println("guardar datos tabla email");

                String id="1";
                if(respObj.has("createdResourceId")){
                    id=respObj.getString("createdResourceId");
                }
                audit.setIdDoppler(id);
                audit.setEstado(1);
                audit.setResponse(resp);
                BigInteger emailEnviado=coopcreaRepository.saveAudiCorreos(audit);
//                DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
//                Date fechahoy = new Date();
//                String dateG = dateFormat.format(fechahoy);
//                Date fechaG = dateFormat.parse(dateG);
//            Audi_envio_correos audit=new Audi_envio_correos();
//            audit.setAsunto(bodyEmail.getSubject());
//            audit.setTitulo(bodyEmail.getSubject());
//            audit.setCuerpo(bodyEmail.getHtml());
//            audit.setMail_destino(String.valueOf(bodyEmail.getRecipients()));
//            audit.setFecha_sistema(fechaG);
//            audit.setCodigo_app_web(data.getJSONObject("headerEmail").getLong("codigo_app_web"));
//            Long emailEnviado=coopcreaRepository.saveAudiEnvioCorreos(audit);
                //System.out.println(emailEnviado);
                //LOG.info(emailEnviado);

                ResponseGeneric<Integer> response = new ResponseGeneric<>(true, respObj.getString("message"), 1,id);
                return response;
            } else {
                audit.setEstado(0);
                audit.setResponse(resp);
                BigInteger emailEnviado=coopcreaRepository.saveAudiCorreos(audit);
                String id="1";
                if(respObj.has("createdResourceId")){
                    id=respObj.getString("createdResourceId");
                }
                ResponseGeneric<Integer> response = new ResponseGeneric<>(false, respObj.getString("message"), 1,id);
                return response;
            }
        }else{
            audit.setEstado(0);
            audit.setResponse(resp);
            BigInteger emailEnviado=coopcreaRepository.saveAudiCorreos(audit);
            ResponseGeneric<JSONObject> response = new ResponseGeneric<>(false, respObj.getString("detail"), respObj,null);
            return response;
        }
//        respSendEmail.put("RespEmail",respObj.getString("message"));
//        respSendEmail.put("ContenidoEmail",jsonObj);
//        return respSendEmail;
        //return null;

    }


}
