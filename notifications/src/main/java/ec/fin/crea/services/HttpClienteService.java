package ec.fin.crea.services;

import jakarta.enterprise.context.ApplicationScoped;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.jboss.logging.Logger;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;



@Slf4j
@ApplicationScoped
public class HttpClienteService   {

//    @Inject
//    CoopcreaRepository coopcreaRepository;

    @ConfigProperty(name = "urlServiceEmail")
    String urlServiceEmail;

    @ConfigProperty(name = "apiKeyEmail")
    String apiKeyEmail;

    private static final Logger LOG = Logger.getLogger(HttpClienteService.class);

    public String postServiceEmail(String data)  {

        //System.out.println(data);
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(urlServiceEmail))
                .POST(HttpRequest.BodyPublishers.ofString(data))
                .header("authorization",  "Bearer " + apiKeyEmail)
                .header("Content-Type", "application/json")
                .build();

        try {
            //System.out.println(request);
            HttpResponse<String> respuesta=client.send(request, HttpResponse.BodyHandlers.ofString());
            System.out.println("resp "+respuesta);
            LOG.info(respuesta);

            if (respuesta.body().equals("")) {
            System.out.println("vacio");
            return null ;
                }
            return respuesta.body();
        } catch (IOException | InterruptedException e) {
            // TODO Auto-generated catch block
            LOG.info(e.getMessage());
            e.printStackTrace();
            return null;
        }
        }

    }



