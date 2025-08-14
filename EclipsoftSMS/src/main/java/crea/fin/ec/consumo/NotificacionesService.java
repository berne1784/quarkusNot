package crea.fin.ec.consumo;

import crea.fin.ec.models.*;
import crea.fin.ec.repositories.CoopcreaRepository;
import crea.fin.ec.service.*;
import crea.fin.ec.webClient.WebClient;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.jboss.logging.Logger;
import org.json.JSONObject;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.io.IOException;
import java.math.BigDecimal;
import java.net.URISyntaxException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.Date;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.List;

@ApplicationScoped
public class NotificacionesService {

    private static final Logger LOG = Logger.getLogger(NotificacionesService.class);

    @Inject
    CoopcreaRepository coopcreaRepository;
    @Inject
    ReadFile readFile;
    String secuenciaGerenal = "";

    @ConfigProperty(name = "diaPagoTC")
    String diaPagoTC;

    @ConfigProperty(name = "nombreEmailTCPrev")
    String nombreEmailTCPrev;

    @ConfigProperty(name = "nombreEmailTCMora")
    String nombreEmailTCMora;

    @ConfigProperty(name = "asuntoEmailTCPrev")
    String asuntoEmailTCPrev;

    @ConfigProperty(name = "asuntoEmailTCMora")
    String asuntoEmailTCMora;

    @ConfigProperty(name = "remitenteEnvioEmailTC")
    String remitenteEnvioEmailTC;

    @ConfigProperty(name = "codigoAppWebTC")
    String codigoAppWebTC;

    @ConfigProperty(name = "htmlPathTC")
    String htmlPathTC;

    @ConfigProperty(name = "emisorSMSTcCortePrev")
    String emisorSMSCortePrev;

    @ConfigProperty(name = "emisorSMSTcPagoPrev")
    String emisorSMSPagoPrev;

    @ConfigProperty(name = "emisorSMSTc130Mora")
    String emisorSMS130Mora;

    @ConfigProperty(name = "emisorSMSTc31Mora")
    String emisorSMS31Mora;

    @ConfigProperty(name = "urlWebClienteNotificaciones")
    String urlWebClienteNotificaciones ;

    @ConfigProperty(name = "notiSMSTcPrev")
    String notiSMSTcPrev;

    @ConfigProperty(name = "notiEmailTcPrev")
    String notiEmailTcPrev;

    @ConfigProperty(name = "notiSMSTcMora")
    String notiSMSTcMora;

    @ConfigProperty(name = "notiSMSTcMoraVenci")
    String notiSMSTcMoraVenci;

    @ConfigProperty(name = "notiEmailTcMora")
    String notiEmailTcMora;

    @ConfigProperty(name = "clavehd5")
    String clavehd5;

    @ConfigProperty(name = "servicioEC")
    String servicioEC;

    @ConfigProperty(name = "emisorEC")
    String emisorEC;

    @ConfigProperty(name = "loginEC")
    String loginEC;

    @ConfigProperty(name = "pwdEC")
    String pwdEC;

    @ConfigProperty(name = "nombreEjecuta")
    String nombreEjecuta;

    @ConfigProperty(name = "urlCaptecTc")
    String urlCaptecTc;

    @Inject
    WebClient webcliente;

    @Inject
    EclipsoftService eclipsoftService;

