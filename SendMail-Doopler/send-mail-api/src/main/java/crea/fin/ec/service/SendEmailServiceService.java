package crea.fin.ec.service;

import crea.fin.ec.model.BodyEmail;

import lombok.extern.slf4j.Slf4j;
//import org.apache.commons.io.FileUtils;
import org.jboss.logging.Logger;
import org.json.JSONObject;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.io.File;
import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@ApplicationScoped
public class SendEmailServiceService {

    @Inject
    HttpClienteService httpClienteService;

    private static final Logger LOG = Logger.getLogger(SendEmailServiceService.class);

    public JSONObject sendEmail(JSONObject data) throws URISyntaxException, IOException, ParseException {

        JSONObject respSendEmail = new JSONObject();

        try {

            BodyEmail bodyEmail=new BodyEmail();
            bodyEmail.setSubject(data.getJSONObject("headerEmail").getString("subject"));
            bodyEmail.setFrom_email(data.getJSONObject("headerEmail").getString("from_email"));
            bodyEmail.setFrom_name(data.getJSONObject("headerEmail").getString("from_name"));
            bodyEmail.setRecipients(data.getJSONObject("headerEmail").getJSONArray("recipients"));
            bodyEmail.setAttachments(data.getJSONObject("headerEmail").getJSONArray("attachments"));
            bodyEmail.setHtml(data.getJSONObject("htmlEmail").getString("html"));

            JSONObject jsonObj = new JSONObject(bodyEmail);

            LOG.info("Envio de correo > Asunto " + bodyEmail.getSubject() + " Destino: " + bodyEmail.getRecipients().toString());

            String resp= httpClienteService.postServiceEmail(String.valueOf(jsonObj));

            JSONObject respObj = new JSONObject(resp);

            if (resp == null) {
                respSendEmail.put("RespEmail","ERROR");
                respSendEmail.put("ContenidoEmail",String.valueOf(jsonObj));
                return respSendEmail;
            }

            respSendEmail.put("RespEmail",respObj.getString("message"));
            respSendEmail.put("ContenidoEmail",jsonObj);

        } catch (Exception ex) {
            LOG.info("SendEmailServiceService > Exception: " + ex.getMessage());
        }

        return respSendEmail;

    }


}
