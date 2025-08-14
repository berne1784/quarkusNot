package ec.fin.crea.services;

import com.google.gson.Gson;
import ec.fin.crea.Controller.NotificationsController;
import ec.fin.crea.entity.AudiCorreosDoppler;
import ec.fin.crea.model.WebhookEvent;
import ec.fin.crea.repositories.CoopcreaRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import lombok.extern.slf4j.Slf4j;
import org.jboss.logging.Logger;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.concurrent.CompletableFuture;

@Slf4j
@ApplicationScoped
public class SaveWebhook {
    private static final Logger LOG = Logger.getLogger(SaveWebhook.class);

    @Inject
    CoopcreaRepository coopcreaRepository;

    public CompletableFuture<String> getDopplerFieldsAsync(String data) {
        return CompletableFuture.supplyAsync(() -> {
            Gson gson = new Gson();

            // Convertir el JSON en un objeto de tipo WebhookEvent
            WebhookEvent webhookEvent = gson.fromJson(data, WebhookEvent.class);
            webhookEvent.getAccountName();
            //LOG.info(webhookEvent.getAccountName());
            DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS");
            AudiCorreosDoppler audiCorreosDoppler = new AudiCorreosDoppler();
            audiCorreosDoppler.setFechaSistema(new Date());
            audiCorreosDoppler.setAccountName(webhookEvent.getAccountName());
            audiCorreosDoppler.setEventType(webhookEvent.getEventType());
            audiCorreosDoppler.setEventDate(webhookEvent.getEventDate());
            audiCorreosDoppler.setFailure(webhookEvent.getFailure());
            audiCorreosDoppler.setFailuremessage(webhookEvent.getFailureMessage());
            audiCorreosDoppler.setDeliveryMessageId(webhookEvent.getDelivery().getMessageId());
            audiCorreosDoppler.setDeliveryDate(webhookEvent.getDelivery().getDate());
            audiCorreosDoppler.setDeliveryStatus(webhookEvent.getDelivery().getStatus());
            audiCorreosDoppler.setDeliveryClicks(webhookEvent.getDelivery().getClicks());
            audiCorreosDoppler.setDeliveryOpens(webhookEvent.getDelivery().getOpens());
            audiCorreosDoppler.setDeliverySenderAddress(webhookEvent.getDelivery().getSenderAddress());
            audiCorreosDoppler.setDeliveryRecipientAddress(webhookEvent.getDelivery().getRecipientAddress());
            audiCorreosDoppler.setDeliverySubject(webhookEvent.getDelivery().getSubject());
            coopcreaRepository.saveAudiCorreosDoppler(audiCorreosDoppler);


            // Devuelve un resultado como String, modifica según tus necesidades
            return webhookEvent.toString(); // o cualquier otra representación que necesites
        });
    }

}