    public String sendNotiTcSMSPrev() throws ParseException, IOException, URISyntaxException {
        LOG.info("sendNotiTcSMSPrev");

        List<tc_ciclo_de_facturacion> listResult = coopcreaRepository.getTc_ciclo_de_facturacion();
        //String fechaCorte= String.valueOf(listResult.get(0).getFechadecorte()).substring(0,10);
        //System.out.println("fecha corte: " + fechaCorte);
        String fechaCorte = String.valueOf(listResult.get(0).getDiacorte());

        int diaCorteN = Integer.parseInt(fechaCorte);
        int diaPagoN = Integer.parseInt(diaPagoTC);

        // Fecha actual
        LocalDate fechaActual = LocalDate.now();

        LOG.info("*********FECHA DE HOY ****** "+fechaActual);

        // Fecha del día 19 del mes actual
        LocalDate fechaObjetivoCorteSMS = LocalDate.of(fechaActual.getYear(), fechaActual.getMonth(), diaCorteN + 1);

        // Fecha del día 03 del mes actual
        LocalDate fechaObjetivoPagoSMS = LocalDate.of(fechaActual.getYear(), fechaActual.getMonth(), diaPagoN - 2);


        // Verificar si el 19 cae en fin de semana
        if (fechaObjetivoCorteSMS.getDayOfWeek() == DayOfWeek.SATURDAY || fechaObjetivoCorteSMS.getDayOfWeek() == DayOfWeek.SUNDAY) {
            // Ajustar la fecha al próximo lunes si cae en fin de semana
            fechaObjetivoCorteSMS = fechaObjetivoCorteSMS.with(TemporalAdjusters.next(DayOfWeek.MONDAY));
        }
        LOG.info("*********FECHA OBJETIVO ****** "+fechaObjetivoCorteSMS);
        // Si la fecha actual coincide con la fecha de envío 19, proceder con el envío
        if (fechaActual.equals(fechaObjetivoCorteSMS)) {
            LOG.info("Enviar sms 19");

            secuenciaGerenal = coopcreaRepository.getSecuenciaGeneral();
            List<Object[]> results = coopcreaRepository.getTc_noti_masi("PM");

            if (results.size() > 0) {
                int numPeticiones = 0;

                int batchSize = 20;
                List<smsEnvio> batch = new ArrayList<>(batchSize);
                DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                java.util.Date fechahoy = new java.util.Date();
                String date = dateFormat.format(fechahoy);
                java.util.Date fecha = dateFormat.parse(date);
                Date fechaSQL = new java.sql.Date(fecha.getTime());
                String asunto = asuntoEmailTCPrev;

                coopcreaRepository.setGeneralSMS(2, fechaSQL, secuenciaGerenal, asunto, "1");

                for (Object[] row : results) {
                    int diasMora = Integer.parseInt(String.valueOf(row[6]));
                    String ttc_identificacion = String.valueOf(row[0]);
                    String ttc_tipo = String.valueOf(row[1]);
                    String ttc_tipo_IDENTIFICACION = String.valueOf(row[2]);
                    String TTC_NOMBRECLIENTE = String.valueOf(row[3]);
                    String ttc_monto_total = String.valueOf(row[4]);
                    String ttc_monto = String.valueOf(row[5]);
                    String TTC_DIAS = String.valueOf(row[6]);
                    String TTC_FCHPROCESO = String.valueOf(row[7]);
                    //Date TTC_FCHPROCESO = (Date) row[7];
                    String ttc_fecha_ven = String.valueOf(row[8]);
                    String ttc_cod_err = String.valueOf(row[9]);
                    String ES_VENCIDO = String.valueOf(row[10]);
                    String TTC_MONTO_MENSUAL = String.valueOf(row[11]);
                    String ttc_email = String.valueOf(row[12]);
                    String ttc_celular = String.valueOf(row[13]);
                    String ttc_codigoSocio = String.valueOf(row[14]);
                    String TTC_TARJETA = String.valueOf(row[15]);

                    SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd");

                    // Convertir la cadena a un objeto Date
                    Date fechaProceso = new java.sql.Date(formatter.parse(TTC_FCHPROCESO).getTime());

                    // Procesa cada fila según tus necesidades
                    //System.out.println("Identificación: " + ttc_identificacion);

                    JSONObject fileFields=  new JSONObject();
                    String file=htmlPathTC+notiSMSTcPrev;
                    String documentContent=readFile.readDocument(file);
                    fileFields.put("montoMin",ttc_monto);
                    fileFields.put("cuotaTotal",TTC_MONTO_MENSUAL);
                    fileFields.put("fechaPago",ttc_fecha_ven);
                    String replaceContent=readFile.fillDocumentFields(fileFields, documentContent);

                    smsEnvio modelosms = new smsEnvio();
                    modelosms.setCelular(ttc_celular);
                    //modelosms.setCelular("0987115846");
                    modelosms.setFecha(fechaProceso);
                    modelosms.setCodigoSocio(Integer.parseInt(ttc_codigoSocio));
                    modelosms.setTexto(replaceContent);
                    //modelosms.setNumero_credito(Integer.parseInt(TTC_TARJETA));
                    modelosms.setMonto(new BigDecimal(ttc_monto_total));
                    //modelosms.setRefinanciado(rs.getString("REFINANCIADO"));
                    batch.add(modelosms);

                    //GUARDAR AUDITORIA NOTIFICACIONES PREV MORA
                    DateFormat dateFormat1 = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                    java.util.Date fechahoy1 = new java.util.Date();
                    String date1 = dateFormat1.format(fechahoy1);
                    java.util.Date fecha1 = dateFormat1.parse(date1);
                    Date fechaSQL1 = new java.sql.Date(fecha1.getTime());
                    TcNotificacionesPrevMora notPrevMora = new TcNotificacionesPrevMora();
                    notPrevMora.setFechaEnvio(fechaSQL1);
                    notPrevMora.setIdentificacion(ttc_identificacion);
                    notPrevMora.setNombre(TTC_NOMBRECLIENTE);
                    notPrevMora.setCanalEnvio("SMS");
                    notPrevMora.setTipoNotificacion("PREVENTIVO");
                    notPrevMora.setEmail(ttc_email);
                    notPrevMora.setCelular(ttc_celular);
                    notPrevMora.setDiasMora(TTC_DIAS);
                    notPrevMora.setEstaodNotificacion(secuenciaGerenal);
                    coopcreaRepository.saveTcNotificacionesPrevMora(notPrevMora);

                    if (batch.size() == 20) {
                        numPeticiones++;
                        LOG.info("Se manda batch #" + numPeticiones);
                        LOG.info(batch);
                        serviceSMSMasivos(batch, asunto,secuenciaGerenal); // Enviar el lote de SMS
                        batch.clear();
                    }

                }

                if (!batch.isEmpty()) {
                    numPeticiones++;
                    LOG.info("Se manda batch #" + numPeticiones);
                    serviceSMSMasivos(batch, asunto,secuenciaGerenal); // Enviar el último lote de SMS restante
                }

                String rp = "NÚMERO DE SMS ENVIADOS: " + results.size() + ", NÚMERO DE SECUENCIA: " + secuenciaGerenal;

                return rp;
            }

        }else{
            LOG.info("No se envía la notificación hoy" );
        }



        return null;
    }

