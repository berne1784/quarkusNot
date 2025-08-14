package ec.fin.crea.Controller;

import ec.fin.crea.model.ResponseGeneric;
import ec.fin.crea.services.SaveWebhook;
import ec.fin.crea.services.SendEmailServiceService;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.jboss.logging.Logger;
import org.json.JSONObject;

import java.io.IOException;
import java.net.URISyntaxException;
import java.text.ParseException;

@Path("/api")
public class NotificationsController {

    private static final Logger LOG = Logger.getLogger(NotificationsController.class);

    @Inject
    SendEmailServiceService sendEmailServiceService;

    @Inject
    SaveWebhook saveWebhook;

    @GET
    @Produces(MediaType.TEXT_PLAIN)
    public String hello() {

        LOG.info("Ingreso");


        return "Hello RESTEasy";
    }

    @POST
    @Path("/send")
    @Produces(MediaType.TEXT_PLAIN)
    public JSONObject send(String data) throws URISyntaxException, IOException, ParseException {
        LOG.info("INGRESA send");
        LOG.info(data);
        JSONObject jsonData = new JSONObject(data);
        //LOG.info(data);
        ResponseGeneric jsonDataResp =sendEmailServiceService.sendEmail(jsonData);
        LOG.info(jsonDataResp);
        JSONObject json = new JSONObject(jsonDataResp);
        return json;
    }

    @POST
    @Path("/webhook")
    @Produces(MediaType.TEXT_PLAIN)
    public Response webhook(String payload)  {
        LOG.info("INGRESA webhook");
        //LOG.info(payload);
        //System.out.println("Webhook received: " + payload);

        saveWebhook.getDopplerFieldsAsync(payload)
                .thenAccept(result -> {
                    // Maneja el resultado aquí
                    //System.out.println("Resultado: " + result);
                })
                .exceptionally(ex -> {
                    // Maneja cualquier excepción que ocurra
                    ex.printStackTrace();
                    return null;
                });
        LOG.info("SALIDA webhook");
        return Response.ok("Webhook processed").build();
    }

}
