package crea.fin.ec.models;

import lombok.Data;
import netscape.javascript.JSObject;
import org.json.JSONObject;

import java.util.ArrayList;

@Data
public class BodyEmail {

    public HeaderEmail headerEmail;
    public HtmlEmail htmlEmail;

    @Data
    public static class Attachment{
        public String base64_content;
        public String filename;
    }

   @Data
    public static class HeaderEmail{
        public String subject;
        public String from_email;
        public String from_name;
        public int codigo_app_web;
        public ArrayList<Recipient> recipients;
        public ArrayList<Attachment> attachments;
    }

    @Data
    public static class HtmlEmail{
        public String htmlPath;
        public String htmlName;
        public JSONObject htmlFields;
    }



    @Data
    public static class Recipient{
        public String email;
    }

}