    public String sendNotiTcSMSPrevFP() throws ParseException, IOException, URISyntaxException {
        LOG.info("sendNotiTcSMSPrevFP");

        List<tc_ciclo_de_facturacion> listResult = coopcreaRepository.getTc_ciclo_de_facturacion();
        //String fechaCorte= String.valueOf(listResult.get(0).getFechadecorte()).substring(0,10);
        //System.out.println("fecha corte: " + fechaCorte);
        String fechaCorte = String.valueOf(listResult.get(0).getDiacorte());

        int diaCorteN = Integer.parseInt(fechaCorte);
        int diaPagoN = Integer.parseInt(diaPagoTC);

        // Fecha actual
        LocalDate fechaActual = LocalDate.now();

        LOG.info("*********FECHA DE HOY ****** "+fechaActual);

        // Fecha del día 03 del mes actual
        LocalDate fechaObjetivoPagoSMS = LocalDate.of(fechaActual.getYear(), fechaActual.getMonth(), diaPagoN - 2);
        LOG.info("*********FECHA DE OBJETIVO ****** "+fechaObjetivoPagoSMS);
        // Si la fecha actual coincide con la fecha de envío 03, proceder con el envío
        if (fechaActual.equals(fechaObjetivoPagoSMS)) {
            LOG.info("Enviar sms 03");

            secuenciaGerenal = coopcreaRepository.getSecuenciaGeneral();
            List<Object[]> results = coopcreaRepository.getTc_noti_masi("PM");

            if (results.size() > 0) {
                int numPeticiones = 0;

                int batchSize = 20;
                List<smsEnvio> batch = new ArrayList<>(batchSize);
                DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                java.util.Date fechahoy = new java.util.Date();
                String date = dateFormat.format(fechahoy);
                java.util.Date fecha = dateFormat.parse(date);
                Date fechaSQL = new java.sql.Date(fecha.getTime());
                String asunto = asuntoEmailTCPrev;

                coopcreaRepository.setGeneralSMS(2, fechaSQL, secuenciaGerenal, asunto, "1");

                for (Object[] row : results) {
                    int diasMora = Integer.parseInt(String.valueOf(row[6]));
                    String ttc_identificacion = String.valueOf(row[0]);
                    String ttc_tipo = String.valueOf(row[1]);
                    String ttc_tipo_IDENTIFICACION = String.valueOf(row[2]);
                    String TTC_NOMBRECLIENTE = String.valueOf(row[3]);
                    String ttc_monto_total = String.valueOf(row[4]);
                    String ttc_monto = String.valueOf(row[5]);
                    String TTC_DIAS = String.valueOf(row[6]);
                    String TTC_FCHPROCESO = String.valueOf(row[7]);
                    //Date TTC_FCHPROCESO = (Date) row[7];
                    String ttc_fecha_ven = String.valueOf(row[8]);
                    String ttc_cod_err = String.valueOf(row[9]);
                    String ES_VENCIDO = String.valueOf(row[10]);
                    String TTC_MONTO_MENSUAL = String.valueOf(row[11]);
                    String ttc_email = String.valueOf(row[12]);
                    String ttc_celular = String.valueOf(row[13]);
                    String ttc_codigoSocio = String.valueOf(row[14]);
                    String TTC_TARJETA = String.valueOf(row[15]);

                    SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd");

                    // Convertir la cadena a un objeto Date
                    Date fechaProceso = new java.sql.Date(formatter.parse(TTC_FCHPROCESO).getTime());

                    // Procesa cada fila según tus necesidades
                    //System.out.println("Identificación: " + ttc_identificacion);

                    JSONObject fileFields=  new JSONObject();
                    String file=htmlPathTC+notiSMSTcPrev;
                    String documentContent=readFile.readDocument(file);
                    fileFields.put("montoMin",ttc_monto);
                    fileFields.put("cuotaTotal",TTC_MONTO_MENSUAL);
                    fileFields.put("fechaPago",ttc_fecha_ven);
                    String replaceContent=readFile.fillDocumentFields(fileFields, documentContent);

                    smsEnvio modelosms = new smsEnvio();
                    modelosms.setCelular(ttc_celular);
                    //modelosms.setCelular("0987115846");
                    //modelosms.setCelular("0992883555");
                    modelosms.setFecha(fechaProceso);
                    modelosms.setCodigoSocio(Integer.parseInt(ttc_codigoSocio));
                    modelosms.setTexto(replaceContent);
                    //modelosms.setNumero_credito(Integer.parseInt(TTC_TARJETA));
                    modelosms.setMonto(new BigDecimal(ttc_monto_total));
                    //modelosms.setRefinanciado(rs.getString("REFINANCIADO"));
                    batch.add(modelosms);

                    //GUARDAR AUDITORIA NOTIFICACIONES PREV MORA
                    DateFormat dateFormat1 = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                    java.util.Date fechahoy1 = new java.util.Date();
                    String date1 = dateFormat1.format(fechahoy1);
                    java.util.Date fecha1 = dateFormat1.parse(date1);
                    Date fechaSQL1 = new java.sql.Date(fecha1.getTime());
                    TcNotificacionesPrevMora notPrevMora = new TcNotificacionesPrevMora();
                    notPrevMora.setFechaEnvio(fechaSQL1);
                    notPrevMora.setIdentificacion(ttc_identificacion);
                    notPrevMora.setNombre(TTC_NOMBRECLIENTE);
                    notPrevMora.setCanalEnvio("SMS");
                    notPrevMora.setTipoNotificacion("PREVENTIVO");
                    notPrevMora.setEmail(ttc_email);
                    notPrevMora.setCelular(ttc_celular);
                    notPrevMora.setDiasMora(TTC_DIAS);
                    notPrevMora.setEstaodNotificacion(secuenciaGerenal);
                    coopcreaRepository.saveTcNotificacionesPrevMora(notPrevMora);

                    if (batch.size() == 20) {
                        numPeticiones++;
                        LOG.info("Se manda batch #" + numPeticiones);
                        LOG.info(batch);
                        serviceSMSMasivos(batch, asunto,secuenciaGerenal); // Enviar el lote de SMS
                        batch.clear();
                    }


                }

                if (!batch.isEmpty()) {
                    numPeticiones++;
                    LOG.info("Se manda batch #" + numPeticiones);


                    serviceSMSMasivos(batch, asunto,secuenciaGerenal); // Enviar el último lote de SMS restante
                }

                String rp = "NÚMERO DE SMS ENVIADOS: " + results.size() + ", NÚMERO DE SECUENCIA: " + secuenciaGerenal;

                return rp;
            }

        }else{
            LOG.info("No se envía la notificación hoy" );
        }

//        List<Object[]> results = coopcreaRepository.getTc_noti_masi("PR");
//        System.out.println(results.size());


        return null;
    }

