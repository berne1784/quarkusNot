package ec.fin.crea.model;

import lombok.Data;

import java.math.BigInteger;
import java.util.List;

@Data
public class WebhookEvent {
    private String accountName;
    private BigInteger eventType;
    private String eventDate;
    private String sourceUserAgent;
    private String sourceIPAddress;
    private String deliverySigningDomain;
    private String linkUrl;
    private String unsubscriptionOrigin;
    private String failure;
    private String failureMessage;
    private Delivery delivery;
    private List<Object> messageMetadata;
    private List<Link> _links;

    // Getters and setters


    @Data
    public class Delivery {
        private String messageId;
        private String id;
        private String date;
        private BigInteger opens;
        private BigInteger clicks;
        private BigInteger type;
        private BigInteger status;
        private String senderAddress;
        private String recipientAddress;
        private String recipientName;
        private String sendingIPAddress;
        private String bounceType;
        private String subject;
        private String templateId;
        private List<Object> _links;

        // Getters and setters
    }

    @Data
    public class Link {
        private String Href;
        private String Description;
        private Relation Relation;

        // Getters and setters
    }

    @Data
    public class Relation {
        private String InputModel;
        private String OutputModel;
        private BigInteger Method;
        private String RelationName;
        private boolean IsVirtual;

        // Getters and setters
    }

}

