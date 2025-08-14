package crea.fin.ec.webClient;

import lombok.extern.slf4j.Slf4j;
import org.jboss.logging.Logger;
import javax.enterprise.context.ApplicationScoped;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

@Slf4j
@ApplicationScoped
public class WebClient {

    private static final Logger LOG = Logger.getLogger(WebClient.class);

    public String postServices(String url, String data){
        LOG.info("entrooooo POST SERVICE uno");
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .POST(HttpRequest.BodyPublishers.ofString(data))
                //.timeout(Duration.ofSeconds(15)) // Tiempo de espera total
                //.header("Content-Type", "application/x-www-form-urlencoded")
                .build();
        //LOG.info(data);
        try {
        	LOG.info("REQUEST POST SERVICES: "+request);
            HttpResponse<String> respuesta=client.send(request, HttpResponse.BodyHandlers.ofString());
            
            //LOG.info("*** respuesta Client: "+respuesta);
             
            //LOG.info("*** respueta body: "+respuesta.body());

            return respuesta+"-----"+respuesta.body();
        } catch (IOException | InterruptedException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
            return null;
        }
    }

    public String postServicesNotificaciones(String url, String data){
        //LOG.info("entrooooo POST SERVICE");
        //LOG.info(data);
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .POST(HttpRequest.BodyPublishers.ofString(data))
                //.timeout(Duration.ofSeconds(15)) // Tiempo de espera total
                .header("Content-Type", "application/json")
                .build();
        //LOG.info(data);
        try {
            //LOG.info("REQUEST POST SERVICES: "+request);
            HttpResponse<String> respuesta=client.send(request, HttpResponse.BodyHandlers.ofString());

            //LOG.info("*** respuesta Client: "+respuesta);

            //LOG.info("*** respueta body: "+respuesta.body());

            return respuesta.body();
        } catch (IOException | InterruptedException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
            return null;
        }
    }

}