    public String sendNotiTcMailPrev() throws ParseException, IOException, URISyntaxException {
        LOG.info("sendNotiTcMailPrev");
        int diaPagoN = Integer.parseInt(diaPagoTC);
        // Fecha actual
        LocalDate fechaActual = LocalDate.now();

        LOG.info("*********FECHA DE HOY ****** "+fechaActual);
        // Fecha del día 04 del mes actual
        LocalDate fechaObjetivoSMS = LocalDate.of(fechaActual.getYear(), fechaActual.getMonth(), diaPagoN - 1);


        // Verificar si el 4 cae en fin de semana
        if (fechaObjetivoSMS.getDayOfWeek() == DayOfWeek.SATURDAY || fechaObjetivoSMS.getDayOfWeek() == DayOfWeek.SUNDAY) {
            // Ajustar la fecha al último día hábil (viernes) si cae en fin de semana
            fechaObjetivoSMS = fechaObjetivoSMS.with(TemporalAdjusters.previous(DayOfWeek.FRIDAY));
        }
        LOG.info("*********FECHA OBJETIVO ****** "+fechaObjetivoSMS);
        // Si la fecha actual coincide con la fecha de envío 04, proceder con el envío
        if (fechaActual.equals(fechaObjetivoSMS)) {
            LOG.info("Enviar email 04");
            //secuenciaGerenal = coopcreaRepository.getSecuenciaGeneral();
            List<Object[]> results = coopcreaRepository.getTc_noti_masi("PM");

            if (results.size() > 0) {
                for (Object[] row : results) {
                    int diasMora = Integer.parseInt(String.valueOf(row[6]));
                    String ttc_identificacion = String.valueOf(row[0]);
                    String ttc_tipo = String.valueOf(row[1]);
                    String ttc_tipo_IDENTIFICACION = String.valueOf(row[2]);
                    String TTC_NOMBRECLIENTE = String.valueOf(row[3]);
                    String ttc_monto_total = String.valueOf(row[4]);
                    String ttc_monto = String.valueOf(row[5]);
                    String TTC_DIAS = String.valueOf(row[6]);
                    String TTC_FCHPROCESO = String.valueOf(row[7]);
                    //Date TTC_FCHPROCESO = (Date) row[7];
                    String ttc_fecha_ven = String.valueOf(row[8]);
                    String ttc_cod_err = String.valueOf(row[9]);
                    String ES_VENCIDO = String.valueOf(row[10]);
                    String TTC_MONTO_MENSUAL = String.valueOf(row[11]);
                    String ttc_email = String.valueOf(row[12]);
                    String ttc_celular = String.valueOf(row[13]);
                    String ttc_codigoSocio = String.valueOf(row[14]);
                    String TTC_TARJETA = String.valueOf(row[15]);

                    // Procesa cada fila según tus necesidades
                    System.out.println("Identificación: " + ttc_identificacion);

                    //ENVÍO EMAIL NOTIFICACION
                    BodyApiNotificaciones bodyNotificaciones = new BodyApiNotificaciones();
                    bodyNotificaciones.setUsar_plantilla(false);
                    bodyNotificaciones.setCodigo_canal(Integer.parseInt(codigoAppWebTC));
                    bodyNotificaciones.setTerminal("MICROSERVICIO SMS MASIVO");
                    BodyApiNotificaciones.EmailDestino emailDestino = new BodyApiNotificaciones.EmailDestino();
                    emailDestino.setEmail(ttc_email);
                    //emailDestino.setEmail("jcaguana@crea.fin.ec");
                    ArrayList<BodyApiNotificaciones.EmailDestino> arrayEmailDestino = new ArrayList<>();
                    arrayEmailDestino.add(emailDestino);
                    bodyNotificaciones.setEmail_destino(arrayEmailDestino);
                    ArrayList<BodyApiNotificaciones.Attachment> arrayAttachment = new ArrayList<>();
                    bodyNotificaciones.setAttachments(arrayAttachment);
                    bodyNotificaciones.setAsunto(asuntoEmailTCPrev);
                    bodyNotificaciones.setEmail_remitente(remitenteEnvioEmailTC);
                    bodyNotificaciones.setTitulo(nombreEmailTCPrev);

                    String file=htmlPathTC+notiEmailTcPrev;
                    //String file="/home/smsMasivoCreditos/html/"+notiEmailTcPrev;
                    String documentContent=readFile.readDocument(file);

                    JSONObject infoTC=  new JSONObject();
                    infoTC.put("codigoSocio",ttc_codigoSocio);
                    infoTC.put("cedula",ttc_identificacion);
                    LOG.info(infoTC);

                   // String respTC = webcliente.postServicesNotificaciones(urlCaptecTc , infoTC.toString());
                    LOG.info(TTC_TARJETA);
                    String respTC= coopcreaRepository.getTcMask(TTC_TARJETA);
                    LOG.info(respTC);
                    TTC_TARJETA = "XXXXXXXXXXXX";
                    if(respTC!=null){
                        TTC_TARJETA=respTC;
                    }
                    LOG.info(TTC_TARJETA);

                    JSONObject fileFields=  new JSONObject();
                    fileFields.put("name", TTC_NOMBRECLIENTE);
                    fileFields.put("tarjeta", TTC_TARJETA);
                    fileFields.put("montoMin", ttc_monto);
                    fileFields.put("cuotaTotal", TTC_MONTO_MENSUAL);
                    fileFields.put("fechaPago", ttc_fecha_ven);
                    String replaceContent=readFile.fillDocumentFields(fileFields, documentContent);

                    bodyNotificaciones.setHtml(replaceContent);

                    JSONObject jsonEnvio = new JSONObject(bodyNotificaciones);
                    LOG.info(jsonEnvio);
                    LOG.info(urlWebClienteNotificaciones );
                    LOG.info(jsonEnvio.toString());

                    String estadoNoti;
                    String resp = webcliente.postServicesNotificaciones(urlWebClienteNotificaciones , jsonEnvio.toString());
                    estadoNoti=resp;
                    if(resp!=null){
                        JSONObject jsonResp = new JSONObject(resp);
                        if(jsonResp.has("success")){
                            if(jsonResp.getBoolean("success")){
                                estadoNoti="OK";
                            } else{
                                estadoNoti="ERROR";
                            }
                        }
                    }

                    LOG.info("RESPUESTA EMAIL");
                    LOG.info(resp);

                    //GUARDAR AUDITORIA NOTIFICACIONES PREV MORA
                    DateFormat dateFormat1 = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                    java.util.Date fechahoy1 = new java.util.Date();
                    String date1 = dateFormat1.format(fechahoy1);
                    java.util.Date fecha1 = dateFormat1.parse(date1);
                    Date fechaSQL1 = new java.sql.Date(fecha1.getTime());
                    TcNotificacionesPrevMora notPrevMora = new TcNotificacionesPrevMora();
                    notPrevMora.setFechaEnvio(fechaSQL1);
                    notPrevMora.setIdentificacion(ttc_identificacion);
                    notPrevMora.setNombre(TTC_NOMBRECLIENTE);
                    notPrevMora.setCanalEnvio("MAIL");
                    notPrevMora.setTipoNotificacion("PREVENTIVO");
                    notPrevMora.setEmail(ttc_email);
                    notPrevMora.setCelular(ttc_celular);
                    notPrevMora.setDiasMora(TTC_DIAS);
                    notPrevMora.setEstaodNotificacion(estadoNoti);
                    coopcreaRepository.saveTcNotificacionesPrevMora(notPrevMora);


                }
            }


        }else{
            LOG.info("NO SE ENVIA LA NOTIFICACION HOY");
        }


        return null;
    }

