package crea.fin.ec.model;

import lombok.Data;
import org.json.JSONArray;

@Data
public class BodyEmail {
    public JSONArray recipients;
    public String from_email;
    public String from_name;
    public String subject;
    public String html;
    public JSONArray attachments;

}
