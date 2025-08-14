package crea.fin.ec.models;

import lombok.Data;
import org.json.JSONObject;

import java.util.ArrayList;

@Data
public class BodyApiNotificaciones {
    private boolean usar_plantilla;
    private int id_plantilla;
    private int codigo_canal;
    private String terminal;
    private ArrayList<EmailDestino> email_destino;
    private ArrayList<Attachment> attachments;
    private JSONObject parametros_plantilla;
    private String asunto;
    private String email_remitente;
    private String titulo;
    private String html;


    // Inner classes
    @Data
    public static class EmailDestino {
        private String email;

    }

    @Data
    public static class Attachment {
        private String base64Content;
        private String filename;


    }
}