    public String sendNotiTcSMSMora() throws ParseException, IOException, URISyntaxException {

        LocalDate fechaActual = LocalDate.now();

        DayOfWeek diaSemana = fechaActual.getDayOfWeek();


        DateTimeFormatter formateador = DateTimeFormatter.ofPattern("yyyy/MM/dd");
        String fechaFormateada = fechaActual.format(formateador);

        LOG.info("*********FECHA DE HOY ****** "+fechaActual);
        //LOG.info("*********FECHA OBJETIVO ****** "+fechaObjetivoSMS);

        int existe = coopcreaRepository.getFinFeriado(fechaFormateada);

        if(existe==0) {

            // Verificar si la fecha es lunes, miércoles o viernes
            if (diaSemana == DayOfWeek.MONDAY || diaSemana == DayOfWeek.WEDNESDAY || diaSemana == DayOfWeek.FRIDAY) {
                // Obtener tarjetas vencidas entre 1 y 30 días
                LOG.info("SI SE ENVIA HOY LA NOTIFICACION" );
                //List<String> tarjetasVencidas = obtenerTarjetasVencidas(1, 30);
                secuenciaGerenal = coopcreaRepository.getSecuenciaGeneral();
                List<Object[]> results = coopcreaRepository.getTc_noti_masi("PR");
                if (results.size() > 0) {


                    int numPeticiones = 0;

                    int batchSize = 20;
                    List<smsEnvio> batch = new ArrayList<>(batchSize);
                    DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                    java.util.Date fechahoy = new java.util.Date();
                    String date = dateFormat.format(fechahoy);
                    java.util.Date fecha = dateFormat.parse(date);
                    Date fechaSQL = new java.sql.Date(fecha.getTime());
                    String asunto = asuntoEmailTCMora;

                    coopcreaRepository.setGeneralSMS(2, fechaSQL, secuenciaGerenal, asunto, "1");

                    for (Object[] row : results) {
                        int diasMora = Integer.parseInt(String.valueOf(row[6]));
                        String ttc_identificacion = String.valueOf(row[0]);
                        String ttc_tipo = String.valueOf(row[1]);
                        String ttc_tipo_IDENTIFICACION = String.valueOf(row[2]);
                        String TTC_NOMBRECLIENTE = String.valueOf(row[3]);
                        String ttc_monto_total = String.valueOf(row[4]);
                        String ttc_monto = String.valueOf(row[5]);
                        String TTC_DIAS = String.valueOf(row[6]);
                        String TTC_FCHPROCESO = String.valueOf(row[7]);
                        //Date TTC_FCHPROCESO = (Date) row[7];
                        String ttc_fecha_ven = String.valueOf(row[8]);
                        String ttc_cod_err = String.valueOf(row[9]);
                        String ES_VENCIDO = String.valueOf(row[10]);
                        String TTC_MONTO_MENSUAL = String.valueOf(row[11]);
                        String ttc_email = String.valueOf(row[12]);
                        String ttc_celular = String.valueOf(row[13]);
                        String ttc_codigoSocio = String.valueOf(row[14]);
                        String TTC_TARJETA = String.valueOf(row[14]);


                        String file;

                        // Verificar si los dias de mora estan entre 1 y 30
                        if (diasMora >= 1 && diasMora <= 30) {

                            file = htmlPathTC + notiSMSTcMora;

                        } else { // Verificar si los dias de mora son mayores a 30

                            file = htmlPathTC + notiSMSTcMoraVenci;

                        }

                        SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd");

                        // Convertir la cadena a un objeto Date
                        Date fechaProceso = new java.sql.Date(formatter.parse(TTC_FCHPROCESO).getTime());

                        // Procesa cada fila según tus necesidades
                        //System.out.println("Identificación: " + ttc_identificacion);

                        JSONObject fileFields = new JSONObject();

                        String documentContent = readFile.readDocument(file);
                        fileFields.put("dias", TTC_DIAS);
                        fileFields.put("montoMin", ttc_monto);
                        fileFields.put("cuotaTotal", TTC_MONTO_MENSUAL);
                        fileFields.put("montoTotal", ttc_monto_total);
                        String replaceContent = readFile.fillDocumentFields(fileFields, documentContent);

                        smsEnvio modelosms = new smsEnvio();
                        modelosms.setCelular(ttc_celular);
                        //modelosms.setCelular("0987115846");
                        //modelosms.setCelular("0992883555");
                        modelosms.setFecha(fechaProceso);
                        modelosms.setCodigoSocio(Integer.parseInt(ttc_codigoSocio));
                        modelosms.setTexto(replaceContent);
                        // modelosms.setNumero_credito(Integer.parseInt(TTC_TARJETA));
                        modelosms.setMonto(new BigDecimal(ttc_monto_total));
                        //modelosms.setRefinanciado(rs.getString("REFINANCIADO"));
                        batch.add(modelosms);

                        //GUARDAR AUDITORIA NOTIFICACIONES PREV MORA
                        DateFormat dateFormat1 = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                        java.util.Date fechahoy1 = new java.util.Date();
                        String date1 = dateFormat1.format(fechahoy1);
                        java.util.Date fecha1 = dateFormat1.parse(date1);
                        Date fechaSQL1 = new java.sql.Date(fecha1.getTime());
                        TcNotificacionesPrevMora notPrevMora = new TcNotificacionesPrevMora();
                        notPrevMora.setFechaEnvio(fechaSQL1);
                        notPrevMora.setIdentificacion(ttc_identificacion);
                        notPrevMora.setNombre(TTC_NOMBRECLIENTE);
                        notPrevMora.setCanalEnvio("SMS");
                        notPrevMora.setTipoNotificacion("MORA");
                        notPrevMora.setEmail(ttc_email);
                        notPrevMora.setCelular(ttc_celular);
                        notPrevMora.setDiasMora(TTC_DIAS);
                        notPrevMora.setEstaodNotificacion(secuenciaGerenal);
                        coopcreaRepository.saveTcNotificacionesPrevMora(notPrevMora);

                        if (batch.size() == 20) {
                            numPeticiones++;
                            LOG.info("Se manda batch #" + numPeticiones);
                            LOG.info(batch);
                            serviceSMSMasivos(batch, asunto, secuenciaGerenal); // Enviar el lote de SMS
                            batch.clear();
                        }

                    }

                    if (!batch.isEmpty()) {
                        numPeticiones++;
                        LOG.info("Se manda batch #" + numPeticiones);

                        serviceSMSMasivos(batch, asunto, secuenciaGerenal); // Enviar el último lote de SMS restante
                    }

                    String rp = "NÚMERO DE SMS ENVIADOS: " + results.size() + ", NÚMERO DE SECUENCIA: " + secuenciaGerenal;

                    return rp;


                }

            }else{
                LOG.info("NO SE ENVIA HOY LA NOTIFICACION" );
            }
        }else{
            LOG.info("NO SE ENVIA HOY LA NOTIFICACION" );
        }

        return null;
    }

