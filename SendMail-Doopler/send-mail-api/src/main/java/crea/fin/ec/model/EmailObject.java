package crea.fin.ec.model;

import lombok.Data;
import org.json.JSONArray;

@Data
public class EmailObject {
    private String subject;
    private String from_email;
    private String from_name;
    private String template;
    public JSONArray recipients;
    private String html;
    public JSONArray attachments;
}
