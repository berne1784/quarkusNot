package ec.fin.crea.model;

import lombok.Data;
import org.json.JSONArray;


@Data
public class BodyEmail {

    //@JsonProperty("to")
    public JSONArray recipients;
    public String from_email;
    public String from_name;
    public String subject;
    public String html;
    public JSONArray attachments;

//    @Data
//    public static class Recipients{
//        public JSObject email;
//    }
//
//    @Data
//    public static class Myattachments{
//        public String filename;
//        public String base64_content;
//    }

//    @Data
//    public static class Bcc{
//        public String email;
//    }
//
//    @Data
//    public static class Cc{
//        public String email;
//    }
//
//    @Data
//    public static class From{
//        public String email;
//        public String name;
//    }
//
//    @Data
//    public static class Options{
//        public ArrayList<Cc> cc;
//        public ArrayList<Bcc> bcc;
//    }
//
//    @Data
//    public static class ReplyTo{
//        public String email;
//        public String name;
//    }

}