    public String sendNotiTcMailMora() throws ParseException, IOException, URISyntaxException {

        // Fecha actual
        LocalDate fechaActual = LocalDate.now();


        DayOfWeek diaSemana = fechaActual.getDayOfWeek();

        DateTimeFormatter formateador = DateTimeFormatter.ofPattern("yyyy/MM/dd");
        String fechaFormateada = fechaActual.format(formateador);

        int existe = coopcreaRepository.getFinFeriado(fechaFormateada);

        if(existe==0) {

            // Verificar si la fecha es martes o jueves
            if (diaSemana == DayOfWeek.TUESDAY || diaSemana == DayOfWeek.THURSDAY) {
                // Obtener tarjetas vencidas
                //secuenciaGerenal = coopcreaRepository.getSecuenciaGeneral();
                List<Object[]> results = coopcreaRepository.getTc_noti_masi("PR");

                if (results.size() > 0) {
                    for (Object[] row : results) {
                        int diasMora = Integer.parseInt(String.valueOf(row[6]));
                        String ttc_identificacion = String.valueOf(row[0]);
                        String ttc_tipo = String.valueOf(row[1]);
                        String ttc_tipo_IDENTIFICACION = String.valueOf(row[2]);
                        String TTC_NOMBRECLIENTE = String.valueOf(row[3]);
                        String ttc_monto_total = String.valueOf(row[4]);
                        String ttc_monto = String.valueOf(row[5]);
                        String TTC_DIAS = String.valueOf(row[6]);
                        String TTC_FCHPROCESO = String.valueOf(row[7]);
                        //Date TTC_FCHPROCESO = (Date) row[7];
                        String ttc_fecha_ven = String.valueOf(row[8]);
                        String ttc_cod_err = String.valueOf(row[9]);
                        String ES_VENCIDO = String.valueOf(row[10]);
                        String TTC_MONTO_MENSUAL = String.valueOf(row[11]);
                        String ttc_email = String.valueOf(row[12]);
                        String ttc_celular = String.valueOf(row[13]);
                        String ttc_codigoSocio = String.valueOf(row[14]);
                        String TTC_TARJETA = String.valueOf(row[15]);


                        // Procesa cada fila según tus necesidades
                        System.out.println("Identificación: " + ttc_identificacion);

                        //ENVÍO EMAIL NOTIFICACION
                        BodyApiNotificaciones bodyNotificaciones = new BodyApiNotificaciones();
                        bodyNotificaciones.setUsar_plantilla(false);
                        bodyNotificaciones.setCodigo_canal(Integer.parseInt(codigoAppWebTC));
                        bodyNotificaciones.setTerminal("MICROSERVICIO SMS MASIVO");
                        BodyApiNotificaciones.EmailDestino emailDestino = new BodyApiNotificaciones.EmailDestino();
                        emailDestino.setEmail(ttc_email);
                        //emailDestino.setEmail("despinoza@crea.fin.ec");
                        ArrayList<BodyApiNotificaciones.EmailDestino> arrayEmailDestino = new ArrayList<>();
                        arrayEmailDestino.add(emailDestino);
                        bodyNotificaciones.setEmail_destino(arrayEmailDestino);
                        ArrayList<BodyApiNotificaciones.Attachment> arrayAttachment = new ArrayList<>();
                        bodyNotificaciones.setAttachments(arrayAttachment);
                        bodyNotificaciones.setAsunto(asuntoEmailTCMora);
                        bodyNotificaciones.setEmail_remitente(remitenteEnvioEmailTC);
                        bodyNotificaciones.setTitulo(nombreEmailTCMora);

                        String file = htmlPathTC + notiEmailTcMora;
                        //String file="/home/smsMasivoCreditos/html/"+notiEmailTcPrev;
                        String documentContent = readFile.readDocument(file);

                        JSONObject infoTC = new JSONObject();
                        infoTC.put("codigoSocio", ttc_codigoSocio);
                        infoTC.put("cedula", ttc_identificacion);
                        LOG.info(infoTC);

                        // String respTC = webcliente.postServicesNotificaciones(urlCaptecTc , infoTC.toString());
                        LOG.info(TTC_TARJETA);
                        String respTC= coopcreaRepository.getTcMask(TTC_TARJETA);
                         LOG.info(respTC);
                        TTC_TARJETA = "XXXXXXXXXXXX";
                    if(respTC!=null){
                        TTC_TARJETA=respTC;
                    }
                        LOG.info(TTC_TARJETA);
                        JSONObject fileFields = new JSONObject();
                        fileFields.put("name", TTC_NOMBRECLIENTE);
                        fileFields.put("dias", TTC_DIAS);
                        fileFields.put("tarjeta", TTC_TARJETA);
                        fileFields.put("montoMin", ttc_monto);
                        fileFields.put("cuotaTotal", TTC_MONTO_MENSUAL);
                        fileFields.put("montoTotal", ttc_monto_total);
                        String replaceContent = readFile.fillDocumentFields(fileFields, documentContent);

                        bodyNotificaciones.setHtml(replaceContent);

                        JSONObject jsonEnvio = new JSONObject(bodyNotificaciones);
                        LOG.info(jsonEnvio);
                        LOG.info(urlWebClienteNotificaciones);
                        LOG.info(jsonEnvio.toString());

                        String estadoNoti;
                        String resp = webcliente.postServicesNotificaciones(urlWebClienteNotificaciones, jsonEnvio.toString());
                        estadoNoti = resp;
                        LOG.info(resp);
                        if (resp != null) {
                            JSONObject jsonResp = new JSONObject(resp);
                            if (jsonResp.has("success")) {
                                if (jsonResp.getBoolean("success")) {
                                    estadoNoti = "OK";
                                } else {
                                    estadoNoti = "ERROR";
                                }
                            }
                        }

                        //GUARDAR AUDITORIA NOTIFICACIONES PREV MORA
                        DateFormat dateFormat1 = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                        java.util.Date fechahoy1 = new java.util.Date();
                        String date1 = dateFormat1.format(fechahoy1);
                        java.util.Date fecha1 = dateFormat1.parse(date1);
                        Date fechaSQL1 = new java.sql.Date(fecha1.getTime());
                        TcNotificacionesPrevMora notPrevMora = new TcNotificacionesPrevMora();
                        notPrevMora.setFechaEnvio(fechaSQL1);
                        notPrevMora.setIdentificacion(ttc_identificacion);
                        notPrevMora.setNombre(TTC_NOMBRECLIENTE);
                        notPrevMora.setCanalEnvio("MAIL");
                        notPrevMora.setTipoNotificacion("MORA");
                        notPrevMora.setEmail(ttc_email);
                        notPrevMora.setCelular(ttc_celular);
                        notPrevMora.setDiasMora(TTC_DIAS);
                        notPrevMora.setEstaodNotificacion(estadoNoti);
                        coopcreaRepository.saveTcNotificacionesPrevMora(notPrevMora);

                    }
                }
            }
        }

        return null;
    }



