package crea.fin.ec.controller;

import crea.fin.ec.model.EmailObject;
import crea.fin.ec.service.NotificacionEmail;
import org.jboss.logging.Logger;
import org.json.JSONObject;

import javax.inject.Inject;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import java.io.IOException;
import java.net.URISyntaxException;
import java.text.ParseException;

@Path("/sendmailapi")
public class SendMailApiController {

    private static final Logger LOG = Logger.getLogger(SendMailApiController.class);

    @Inject
    private NotificacionEmail notificacionEmail;

    @POST
    @Produces(MediaType.TEXT_PLAIN)
    public String send(String data) throws URISyntaxException, IOException, ParseException {

        JSONObject jsonData = new JSONObject(data);

        notificacionEmail.enviarNotificacionSocio(jsonData);

        return "Ejecutado desde API";
    }

}