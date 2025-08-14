package crea.fin.ec.service;

import com.google.gson.Gson;

import com.itextpdf.html2pdf.ConverterProperties;
import com.itextpdf.html2pdf.HtmlConverter;
import com.itextpdf.io.codec.Base64;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.jboss.logging.Logger;
import org.json.JSONArray;
import org.json.JSONObject;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.io.ByteArrayOutputStream;
import java.util.Calendar;
import java.util.List;

@ApplicationScoped
public class NotificacionEmail {

    @Inject
    SendEmailServiceService sendEmailServiceService;
    private static final Logger LOG = Logger.getLogger(NotificacionEmail.class);

    public void enviarNotificacionSocio (JSONObject correo) {

        try {

            // Obtener Configuracion Correo:

            JSONObject headerEmail = new JSONObject();
            headerEmail.put("subject", correo.getString("subject"));
            headerEmail.put("from_email", correo.getString("from_email"));
            headerEmail.put("from_name",  correo.getString("from_name"));
            headerEmail.put("template",  correo.getString("template"));
            headerEmail.put("codigo_app_web", 99);

            headerEmail.put("recipients",  correo.getJSONArray("recipients"));

            JSONArray attachments = new JSONArray();

            int contador = 0;

            if (correo.getBoolean("voucher")) {
                // Generar PDF
                String voucher = this.generarPDF(correo.getString("html"));
                String fileName = correo.getString("subject")+".pdf";
                JSONObject attachmentVoucher = new JSONObject();
                attachmentVoucher.put("base64_content", voucher);
                attachmentVoucher.put("filename", fileName);
                attachments.put(contador,attachmentVoucher);
                contador = contador+1;
            }

            if (correo.getJSONArray("attachments").length() > 0) {
                for (Object adjunto: correo.getJSONArray("attachments")) {
                    JSONObject attachment = new JSONObject();
                    attachments.put(contador, adjunto);
                    contador = contador+1;
                }
            }

            headerEmail.put("attachments", attachments);

            JSONObject htmlEmail = new JSONObject();
            htmlEmail.put("html",  correo.getString("html"));

            JSONObject mainObject = new JSONObject();
            mainObject.put("headerEmail", headerEmail);
            mainObject.put("htmlEmail", htmlEmail);

            JSONObject jsonObject  = sendEmailServiceService.sendEmail(mainObject);

        } catch (Exception e) {
            LOG.error("enviarNotificacionSocio > Exception: " + e.getMessage());
        }
    }

    // Pasa una cadena html a PDF
    private String generarPDF (String inputHtml) {
        String base64pdf = "";
        try {
            String htmlAdjuntoCSS = inputHtml.replace("@import url(\"https://fonts.googleapis.com/css2?family=Montserrat:wght@400;600&display=swap\");", "");
            String htmlAdjuntoHeader = htmlAdjuntoCSS.replace("https://ws.crea.fin.ec/CDN/header-correo.jpeg", "/var/www/APIDoppler/header-correo.jpeg");
            String htmlAdjuntoFooter = htmlAdjuntoHeader.replace("https://ws.crea.fin.ec/CDN/footer-correo.png", "/var/www/APIDoppler/footer-correo.png");
            String htmlAdjuntoGif = htmlAdjuntoFooter.replace("https://ws.crea.fin.ec/CDN/tarjeta-animacion.gif", "/var/www/APIDoppler/tarjeta-animacion.gif");
            ByteArrayOutputStream pdfOutputStream = new ByteArrayOutputStream();
            PdfWriter writer = new PdfWriter(pdfOutputStream);
            PdfDocument pdf = new PdfDocument(writer);
            Document document = new Document(pdf);
            // Convertir HTML a PDF
            ConverterProperties converterProperties = new ConverterProperties();
            HtmlConverter.convertToPdf(htmlAdjuntoGif, document.getPdfDocument(), converterProperties);
            byte[] pdfBytes = pdfOutputStream.toByteArray();
            base64pdf = Base64.encodeBytes(pdfBytes);
        } catch (Exception ex) {
            LOG.error("generarPDF >  Exception: " + ex.getMessage());
        }
        return base64pdf;
    }

}