    public String serviceSMSMasivos(List<smsEnvio> batch, String asunto, String secuenciaG)
    {
        String secuencia = coopcreaRepository.getSecuencia();

        LocalDate fechaActual = LocalDate.now();

        DateTimeFormatter formateador = DateTimeFormatter.ofPattern("MM/dd/yyyy");
        Date fechaSQL = Date.valueOf(fechaActual);

        String fechaFormateada = fechaActual.format(formateador);

        WscSMSEmp service = new WscSMSEmp();

        WscSMSEmpSoap port = service.getWscSMSEmpSoap();

        ClsEmisor emisor=new ClsEmisor();
        emisor.setEmServicio(servicioEC);
        emisor.setEmEmisor(emisorEC);
        emisor.setEmLogin(loginEC);
        emisor.setEmPwd(pwdEC);
        emisor.setEmReferencia(secuencia);
        emisor.setEmFechaEnv(fechaFormateada);
        emisor.setEmHoraEnv("00:00");
        emisor.setEmNombrePC(nombreEjecuta);
        emisor.setEmKey(generateMD5Hash(secuencia));
        emisor.setEmLimite(0);
        emisor.setEmTotalMes(0);

        ArrayOfClsMensaje arrayMensaje =  new ArrayOfClsMensaje();

        for(smsEnvio sms : batch )
        {
            ClsMensaje mensaje = new ClsMensaje();
            mensaje.setMeMensaje(sms.getTexto());
            mensaje.setMeDestinatario(sms.getCelular());

            arrayMensaje.getClsMensaje().add(mensaje);
        }

        ClsResEnviar result = port.enviarBulkSMS(emisor,arrayMensaje);

        JSONObject json = new JSONObject(result.getReErrores().getSErrores());
        LOG.info("Respuesta del consumo WS: " + json);

        int numErrores = result.getReNumErrores();
        LOG.info("Numero de errores en el envio:" + numErrores);



        coopcreaRepository.setCabeceraSMS(2, fechaSQL,numErrores,secuencia,asunto, secuenciaG);

        for(smsEnvio audi : batch )
        {
            coopcreaRepository.setDetalleSMS(audi.getCodigoSocio(), audi.getCelular(), secuencia,audi.getTexto(), audi.numero_credito, audi.monto, audi.getFecha(), audi.refinanciado);
        }
        if(numErrores>0)
        {
            for(int i = 0; i< numErrores; i++)
            {
                for(smsEnvio audi : batch ){

                    if (result.getReErrores().getSErrores().get(i).getReDestinatario().equals(audi.getCelular()))
                    {
                        coopcreaRepository.setErroresSMS(audi.getCodigoSocio(),audi.getCelular(),secuencia,audi.getTexto(),result.getReErrores().getSErrores().get(i).getReError(),
                                audi.numero_credito, audi.monto);
                        break;
                    }
                }
            }
        }

        return null;
    }

    public String generateMD5Hash(String secuencia) {
        try {

            LOG.info("Se genera la clave MD5");
            String generateMD5 = clavehd5 + secuencia;

            MessageDigest md = MessageDigest.getInstance("MD5");

            byte[] inputBytes = generateMD5.getBytes();

            byte[] hashBytes = md.digest(inputBytes);

            StringBuilder sb = new StringBuilder();
            for (byte hashByte : hashBytes) {
                sb.append(String.format("%02x", hashByte));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            e.printStackTrace();
            return null;
        }
    }


}

