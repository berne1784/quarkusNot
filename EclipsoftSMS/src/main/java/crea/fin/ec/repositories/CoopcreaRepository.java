package crea.fin.ec.repositories;


import crea.fin.ec.models.TEnvioNotificaCreditoSmsEmail;
import crea.fin.ec.models.TParametrizaNotificacionCartera;
import crea.fin.ec.models.TcNotificacionesPrevMora;
import crea.fin.ec.models.datosEmailContacto;
import crea.fin.ec.models.smsEnvio;
import crea.fin.ec.models.tc_ciclo_de_facturacion;
import io.agroal.api.AgroalDataSource;
import io.quarkus.logging.Log;
import lombok.extern.slf4j.Slf4j;

import org.eclipse.microprofile.faulttolerance.Fallback;
import org.eclipse.microprofile.faulttolerance.Retry;
import org.jboss.logging.Logger;
import org.json.JSONObject;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.persistence.EntityManager;
import javax.persistence.ParameterMode;
import javax.persistence.Query;
import javax.persistence.StoredProcedureQuery;
import javax.transaction.Transactional;


import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@ApplicationScoped
public class CoopcreaRepository {

    private static final Logger LOG = Logger.getLogger(CoopcreaRepository.class);

    @Inject
    AgroalDataSource dataSource;

    public List<smsEnvio> getAuditoriaCreditos(String fechaConsulta) {
        StringBuilder sb = new StringBuilder();
        List<smsEnvio> resp = new ArrayList<>();

        try (Connection connection = dataSource.getConnection();
             PreparedStatement ps =
                     connection.prepareStatement("SELECT DISTINCT (NUMERO_CREDITO),\n" +
                             "REFINANCIADO,\n" +
                             "codigo_socio,\n" +
                             "                CELULAR,\n" +
                             "                TOTAL,\n" +
                             "                FECHA,\n" +
                             "                NOMBRES,\n" +
                             "                'Estimado(a) Socio(a) '||NOMBRES||' le recordamos que su cuota de '||total||' vence el '||fecha||' Que tenga un excelente día. CREA' AS FORMULA\n" +
                             "  FROM (SELECT bb.fecfincal FECHA,\n" +
                             "  'NO' REFINANCIADO,\n" +
                             "               (CASE WHEN (select nvl(max(nvl(repr.num_actualiza,0)),0) repro from COOPCREA.CRED_TABLA_REPROGRAMA repr where repr.numero_credito=A.NUMERO_CREDITO and ROWNUM=1) = 0 then A.TOTAL \n" +
                             "                else (select round(repr.capital_nuevo+repr.interes_nuevo+nvl(repr.interes_1_nuevo,0)+nvl(repr.Mora_Nuevo,0)+repr.rubros_nuevo+nvl(repr.gestion_cobro_nuevo,0),2) \n" +
                             "                    from COOPCREA.cred_tabla_reprograma repr where numero_credito=A.NUMERO_CREDITO and trunc(repr.fecha_nueva_pago) = TRUNC(to_date(" + "'" + fechaConsulta + "','yyyy/mm/dd')) and ROWNUM=1) end) TOTAL,\n" +
                             "               A.NUMERO_CREDITO,\n" +
                             "               ORDEN,\n" +
                             "               (SELECT COOPCREA.f_nombre_socio(vv.CODIGO_PERSONA)\n" +
                             "                  FROM VIMACOOP.PERS_PERSONAS vv\n" +
                             "                 WHERE vv.CODIGO_PERSONA = B.CODIGO_SOCIO) NOMBRES,\n" +
                             "           (SELECT max(ssdg.NUMERO)\n" +
                             "          FROM VIMACOOP.Pers_Telefonos_Movil ssdg\n" +
                             "         WHERE SSDG.CODIGO_PERSONA = B.CODIGO_SOCIO) CELULAR\n" +
                             ",b.codigo_socio\n" +
                             "          FROM COOPCREA.CRED_TABLA_AMORTIZA_CONTRATADA A, COOPCREA.CRED_CREDITOS B, COOPCREA.cred_tabla_amortiza_variable BB\n" +
                             "         WHERE A.CODIGO_EMPRESA = B.CODIGO_EMPRESA\n" +
                             "           AND A.NUMERO_CREDITO = B.NUMERO_CREDITO\n" +
                             "           AND B.ESTADO_CRED='L'\n" +
                             "           AND A.ESTADO = 'P'\n" +
                             "  and TRUNC(bb.fecfincal)=TRUNC(to_date(" + "'" + fechaConsulta + "','yyyy/mm/dd'))\n" +
                             "           AND A.TOTAL <> 0\n" +
                             "            AND A.NUMERO_CREDITO=BB.NUMERO_CREDITO\n" +
                             "           AND A.ORDEN=BB.ORDENCAL\n" +
                             "           AND BB.ESTADOCAL!='C'\n" +
                             "and bb.ordencal not in (select ordencal from COOPCREA.cred_tabla_amortiza_variable gg where gg.numero_credito=bb.numero_credito\n" +
                             "           and gg.ordencal=bb.ordencal\n" +
                             "           and gg.estadocal='C' ) \n" +
                             "           and b.numero_credito not in (select numero_credito FROM COOPCREA.CRED_TABLA_ORI_EMERG C)\n" +
                             "           order by B.NUMERO_CREDITO asc\n" +
                             "           )\n" +
                             "           WHERE \n" +
                             "           CELULAR LIKE '09%'\n" +
                             "           AND LENGTH(CELULAR) = 10\n" +
                             "           AND CELULAR <> '0999999999'\n" +
                             "           AND CELULAR <> '0900000000'\n" +
                             "           AND REGEXP_LIKE(CELULAR, '^09[0-9]{8}$')\n" +
                             "           UNION ALL\n" +
                             "       SELECT DISTINCT (NUMERO_CREDITO),\n" +
                             "REFINANCIADO,\n" +
                             "codigo_socio,\n" +
                             "                CELULAR,\n" +
                             "                TOTAL,\n" +
                             "                FECHA,\n" +
                             "                NOMBRES,\n" +
                             "                'Estimado(a) Socio(a) '||NOMBRES||' le recordamos que su cuota de '||total||' vence el '||fecha||' Que tenga un excelente día. CREA' AS FORMULA\n" +
                             "  FROM (    SELECT bb.fecfincal FECHA,\n" +
                             "  'SI' REFINANCIADO,\n" +
                             "               (CASE WHEN (select nvl(max(nvl(repr.num_actualiza,0)),0) repro from COOPCREA.CRED_TABLA_REPROGRAMA repr where repr.numero_credito=A.NUMERO_CREDITO and ROWNUM=1) = 0 then C.TOTAL \n" +
                             "                else (select round(repr.capital_nuevo+repr.interes_nuevo+nvl(repr.interes_1_nuevo,0)+nvl(repr.Mora_Nuevo,0)+repr.rubros_nuevo+nvl(repr.gestion_cobro_nuevo,0),2) \n" +
                             "                    from COOPCREA.cred_tabla_reprograma repr where numero_credito=A.NUMERO_CREDITO and trunc(repr.fecha_nueva_pago) = TRUNC(to_date(" + "'" + fechaConsulta + "','yyyy/mm/dd')) and ROWNUM=1) end) TOTAL,\n" +
                             "               A.NUMERO_CREDITO,\n" +
                             "               A.ORDEN,\n" +
                             "               (SELECT COOPCREA.f_nombre_socio(vv.CODIGO_PERSONA)\n" +
                             "                  FROM VIMACOOP.PERS_PERSONAS vv\n" +
                             "                 WHERE vv.CODIGO_PERSONA = B.CODIGO_SOCIO) NOMBRES,\n" +
                             "           (SELECT max(nc.NUMERO)\n" +
                             "          FROM VIMACOOP.Pers_Telefonos_Movil nc\n" +
                             "         WHERE nc.CODIGO_PERSONA = B.CODIGO_SOCIO) CELULAR\n" +
                             ",b.codigo_socio\n" +
                             "           FROM COOPCREA.CRED_TABLA_ORI_EMERG C, COOPCREA.cred_tabla_amortiza_variable BB, COOPCREA.CRED_CREDITOS B,COOPCREA.CRED_TABLA_AMORTIZA_CONTRATADA A\n" +
                             "           WHERE\n" +
                             "           A.CODIGO_EMPRESA = B.CODIGO_EMPRESA and\n" +
                             "           A.NUMERO_CREDITO = B.NUMERO_CREDITO and\n" +
                             "           C.NUMERO_CREDITO = BB.NUMERO_CREDITO and\n" +
                             "           b.NUMERO_CREDITO = BB.NUMERO_CREDITO and\n" +
                             "            c.NUMERO_CREDITO = B.NUMERO_CREDITO and\n" +
                             "           TRUNC(BB.fecfincal)=TRUNC(to_date(" + "'" + fechaConsulta + "','yyyy/mm/dd'))\n" +
                             "           and EXTRACT(MONTH FROM  bb.fecfincal) = EXTRACT(MONTH FROM  c.fecha)\n" +
                             "           and EXTRACT(YEAR FROM  bb.fecfincal) = EXTRACT(YEAR FROM  c.fecha)\n" +
                             "           AND B.ESTADO_CRED='L'\n" +
                             "           AND BB.ESTADOCAL!='C'\n" +
                             "           AND A.ESTADO = 'P'\n" +
                             "           AND A.TOTAL <> 0\n" +
                             "           AND A.ORDEN=BB.ORDENCAL\n" +
                             "           and c.numero_credito in (select numero_credito FROM COOPCREA.CRED_TABLA_ORI_EMERG C)\n" +
                             "           order by B.NUMERO_CREDITO asc)\n" +
                             "           WHERE \n" +
                             "           CELULAR LIKE '09%'\n" +
                             "           AND LENGTH(CELULAR) = 10\n" +
                             "           AND CELULAR <> '0999999999'\n" +
                             "           AND CELULAR <> '0900000000'\n" +
                             "           AND REGEXP_LIKE(CELULAR, '^09[0-9]{8}$')");
             ResultSet rs = ps.executeQuery()) {
            System.out.println(rs);
            while (rs.next()) {
                smsEnvio modelosms = new smsEnvio();
                modelosms.setCelular(rs.getString("CELULAR"));
                modelosms.setFecha(rs.getDate("FECHA"));
                modelosms.setNumero_credito(rs.getInt("NUMERO_CREDITO"));
                modelosms.setTexto(rs.getString("FORMULA"));
                modelosms.setCodigoSocio(rs.getInt("CODIGO_SOCIO"));
                modelosms.setMonto(rs.getBigDecimal("TOTAL"));
                modelosms.setRefinanciado(rs.getString("REFINANCIADO"));
                resp.add(modelosms);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

      /*  LocalDate fechaActual = LocalDate.now();
        Date fechaSQL = Date.valueOf(fechaActual);
            smsEnvio modelosms = new smsEnvio();
            modelosms.setCelular("0987969006");
            modelosms.setFecha(fechaSQL);
            modelosms.setNumero_credito(114873);
            modelosms.setTexto("Estimado(a) Socio(a) HIDALGO MIRIAM PATRICIA le recordamos que su cuota de 579.18 vence el 15-06-23 Que tenga una excelente tarde. CREA");
            modelosms.setCodigoSocio(29713);
            resp.add(modelosms);

        smsEnvio modelosms2 = new smsEnvio();
        modelosms2.setCelular("0987969006");
        modelosms2.setFecha(fechaSQL);
        modelosms2.setNumero_credito(150870);
        modelosms2.setTexto("Estimado(a) Socio(a) TENESACA WALTER LEONARDO le recordamos que su cuota de 300.54 vence el 07-06-23 Que tenga un buen día Att: CREA");
        modelosms2.setCodigoSocio(28168);
        resp.add(modelosms2);

        smsEnvio modelosms3= new smsEnvio();
        modelosms3.setCelular("0987969006");
        modelosms3.setFecha(fechaSQL);
        modelosms3.setNumero_credito(153597);
        modelosms3.setTexto("Estimado(a) Socio(a) AREVALO MIRIAM PATRICIA le recordamos que su cuota de 118.96 vence el 07-06-23 Que tenga un buen día Att: CREA");
        modelosms3.setCodigoSocio(249545);
        resp.add(modelosms3);

        smsEnvio modelosms4 = new smsEnvio();
        modelosms4.setCelular("2");
        modelosms4.setFecha(fechaSQL);
        modelosms4.setNumero_credito(154472);
        modelosms4.setTexto("Estimado(a) Socio(a) BARRERA ANGEL RENE le recordamos que su cuota de 395.48 vence el 07-06-23 Que tenga un buen día Att: CREA");
        modelosms4.setCodigoSocio(250649);
        resp.add(modelosms4);

        smsEnvio modelosms5 = new smsEnvio();
        modelosms5.setCelular("3");
        modelosms5.setFecha(fechaSQL);
        modelosms5.setNumero_credito(162565);
        modelosms5.setTexto("Estimado(a) Socio(a) IÑIGUEZ MAYRA ALEJANDRA le recordamos que su cuota de 457.55 vence el 07-06-23 Que tenga un buen día Att: CREA");
        modelosms5.setCodigoSocio(31232);
        resp.add(modelosms5);

        smsEnvio modelosms6 = new smsEnvio();
        modelosms6.setCelular("4");
        modelosms6.setFecha(fechaSQL);
        modelosms6.setNumero_credito(163802);
        modelosms6.setTexto("Estimado(a) Socio(a) TOALONGO ADOLFO le recordamos que su cuota de 809.05 vence el 07-06-23 Que tenga un buen día Att: CREA");
        modelosms6.setCodigoSocio(39333);
        resp.add(modelosms6);

        smsEnvio modelosms7 = new smsEnvio();
        modelosms7.setCelular("32");
        modelosms7.setFecha(fechaSQL);
        modelosms7.setNumero_credito(164944);
        modelosms7.setTexto("Estimado(a) Socio(a) CHIWAINT WAMPIU BARTOLOME le recordamos que su cuota de 230.91 vence el 07-06-23 Que tenga un buen día Att: CREA");
        modelosms7.setCodigoSocio(258583);
        resp.add(modelosms7);

        smsEnvio modelosms8 = new smsEnvio();
        modelosms8.setCelular("5");
        modelosms8.setFecha(fechaSQL);
        modelosms8.setNumero_credito(164830);
        modelosms8.setTexto("Estimado(a) Socio(a) TACURI DIANA MARIUXI le recordamos que su cuota de 396.15 vence el 07-06-23 Que tenga un buen día Att: CREA");
        modelosms8.setCodigoSocio(258540);
        resp.add(modelosms8);

        smsEnvio modelosms9 = new smsEnvio();
        modelosms9.setCelular("6");
        modelosms9.setFecha(fechaSQL);
        modelosms9.setNumero_credito(166019);
        modelosms9.setTexto("Estimado(a) Socio(a) MOSCOSO PATRICIO XAVIER le recordamos que su cuota de 407.55 vence el 07-06-23 Que tenga un buen día Att: CREA");
        modelosms9.setCodigoSocio(259621);
        resp.add(modelosms9);

        smsEnvio modelosms10 = new smsEnvio();
        modelosms10.setCelular("7");
        modelosms10.setFecha(fechaSQL);
        modelosms10.setNumero_credito(165928);
        modelosms10.setTexto("Estimado(a) Socio(a) MORA MANOLO VINICIO le recordamos que su cuota de 371.69 vence el 07-06-23 Que tenga un buen día Att: CREA");
        modelosms10.setCodigoSocio(3378);
        resp.add(modelosms10);

        smsEnvio modelosms11 = new smsEnvio();
        modelosms11.setCelular("8");
        modelosms11.setFecha(fechaSQL);
        modelosms11.setNumero_credito(168773);
        modelosms11.setTexto("Estimado(a) Socio(a) URGILES NUBE TERESITA le recordamos que su cuota de 842.97 vence el 07-06-23 Que tenga un buen día Att: CREA");
        modelosms11.setCodigoSocio(262250);
        resp.add(modelosms11);


        smsEnvio modelosms12 = new smsEnvio();
        modelosms12.setCelular("9");
        modelosms12.setFecha(fechaSQL);
        modelosms12.setNumero_credito(169999);
        modelosms12.setTexto("Estimado(a) Socio(a) MARTINEZ JUAN PABLO le recordamos que su cuota de 232.05 vence el 07-06-23 Que tenga un buen día Att: CREA");
        modelosms12.setCodigoSocio(27632);
        resp.add(modelosms12);

        smsEnvio modelosms13= new smsEnvio();
        modelosms13.setCelular("10");
        modelosms13.setFecha(fechaSQL);
        modelosms13.setNumero_credito(171094);
        modelosms13.setTexto("Estimado(a) Socio(a) LLUISUPA MARCOS BALENTIN le recordamos que su cuota de 97.52 vence el 07-06-23 Que tenga un buen día Att: CREA");
        modelosms13.setCodigoSocio(16975);
        resp.add(modelosms13);

        smsEnvio modelosms14 = new smsEnvio();
        modelosms14.setCelular("11");
        modelosms14.setFecha(fechaSQL);
        modelosms14.setNumero_credito(171069);
        modelosms14.setTexto("Estimado(a) Socio(a) ORTEGA LORENA DEL PILAR le recordamos que su cuota de 116.2 vence el 07-06-23 Que tenga un buen día Att: CREA");
        modelosms14.setCodigoSocio(264620);
        resp.add(modelosms14);

        smsEnvio modelosms15 = new smsEnvio();
        modelosms15.setCelular("12");
        modelosms15.setFecha(fechaSQL);
        modelosms15.setNumero_credito(170850);
        modelosms15.setTexto("Estimado(a) Socio(a) BECERRA DANILO OMAR le recordamos que su cuota de 377.74 vence el 07-06-23 Que tenga un buen día Att: CREA");
        modelosms15.setCodigoSocio(264473);
        resp.add(modelosms15);

        smsEnvio modelosms16 = new smsEnvio();
        modelosms16.setCelular("13");
        modelosms16.setFecha(fechaSQL);
        modelosms16.setNumero_credito(171063);
        modelosms16.setTexto("Estimado(a) Socio(a) MACANCELA ZAIDA DEL CONSUELO le recordamos que su cuota de 560.41 vence el 07-06-23 Que tenga un buen día Att: CREA");
        modelosms16.setCodigoSocio(264634);
        resp.add(modelosms16);

        smsEnvio modelosms17 = new smsEnvio();
        modelosms17.setCelular("33");
        modelosms17.setFecha(fechaSQL);
        modelosms17.setNumero_credito(172280);
        modelosms17.setTexto("Estimado(a) Socio(a) TUAPANTE  ERIKA CRISTINA  le recordamos que su cuota de 80.76 vence el 07-06-23 Que tenga un buen día Att: CREA");
        modelosms17.setCodigoSocio(244338);
        resp.add(modelosms17);

        smsEnvio modelosms18 = new smsEnvio();
        modelosms18.setCelular("14");
        modelosms18.setFecha(fechaSQL);
        modelosms18.setNumero_credito(173857);
        modelosms18.setTexto("Estimado(a) Socio(a) JARAMILLO JENNY TAMARA le recordamos que su cuota de 269.11 vence el 07-06-23 Que tenga un buen día Att: CREA");
        modelosms18.setCodigoSocio(267527);
        resp.add(modelosms18);

        smsEnvio modelosms19 = new smsEnvio();
        modelosms19.setCelular("15");
        modelosms19.setFecha(fechaSQL);
        modelosms19.setNumero_credito(176949);
        modelosms19.setTexto("Estimado(a) Socio(a) VANEGAS MARIA TRANSITO le recordamos que su cuota de 97.38 vence el 07-06-23 Que tenga un buen día Att: CREA");
        modelosms19.setCodigoSocio(27729);
        resp.add(modelosms19);

        smsEnvio modelosms20 = new smsEnvio();
        modelosms20.setCelular("16");
        modelosms20.setFecha(fechaSQL);
        modelosms20.setNumero_credito(183938);
        modelosms20.setTexto("Estimado(a) Socio(a) LOAIZA FEDERICO VICENTE le recordamos que su cuota de 385.03 vence el 07-06-23 Que tenga un buen día Att: CREA");
        modelosms20.setCodigoSocio(277679);
        resp.add(modelosms20);

        smsEnvio modelosms21 = new smsEnvio();
        modelosms21.setCelular("17");
        modelosms21.setFecha(fechaSQL);
        modelosms21.setNumero_credito(178526);
        modelosms21.setTexto("Estimado(a) Socio(a) AYAVACA ZOILA TERESA le recordamos que su cuota de 117.26 vence el 07-06-23 Que tenga un buen día Att: CREA");
        modelosms21.setCodigoSocio(9581);
        resp.add(modelosms21);

        smsEnvio modelosms22 = new smsEnvio();
        modelosms22.setCelular("18");
        modelosms22.setFecha(fechaSQL);
        modelosms22.setNumero_credito(168983);
        modelosms22.setTexto("Estimado(a) Socio(a) GUAMAN TANIA PRISCILA le recordamos que su cuota de 114.43 vence el 07-06-23 Que tenga un buen día Att: CREA");
        modelosms22.setCodigoSocio(261213);
        resp.add(modelosms22);*/

        return resp;
    }

    public List<smsEnvio> getAuditoriaCreditosFechas(String fechaInicio, String fechaFinal) {
        StringBuilder sb = new StringBuilder();
        List<smsEnvio> resp = new ArrayList<>();

        System.out.println(dataSource);
        try (Connection connection = dataSource.getConnection();
             PreparedStatement ps =
                     connection.prepareStatement(" SELECT DISTINCT (NUMERO_CREDITO),\n" +
                             "REFINANCIADO,\n" +
                             "codigo_socio,\n" +
                             "                CELULAR,\n" +
                             "                TOTAL,\n" +
                             "                FECHA,\n" +
                             "                NOMBRES,\n" +
                             "                'Estimado(a) Socio(a) '||NOMBRES||' le recordamos que su cuota de '||total||' vence el '||fecha||' Que tenga un excelente día. CREA' AS FORMULA\n" +
                             "  FROM (SELECT bb.fecfincal FECHA,\n" +
                             "  'NO' REFINANCIADO,\n" +
                             "               (CASE WHEN (select nvl(max(nvl(repr.num_actualiza,0)),0) repro from COOPCREA.CRED_TABLA_REPROGRAMA repr where repr.numero_credito=A.NUMERO_CREDITO and ROWNUM=1) = 0 then A.TOTAL \n" +
                             "                else (select round(repr.capital_nuevo+repr.interes_nuevo+nvl(repr.interes_1_nuevo,0)+nvl(repr.Mora_Nuevo,0)+repr.rubros_nuevo+nvl(repr.gestion_cobro_nuevo,0),2) \n" +
                             "                    from COOPCREA.cred_tabla_reprograma repr where numero_credito=A.NUMERO_CREDITO and trunc(repr.fecha_nueva_pago) BETWEEN to_date(" + "'" + fechaInicio + "','yyyy/mm/dd') AND to_date(" + "'" + fechaFinal + "','yyyy/mm/dd') and ROWNUM=1) end) TOTAL," +
                             "               A.NUMERO_CREDITO,\n" +
                             "               ORDEN,\n" +
                             "               (SELECT COOPCREA.f_nombre_socio(vv.CODIGO_PERSONA)\n" +
                             "                  FROM VIMACOOP.PERS_PERSONAS vv\n" +
                             "                 WHERE vv.CODIGO_PERSONA = B.CODIGO_SOCIO) NOMBRES,\n" +
                             "           (SELECT max(nc.NUMERO)\n" +
                             "          FROM VIMACOOP.Pers_Telefonos_Movil nc\n" +
                             "         WHERE nc.CODIGO_PERSONA = B.CODIGO_SOCIO) CELULAR\n" +
                             ",b.codigo_socio\n" +
                             "          FROM COOPCREA.CRED_TABLA_AMORTIZA_CONTRATADA A, COOPCREA.CRED_CREDITOS B, COOPCREA.cred_tabla_amortiza_variable BB\n" +
                             "         WHERE A.CODIGO_EMPRESA = B.CODIGO_EMPRESA\n" +
                             "           AND A.NUMERO_CREDITO = B.NUMERO_CREDITO\n" +
                             "           AND B.ESTADO_CRED='L'\n" +
                             "           AND A.ESTADO = 'P'\n" +
                             "  and TRUNC(bb.fecfincal) BETWEEN to_date(" + "'" + fechaInicio + "','yyyy/mm/dd') AND to_date(" + "'" + fechaFinal + "','yyyy/mm/dd')\n" +
                             "           AND A.TOTAL <> 0\n" +
                             "            AND A.NUMERO_CREDITO=BB.NUMERO_CREDITO\n" +
                             "           AND A.ORDEN=BB.ORDENCAL\n" +
                             "           AND BB.ESTADOCAL!='C'\n" +
                             "and bb.ordencal not in (select ordencal from COOPCREA.cred_tabla_amortiza_variable gg where gg.numero_credito=bb.numero_credito\n" +
                             "           and gg.ordencal=bb.ordencal\n" +
                             "           and gg.estadocal='C' ) \n" +
                             "           and b.numero_credito not in (select numero_credito FROM COOPCREA.CRED_TABLA_ORI_EMERG C)\n" +
                             "           order by B.NUMERO_CREDITO asc\n" +
                             "           )\n" +
                             "           WHERE \n" +
                             "           CELULAR LIKE '09%'\n" +
                             "           AND LENGTH(CELULAR) = 10\n" +
                             "           AND CELULAR <> '0999999999'\n" +
                             "           AND CELULAR <> '0900000000'\n" +
                             "           AND REGEXP_LIKE(CELULAR, '^09[0-9]{8}$')\n" +
                             "           UNION ALL\n" +
                             "       SELECT DISTINCT (NUMERO_CREDITO),\n" +
                             "REFINANCIADO,\n" +
                             "codigo_socio,\n" +
                             "                CELULAR,\n" +
                             "                TOTAL,\n" +
                             "                FECHA,\n" +
                             "                NOMBRES,\n" +
                             "                'Estimado(a) Socio(a) '||NOMBRES||' le recordamos que su cuota de '||total||' vence el '||fecha||' Que tenga un excelente día. CREA' AS FORMULA\n" +
                             "  FROM (    SELECT bb.fecfincal FECHA,\n" +
                             "  'SI' REFINANCIADO,\n" +
                             "               (CASE WHEN (select nvl(max(nvl(repr.num_actualiza,0)),0) repro from COOPCREA.CRED_TABLA_REPROGRAMA repr where repr.numero_credito=A.NUMERO_CREDITO and ROWNUM=1) = 0 then A.TOTAL \n" +
                             "                else (select round(repr.capital_nuevo+repr.interes_nuevo+nvl(repr.interes_1_nuevo,0)+nvl(repr.Mora_Nuevo,0)+repr.rubros_nuevo+nvl(repr.gestion_cobro_nuevo,0),2) \n" +
                             "                    from COOPCREA.cred_tabla_reprograma repr where numero_credito=A.NUMERO_CREDITO and trunc(repr.fecha_nueva_pago) BETWEEN to_date(" + "'" + fechaInicio + "','yyyy/mm/dd') AND to_date(" + "'" + fechaFinal + "','yyyy/mm/dd') and ROWNUM=1) end) TOTAL,\n" +
                             "               A.NUMERO_CREDITO,\n" +
                             "               A.ORDEN,\n" +
                             "               (SELECT COOPCREA.f_nombre_socio(vv.CODIGO_PERSONA)\n" +
                             "                  FROM VIMACOOP.PERS_PERSONAS vv\n" +
                             "                 WHERE vv.CODIGO_PERSONA = B.CODIGO_SOCIO) NOMBRES,\n" +
                             "           (SELECT max(ssdg.NUMERO)\n" +
                             "          FROM VIMACOOP.Pers_Telefonos_Movil ssdg\n" +
                             "         WHERE SSDG.CODIGO_PERSONA = B.CODIGO_SOCIO) CELULAR\n" +
                             ",b.codigo_socio\n" +
                             "           FROM COOPCREA.CRED_TABLA_ORI_EMERG C, COOPCREA.cred_tabla_amortiza_variable BB, COOPCREA.CRED_CREDITOS B,COOPCREA.CRED_TABLA_AMORTIZA_CONTRATADA A\n" +
                             "           WHERE\n" +
                             "           A.CODIGO_EMPRESA = B.CODIGO_EMPRESA and\n" +
                             "           A.NUMERO_CREDITO = B.NUMERO_CREDITO and\n" +
                             "           C.NUMERO_CREDITO = BB.NUMERO_CREDITO and\n" +
                             "           b.NUMERO_CREDITO = BB.NUMERO_CREDITO and\n" +
                             "            c.NUMERO_CREDITO = B.NUMERO_CREDITO and\n" +
                             "           TRUNC(BB.fecfincal) BETWEEN to_date(" + "'" + fechaInicio + "','yyyy/mm/dd') AND to_date(" + "'" + fechaFinal + "','yyyy/mm/dd')\n" +
                             "           and EXTRACT(MONTH FROM  bb.fecfincal) = EXTRACT(MONTH FROM  c.fecha)\n" +
                             "           and EXTRACT(YEAR FROM  bb.fecfincal) = EXTRACT(YEAR FROM  c.fecha)\n" +
                             "           AND B.ESTADO_CRED='L'\n" +
                             "           AND BB.ESTADOCAL!='C'\n" +
                             "           AND A.ESTADO = 'P'\n" +
                             "           AND A.TOTAL <> 0\n" +
                             "           AND A.ORDEN=BB.ORDENCAL\n" +
                             "           and c.numero_credito in (select numero_credito FROM COOPCREA.CRED_TABLA_ORI_EMERG C)\n" +
                             "           order by B.NUMERO_CREDITO asc)\n" +
                             "           WHERE \n" +
                             "           CELULAR LIKE '09%'\n" +
                             "           AND LENGTH(CELULAR) = 10\n" +
                             "           AND CELULAR <> '0999999999'\n" +
                             "           AND CELULAR <> '0900000000'\n" +
                             "           AND REGEXP_LIKE(CELULAR, '^09[0-9]{8}$')");
             ResultSet rs = ps.executeQuery()) {
            System.out.println(rs);
            while (rs.next()) {
                smsEnvio modelosms = new smsEnvio();
                modelosms.setCelular(rs.getString("CELULAR"));
                modelosms.setFecha(rs.getDate("FECHA"));
                modelosms.setNumero_credito(rs.getInt("NUMERO_CREDITO"));
                modelosms.setTexto(rs.getString("FORMULA"));
                modelosms.setCodigoSocio(rs.getInt("CODIGO_SOCIO"));
                modelosms.setMonto(rs.getBigDecimal("TOTAL"));
                modelosms.setRefinanciado(rs.getString("REFINANCIADO"));
                resp.add(modelosms);

            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }



        /*LocalDate fechaActual = LocalDate.now();
        Date fechaSQL = Date.valueOf(fechaActual);
        smsEnvio modelosms = new smsEnvio();
        modelosms.setCelular("0987969006");
        modelosms.setFecha(fechaSQL);
        modelosms.setNumero_credito(265645);
        modelosms.setTexto("Estimado(a) Socio(a) SINCHI SINCHI DIANA GUADALUPE le recordamos que su cuota de 298.6 vence el 25-05-23 Que tenga una excelente tarde Att: CREA");
        modelosms.setCodigoSocio(259760);
        resp.add(modelosms);

        smsEnvio modelosms2 = new smsEnvio();
        modelosms2.setCelular("0636979463");
        modelosms2.setFecha(fechaSQL);
        modelosms2.setNumero_credito(264545);
        modelosms2.setTexto("Estimado(a) Socio(a) ESPINOZA FARFAN DAVID ANTONIO le recordamos que su cuota de 142.6 vence el 25-05-23 Que tenga una excelente tarde Att: CREA");
        modelosms2.setCodigoSocio(274913);
        resp.add(modelosms2);*/

        return resp;
    }


    public String getSecuencia() {
        StringBuilder sb = new StringBuilder();
        // List<JSONObject> resp=new ArrayList<>();
        String secuencia = "";
        try (Connection connection = dataSource.getConnection();
             PreparedStatement ps =
                     connection.prepareStatement(" SELECT coopcrea.S_SMS_IDENTIFICADOR_MASIVO.nextval SECUENCIA FROM DUAL");
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                secuencia = rs.getString("SECUENCIA");
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return secuencia;
    }

    public String getSecuenciaGeneral() {
        StringBuilder sb = new StringBuilder();
        // List<JSONObject> resp=new ArrayList<>();
        String secuencia = "";
        try (Connection connection = dataSource.getConnection();
             PreparedStatement ps =
                     connection.prepareStatement(" SELECT coopcrea.S_SMS_MASIVO_GENERAL.nextval SECUENCIA FROM DUAL");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                secuencia = rs.getString("SECUENCIA");
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return secuencia;
    }

    /*public int getFinFeriado(String fecha) {
        StringBuilder sb = new StringBuilder();
        // List<JSONObject> resp=new ArrayList<>();
        int existe = 0;
        try (Connection connection = dataSource.getConnection();
             PreparedStatement ps =
                     connection.prepareStatement(" SELECT COUNT(*) EXISTE FROM mdt_pagoservicios.MDT_FIN_SEMANA_FERIADOS mfsf WHERE TRUNC(FECHA) = to_date(" + "'" + fecha + "','yyyy/mm/dd')");
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                existe = rs.getInt("EXISTE");

            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return existe;
    }
    */
    public int getFinFeriadoSinJPA(String fecha) {
        Log.info("**** INGRESA CONSULTA FIN DE FERIADO getFinFeriado ***");

        String sql = "SELECT COUNT(1) AS EXISTE " +
                     "FROM mdt_pagoservicios.MDT_FIN_SEMANA_FERIADOS " +
                     "WHERE FECHA = TO_DATE(?, 'YYYY-MM-DD')";

        int existe = 0;
        try (Connection connection = dataSource.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, fecha); // Asignamos la fecha como parámetro seguro

            Log.info("*** Ejecutando consulta: " + ps.toString());

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    existe = rs.getInt("EXISTE");
                }
            }

        } catch (SQLException e) {
            Log.error("Error en getFinFeriado: ", e);
        }    	      
        return existe;
    }

    public int getFechaUltimaLaboral(String fecha) {
        StringBuilder sb = new StringBuilder();
        // List<JSONObject> resp=new ArrayList<>();
        int existe = 0;
        try (Connection connection = dataSource.getConnection();
             PreparedStatement ps =
                     connection.prepareStatement(" SELECT COUNT(*) EXISTE FROM mdt_pagoservicios.MDT_FIN_SEMANA_FERIADOS mfsf WHERE TRUNC(FECHA_ULTIMA_LABORAL) = to_date(" + "'" + fecha + "','yyyy/mm/dd')");
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                existe = rs.getInt("EXISTE");

            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return existe;
    }

    public List<JSONObject> getFechas(String fecha) {
        StringBuilder sb = new StringBuilder();
        List<JSONObject> resp = new ArrayList<>();


        int existe = 0;
        try (Connection connection = dataSource.getConnection();
             PreparedStatement ps =
                     connection.prepareStatement(" SELECT FECHA_LABORAL,FECHA_ULTIMA_LABORAL FROM mdt_pagoservicios.MDT_FIN_SEMANA_FERIADOS mfsf WHERE TRUNC(FECHA) = to_date(" + "'" + fecha + "','yyyy/mm/dd')");
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                JSONObject json = new JSONObject();
                json.put("FECHA_LABORAL", rs.getDate("FECHA_LABORAL"));
                json.put("FECHA_ULTIMA_LABORAL", rs.getDate("FECHA_ULTIMA_LABORAL"));
                resp.add(json);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return resp;

    }

    public boolean setGeneralSMS(Integer id_producto, Date fecha, String secuencia, String emisor, String envio) {

        LOG.info("Se manda a guardar auditoria de NOTIFICACION_SMS_MASIVO");

        String SQL_INSERT = "INSERT INTO coopcrea.NOTIFICACION_SMS_MASIVO (SEQ_ENVIO_GENERAL, ID_PRODUCTO,FECHA_ENVIO, EMISOR, ENVIO)" +
                " VALUES (?,?,?,?,?) ";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement preparedStatement = conn.prepareStatement(SQL_INSERT)) {

            preparedStatement.setInt(1, Integer.parseInt(secuencia));
            preparedStatement.setInt(2, id_producto);
            preparedStatement.setDate(3, fecha);
            preparedStatement.setString(4, emisor);
            preparedStatement.setString(5, envio);

            int row = preparedStatement.executeUpdate();

            LOG.info("setGeneralSMS secuencia: "+secuencia);
            // rows affected
            //System.out.println(row); //1
            return true;

        } catch (SQLException e) {
            System.err.format("SQL State: %s\n%s", e.getSQLState(), e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean setCabeceraSMS(Integer id_producto, Date fecha, Integer numErrores, String secuencia, String emisor, String secuenciaGeneral) {

        LOG.info("Entra a guardar auditoria en NOTIFICACION_SMS_MASIVO_CAB");

        String SQL_INSERT = "INSERT INTO coopcrea.NOTIFICACION_SMS_MASIVO_CAB (ID_PRODUCTO, FECHA_ENVIO,NUMERO_ERRORES,SEQ_ENVIO_TRAMA, EMISOR, SEQ_ENVIO_GENERAL)" +
                " VALUES (?,?,?,?,?,?) ";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement preparedStatement = conn.prepareStatement(SQL_INSERT)) {

            preparedStatement.setInt(1, id_producto);
            preparedStatement.setDate(2, fecha);
            preparedStatement.setString(3, String.valueOf(numErrores));
            preparedStatement.setInt(4, Integer.parseInt(secuencia));
            preparedStatement.setString(5, emisor);
            preparedStatement.setInt(6, Integer.parseInt(secuenciaGeneral));

            //LOG.info(preparedStatement);
            //System.out.println(preparedStatement);

            int row = preparedStatement.executeUpdate();

            // rows affected
            //System.out.println(row); //1
            return true;

        } catch (SQLException e) {
            System.err.format("SQL State: %s\n%s", e.getSQLState(), e.getMessage());
            LOG.info("ERROR " + e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean setDetalleSMS(int codigoSocio, String numCelular, String secuencia, String mensajeEnvio,
                                 int numCredito, BigDecimal montoTotal, Date fechaCredito, String refinanciado) {

        LOG.info("Entra a guardar auditoria en NOTIFICACION_SMS_MASIVO_DET");
        //LOG.info(codigoSocio);
        String SQL_INSERT = "INSERT INTO coopcrea.NOTIFICACION_SMS_MASIVO_DET (CODIGO_EMPRESA,CODIGO_SOCIO,NUMERO_CELULAR," +
                "MENSAJE_ENVIO, SEQ_ENVIO_TRAMA, NUMERO_CREDITO, MONTO_TOTAL, FECHA_CREDITO, REFINANCIADO)" +
                " VALUES (?,?,?,?,?,?,?,?,?) ";


        try (Connection conn = dataSource.getConnection();
             PreparedStatement preparedStatement = conn.prepareStatement(SQL_INSERT)) {

            preparedStatement.setInt(1, 1);
            preparedStatement.setInt(2, codigoSocio);
            preparedStatement.setString(3, numCelular);
            preparedStatement.setString(4, mensajeEnvio);
            preparedStatement.setInt(5, Integer.parseInt(secuencia));
            preparedStatement.setInt(6, numCredito);
            preparedStatement.setBigDecimal(7, montoTotal);
            preparedStatement.setDate(8, fechaCredito);
            preparedStatement.setString(9, refinanciado);

            //LOG.info(preparedStatement);
            //System.out.println(preparedStatement);

            int row = preparedStatement.executeUpdate();

            // rows affected
            // System.out.println(row); //1
            return true;

        } catch (SQLException e) {
            System.err.format("SQL State: %s\n%s", e.getSQLState(), e.getMessage());
            LOG.info("ERROR " + e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean setErroresSMS(int codigoSocio, String numCelular, String secuencia, String mensajeEnvio, String mensajeError, int numCredito, BigDecimal montoTotal) {

        LOG.info("Entra a guardar auditoria en ERROR_SMS_MASIVO");

        String SQL_INSERT = "INSERT INTO coopcrea.ERROR_SMS_MASIVO (CODIGO_EMPRESA,CODIGO_SOCIO,NUMERO_CELULAR,MENSAJE_ENVIO,MENSAJE_ERROR, SEQ_ENVIO_TRAMA,NUMERO_CREDITO, MONTO_TOTAL)" +
                " VALUES (?,?,?,?,?,?,?,?) ";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement preparedStatement = conn.prepareStatement(SQL_INSERT)) {

            preparedStatement.setInt(1, 1);
            preparedStatement.setInt(2, codigoSocio);
            preparedStatement.setString(3, numCelular);
            preparedStatement.setString(4, mensajeEnvio);
            preparedStatement.setString(5, mensajeError);
            preparedStatement.setInt(6, Integer.parseInt(secuencia));
            preparedStatement.setInt(7, numCredito);
            preparedStatement.setBigDecimal(8, montoTotal);

            int row = preparedStatement.executeUpdate();

            // rows affected
            //System.out.println(row); //1
            return true;

        } catch (SQLException e) {
            System.err.format("SQL State: %s\n%s", e.getSQLState(), e.getMessage());
            LOG.info("ERROR " + e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    @Inject
    EntityManager em;

    @Transactional
    public boolean setMensajesError(String date, String smsId) {

        try {
            StoredProcedureQuery query = em.createStoredProcedureQuery("COOPCREA.PK_AUDITORIA_SMS_MASIVOS.p_guardar_sms_incorrectos");

            query.registerStoredProcedureParameter("pv_fecha", String.class, ParameterMode.IN);
            query.registerStoredProcedureParameter("pn_idSMS", String.class, ParameterMode.IN);
            query.registerStoredProcedureParameter("pv_error", String.class, ParameterMode.OUT);

            query.setParameter("pv_fecha", date);
            query.setParameter("pn_idSMS", smsId);

            query.execute();

            String pvError = (String) query.getOutputParameterValue("pv_error");

            if (pvError.length() == 0) {
                return true;
            } else {
                return false;
            }

        } catch (Exception e) {
            LOG.info("ERROR PROCEDIMIENTO " + e.getMessage());
            return false;
        }
    }

    public boolean setMensajesErrorFechas(String dateI, String dateF, String smsId) {

        try {
            StoredProcedureQuery query = em.createStoredProcedureQuery("COOPCREA.PK_AUDITORIA_SMS_MASIVOS.p_guardar_sms_incorrectos_fechas");

            query.registerStoredProcedureParameter("pv_fechaI", String.class, ParameterMode.IN);
            query.registerStoredProcedureParameter("pv_fechaF", String.class, ParameterMode.IN);
            query.registerStoredProcedureParameter("pn_idSMS", String.class, ParameterMode.IN);
            query.registerStoredProcedureParameter("pv_error", String.class, ParameterMode.OUT);

            query.setParameter("pv_fechaI", dateI);
            query.setParameter("pv_fechaF", dateF);
            query.setParameter("pn_idSMS", smsId);

            query.execute();

            String pvError = (String) query.getOutputParameterValue("pv_error");

            if (pvError.length() == 0) {
                return true;
            } else {
                return false;
            }

        } catch (Exception e) {
            LOG.info("ERROR PROCEDIMIENTO " + e.getMessage());
            return false;
        }
    }

    public List<datosEmailContacto> getDatosParaEnvioNotificacion(String fechaIni, String fechaFin) {
        StringBuilder sb = new StringBuilder();
        List<datosEmailContacto> resp = new ArrayList<>();
        String queryConsulta = " SELECT DISTINCT (NUMERO_CREDITO) as numero_credito, "
                + "        REFINANCIADO, "
                + "        codigo_socio, "
                + "                        CELULAR, "
                + "                        email, "
                + "                        TOTAL, "
                + "                        FECHA, "
                + "                        NOMBRES "
                + "          FROM (SELECT bb.fecfincal FECHA, "
                + "          'NO' REFINANCIADO, "
                + "                       (CASE WHEN (select nvl(max(nvl(repr.num_actualiza,0)),0) repro from COOPCREA.CRED_TABLA_REPROGRAMA repr where repr.numero_credito=A.NUMERO_CREDITO and ROWNUM=1) = 0 then A.TOTAL  "
                + "                        else (select round(repr.capital_nuevo+repr.interes_nuevo+nvl(repr.interes_1_nuevo,0)+nvl(repr.Mora_Nuevo,0)+repr.rubros_nuevo+nvl(repr.gestion_cobro_nuevo,0),2)  "
                + "                            from COOPCREA.cred_tabla_reprograma repr where numero_credito=A.NUMERO_CREDITO and trunc(repr.fecha_nueva_pago) between TRUNC(to_date('" + fechaIni + "','yyyy/mm/dd')) AND TRUNC(to_date('" + fechaFin + "','yyyy/mm/dd')) and ROWNUM=1) end) TOTAL,                                                                                                   "
                + "                       A.NUMERO_CREDITO, "
                + "                       ORDEN, "
                + "                       (SELECT coopcrea.f_nombre_socio(vv.CODIGO_PERSONA) "
                + "                          FROM VIMACOOP.PERS_PERSONAS vv "
                + "                         WHERE vv.CODIGO_PERSONA = B.CODIGO_SOCIO) NOMBRES, "
                + "                   (SELECT max(ssdg.NUMERO) "
                + "                  FROM VIMACOOP.Pers_Telefonos_Movil ssdg "
                + "                 WHERE SSDG.CODIGO_PERSONA = B.CODIGO_SOCIO) CELULAR, "
                + "        (select max(vpc.CORREO_ELECTRONICO) from VIMACOOP.pers_correos_electronicos vpc where vpc.CODIGO_PERSONA = b.codigo_socio) email, "
                + "        b.codigo_socio "
                + "                  FROM COOPCREA.CRED_TABLA_AMORTIZA_CONTRATADA A, COOPCREA.CRED_CREDITOS B, COOPCREA.cred_tabla_amortiza_variable BB "
                + "                 WHERE A.CODIGO_EMPRESA = B.CODIGO_EMPRESA "
                + "                   AND A.NUMERO_CREDITO = B.NUMERO_CREDITO "
                + "                   AND B.ESTADO_CRED='L' "
                + "                   AND A.ESTADO = 'P' "
                + "          and TRUNC(bb.fecfincal) between TRUNC(to_date('" + fechaIni + "','yyyy/mm/dd')) AND TRUNC(to_date('" + fechaFin + "','yyyy/mm/dd')) "
                + "                   AND A.TOTAL <> 0 "
                + "                    AND A.NUMERO_CREDITO=BB.NUMERO_CREDITO "
                + "                   AND A.ORDEN=BB.ORDENCAL "
                + "                   AND BB.ESTADOCAL!='C' "
                + "        and bb.ordencal not in (select ordencal from coopcrea.cred_tabla_amortiza_variable gg where gg.numero_credito=bb.numero_credito "
                + "                   and gg.ordencal=bb.ordencal "
                + "                   and gg.estadocal='C' )  "
                + "                   and b.numero_credito not in (select numero_credito FROM coopcrea.CRED_TABLA_ORI_EMERG C) "
                + "                   order by B.NUMERO_CREDITO asc "
                + "                   )  "
                + "                   UNION ALL "
                + "               SELECT DISTINCT (NUMERO_CREDITO) as numero_credito, "
                + "        REFINANCIADO, "
                + "        codigo_socio, "
                + "                        CELULAR, "
                + "                        email, "
                + "                        TOTAL, "
                + "                        FECHA, "
                + "                        NOMBRES "
                + "          FROM (    SELECT bb.fecfincal FECHA, "
                + "          'SI' REFINANCIADO, "
                + "                       (CASE WHEN (select nvl(max(nvl(repr.num_actualiza,0)),0) repro from COOPCREA.CRED_TABLA_REPROGRAMA repr where repr.numero_credito=A.NUMERO_CREDITO and ROWNUM=1) = 0 then C.TOTAL  "
                + "                        else (select round(repr.capital_nuevo+repr.interes_nuevo+nvl(repr.interes_1_nuevo,0)+nvl(repr.Mora_Nuevo,0)+repr.rubros_nuevo+nvl(repr.gestion_cobro_nuevo,0),2)  "
                + "                            from COOPCREA.cred_tabla_reprograma repr where numero_credito=A.NUMERO_CREDITO and trunc(repr.fecha_nueva_pago) between TRUNC(to_date('" + fechaIni + "','yyyy/mm/dd')) AND TRUNC(to_date('" + fechaFin + "','yyyy/mm/dd')) and ROWNUM=1) end) TOTAL, "
                + "                       A.NUMERO_CREDITO, "
                + "                       A.ORDEN, "
                + "                       (SELECT coopcrea.f_nombre_socio(vv.CODIGO_PERSONA) "
                + "                          FROM VIMACOOP.PERS_PERSONAS vv "
                + "                         WHERE vv.CODIGO_PERSONA = B.CODIGO_SOCIO) NOMBRES, "
                + "                   (SELECT max(ssdg.NUMERO) "
                + "                  FROM VIMACOOP.Pers_Telefonos_Movil ssdg "
                + "                 WHERE SSDG.CODIGO_PERSONA = B.CODIGO_SOCIO) CELULAR, "
                + "        (select max(vpc.CORREO_ELECTRONICO) from VIMACOOP.pers_correos_electronicos vpc where vpc.CODIGO_PERSONA = b.codigo_socio) email, "
                + "        b.codigo_socio "
                + "                   FROM COOPCREA.CRED_TABLA_ORI_EMERG C, COOPCREA.cred_tabla_amortiza_variable BB, COOPCREA.CRED_CREDITOS B, COOPCREA.CRED_TABLA_AMORTIZA_CONTRATADA A "
                + "                   WHERE "
                + "                   A.CODIGO_EMPRESA = B.CODIGO_EMPRESA and "
                + "                   A.NUMERO_CREDITO = B.NUMERO_CREDITO and "
                + "                   C.NUMERO_CREDITO = BB.NUMERO_CREDITO and "
                + "                   b.NUMERO_CREDITO = BB.NUMERO_CREDITO and "
                + "                    c.NUMERO_CREDITO = B.NUMERO_CREDITO and "
                + "                   TRUNC(BB.fecfincal) between TRUNC(to_date('" + fechaIni + "','yyyy/mm/dd')) AND TRUNC(to_date('" + fechaFin + "','yyyy/mm/dd')) "
                + "                   and EXTRACT(MONTH FROM  bb.fecfincal) = EXTRACT(MONTH FROM  c.fecha) "
                + "                   and EXTRACT(YEAR FROM  bb.fecfincal) = EXTRACT(YEAR FROM  c.fecha) "
                + "                   AND B.ESTADO_CRED='L' "
                + "                   AND BB.ESTADOCAL!='C' "
                + "                   AND A.ESTADO = 'P' "
                + "                   AND A.TOTAL <> 0 "
                + "                   AND A.ORDEN=BB.ORDENCAL "
                + "                   and c.numero_credito in (select numero_credito FROM coopcrea.CRED_TABLA_ORI_EMERG C) "
                + "                   order by B.NUMERO_CREDITO asc) "
                + "			order by NUMERO_CREDITO";

        LOG.info("***** QUERY CONSULTA DE METODO getDatosParaEnvioNotificacion: " + queryConsulta);

        try (Connection connection = dataSource.getConnection();
             PreparedStatement ps = connection.prepareStatement(queryConsulta);


             ResultSet rs = ps.executeQuery()) {
            System.out.println(rs);
            while (rs.next()) {
                datosEmailContacto datosMail = new datosEmailContacto();
                datosMail.setDireccionCorreo(rs.getString("email"));
                datosMail.setFechaPago(rs.getDate("fecha"));
                datosMail.setTotal(rs.getBigDecimal("total"));
                datosMail.setNombres(rs.getString("nombres"));
                datosMail.setNumeroCredito(rs.getInt("numero_credito"));
                datosMail.setNumeroCelular(rs.getString("CELULAR"));
                datosMail.setCodigoSocio(rs.getInt("codigo_socio"));
                datosMail.setRefinanciado(rs.getString("REFINANCIADO"));
                resp.add(datosMail);

            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return resp;

    }


    public List<datosEmailContacto> getDatosParaEnvioNotificacionFecha(String fechaConsulta) {

        System.out.print("****FECHA CONSULTA: " + fechaConsulta);
        StringBuilder sb = new StringBuilder();
        List<datosEmailContacto> resp = new ArrayList<>();

        String queryConsulta = " SELECT DISTINCT (NUMERO_CREDITO) as numero_credito, "
                + "        REFINANCIADO, "
                + "        codigo_socio, "
                + "                        CELULAR, "
                + "                        email, "
                + "                        TOTAL, "
                + "                        FECHA, "
                + "                        NOMBRES "
                + "          FROM (SELECT bb.fecfincal FECHA, "
                + "          'NO' REFINANCIADO, "
                + "                       (CASE WHEN (select nvl(max(nvl(repr.num_actualiza,0)),0) repro from COOPCREA.CRED_TABLA_REPROGRAMA repr where repr.numero_credito=A.NUMERO_CREDITO and ROWNUM=1) = 0 then A.TOTAL  "
                + "                        else (select round(repr.capital_nuevo+repr.interes_nuevo+nvl(repr.interes_1_nuevo,0)+nvl(repr.Mora_Nuevo,0)+repr.rubros_nuevo+nvl(repr.gestion_cobro_nuevo,0),2)  "
                + "                            from COOPCREA.cred_tabla_reprograma repr where numero_credito=A.NUMERO_CREDITO and trunc(repr.fecha_nueva_pago) = TRUNC(to_date('" + fechaConsulta + "','yyyy/mm/dd'))  and ROWNUM=1) end) TOTAL, "
                + "                       A.NUMERO_CREDITO, "
                + "                       ORDEN, "
                + "                       (SELECT coopcrea.f_nombre_socio(vv.CODIGO_PERSONA) "
                + "                          FROM VIMACOOP.PERS_PERSONAS vv "
                + "                         WHERE vv.CODIGO_PERSONA = B.CODIGO_SOCIO) NOMBRES, "
                + "                   (SELECT max(ssdg.NUMERO) "
                + "                  FROM VIMACOOP.Pers_Telefonos_Movil ssdg "
                + "                 WHERE SSDG.CODIGO_PERSONA = B.CODIGO_SOCIO) CELULAR, "
                + "        (select max(vpc.CORREO_ELECTRONICO) from VIMACOOP.pers_correos_electronicos vpc where vpc.CODIGO_PERSONA = b.codigo_socio ) email, "
                + "        b.codigo_socio "
                + "                  FROM COOPCREA.CRED_TABLA_AMORTIZA_CONTRATADA A, COOPCREA.CRED_CREDITOS B, COOPCREA.cred_tabla_amortiza_variable BB "
                + "                 WHERE A.CODIGO_EMPRESA = B.CODIGO_EMPRESA "
                + "                   AND A.NUMERO_CREDITO = B.NUMERO_CREDITO "
                + "                   AND B.ESTADO_CRED='L' "
                + "                   AND A.ESTADO = 'P' "
                + "          and TRUNC(bb.fecfincal) = TRUNC(to_date('" + fechaConsulta + "','yyyy/mm/dd')) "
                + "                   AND A.TOTAL <> 0 "
                + "                    AND A.NUMERO_CREDITO=BB.NUMERO_CREDITO "
                + "                   AND A.ORDEN=BB.ORDENCAL "
                + "                   AND BB.ESTADOCAL!='C' "
                + "        and bb.ordencal not in (select ordencal from coopcrea.cred_tabla_amortiza_variable gg where gg.numero_credito=bb.numero_credito "
                + "                   and gg.ordencal=bb.ordencal "
                + "                   and gg.estadocal='C' )  "
                + "                   and b.numero_credito not in (select numero_credito FROM coopcrea.CRED_TABLA_ORI_EMERG C) "
                + "                   order by B.NUMERO_CREDITO asc "
                + "                   )  "
                + "                   UNION ALL "
                + "               SELECT DISTINCT (NUMERO_CREDITO) as numero_credito, "
                + "        REFINANCIADO, "
                + "        codigo_socio, "
                + "                        CELULAR, "
                + "                        email, "
                + "                        TOTAL, "
                + "                        FECHA, "
                + "                        NOMBRES "
                + "          FROM (    SELECT bb.fecfincal FECHA, "
                + "          'SI' REFINANCIADO, "
                + "                       (CASE WHEN (select nvl(max(nvl(repr.num_actualiza,0)),0) repro from coopcrea.CRED_TABLA_REPROGRAMA repr where repr.numero_credito=A.NUMERO_CREDITO and ROWNUM=1) = 0 then C.TOTAL  "
                + "                        else (select round(repr.capital_nuevo+repr.interes_nuevo+nvl(repr.interes_1_nuevo,0)+nvl(repr.Mora_Nuevo,0)+repr.rubros_nuevo+nvl(repr.gestion_cobro_nuevo,0),2)  "
                + "                            from coopcrea.cred_tabla_reprograma repr where numero_credito=A.NUMERO_CREDITO and trunc(repr.fecha_nueva_pago) = TRUNC(to_date('" + fechaConsulta + "','yyyy/mm/dd')) and ROWNUM=1) end) TOTAL, "
                + "                       A.NUMERO_CREDITO, "
                + "                       A.ORDEN, "
                + "                       (SELECT coopcrea.f_nombre_socio(vv.CODIGO_PERSONA) "
                + "                          FROM VIMACOOP.PERS_PERSONAS vv "
                + "                         WHERE vv.CODIGO_PERSONA = B.CODIGO_SOCIO) NOMBRES, "
                + "                   (SELECT max(ssdg.NUMERO) "
                + "                  FROM VIMACOOP.Pers_Telefonos_Movil ssdg "
                + "                 WHERE SSDG.CODIGO_PERSONA = B.CODIGO_SOCIO) CELULAR, "
                + "        (select max(vpc.CORREO_ELECTRONICO) from VIMACOOP.pers_correos_electronicos vpc where vpc.CODIGO_PERSONA = b.codigo_socio ) email, "
                + "        b.codigo_socio "
                + "                   FROM COOPCREA.CRED_TABLA_ORI_EMERG C, COOPCREA.cred_tabla_amortiza_variable BB, COOPCREA.CRED_CREDITOS B, COOPCREA.CRED_TABLA_AMORTIZA_CONTRATADA A "
                + "                   WHERE "
                + "                   A.CODIGO_EMPRESA = B.CODIGO_EMPRESA and "
                + "                   A.NUMERO_CREDITO = B.NUMERO_CREDITO and "
                + "                   C.NUMERO_CREDITO = BB.NUMERO_CREDITO and "
                + "                   b.NUMERO_CREDITO = BB.NUMERO_CREDITO and "
                + "                    c.NUMERO_CREDITO = B.NUMERO_CREDITO and "
                + "                   TRUNC(BB.fecfincal) = TRUNC(to_date('" + fechaConsulta + "','yyyy/mm/dd')) "
                + "                   and EXTRACT(MONTH FROM  bb.fecfincal) = EXTRACT(MONTH FROM  c.fecha) "
                + "                   and EXTRACT(YEAR FROM  bb.fecfincal) = EXTRACT(YEAR FROM  c.fecha) "
                + "                   AND B.ESTADO_CRED='L' "
                + "                   AND BB.ESTADOCAL!='C' "
                + "                   AND A.ESTADO = 'P' "
                + "                   AND A.TOTAL <> 0 "
                + "                   AND A.ORDEN=BB.ORDENCAL "
                + "                   and c.numero_credito in (select numero_credito FROM coopcrea.CRED_TABLA_ORI_EMERG C) "
                + "                   order by B.NUMERO_CREDITO asc) "
                + "				order by NUMERO_CREDITO ";

        LOG.info("***** QUERY CONSULTA DE METODO getDatosParaEnvioNotificacionFecha: " + queryConsulta);

        try (Connection connection = dataSource.getConnection();
             PreparedStatement ps = connection.prepareStatement(queryConsulta);
             ResultSet rs = ps.executeQuery()) {

            System.out.println(rs);
            while (rs.next()) {
                datosEmailContacto datosMail = new datosEmailContacto();
                datosMail.setDireccionCorreo(rs.getString("email"));
                datosMail.setFechaPago(rs.getDate("fecha"));
                datosMail.setTotal(rs.getBigDecimal("total"));
                datosMail.setNombres(rs.getString("nombres"));
                datosMail.setNumeroCredito(rs.getInt("numero_credito"));
                datosMail.setNumeroCelular(rs.getString("CELULAR"));
                datosMail.setCodigoSocio(rs.getInt("codigo_socio"));
                datosMail.setRefinanciado(rs.getString("REFINANCIADO"));
                resp.add(datosMail);

            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return resp;

    }


    public boolean setMensajesErrorFechasEmail(String dateI, String dateF, String smsId) {

        try {
            StoredProcedureQuery query = em.createStoredProcedureQuery("COOPCREA.PK_AUDITORIA_EMAIL_MASIVOS.p_guardar_email_incorrectos_fechas");

            query.registerStoredProcedureParameter("pv_fechaI", String.class, ParameterMode.IN);
            query.registerStoredProcedureParameter("pv_fechaF", String.class, ParameterMode.IN);
            query.registerStoredProcedureParameter("pn_idSMS", String.class, ParameterMode.IN);
            query.registerStoredProcedureParameter("pv_error", String.class, ParameterMode.OUT);

            query.setParameter("pv_fechaI", dateI);
            query.setParameter("pv_fechaF", dateF);
            query.setParameter("pn_idSMS", smsId);

            query.execute();

            String pvError = (String) query.getOutputParameterValue("pv_error");

            if (pvError.length() == 0) {
                return true;
            } else {
                return false;
            }

        } catch (Exception e) {
            LOG.info("ERROR PROCEDIMIENTO " + e.getMessage());
            return false;
        }
    }

    public String getSecuenciaGeneralEmail() {
        StringBuilder sb = new StringBuilder();
        // List<JSONObject> resp=new ArrayList<>();
        String secuencia = "";
        try (Connection connection = dataSource.getConnection();
             PreparedStatement ps =
                     connection.prepareStatement(" SELECT coopcrea.S_EMAIL_MASIVO_GENERAL.nextval SECUENCIA FROM DUAL");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                secuencia = rs.getString("SECUENCIA");
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return secuencia;
    }

    @Transactional
    public boolean setMensajesErrorEmail(String date, String smsId) {

        try {
            StoredProcedureQuery query = em.createStoredProcedureQuery("COOPCREA.PK_AUDITORIA_EMAIL_MASIVOS.p_guardar_email_incorrectos");

            query.registerStoredProcedureParameter("pv_fecha", String.class, ParameterMode.IN);
            query.registerStoredProcedureParameter("pn_idSMS", String.class, ParameterMode.IN);
            query.registerStoredProcedureParameter("pv_error", String.class, ParameterMode.OUT);

            query.setParameter("pv_fecha", date);
            query.setParameter("pn_idSMS", smsId);

            query.execute();

            String pvError = (String) query.getOutputParameterValue("pv_error");

            if (pvError.length() == 0) {
                return true;
            } else {
                return false;
            }

        } catch (Exception e) {
            LOG.info("ERROR PROCEDIMIENTO " + e.getMessage());
            return false;
        }
    }

    public boolean setGeneralEmail(Integer id_producto, Date fecha, String secuencia, String emisor, String envio) {

        LOG.info("Se manda a guardar auditoria de AUD_NOTIFICA_EMAIL_MASIVO");

        String SQL_INSERT = "INSERT INTO coopcrea.AUD_NOTIFICA_EMAIL_MASIVO (ANOT_SEQ_ENVIO_GENERAL, ANOT_ID_PRODUCTO,ANOT_FECHA_ENVIO, ANOT_EMISOR, ANOT_ENVIO)" +
                " VALUES (?,?,?,?,?) ";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement preparedStatement = conn.prepareStatement(SQL_INSERT)) {

            preparedStatement.setInt(1, Integer.parseInt(secuencia));
            preparedStatement.setInt(2, id_producto);
            preparedStatement.setDate(3, fecha);
            preparedStatement.setString(4, emisor);
            preparedStatement.setString(5, envio);

            int row = preparedStatement.executeUpdate();

            // rows affected
            //System.out.println(row); //1
            return true;

        } catch (SQLException e) {
            System.err.format("SQL State AUD_NOTIFICA_EMAIL_MASIVO: %s\n%s", e.getSQLState(), e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean setErrorEnvioEmail(datosEmailContacto objetoContacto, String codigoError, String motivoError) {

        //LOG.info("Se manda a guardar auditoria de AUD_EMAIL_NO_ENVIADOS");

        LOG.info("Se manda a guardar auditoria de AUD_EMAIL_NO_ENVIADOS: " + codigoError + " -motivoError-: " + motivoError);

        String SQL_INSERT = "INSERT INTO coopcrea.AUD_EMAIL_NO_ENVIADOS (AEMA_NUMERO_CREDITO, AEMA_CELULAR, AEMA_CORREO, AEMA_TOTAL, AEMA_FECHA, "
                + "														AEMA_NOMBRES, AEMA_CODIGO_SOCIO, AEMA_REFINANCIADO, "
                + "														AEMA_CODIGO_ERROR, AEMA_MOTIVO_ERROR, AEMA_FECHA_ENVIO, AEMA_TIEMPOHORA, AEMA_TIPO_CREDITO) " +
                " VALUES (?,?,?,?,?,?,?,?,?,?,sysdate,?,?) ";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement preparedStatement = conn.prepareStatement(SQL_INSERT)) {

            preparedStatement.setInt(1, objetoContacto.getNumeroCredito());
            preparedStatement.setString(2, objetoContacto.getNumeroCelular());
            preparedStatement.setString(3, objetoContacto.getDireccionCorreo());
            preparedStatement.setBigDecimal(4, objetoContacto.getTotal());
            preparedStatement.setDate(5, objetoContacto.getFechaPago());
            preparedStatement.setString(6, objetoContacto.getNombres());
            preparedStatement.setInt(7, objetoContacto.getCodigoSocio());
            preparedStatement.setString(8, objetoContacto.getRefinanciado());
            preparedStatement.setString(9, codigoError);
            preparedStatement.setString(10, motivoError);
            preparedStatement.setInt(11, objetoContacto.getTiempohoras());
            preparedStatement.setString(12, objetoContacto.getTipoCredito());

            int row = preparedStatement.executeUpdate();

            // rows affected
            //System.out.println("FIIIIIIIIIIIIILLLLLLLLLLLASSSSSSSSSS AFECTADAS: "+row); //1
            return true;

        } catch (SQLException e) {
            System.err.format("SQL State AUD_NOTIFICA_EMAIL_MASIVO: %s\n%s", e.getSQLState(), e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }
    /*
    public List<datosEmailContacto> getReintentoNotificacion() {
    	
    	System.out.print("****FECHA CONSULTA: "+fechaConsulta);
        StringBuilder sb = new StringBuilder();
        List<datosEmailContacto> resp=new ArrayList<>();

        String queryConsulta = " ";
        
        LOG.info("***** QUERY CONSULTA DE METODO getDatosParaEnvioNotificacionFecha: "+queryConsulta);

        try (Connection connection = dataSource.getConnection();
                PreparedStatement ps = connection.prepareStatement(queryConsulta);  
        		ResultSet rs = ps.executeQuery()) {
        	
               System.out.println(rs);
               while (rs.next()) {
            	   datosEmailContacto datosMail = new datosEmailContacto();
            	   datosMail.setDireccionCorreo(rs.getString("email"));
            	   datosMail.setFechaPago(rs.getDate("fecha"));
            	   datosMail.setTotal(rs.getBigDecimal("total"));
            	   datosMail.setNombres(rs.getString("nombres"));
            	   datosMail.setNumeroCredito(rs.getInt("numero_credito"));            	   
            	   datosMail.setNumeroCelular(rs.getString("CELULAR"));
            	   datosMail.setCodigoSocio(rs.getInt("codigo_socio"));
            	   datosMail.setRefinanciado(rs.getString("REFINANCIADO"));
                   resp.add(datosMail);

               }
           } catch (SQLException e) {
               throw new RuntimeException(e);
           }

        return resp;

    }
*/

    /////////////////////////////////////////////////COBRANZAS//////////////////////////////////////////////////////

    public List<smsEnvio> getCreditos30(String fechaActual, String fechaConsulta3, String fechaConsulta5) {
        StringBuilder sb = new StringBuilder();
        List<smsEnvio> resp = new ArrayList<>();

        try (Connection connection = dataSource.getConnection();
             PreparedStatement ps =
                     connection.prepareStatement("WITH  aux1 AS (\r\n"
                             + "SELECT \r\n"
                             + "cred.codigo_socio  \r\n"
                             + "    , cred.NUMERO_CREDITO \r\n"
                             + "    , CRED.fecha_credito\r\n"
                             + "    , CRED.estado_cred\r\n"
                             + "    , cred.CODIGO_GRUPO\r\n"
                             + "    , cred.CODIGO_PRODUCTO\r\n"
                             + "        , CRED.CREDITO_REESTRUCTURADO\r\n"
                             + "FROM CRED_CREDITOS CRED\r\n"
                             + "WHERE cred.estado_cred IN ('L','C')\r\n"
                             + "), aux2 AS (\r\n"
                             + "SELECT \r\n"
                             + "CODIGO_PERSONA AS CODIGO_SOCIO,\r\n"
                             + "NUMERO AS CELULAR\r\n"
                             + "FROM VIMACOOP.PERS_TELEFONOS_MOVIL\r\n"
                             + "WHERE principal='1'\r\n"
                             + "), aux6 AS (\r\n"
                             + " SELECT\r\n"
                             + " t6.codigo_persona,\r\n"
                             + " (t6.NOMBRES || ' ' || APELLIDO_PATERNO) AS nombres\r\n"
                             + " FROM VIMACOOP.pers_personas_naturales t6\r\n"
                             + "), aux5 AS (\r\n"
                             + "SELECT NUMERO_CREDITO,count(NUMERO_CREDITO) AS nro\r\n"
                             + "FROM coopcrea.CRED_CAB_COSTOS_JUDICIALES \r\n"
                             + "WHERE CJ_ESTADO='P'\r\n"
                             + "GROUP BY NUMERO_CREDITO\r\n"
                             + "), aux AS (\r\n"
                             + "SELECT\r\n"
                             + "ch.numero_credito,\r\n"
                             + "CC.CODIGO_SOCIO,\r\n"
                             + "cc.codigo_grupo,\r\n"
                             + "cc.codigo_producto,\r\n"
                             + "CASE \r\n"
                             + "    WHEN cc.credito_reestructurado='N' THEN 'ORIGINAL' \r\n"
                             + "    WHEN cc.credito_reestructurado='V' THEN 'NOVADA' \r\n"
                             + "    WHEN cc.credito_reestructurado='E' THEN 'REESTRUCTURADA' \r\n"
                             + "    WHEN cc.credito_reestructurado='F' THEN 'REFINANCIADA'\r\n"
                             + "    WHEN cc.credito_reestructurado='F' THEN 'RECOMPRA'\r\n"
                             + "    WHEN cc.credito_reestructurado='F' THEN 'PAGADA'\r\n"
                             + "    ELSE '-' END AS descripcion_estado,\r\n"
                             + "max(ch.DIASMORACAL) AS diasmora,\r\n"
                             + "round(SUM (case when ch.DIASMORACAL>=1 then nvl(capitalcal,0)+nvl(interescal,0)+nvl(moracal,0)+nvl(rubroscal,0)+nvl(GESTION_COBRO,0)+nvl(interes_1,0) else 0 end),2) AS vencido_448\r\n"
                             + "FROM coopcrea.CRED_TABLA_AMORTIZA_VARIABLE CH\r\n"
                             + "INNER JOIN aux1 cc\r\n"
                             + "on ch.NUMERO_CREDITO=cc.NUMERO_CREDITO\r\n"
                             + "WHERE ch.ESTADOCAL IN ('P')\r\n"
                             + "GROUP BY \r\n"
                             + "ch.numero_credito,\r\n"
                             + "CC.CODIGO_SOCIO,\r\n"
                             + "cc.codigo_grupo,\r\n"
                             + "cc.codigo_producto,\r\n"
                             + "cc.credito_reestructurado\r\n"
                             + ")\r\n"
                             + ", aux3 AS (\r\n"
                             + "SELECT \r\n"
                             + "NUMERO_CREDITO,\r\n"
                             + "max(ORDENCAL) maximo \r\n"
                             + "FROM CRED_TABLA_AMORTIZA_VARIABLE\r\n"
                             + "WHERE ESTADOCAL IN ('C','P')\r\n"
                             + "AND trunc(FECFINCAL)<=TRUNC(SYSDATE)\r\n"
                             + "GROUP BY NUMERO_CREDITO\r\n"
                             + "), aux1_2 AS (\r\n"
                             + "SELECT \r\n"
                             + "NUMERO_CREDITO,\r\n"
                             + "min(ordencal) AS orden_minimo,\r\n"
                             + "min(a.FECFINCAL) fecha_minima\r\n"
                             + "FROM COOPCREA.CRED_TABLA_AMORTIZA_VARIABLE a \r\n"
                             + "WHERE\r\n"
                             + "a.ESTADOCAL='P'\r\n"
                             + "GROUP BY NUMERO_CREDITO\r\n"
                             + ")\r\n"
                             + "SELECT \r\n"
                             + "t1.*,\r\n"
                             + "('Coop. CREA: Socio(a) ' || t1.nombres || ' le informamos que su credito vence el ' || t1.fecha_cuota || ', por ' || t1.VALOR_CUOTA || '. Agradecemos su pago puntual.') as formula\r\n"
                             + "FROM (\r\n"
                             + "SELECT \r\n"
                             + "t1.numero_credito,\r\n"
                             + "T1.CODIGO_SOCIO,\r\n"
                             + "t4.celular AS celular_socio,\r\n"
                             + "t6.nombres,\r\n"
                             + "t1.diasmora AS diasmora_actual,\r\n"
                             + "T1.VENCIDO_448 AS VALOR_VENCIDO,\r\n"
                             + "t1.descripcion_estado,\r\n"
                             + "CASE WHEN t18.nro IS null AND t1.diasmora BETWEEN 1 AND 8 THEN 'CONTACT-CENTER'\r\n"
                             + "WHEN t18.nro IS NULL AND t1.diasmora BETWEEN 9 AND 110 THEN 'PREJUDICIAL'\r\n"
                             + "WHEN t18.nro>0 THEN 'JUDICIAL'\r\n"
                             + "ELSE 'N/D' END AS canal_actual, \r\n"
                             + "(SELECT min(a.FECFINCAL) FROM COOPCREA.CRED_TABLA_AMORTIZA_VARIABLE a WHERE a.DIASMORACAL=t1.diasmora AND a.NUMERO_CREDITO=t1.numero_credito AND a.ESTADOCAL='P') fecha_cuota,\r\n"
                             + "CASE WHEN t8.mora_promedio_6 IS NULL THEN -1 ELSE t8.mora_promedio_6 END AS mora_promedio_6,\r\n"
                             + "CASE WHEN t9.mora_promedio_3 IS NULL THEN -1 ELSE t9.mora_promedio_3 END AS mora_promedio_3,\r\n"
                             + "CASE WHEN t1_2.fecha_minima>TRUNC(SYSDATE) THEN (SELECT a.TOTAL FROM coopcrea.CRED_TABLA_AMORTIZA_CONTRATADA a WHERE a.NUMERO_CREDITO=t1.numero_credito AND a.orden=T1_2.orden_minimo) ELSE t15.valor_cuota END AS valor_cuota\r\n"
                             + "FROM aux t1\r\n"
                             + "LEFT JOIN aux2 t4 ON t1.codigo_socio=t4.codigo_socio\r\n"
                             + "LEFT JOIN aux6 t6 ON t1.codigo_socio = t6.codigo_persona\r\n"
                             + "LEFT JOIN (SELECT  CTAV.NUMERO_CREDITO, round(avg(CTAV.DIASMORACAL)) mora_promedio_6 FROM COOPCREA.CRED_TABLA_AMORTIZA_VARIABLE ctav INNER JOIN aux3 a  ON a.numero_credito=ctav.NUMERO_CREDITO WHERE ESTADOCAL IN ('C','P') AND ORDENCAL BETWEEN  A.MAXIMO-5 AND a.maximo GROUP BY CTAV.NUMERO_CREDITO) t8 ON t1.numero_credito=t8.numero_credito\r\n"
                             + "LEFT JOIN (SELECT CTAV.NUMERO_CREDITO, round(avg(CTAV.DIASMORACAL)) mora_promedio_3 FROM COOPCREA.CRED_TABLA_AMORTIZA_VARIABLE ctav INNER JOIN aux3 a  ON a.numero_credito=ctav.NUMERO_CREDITO WHERE ESTADOCAL IN ('C','P') AND ORDENCAL BETWEEN A.MAXIMO-2 AND a.maximo GROUP BY CTAV.NUMERO_CREDITO) t9 ON t1.numero_credito=t9.numero_credito\r\n"
                             + "LEFT JOIN aux5 t18 ON t18.numero_credito=t1.NUMERO_credito\r\n"
                             + "LEFT JOIN (SELECT * FROM (\r\n"
                             + "  SELECT numero_credito, nvl(round(nvl(a.capitalcal,0)+nvl(a.interescal,0)+nvl(a.moracal,0)+nvl(a.rubroscal,0)+nvl(a.GESTION_COBRO,0)+nvl(a.interes_1,0),2),0) AS valor_cuota,\r\n"
                             + "    ROW_NUMBER() OVER (PARTITION BY numero_credito ORDER BY ordencal asc) AS rn\r\n"
                             + "  FROM coopcrea.cred_tabla_amortiza_variable a WHERE estadocal='P' ) ranked_data \r\n"
                             + "WHERE rn = 1\r\n"
                             + ") t15\r\n"
                             + "ON t1.numero_credito=t15.numero_credito\r\n"
                             + "LEFT JOIN aux1_2 t1_2 ON t1.numero_credito=t1_2.numero_credito\r\n"
                             + ") t1\r\n"
                             + "LEFT JOIN aux5 t18\r\n"
                             + "ON t18.numero_credito=t1.NUMERO_credito "
                             + "WHERE t1.fecha_cuota IN (to_date('" + fechaActual + "','yyyy/mm/dd'),to_date('" + fechaConsulta3 + "','yyyy/mm/dd'),to_date('" + fechaConsulta5 + "','yyyy/mm/dd'))\r\n"
                             + "AND t1.canal_actual !='JUDICIAL'\r\n"
                             + "AND (t1.mora_promedio_3>20 OR t1.descripcion_estado='NOVADA')");
             ResultSet rs = ps.executeQuery()) {
            System.out.println(rs);
            while (rs.next()) {
                smsEnvio modelosms = new smsEnvio();
                modelosms.setCelular(rs.getString("CELULAR_SOCIO"));
                modelosms.setFecha(rs.getDate("FECHA_CUOTA"));
                modelosms.setNumero_credito(rs.getInt("NUMERO_CREDITO"));
                modelosms.setTexto(rs.getString("FORMULA"));
                modelosms.setCodigoSocio(rs.getInt("CODIGO_SOCIO"));
                modelosms.setMonto(rs.getBigDecimal("VALOR_CUOTA"));
                modelosms.setRefinanciado("");
                resp.add(modelosms);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return resp;
    }

    public List<smsEnvio> getCreditos_15_29(String fechaConsulta3) {
        StringBuilder sb = new StringBuilder();
        List<smsEnvio> resp = new ArrayList<>();

        try (Connection connection = dataSource.getConnection();
             PreparedStatement ps =
                     connection.prepareStatement("WITH  aux1 AS (\r\n"
                             + "SELECT \r\n"
                             + "cred.codigo_socio  \r\n"
                             + "    , cred.NUMERO_CREDITO \r\n"
                             + "    , CRED.fecha_credito\r\n"
                             + "    , CRED.estado_cred\r\n"
                             + "    , cred.CODIGO_GRUPO\r\n"
                             + "    , cred.CODIGO_PRODUCTO\r\n"
                             + "        , CRED.CREDITO_REESTRUCTURADO\r\n"
                             + "FROM CRED_CREDITOS CRED\r\n"
                             + "WHERE cred.estado_cred IN ('L','C')\r\n"
                             + "), aux2 AS (\r\n"
                             + "SELECT \r\n"
                             + "CODIGO_PERSONA AS CODIGO_SOCIO,\r\n"
                             + "NUMERO AS CELULAR\r\n"
                             + "FROM VIMACOOP.PERS_TELEFONOS_MOVIL\r\n"
                             + "WHERE principal='1'\r\n"
                             + "), aux6 AS (\r\n"
                             + " SELECT\r\n"
                             + " t6.codigo_persona,\r\n"
                             + " (t6.NOMBRES || ' ' || APELLIDO_PATERNO) AS nombres\r\n"
                             + " FROM VIMACOOP.pers_personas_naturales t6\r\n"
                             + "), aux5 AS (\r\n"
                             + "SELECT NUMERO_CREDITO,count(NUMERO_CREDITO) AS nro\r\n"
                             + "FROM coopcrea.CRED_CAB_COSTOS_JUDICIALES \r\n"
                             + "WHERE CJ_ESTADO='P'\r\n"
                             + "GROUP BY NUMERO_CREDITO\r\n"
                             + "), aux AS (\r\n"
                             + "SELECT\r\n"
                             + "ch.numero_credito,\r\n"
                             + "CC.CODIGO_SOCIO,\r\n"
                             + "cc.codigo_grupo,\r\n"
                             + "cc.codigo_producto,\r\n"
                             + "CASE \r\n"
                             + "    WHEN cc.credito_reestructurado='N' THEN 'ORIGINAL' \r\n"
                             + "    WHEN cc.credito_reestructurado='V' THEN 'NOVADA' \r\n"
                             + "    WHEN cc.credito_reestructurado='E' THEN 'REESTRUCTURADA' \r\n"
                             + "    WHEN cc.credito_reestructurado='F' THEN 'REFINANCIADA'\r\n"
                             + "    WHEN cc.credito_reestructurado='F' THEN 'RECOMPRA'\r\n"
                             + "    WHEN cc.credito_reestructurado='F' THEN 'PAGADA'\r\n"
                             + "    ELSE '-' END AS descripcion_estado,\r\n"
                             + "max(ch.DIASMORACAL) AS diasmora,\r\n"
                             + "round(SUM (case when ch.DIASMORACAL>=1 then nvl(capitalcal,0)+nvl(interescal,0)+nvl(moracal,0)+nvl(rubroscal,0)+nvl(GESTION_COBRO,0)+nvl(interes_1,0) else 0 end),2) AS vencido_448\r\n"
                             + "FROM coopcrea.CRED_TABLA_AMORTIZA_VARIABLE CH\r\n"
                             + "INNER JOIN aux1 cc\r\n"
                             + "on ch.NUMERO_CREDITO=cc.NUMERO_CREDITO\r\n"
                             + "WHERE ch.ESTADOCAL IN ('P')\r\n"
                             + "GROUP BY \r\n"
                             + "ch.numero_credito,\r\n"
                             + "CC.CODIGO_SOCIO,\r\n"
                             + "cc.codigo_grupo,\r\n"
                             + "cc.codigo_producto,\r\n"
                             + "cc.credito_reestructurado\r\n"
                             + ")\r\n"
                             + ", aux3 AS (\r\n"
                             + "SELECT \r\n"
                             + "NUMERO_CREDITO,\r\n"
                             + "max(ORDENCAL) maximo \r\n"
                             + "FROM CRED_TABLA_AMORTIZA_VARIABLE\r\n"
                             + "WHERE ESTADOCAL IN ('C','P')\r\n"
                             + "AND trunc(FECFINCAL)<=TRUNC(SYSDATE)\r\n"
                             + "GROUP BY NUMERO_CREDITO\r\n"
                             + "), aux1_2 AS (\r\n"
                             + "SELECT \r\n"
                             + "NUMERO_CREDITO,\r\n"
                             + "min(ordencal) AS orden_minimo,\r\n"
                             + "min(a.FECFINCAL) fecha_minima\r\n"
                             + "FROM COOPCREA.CRED_TABLA_AMORTIZA_VARIABLE a \r\n"
                             + "WHERE\r\n"
                             + "a.ESTADOCAL='P'\r\n"
                             + "GROUP BY NUMERO_CREDITO\r\n"
                             + ")\r\n"
                             + "SELECT \r\n"
                             + "t1.*,\r\n"
                             + "('Coop. CREA: Socio(a) ' || t1.nombres || ' le informamos que su credito vence el ' || t1.fecha_cuota || ', por ' || t1.VALOR_CUOTA || '. Agradecemos su pago puntual.') as formula\r\n"
                             + "FROM (\r\n"
                             + "SELECT \r\n"
                             + "t1.numero_credito,\r\n"
                             + "T1.CODIGO_SOCIO,\r\n"
                             + "t4.celular AS celular_socio,\r\n"
                             + "t6.nombres,\r\n"
                             + "t1.diasmora AS diasmora_actual,\r\n"
                             + "T1.VENCIDO_448 AS VALOR_VENCIDO,\r\n"
                             + "t1.descripcion_estado,\r\n"
                             + "CASE WHEN t18.nro IS null AND t1.diasmora BETWEEN 1 AND 8 THEN 'CONTACT-CENTER'\r\n"
                             + "WHEN t18.nro IS NULL AND t1.diasmora BETWEEN 9 AND 110 THEN 'PREJUDICIAL'\r\n"
                             + "WHEN t18.nro>0 THEN 'JUDICIAL'\r\n"
                             + "ELSE 'N/D' END AS canal_actual, \r\n"
                             + "(SELECT min(a.FECFINCAL) FROM COOPCREA.CRED_TABLA_AMORTIZA_VARIABLE a WHERE a.DIASMORACAL=t1.diasmora AND a.NUMERO_CREDITO=t1.numero_credito AND a.ESTADOCAL='P') fecha_cuota,\r\n"
                             + "CASE WHEN t8.mora_promedio_6 IS NULL THEN -1 ELSE t8.mora_promedio_6 END AS mora_promedio_6,\r\n"
                             + "CASE WHEN t9.mora_promedio_3 IS NULL THEN -1 ELSE t9.mora_promedio_3 END AS mora_promedio_3,\r\n"
                             + "CASE WHEN t1_2.fecha_minima>TRUNC(SYSDATE) THEN (SELECT a.TOTAL FROM coopcrea.CRED_TABLA_AMORTIZA_CONTRATADA a WHERE a.NUMERO_CREDITO=t1.numero_credito AND a.orden=T1_2.orden_minimo) ELSE t15.valor_cuota END AS valor_cuota\r\n"
                             + "FROM aux t1\r\n"
                             + "LEFT JOIN aux2 t4 ON t1.codigo_socio=t4.codigo_socio\r\n"
                             + "LEFT JOIN aux6 t6 ON t1.codigo_socio = t6.codigo_persona\r\n"
                             + "LEFT JOIN (SELECT  CTAV.NUMERO_CREDITO, round(avg(CTAV.DIASMORACAL)) mora_promedio_6 FROM COOPCREA.CRED_TABLA_AMORTIZA_VARIABLE ctav INNER JOIN aux3 a  ON a.numero_credito=ctav.NUMERO_CREDITO WHERE ESTADOCAL IN ('C','P') AND ORDENCAL BETWEEN  A.MAXIMO-5 AND a.maximo GROUP BY CTAV.NUMERO_CREDITO) t8 ON t1.numero_credito=t8.numero_credito\r\n"
                             + "LEFT JOIN (SELECT CTAV.NUMERO_CREDITO, round(avg(CTAV.DIASMORACAL)) mora_promedio_3 FROM COOPCREA.CRED_TABLA_AMORTIZA_VARIABLE ctav INNER JOIN aux3 a  ON a.numero_credito=ctav.NUMERO_CREDITO WHERE ESTADOCAL IN ('C','P') AND ORDENCAL BETWEEN A.MAXIMO-2 AND a.maximo GROUP BY CTAV.NUMERO_CREDITO) t9 ON t1.numero_credito=t9.numero_credito\r\n"
                             + "LEFT JOIN aux5 t18 ON t18.numero_credito=t1.NUMERO_credito\r\n"
                             + "LEFT JOIN (SELECT * FROM (\r\n"
                             + "  SELECT numero_credito, nvl(round(nvl(a.capitalcal,0)+nvl(a.interescal,0)+nvl(a.moracal,0)+nvl(a.rubroscal,0)+nvl(a.GESTION_COBRO,0)+nvl(a.interes_1,0),2),0) AS valor_cuota,\r\n"
                             + "    ROW_NUMBER() OVER (PARTITION BY numero_credito ORDER BY ordencal asc) AS rn\r\n"
                             + "  FROM coopcrea.cred_tabla_amortiza_variable a WHERE estadocal='P' ) ranked_data \r\n"
                             + "WHERE rn = 1\r\n"
                             + ") t15\r\n"
                             + "ON t1.numero_credito=t15.numero_credito\r\n"
                             + "LEFT JOIN aux1_2 t1_2 ON t1.numero_credito=t1_2.numero_credito\r\n"
                             + ") t1\r\n"
                             + "LEFT JOIN aux5 t18\r\n"
                             + "ON t18.numero_credito=t1.NUMERO_credito "
                             + "WHERE t1.fecha_cuota IN (to_date('" + fechaConsulta3 + "','yyyy/mm/dd'))\r\n"
                             + "AND t1.canal_actual !='JUDICIAL'\r\n"
                             + "AND t1.mora_promedio_3 BETWEEN 15 AND 20");
             ResultSet rs = ps.executeQuery()) {
            System.out.println(rs);
            while (rs.next()) {
                smsEnvio modelosms = new smsEnvio();
                modelosms.setCelular(rs.getString("CELULAR_SOCIO"));
                modelosms.setFecha(rs.getDate("FECHA_CUOTA"));
                modelosms.setNumero_credito(rs.getInt("NUMERO_CREDITO"));
                modelosms.setTexto(rs.getString("FORMULA"));
                modelosms.setCodigoSocio(rs.getInt("CODIGO_SOCIO"));
                modelosms.setMonto(rs.getBigDecimal("VALOR_CUOTA"));
                modelosms.setRefinanciado("");
                resp.add(modelosms);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return resp;
    }

    public List<smsEnvio> getCreditos_5_14(String fechaActual) {
        StringBuilder sb = new StringBuilder();
        List<smsEnvio> resp = new ArrayList<>();

        try (Connection connection = dataSource.getConnection();
             PreparedStatement ps =
                     connection.prepareStatement("WITH aux1 AS (\r\n"
                             + "SELECT \r\n"
                             + "cred.codigo_socio  \r\n"
                             + "    , cred.NUMERO_CREDITO \r\n"
                             + "    , CRED.fecha_credito\r\n"
                             + "    , CRED.estado_cred\r\n"
                             + "    , cred.CODIGO_GRUPO\r\n"
                             + "    , cred.CODIGO_PRODUCTO\r\n"
                             + "        , CRED.CREDITO_REESTRUCTURADO\r\n"
                             + "FROM CRED_CREDITOS CRED\r\n"
                             + "WHERE cred.estado_cred IN ('L','C')\r\n"
                             + "), aux2 AS (\r\n"
                             + "SELECT \r\n"
                             + "CODIGO_PERSONA AS CODIGO_SOCIO,\r\n"
                             + "NUMERO AS CELULAR\r\n"
                             + "FROM VIMACOOP.PERS_TELEFONOS_MOVIL\r\n"
                             + "WHERE principal='1'\r\n"
                             + "), aux6 AS (\r\n"
                             + " SELECT\r\n"
                             + " t6.codigo_persona,\r\n"
                             + " (t6.NOMBRES || ' ' || APELLIDO_PATERNO) AS nombres\r\n"
                             + " FROM VIMACOOP.pers_personas_naturales t6\r\n"
                             + "), aux5 AS (\r\n"
                             + "SELECT NUMERO_CREDITO,count(NUMERO_CREDITO) AS nro\r\n"
                             + "FROM coopcrea.CRED_CAB_COSTOS_JUDICIALES \r\n"
                             + "WHERE CJ_ESTADO='P'\r\n"
                             + "GROUP BY NUMERO_CREDITO\r\n"
                             + "), aux AS (\r\n"
                             + "SELECT\r\n"
                             + "ch.numero_credito,\r\n"
                             + "CC.CODIGO_SOCIO,\r\n"
                             + "cc.codigo_grupo,\r\n"
                             + "cc.codigo_producto,\r\n"
                             + "CASE \r\n"
                             + "    WHEN cc.credito_reestructurado='N' THEN 'ORIGINAL' \r\n"
                             + "    WHEN cc.credito_reestructurado='V' THEN 'NOVADA' \r\n"
                             + "    WHEN cc.credito_reestructurado='E' THEN 'REESTRUCTURADA' \r\n"
                             + "    WHEN cc.credito_reestructurado='F' THEN 'REFINANCIADA'\r\n"
                             + "    WHEN cc.credito_reestructurado='F' THEN 'RECOMPRA'\r\n"
                             + "    WHEN cc.credito_reestructurado='F' THEN 'PAGADA'\r\n"
                             + "    ELSE '-' END AS descripcion_estado,\r\n"
                             + "max(ch.DIASMORACAL) AS diasmora,\r\n"
                             + "round(SUM (case when ch.DIASMORACAL>=1 then nvl(capitalcal,0)+nvl(interescal,0)+nvl(moracal,0)+nvl(rubroscal,0)+nvl(GESTION_COBRO,0)+nvl(interes_1,0) else 0 end),2) AS vencido_448\r\n"
                             + "FROM coopcrea.CRED_TABLA_AMORTIZA_VARIABLE CH\r\n"
                             + "INNER JOIN aux1 cc\r\n"
                             + "on ch.NUMERO_CREDITO=cc.NUMERO_CREDITO\r\n"
                             + "WHERE ch.ESTADOCAL IN ('P')\r\n"
                             + "GROUP BY \r\n"
                             + "ch.numero_credito,\r\n"
                             + "CC.CODIGO_SOCIO,\r\n"
                             + "cc.codigo_grupo,\r\n"
                             + "cc.codigo_producto,\r\n"
                             + "cc.credito_reestructurado\r\n"
                             + ")\r\n"
                             + ", aux3 AS (\r\n"
                             + "SELECT \r\n"
                             + "NUMERO_CREDITO,\r\n"
                             + "max(ORDENCAL) maximo \r\n"
                             + "FROM CRED_TABLA_AMORTIZA_VARIABLE\r\n"
                             + "WHERE ESTADOCAL IN ('C','P')\r\n"
                             + "AND trunc(FECFINCAL)<=TRUNC(SYSDATE)\r\n"
                             + "GROUP BY NUMERO_CREDITO\r\n"
                             + "), aux1_2 AS (\r\n"
                             + "SELECT \r\n"
                             + "NUMERO_CREDITO,\r\n"
                             + "min(ordencal) AS orden_minimo,\r\n"
                             + "min(a.FECFINCAL) fecha_minima\r\n"
                             + "FROM COOPCREA.CRED_TABLA_AMORTIZA_VARIABLE a \r\n"
                             + "WHERE\r\n"
                             + "a.ESTADOCAL='P'\r\n"
                             + "GROUP BY NUMERO_CREDITO\r\n"
                             + ")\r\n"
                             + "SELECT \r\n"
                             + "t1.*,\r\n"
                             + "('Coop. CREA: Socio(a) ' || t1.nombres || ' le informamos que su credito vence el ' || t1.fecha_cuota || ', por ' || t1.VALOR_CUOTA || '. Agradecemos su pago puntual.') as formula\r\n"
                             + "FROM (\r\n"
                             + "SELECT \r\n"
                             + "t1.numero_credito,\r\n"
                             + "T1.CODIGO_SOCIO,\r\n"
                             + "t4.celular AS celular_socio,\r\n"
                             + "t6.nombres,\r\n"
                             + "t1.diasmora AS diasmora_actual,\r\n"
                             + "T1.VENCIDO_448 AS VALOR_VENCIDO,\r\n"
                             + "t1.descripcion_estado,\r\n"
                             + "CASE WHEN t18.nro IS null AND t1.diasmora BETWEEN 1 AND 8 THEN 'CONTACT-CENTER'\r\n"
                             + "WHEN t18.nro IS NULL AND t1.diasmora BETWEEN 9 AND 110 THEN 'PREJUDICIAL'\r\n"
                             + "WHEN t18.nro>0 THEN 'JUDICIAL'\r\n"
                             + "ELSE 'N/D' END AS canal_actual, \r\n"
                             + "(SELECT min(a.FECFINCAL) FROM COOPCREA.CRED_TABLA_AMORTIZA_VARIABLE a WHERE a.DIASMORACAL=t1.diasmora AND a.NUMERO_CREDITO=t1.numero_credito AND a.ESTADOCAL='P') fecha_cuota,\r\n"
                             + "CASE WHEN t8.mora_promedio_6 IS NULL THEN -1 ELSE t8.mora_promedio_6 END AS mora_promedio_6,\r\n"
                             + "CASE WHEN t9.mora_promedio_3 IS NULL THEN -1 ELSE t9.mora_promedio_3 END AS mora_promedio_3,\r\n"
                             + "CASE WHEN t1_2.fecha_minima>TRUNC(SYSDATE) THEN (SELECT a.TOTAL FROM coopcrea.CRED_TABLA_AMORTIZA_CONTRATADA a WHERE a.NUMERO_CREDITO=t1.numero_credito AND a.orden=T1_2.orden_minimo) ELSE t15.valor_cuota END AS valor_cuota\r\n"
                             + "FROM aux t1\r\n"
                             + "LEFT JOIN aux2 t4 ON t1.codigo_socio=t4.codigo_socio\r\n"
                             + "LEFT JOIN aux6 t6 ON t1.codigo_socio = t6.codigo_persona\r\n"
                             + "LEFT JOIN (SELECT  CTAV.NUMERO_CREDITO, round(avg(CTAV.DIASMORACAL)) mora_promedio_6 FROM COOPCREA.CRED_TABLA_AMORTIZA_VARIABLE ctav INNER JOIN aux3 a  ON a.numero_credito=ctav.NUMERO_CREDITO WHERE ESTADOCAL IN ('C','P') AND ORDENCAL BETWEEN  A.MAXIMO-5 AND a.maximo GROUP BY CTAV.NUMERO_CREDITO) t8 ON t1.numero_credito=t8.numero_credito\r\n"
                             + "LEFT JOIN (SELECT CTAV.NUMERO_CREDITO, round(avg(CTAV.DIASMORACAL)) mora_promedio_3 FROM COOPCREA.CRED_TABLA_AMORTIZA_VARIABLE ctav INNER JOIN aux3 a  ON a.numero_credito=ctav.NUMERO_CREDITO WHERE ESTADOCAL IN ('C','P') AND ORDENCAL BETWEEN A.MAXIMO-2 AND a.maximo GROUP BY CTAV.NUMERO_CREDITO) t9 ON t1.numero_credito=t9.numero_credito\r\n"
                             + "LEFT JOIN aux5 t18 ON t18.numero_credito=t1.NUMERO_credito\r\n"
                             + "LEFT JOIN (SELECT * FROM (\r\n"
                             + "  SELECT numero_credito, nvl(round(nvl(a.capitalcal,0)+nvl(a.interescal,0)+nvl(a.moracal,0)+nvl(a.rubroscal,0)+nvl(a.GESTION_COBRO,0)+nvl(a.interes_1,0),2),0) AS valor_cuota,\r\n"
                             + "    ROW_NUMBER() OVER (PARTITION BY numero_credito ORDER BY ordencal asc) AS rn\r\n"
                             + "  FROM coopcrea.cred_tabla_amortiza_variable a WHERE estadocal='P' ) ranked_data \r\n"
                             + "WHERE rn = 1\r\n"
                             + ") t15\r\n"
                             + "ON t1.numero_credito=t15.numero_credito\r\n"
                             + "LEFT JOIN aux1_2 t1_2 ON t1.numero_credito=t1_2.numero_credito\r\n"
                             + ") t1\r\n"
                             + "LEFT JOIN aux5 t18\r\n"
                             + "ON t18.numero_credito=t1.NUMERO_credito "
                             + "WHERE t1.fecha_cuota IN (to_date('" + fechaActual + "','yyyy/mm/dd'))\r\n"
                             + "AND t1.canal_actual !='JUDICIAL'\r\n"
                             + "AND t1.mora_promedio_3 BETWEEN 0 AND 14");
             ResultSet rs = ps.executeQuery()) {
            System.out.println(rs);
            while (rs.next()) {
                smsEnvio modelosms = new smsEnvio();
                modelosms.setCelular(rs.getString("CELULAR_SOCIO"));
                modelosms.setFecha(rs.getDate("FECHA_CUOTA"));
                modelosms.setNumero_credito(rs.getInt("NUMERO_CREDITO"));
                modelosms.setTexto(rs.getString("FORMULA"));
                modelosms.setCodigoSocio(rs.getInt("CODIGO_SOCIO"));
                modelosms.setMonto(rs.getBigDecimal("VALOR_CUOTA"));
                modelosms.setRefinanciado("");
                resp.add(modelosms);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return resp;
    }

    public List<smsEnvio> getCreditos30Ven() {
        StringBuilder sb = new StringBuilder();
        List<smsEnvio> resp = new ArrayList<>();

        try (Connection connection = dataSource.getConnection();
             PreparedStatement ps =
                     connection.prepareStatement("WITH  aux1 AS (\r\n"
                             + "SELECT \r\n"
                             + "cred.codigo_socio  \r\n"
                             + "    , cred.NUMERO_CREDITO \r\n"
                             + "    , CRED.fecha_credito\r\n"
                             + "    , CRED.estado_cred\r\n"
                             + "    , cred.CODIGO_GRUPO\r\n"
                             + "    , cred.CODIGO_PRODUCTO\r\n"
                             + "        , CRED.CREDITO_REESTRUCTURADO\r\n"
                             + "FROM CRED_CREDITOS CRED\r\n"
                             + "WHERE cred.estado_cred IN ('L','C')\r\n"
                             + "), aux2 AS (\r\n"
                             + "SELECT \r\n"
                             + "CODIGO_PERSONA AS CODIGO_SOCIO,\r\n"
                             + "NUMERO AS CELULAR\r\n"
                             + "FROM VIMACOOP.PERS_TELEFONOS_MOVIL\r\n"
                             + "WHERE principal='1'\r\n"
                             + "), aux6 AS (\r\n"
                             + " SELECT\r\n"
                             + " t6.codigo_persona,\r\n"
                             + " (t6.NOMBRES || ' ' || APELLIDO_PATERNO) AS nombres\r\n"
                             + " FROM VIMACOOP.pers_personas_naturales t6\r\n"
                             + "), aux5 AS (\r\n"
                             + "SELECT NUMERO_CREDITO,count(NUMERO_CREDITO) AS nro\r\n"
                             + "FROM coopcrea.CRED_CAB_COSTOS_JUDICIALES \r\n"
                             + "WHERE CJ_ESTADO='P'\r\n"
                             + "GROUP BY NUMERO_CREDITO\r\n"
                             + "), aux AS (\r\n"
                             + "SELECT\r\n"
                             + "ch.numero_credito,\r\n"
                             + "CC.CODIGO_SOCIO,\r\n"
                             + "cc.codigo_grupo,\r\n"
                             + "cc.codigo_producto,\r\n"
                             + "CASE \r\n"
                             + "    WHEN cc.credito_reestructurado='N' THEN 'ORIGINAL' \r\n"
                             + "    WHEN cc.credito_reestructurado='V' THEN 'NOVADA' \r\n"
                             + "    WHEN cc.credito_reestructurado='E' THEN 'REESTRUCTURADA' \r\n"
                             + "    WHEN cc.credito_reestructurado='F' THEN 'REFINANCIADA'\r\n"
                             + "    WHEN cc.credito_reestructurado='F' THEN 'RECOMPRA'\r\n"
                             + "    WHEN cc.credito_reestructurado='F' THEN 'PAGADA'\r\n"
                             + "    ELSE '-' END AS descripcion_estado,\r\n"
                             + "max(ch.DIASMORACAL) AS diasmora,\r\n"
                             + "round(SUM (case when ch.DIASMORACAL>=1 then nvl(capitalcal,0)+nvl(interescal,0)+nvl(moracal,0)+nvl(rubroscal,0)+nvl(GESTION_COBRO,0)+nvl(interes_1,0) else 0 end),2) AS vencido_448\r\n"
                             + "FROM coopcrea.CRED_TABLA_AMORTIZA_VARIABLE CH\r\n"
                             + "INNER JOIN aux1 cc\r\n"
                             + "on ch.NUMERO_CREDITO=cc.NUMERO_CREDITO\r\n"
                             + "WHERE ch.ESTADOCAL IN ('P')\r\n"
                             + "GROUP BY \r\n"
                             + "ch.numero_credito,\r\n"
                             + "CC.CODIGO_SOCIO,\r\n"
                             + "cc.codigo_grupo,\r\n"
                             + "cc.codigo_producto,\r\n"
                             + "cc.credito_reestructurado\r\n"
                             + ")\r\n"
                             + ", aux3 AS (\r\n"
                             + "SELECT \r\n"
                             + "NUMERO_CREDITO,\r\n"
                             + "max(ORDENCAL) maximo \r\n"
                             + "FROM CRED_TABLA_AMORTIZA_VARIABLE\r\n"
                             + "WHERE ESTADOCAL IN ('C','P')\r\n"
                             + "AND trunc(FECFINCAL)<=TRUNC(SYSDATE)\r\n"
                             + "GROUP BY NUMERO_CREDITO\r\n"
                             + "), aux1_2 AS (\r\n"
                             + "SELECT \r\n"
                             + "NUMERO_CREDITO,\r\n"
                             + "min(ordencal) AS orden_minimo,\r\n"
                             + "min(a.FECFINCAL) fecha_minima\r\n"
                             + "FROM COOPCREA.CRED_TABLA_AMORTIZA_VARIABLE a \r\n"
                             + "WHERE\r\n"
                             + "a.ESTADOCAL='P'\r\n"
                             + "GROUP BY NUMERO_CREDITO\r\n"
                             + ")\r\n"
                             + "SELECT \r\n"
                             + "t1.*,\r\n"
                             + "('Coop. CREA: Socio(a) ' || t1.nombres || ' le informamos que su credito vencio el ' || t1.fecha_cuota || ', por ' || t1.VALOR_VENCIDO || '. Agradecemos su pago.') as formula\r\n"
                             + "FROM (\r\n"
                             + "SELECT \r\n"
                             + "t1.numero_credito,\r\n"
                             + "T1.CODIGO_SOCIO,\r\n"
                             + "t4.celular AS celular_socio,\r\n"
                             + "t6.nombres,\r\n"
                             + "t1.diasmora AS diasmora_actual,\r\n"
                             + "T1.VENCIDO_448 AS VALOR_VENCIDO,\r\n"
                             + "t1.descripcion_estado,\r\n"
                             + "CASE WHEN t18.nro IS null AND t1.diasmora BETWEEN 1 AND 8 THEN 'CONTACT-CENTER'\r\n"
                             + "WHEN t18.nro IS NULL AND t1.diasmora BETWEEN 9 AND 110 THEN 'PREJUDICIAL'\r\n"
                             + "WHEN t18.nro>0 THEN 'JUDICIAL'\r\n"
                             + "ELSE 'N/D' END AS canal_actual, \r\n"
                             + "(SELECT min(a.FECFINCAL) FROM COOPCREA.CRED_TABLA_AMORTIZA_VARIABLE a WHERE a.DIASMORACAL=t1.diasmora AND a.NUMERO_CREDITO=t1.numero_credito AND a.ESTADOCAL='P') fecha_cuota,\r\n"
                             + "CASE WHEN t8.mora_promedio_6 IS NULL THEN -1 ELSE t8.mora_promedio_6 END AS mora_promedio_6,\r\n"
                             + "CASE WHEN t9.mora_promedio_3 IS NULL THEN -1 ELSE t9.mora_promedio_3 END AS mora_promedio_3,\r\n"
                             + "CASE WHEN t1_2.fecha_minima>=TRUNC(SYSDATE) THEN (SELECT a.TOTAL FROM coopcrea.CRED_TABLA_AMORTIZA_CONTRATADA a WHERE a.NUMERO_CREDITO=t1.numero_credito AND a.orden=T1_2.orden_minimo) ELSE t15.valor_cuota END AS valor_cuota\r\n"
                             + "FROM aux t1\r\n"
                             + "LEFT JOIN aux2 t4 ON t1.codigo_socio=t4.codigo_socio\r\n"
                             + "LEFT JOIN aux6 t6 ON t1.codigo_socio = t6.codigo_persona\r\n"
                             + "LEFT JOIN (SELECT  CTAV.NUMERO_CREDITO, round(avg(CTAV.DIASMORACAL)) mora_promedio_6 FROM COOPCREA.CRED_TABLA_AMORTIZA_VARIABLE ctav INNER JOIN aux3 a  ON a.numero_credito=ctav.NUMERO_CREDITO WHERE ESTADOCAL IN ('C','P') AND ORDENCAL BETWEEN  A.MAXIMO-5 AND a.maximo GROUP BY CTAV.NUMERO_CREDITO) t8 ON t1.numero_credito=t8.numero_credito\r\n"
                             + "LEFT JOIN (SELECT CTAV.NUMERO_CREDITO, round(avg(CTAV.DIASMORACAL)) mora_promedio_3 FROM COOPCREA.CRED_TABLA_AMORTIZA_VARIABLE ctav INNER JOIN aux3 a  ON a.numero_credito=ctav.NUMERO_CREDITO WHERE ESTADOCAL IN ('C','P') AND ORDENCAL BETWEEN A.MAXIMO-2 AND a.maximo GROUP BY CTAV.NUMERO_CREDITO) t9 ON t1.numero_credito=t9.numero_credito\r\n"
                             + "LEFT JOIN aux5 t18 ON t18.numero_credito=t1.NUMERO_credito\r\n"
                             + "LEFT JOIN (SELECT * FROM (\r\n"
                             + "  SELECT numero_credito, nvl(round(nvl(a.capitalcal,0)+nvl(a.interescal,0)+nvl(a.moracal,0)+nvl(a.rubroscal,0)+nvl(a.GESTION_COBRO,0)+nvl(a.interes_1,0),2),0) AS valor_cuota,\r\n"
                             + "    ROW_NUMBER() OVER (PARTITION BY numero_credito ORDER BY ordencal asc) AS rn\r\n"
                             + "  FROM coopcrea.cred_tabla_amortiza_variable a WHERE estadocal='P' ) ranked_data \r\n"
                             + "WHERE rn = 1\r\n"
                             + ") t15\r\n"
                             + "ON t1.numero_credito=t15.numero_credito\r\n"
                             + "LEFT JOIN aux1_2 t1_2 ON t1.numero_credito=t1_2.numero_credito\r\n"
                             + ") t1\r\n"
                             + "LEFT JOIN aux5 t18\r\n"
                             + "ON t18.numero_credito=t1.NUMERO_credito\r\n"
                             + "WHERE t1.canal_actual !='JUDICIAL'\r\n"
                             + "AND ((t1.DIASMORA_ACTUAL >= 20) OR (T1.DIASMORA_ACTUAL >= 1 AND T1.DESCRIPCION_ESTADO = 'NOVADA'))");
             ResultSet rs = ps.executeQuery()) {
            System.out.println(rs);
            while (rs.next()) {
                smsEnvio modelosms = new smsEnvio();
                modelosms.setCelular(rs.getString("CELULAR_SOCIO"));
                modelosms.setFecha(rs.getDate("FECHA_CUOTA"));
                modelosms.setNumero_credito(rs.getInt("NUMERO_CREDITO"));
                modelosms.setTexto(rs.getString("FORMULA"));
                modelosms.setCodigoSocio(rs.getInt("CODIGO_SOCIO"));
                modelosms.setMonto(rs.getBigDecimal("VALOR_CUOTA"));
                modelosms.setRefinanciado("");
                resp.add(modelosms);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return resp;
    }

    public List<smsEnvio> getCreditos_15_29_Ven() {
        StringBuilder sb = new StringBuilder();
        List<smsEnvio> resp = new ArrayList<>();

        try (Connection connection = dataSource.getConnection();
             PreparedStatement ps =
                     connection.prepareStatement("WITH  aux1 AS (\r\n"
                             + "SELECT \r\n"
                             + "cred.codigo_socio  \r\n"
                             + "    , cred.NUMERO_CREDITO \r\n"
                             + "    , CRED.fecha_credito\r\n"
                             + "    , CRED.estado_cred\r\n"
                             + "    , cred.CODIGO_GRUPO\r\n"
                             + "    , cred.CODIGO_PRODUCTO\r\n"
                             + "        , CRED.CREDITO_REESTRUCTURADO\r\n"
                             + "FROM CRED_CREDITOS CRED\r\n"
                             + "WHERE cred.estado_cred IN ('L','C')\r\n"
                             + "), aux2 AS (\r\n"
                             + "SELECT \r\n"
                             + "CODIGO_PERSONA AS CODIGO_SOCIO,\r\n"
                             + "NUMERO AS CELULAR\r\n"
                             + "FROM VIMACOOP.PERS_TELEFONOS_MOVIL\r\n"
                             + "WHERE principal='1'\r\n"
                             + "), aux6 AS (\r\n"
                             + " SELECT\r\n"
                             + " t6.codigo_persona,\r\n"
                             + " (t6.NOMBRES || ' ' || APELLIDO_PATERNO) AS nombres\r\n"
                             + " FROM VIMACOOP.pers_personas_naturales t6\r\n"
                             + "), aux5 AS (\r\n"
                             + "SELECT NUMERO_CREDITO,count(NUMERO_CREDITO) AS nro\r\n"
                             + "FROM coopcrea.CRED_CAB_COSTOS_JUDICIALES \r\n"
                             + "WHERE CJ_ESTADO='P'\r\n"
                             + "GROUP BY NUMERO_CREDITO\r\n"
                             + "), aux AS (\r\n"
                             + "SELECT\r\n"
                             + "ch.numero_credito,\r\n"
                             + "CC.CODIGO_SOCIO,\r\n"
                             + "cc.codigo_grupo,\r\n"
                             + "cc.codigo_producto,\r\n"
                             + "CASE \r\n"
                             + "    WHEN cc.credito_reestructurado='N' THEN 'ORIGINAL' \r\n"
                             + "    WHEN cc.credito_reestructurado='V' THEN 'NOVADA' \r\n"
                             + "    WHEN cc.credito_reestructurado='E' THEN 'REESTRUCTURADA' \r\n"
                             + "    WHEN cc.credito_reestructurado='F' THEN 'REFINANCIADA'\r\n"
                             + "    WHEN cc.credito_reestructurado='F' THEN 'RECOMPRA'\r\n"
                             + "    WHEN cc.credito_reestructurado='F' THEN 'PAGADA'\r\n"
                             + "    ELSE '-' END AS descripcion_estado,\r\n"
                             + "max(ch.DIASMORACAL) AS diasmora,\r\n"
                             + "round(SUM (case when ch.DIASMORACAL>=1 then nvl(capitalcal,0)+nvl(interescal,0)+nvl(moracal,0)+nvl(rubroscal,0)+nvl(GESTION_COBRO,0)+nvl(interes_1,0) else 0 end),2) AS vencido_448\r\n"
                             + "FROM coopcrea.CRED_TABLA_AMORTIZA_VARIABLE CH\r\n"
                             + "INNER JOIN aux1 cc\r\n"
                             + "on ch.NUMERO_CREDITO=cc.NUMERO_CREDITO\r\n"
                             + "WHERE ch.ESTADOCAL IN ('P')\r\n"
                             + "GROUP BY \r\n"
                             + "ch.numero_credito,\r\n"
                             + "CC.CODIGO_SOCIO,\r\n"
                             + "cc.codigo_grupo,\r\n"
                             + "cc.codigo_producto,\r\n"
                             + "cc.credito_reestructurado\r\n"
                             + ")\r\n"
                             + ", aux3 AS (\r\n"
                             + "SELECT \r\n"
                             + "NUMERO_CREDITO,\r\n"
                             + "max(ORDENCAL) maximo \r\n"
                             + "FROM CRED_TABLA_AMORTIZA_VARIABLE\r\n"
                             + "WHERE ESTADOCAL IN ('C','P')\r\n"
                             + "AND trunc(FECFINCAL)<=TRUNC(SYSDATE)\r\n"
                             + "GROUP BY NUMERO_CREDITO\r\n"
                             + "), aux1_2 AS (\r\n"
                             + "SELECT \r\n"
                             + "NUMERO_CREDITO,\r\n"
                             + "min(ordencal) AS orden_minimo,\r\n"
                             + "min(a.FECFINCAL) fecha_minima\r\n"
                             + "FROM COOPCREA.CRED_TABLA_AMORTIZA_VARIABLE a \r\n"
                             + "WHERE\r\n"
                             + "a.ESTADOCAL='P'\r\n"
                             + "GROUP BY NUMERO_CREDITO\r\n"
                             + ")\r\n"
                             + "SELECT \r\n"
                             + "t1.*,\r\n"
                             + "('Coop. CREA: Socio(a) ' || t1.nombres || ' le informamos que su credito vencio el ' || t1.fecha_cuota || ', por ' || t1.VALOR_VENCIDO || '. Agradecemos su pago.') as formula\r\n"
                             + "FROM (\r\n"
                             + "SELECT \r\n"
                             + "t1.numero_credito,\r\n"
                             + "T1.CODIGO_SOCIO,\r\n"
                             + "t4.celular AS celular_socio,\r\n"
                             + "t6.nombres,\r\n"
                             + "t1.diasmora AS diasmora_actual,\r\n"
                             + "T1.VENCIDO_448 AS VALOR_VENCIDO,\r\n"
                             + "t1.descripcion_estado,\r\n"
                             + "CASE WHEN t18.nro IS null AND t1.diasmora BETWEEN 1 AND 8 THEN 'CONTACT-CENTER'\r\n"
                             + "WHEN t18.nro IS NULL AND t1.diasmora BETWEEN 9 AND 110 THEN 'PREJUDICIAL'\r\n"
                             + "WHEN t18.nro>0 THEN 'JUDICIAL'\r\n"
                             + "ELSE 'N/D' END AS canal_actual, \r\n"
                             + "(SELECT min(a.FECFINCAL) FROM COOPCREA.CRED_TABLA_AMORTIZA_VARIABLE a WHERE a.DIASMORACAL=t1.diasmora AND a.NUMERO_CREDITO=t1.numero_credito AND a.ESTADOCAL='P') fecha_cuota,\r\n"
                             + "CASE WHEN t8.mora_promedio_6 IS NULL THEN -1 ELSE t8.mora_promedio_6 END AS mora_promedio_6,\r\n"
                             + "CASE WHEN t9.mora_promedio_3 IS NULL THEN -1 ELSE t9.mora_promedio_3 END AS mora_promedio_3,\r\n"
                             + "CASE WHEN t1_2.fecha_minima>=TRUNC(SYSDATE) THEN (SELECT a.TOTAL FROM coopcrea.CRED_TABLA_AMORTIZA_CONTRATADA a WHERE a.NUMERO_CREDITO=t1.numero_credito AND a.orden=T1_2.orden_minimo) ELSE t15.valor_cuota END AS valor_cuota\r\n"
                             + "FROM aux t1\r\n"
                             + "LEFT JOIN aux2 t4 ON t1.codigo_socio=t4.codigo_socio\r\n"
                             + "LEFT JOIN aux6 t6 ON t1.codigo_socio = t6.codigo_persona\r\n"
                             + "LEFT JOIN (SELECT  CTAV.NUMERO_CREDITO, round(avg(CTAV.DIASMORACAL)) mora_promedio_6 FROM COOPCREA.CRED_TABLA_AMORTIZA_VARIABLE ctav INNER JOIN aux3 a  ON a.numero_credito=ctav.NUMERO_CREDITO WHERE ESTADOCAL IN ('C','P') AND ORDENCAL BETWEEN  A.MAXIMO-5 AND a.maximo GROUP BY CTAV.NUMERO_CREDITO) t8 ON t1.numero_credito=t8.numero_credito\r\n"
                             + "LEFT JOIN (SELECT CTAV.NUMERO_CREDITO, round(avg(CTAV.DIASMORACAL)) mora_promedio_3 FROM COOPCREA.CRED_TABLA_AMORTIZA_VARIABLE ctav INNER JOIN aux3 a  ON a.numero_credito=ctav.NUMERO_CREDITO WHERE ESTADOCAL IN ('C','P') AND ORDENCAL BETWEEN A.MAXIMO-2 AND a.maximo GROUP BY CTAV.NUMERO_CREDITO) t9 ON t1.numero_credito=t9.numero_credito\r\n"
                             + "LEFT JOIN aux5 t18 ON t18.numero_credito=t1.NUMERO_credito\r\n"
                             + "LEFT JOIN (SELECT * FROM (\r\n"
                             + "  SELECT numero_credito, nvl(round(nvl(a.capitalcal,0)+nvl(a.interescal,0)+nvl(a.moracal,0)+nvl(a.rubroscal,0)+nvl(a.GESTION_COBRO,0)+nvl(a.interes_1,0),2),0) AS valor_cuota,\r\n"
                             + "    ROW_NUMBER() OVER (PARTITION BY numero_credito ORDER BY ordencal asc) AS rn\r\n"
                             + "  FROM coopcrea.cred_tabla_amortiza_variable a WHERE estadocal='P' ) ranked_data \r\n"
                             + "WHERE rn = 1\r\n"
                             + ") t15\r\n"
                             + "ON t1.numero_credito=t15.numero_credito\r\n"
                             + "LEFT JOIN aux1_2 t1_2 ON t1.numero_credito=t1_2.numero_credito\r\n"
                             + ") t1\r\n"
                             + "LEFT JOIN aux5 t18\r\n"
                             + "ON t18.numero_credito=t1.NUMERO_credito\r\n"
                             + "WHERE t1.canal_actual !='JUDICIAL'\r\n"
                             + "AND t1.DIASMORA_ACTUAL BETWEEN 15 AND 29");
             ResultSet rs = ps.executeQuery()) {
            System.out.println(rs);
            while (rs.next()) {
                smsEnvio modelosms = new smsEnvio();
                modelosms.setCelular(rs.getString("CELULAR_SOCIO"));
                modelosms.setFecha(rs.getDate("FECHA_CUOTA"));
                modelosms.setNumero_credito(rs.getInt("NUMERO_CREDITO"));
                modelosms.setTexto(rs.getString("FORMULA"));
                modelosms.setCodigoSocio(rs.getInt("CODIGO_SOCIO"));
                modelosms.setMonto(rs.getBigDecimal("VALOR_CUOTA"));
                modelosms.setRefinanciado("");
                resp.add(modelosms);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return resp;
    }

    public List<smsEnvio> getCreditos_5_14_Ven() {
        StringBuilder sb = new StringBuilder();
        List<smsEnvio> resp = new ArrayList<>();

        try (Connection connection = dataSource.getConnection();
             PreparedStatement ps =
                     connection.prepareStatement("WITH  aux1 AS (\r\n"
                             + "SELECT \r\n"
                             + "cred.codigo_socio  \r\n"
                             + "    , cred.NUMERO_CREDITO \r\n"
                             + "    , CRED.fecha_credito\r\n"
                             + "    , CRED.estado_cred\r\n"
                             + "    , cred.CODIGO_GRUPO\r\n"
                             + "    , cred.CODIGO_PRODUCTO\r\n"
                             + "        , CRED.CREDITO_REESTRUCTURADO\r\n"
                             + "FROM CRED_CREDITOS CRED\r\n"
                             + "WHERE cred.estado_cred IN ('L','C')\r\n"
                             + "), aux2 AS (\r\n"
                             + "SELECT \r\n"
                             + "CODIGO_PERSONA AS CODIGO_SOCIO,\r\n"
                             + "NUMERO AS CELULAR\r\n"
                             + "FROM VIMACOOP.PERS_TELEFONOS_MOVIL\r\n"
                             + "WHERE principal='1'\r\n"
                             + "), aux6 AS (\r\n"
                             + " SELECT\r\n"
                             + " t6.codigo_persona,\r\n"
                             + " (t6.NOMBRES || ' ' || APELLIDO_PATERNO) AS nombres\r\n"
                             + " FROM VIMACOOP.pers_personas_naturales t6\r\n"
                             + "), aux5 AS (\r\n"
                             + "SELECT NUMERO_CREDITO,count(NUMERO_CREDITO) AS nro\r\n"
                             + "FROM coopcrea.CRED_CAB_COSTOS_JUDICIALES \r\n"
                             + "WHERE CJ_ESTADO='P'\r\n"
                             + "GROUP BY NUMERO_CREDITO\r\n"
                             + "), aux AS (\r\n"
                             + "SELECT\r\n"
                             + "ch.numero_credito,\r\n"
                             + "CC.CODIGO_SOCIO,\r\n"
                             + "cc.codigo_grupo,\r\n"
                             + "cc.codigo_producto,\r\n"
                             + "CASE \r\n"
                             + "    WHEN cc.credito_reestructurado='N' THEN 'ORIGINAL' \r\n"
                             + "    WHEN cc.credito_reestructurado='V' THEN 'NOVADA' \r\n"
                             + "    WHEN cc.credito_reestructurado='E' THEN 'REESTRUCTURADA' \r\n"
                             + "    WHEN cc.credito_reestructurado='F' THEN 'REFINANCIADA'\r\n"
                             + "    WHEN cc.credito_reestructurado='F' THEN 'RECOMPRA'\r\n"
                             + "    WHEN cc.credito_reestructurado='F' THEN 'PAGADA'\r\n"
                             + "    ELSE '-' END AS descripcion_estado,\r\n"
                             + "max(ch.DIASMORACAL) AS diasmora,\r\n"
                             + "round(SUM (case when ch.DIASMORACAL>=1 then nvl(capitalcal,0)+nvl(interescal,0)+nvl(moracal,0)+nvl(rubroscal,0)+nvl(GESTION_COBRO,0)+nvl(interes_1,0) else 0 end),2) AS vencido_448\r\n"
                             + "FROM coopcrea.CRED_TABLA_AMORTIZA_VARIABLE CH\r\n"
                             + "INNER JOIN aux1 cc\r\n"
                             + "on ch.NUMERO_CREDITO=cc.NUMERO_CREDITO\r\n"
                             + "WHERE ch.ESTADOCAL IN ('P')\r\n"
                             + "GROUP BY \r\n"
                             + "ch.numero_credito,\r\n"
                             + "CC.CODIGO_SOCIO,\r\n"
                             + "cc.codigo_grupo,\r\n"
                             + "cc.codigo_producto,\r\n"
                             + "cc.credito_reestructurado\r\n"
                             + ")\r\n"
                             + ", aux3 AS (\r\n"
                             + "SELECT \r\n"
                             + "NUMERO_CREDITO,\r\n"
                             + "max(ORDENCAL) maximo \r\n"
                             + "FROM CRED_TABLA_AMORTIZA_VARIABLE\r\n"
                             + "WHERE ESTADOCAL IN ('C','P')\r\n"
                             + "AND trunc(FECFINCAL)<=TRUNC(SYSDATE)\r\n"
                             + "GROUP BY NUMERO_CREDITO\r\n"
                             + "), aux1_2 AS (\r\n"
                             + "SELECT \r\n"
                             + "NUMERO_CREDITO,\r\n"
                             + "min(ordencal) AS orden_minimo,\r\n"
                             + "min(a.FECFINCAL) fecha_minima\r\n"
                             + "FROM COOPCREA.CRED_TABLA_AMORTIZA_VARIABLE a \r\n"
                             + "WHERE\r\n"
                             + "a.ESTADOCAL='P'\r\n"
                             + "GROUP BY NUMERO_CREDITO\r\n"
                             + ")\r\n"
                             + "SELECT \r\n"
                             + "t1.*,\r\n"
                             + "('Coop. CREA: Socio(a) ' || t1.nombres || ' le informamos que su credito vencio el ' || t1.fecha_cuota || ', por ' || t1.VALOR_VENCIDO || '. Agradecemos su pago.') as formula\r\n"
                             + "FROM (\r\n"
                             + "SELECT \r\n"
                             + "t1.numero_credito,\r\n"
                             + "T1.CODIGO_SOCIO,\r\n"
                             + "t4.celular AS celular_socio,\r\n"
                             + "t6.nombres,\r\n"
                             + "t1.diasmora AS diasmora_actual,\r\n"
                             + "T1.VENCIDO_448 AS VALOR_VENCIDO,\r\n"
                             + "t1.descripcion_estado,\r\n"
                             + "CASE WHEN t18.nro IS null AND t1.diasmora BETWEEN 1 AND 8 THEN 'CONTACT-CENTER'\r\n"
                             + "WHEN t18.nro IS NULL AND t1.diasmora BETWEEN 9 AND 110 THEN 'PREJUDICIAL'\r\n"
                             + "WHEN t18.nro>0 THEN 'JUDICIAL'\r\n"
                             + "ELSE 'N/D' END AS canal_actual, \r\n"
                             + "(SELECT min(a.FECFINCAL) FROM COOPCREA.CRED_TABLA_AMORTIZA_VARIABLE a WHERE a.DIASMORACAL=t1.diasmora AND a.NUMERO_CREDITO=t1.numero_credito AND a.ESTADOCAL='P') fecha_cuota,\r\n"
                             + "CASE WHEN t8.mora_promedio_6 IS NULL THEN -1 ELSE t8.mora_promedio_6 END AS mora_promedio_6,\r\n"
                             + "CASE WHEN t9.mora_promedio_3 IS NULL THEN -1 ELSE t9.mora_promedio_3 END AS mora_promedio_3,\r\n"
                             + "CASE WHEN t1_2.fecha_minima>=TRUNC(SYSDATE) THEN (SELECT a.TOTAL FROM coopcrea.CRED_TABLA_AMORTIZA_CONTRATADA a WHERE a.NUMERO_CREDITO=t1.numero_credito AND a.orden=T1_2.orden_minimo) ELSE t15.valor_cuota END AS valor_cuota\r\n"
                             + "FROM aux t1\r\n"
                             + "LEFT JOIN aux2 t4 ON t1.codigo_socio=t4.codigo_socio\r\n"
                             + "LEFT JOIN aux6 t6 ON t1.codigo_socio = t6.codigo_persona\r\n"
                             + "LEFT JOIN (SELECT  CTAV.NUMERO_CREDITO, round(avg(CTAV.DIASMORACAL)) mora_promedio_6 FROM COOPCREA.CRED_TABLA_AMORTIZA_VARIABLE ctav INNER JOIN aux3 a  ON a.numero_credito=ctav.NUMERO_CREDITO WHERE ESTADOCAL IN ('C','P') AND ORDENCAL BETWEEN  A.MAXIMO-5 AND a.maximo GROUP BY CTAV.NUMERO_CREDITO) t8 ON t1.numero_credito=t8.numero_credito\r\n"
                             + "LEFT JOIN (SELECT CTAV.NUMERO_CREDITO, round(avg(CTAV.DIASMORACAL)) mora_promedio_3 FROM COOPCREA.CRED_TABLA_AMORTIZA_VARIABLE ctav INNER JOIN aux3 a  ON a.numero_credito=ctav.NUMERO_CREDITO WHERE ESTADOCAL IN ('C','P') AND ORDENCAL BETWEEN A.MAXIMO-2 AND a.maximo GROUP BY CTAV.NUMERO_CREDITO) t9 ON t1.numero_credito=t9.numero_credito\r\n"
                             + "LEFT JOIN aux5 t18 ON t18.numero_credito=t1.NUMERO_credito\r\n"
                             + "LEFT JOIN (SELECT * FROM (\r\n"
                             + "  SELECT numero_credito, nvl(round(nvl(a.capitalcal,0)+nvl(a.interescal,0)+nvl(a.moracal,0)+nvl(a.rubroscal,0)+nvl(a.GESTION_COBRO,0)+nvl(a.interes_1,0),2),0) AS valor_cuota,\r\n"
                             + "    ROW_NUMBER() OVER (PARTITION BY numero_credito ORDER BY ordencal asc) AS rn\r\n"
                             + "  FROM coopcrea.cred_tabla_amortiza_variable a WHERE estadocal='P' ) ranked_data \r\n"
                             + "WHERE rn = 1\r\n"
                             + ") t15\r\n"
                             + "ON t1.numero_credito=t15.numero_credito\r\n"
                             + "LEFT JOIN aux1_2 t1_2 ON t1.numero_credito=t1_2.numero_credito\r\n"
                             + ") t1\r\n"
                             + "LEFT JOIN aux5 t18\r\n"
                             + "ON t18.numero_credito=t1.NUMERO_credito\r\n"
                             + "WHERE t1.canal_actual !='JUDICIAL'\r\n"
                             + "AND t1.DIASMORA_ACTUAL BETWEEN 5 AND 14");
             ResultSet rs = ps.executeQuery()) {
            System.out.println(rs);
            while (rs.next()) {
                smsEnvio modelosms = new smsEnvio();
                modelosms.setCelular(rs.getString("CELULAR_SOCIO"));
                modelosms.setFecha(rs.getDate("FECHA_CUOTA"));
                modelosms.setNumero_credito(rs.getInt("NUMERO_CREDITO"));
                modelosms.setTexto(rs.getString("FORMULA"));
                modelosms.setCodigoSocio(rs.getInt("CODIGO_SOCIO"));
                modelosms.setMonto(rs.getBigDecimal("VALOR_CUOTA"));
                modelosms.setRefinanciado("");
                resp.add(modelosms);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return resp;
    }

    public List<datosEmailContacto> getCreditosMail30(String fechaActual, String fechaConsulta3, String fechaConsulta5) {
        StringBuilder sb = new StringBuilder();
        List<datosEmailContacto> resp = new ArrayList<>();

        try (Connection connection = dataSource.getConnection();
             PreparedStatement ps =
                     connection.prepareStatement("WITH  aux1 AS (\r\n"
                             + "SELECT \r\n"
                             + "cred.codigo_socio  \r\n"
                             + "    , cred.NUMERO_CREDITO \r\n"
                             + "    , CRED.fecha_credito\r\n"
                             + "    , CRED.estado_cred\r\n"
                             + "    , cred.CODIGO_GRUPO\r\n"
                             + "    , cred.CODIGO_PRODUCTO\r\n"
                             + "        , CRED.CREDITO_REESTRUCTURADO\r\n"
                             + "FROM CRED_CREDITOS CRED\r\n"
                             + "WHERE cred.estado_cred IN ('L','C')\r\n"
                             + "), aux2 AS (\r\n"
                             + "SELECT \r\n"
                             + "CODIGO_PERSONA AS CODIGO_SOCIO,\r\n"
                             + "NUMERO AS CELULAR\r\n"
                             + "FROM VIMACOOP.PERS_TELEFONOS_MOVIL\r\n"
                             + "WHERE principal='1'\r\n"
                             + "), aux6 AS (\r\n"
                             + " SELECT\r\n"
                             + " t6.codigo_persona,\r\n"
                             + " (t6.NOMBRES || ' ' || APELLIDO_PATERNO) AS nombres\r\n"
                             + " FROM VIMACOOP.pers_personas_naturales t6\r\n"
                             + "), aux7 AS (\r\n"
                             + "SELECT t7.codigo_persona, t7.CORREO_ELECTRONICO AS EMAIL \r\n"
                             + "FROM VIMACOOP.pers_correos_electronicos t7 \r\n"
                             + "), aux5 AS (\r\n"
                             + "SELECT NUMERO_CREDITO,count(NUMERO_CREDITO) AS nro\r\n"
                             + "FROM coopcrea.CRED_CAB_COSTOS_JUDICIALES \r\n"
                             + "WHERE CJ_ESTADO='P'\r\n"
                             + "GROUP BY NUMERO_CREDITO\r\n"
                             + "), aux AS (\r\n"
                             + "SELECT\r\n"
                             + "ch.numero_credito,\r\n"
                             + "CC.CODIGO_SOCIO,\r\n"
                             + "cc.codigo_grupo,\r\n"
                             + "cc.codigo_producto,\r\n"
                             + "CASE \r\n"
                             + "    WHEN cc.credito_reestructurado='N' THEN 'ORIGINAL' \r\n"
                             + "    WHEN cc.credito_reestructurado='V' THEN 'NOVADA' \r\n"
                             + "    WHEN cc.credito_reestructurado='E' THEN 'REESTRUCTURADA' \r\n"
                             + "    WHEN cc.credito_reestructurado='F' THEN 'REFINANCIADA'\r\n"
                             + "    WHEN cc.credito_reestructurado='F' THEN 'RECOMPRA'\r\n"
                             + "    WHEN cc.credito_reestructurado='F' THEN 'PAGADA'\r\n"
                             + "    ELSE '-' END AS descripcion_estado,\r\n"
                             + "max(ch.DIASMORACAL) AS diasmora,\r\n"
                             + "round(SUM (case when ch.DIASMORACAL>=1 then nvl(capitalcal,0)+nvl(interescal,0)+nvl(moracal,0)+nvl(rubroscal,0)+nvl(GESTION_COBRO,0)+nvl(interes_1,0) else 0 end),2) AS vencido_448\r\n"
                             + "FROM coopcrea.CRED_TABLA_AMORTIZA_VARIABLE CH\r\n"
                             + "INNER JOIN aux1 cc\r\n"
                             + "on ch.NUMERO_CREDITO=cc.NUMERO_CREDITO\r\n"
                             + "WHERE ch.ESTADOCAL IN ('P')\r\n"
                             + "GROUP BY \r\n"
                             + "ch.numero_credito,\r\n"
                             + "CC.CODIGO_SOCIO,\r\n"
                             + "cc.codigo_grupo,\r\n"
                             + "cc.codigo_producto,\r\n"
                             + "cc.credito_reestructurado\r\n"
                             + ")\r\n"
                             + ", aux3 AS (\r\n"
                             + "SELECT \r\n"
                             + "NUMERO_CREDITO,\r\n"
                             + "max(ORDENCAL) maximo \r\n"
                             + "FROM CRED_TABLA_AMORTIZA_VARIABLE\r\n"
                             + "WHERE ESTADOCAL IN ('C','P')\r\n"
                             + "AND trunc(FECFINCAL)<=TRUNC(SYSDATE)\r\n"
                             + "GROUP BY NUMERO_CREDITO\r\n"
                             + "), aux1_2 AS (\r\n"
                             + "SELECT \r\n"
                             + "NUMERO_CREDITO,\r\n"
                             + "min(ordencal) AS orden_minimo,\r\n"
                             + "min(a.FECFINCAL) fecha_minima\r\n"
                             + "FROM COOPCREA.CRED_TABLA_AMORTIZA_VARIABLE a \r\n"
                             + "WHERE\r\n"
                             + "a.ESTADOCAL='P'\r\n"
                             + "GROUP BY NUMERO_CREDITO\r\n"
                             + ")\r\n"
                             + "SELECT \r\n"
                             + "t1.*,\r\n"
                             + "('Coop. CREA: Socio(a) ' || t1.nombres || ' le informamos que su credito vence el ' || t1.fecha_cuota || ', por ' || t1.VALOR_CUOTA || '. Agradecemos su pago puntual.') as formula\r\n"
                             + "FROM (\r\n"
                             + "SELECT \r\n"
                             + "t1.numero_credito,\r\n"
                             + "T1.CODIGO_SOCIO,\r\n"
                             + "t4.celular AS celular_socio,\r\n"
                             + "t6.nombres,\r\n"
                             + "t7.email,\r\n"
                             + "t1.diasmora AS diasmora_actual,\r\n"
                             + "T1.VENCIDO_448 AS VALOR_VENCIDO,\r\n"
                             + "t1.descripcion_estado,\r\n"
                             + "CASE WHEN t18.nro IS null AND t1.diasmora BETWEEN 1 AND 8 THEN 'CONTACT-CENTER'\r\n"
                             + "WHEN t18.nro IS NULL AND t1.diasmora BETWEEN 9 AND 110 THEN 'PREJUDICIAL'\r\n"
                             + "WHEN t18.nro>0 THEN 'JUDICIAL'\r\n"
                             + "ELSE 'N/D' END AS canal_actual, \r\n"
                             + "(SELECT min(a.FECFINCAL) FROM COOPCREA.CRED_TABLA_AMORTIZA_VARIABLE a WHERE a.DIASMORACAL=t1.diasmora AND a.NUMERO_CREDITO=t1.numero_credito AND a.ESTADOCAL='P') fecha_cuota,\r\n"
                             + "CASE WHEN t8.mora_promedio_6 IS NULL THEN -1 ELSE t8.mora_promedio_6 END AS mora_promedio_6,\r\n"
                             + "CASE WHEN t9.mora_promedio_3 IS NULL THEN -1 ELSE t9.mora_promedio_3 END AS mora_promedio_3,\r\n"
                             + "CASE WHEN t1_2.fecha_minima>TRUNC(SYSDATE) THEN (SELECT a.TOTAL FROM coopcrea.CRED_TABLA_AMORTIZA_CONTRATADA a WHERE a.NUMERO_CREDITO=t1.numero_credito AND a.orden=T1_2.orden_minimo) ELSE t15.valor_cuota END AS valor_cuota\r\n"
                             + "FROM aux t1\r\n"
                             + "LEFT JOIN aux2 t4 ON t1.codigo_socio=t4.codigo_socio\r\n"
                             + "LEFT JOIN aux6 t6 ON t1.codigo_socio = t6.codigo_persona\r\n"
                             + "LEFT JOIN aux7 t7 ON t1.codigo_socio = t7.codigo_persona\r\n"
                             + "LEFT JOIN (SELECT  CTAV.NUMERO_CREDITO, round(avg(CTAV.DIASMORACAL)) mora_promedio_6 FROM COOPCREA.CRED_TABLA_AMORTIZA_VARIABLE ctav INNER JOIN aux3 a  ON a.numero_credito=ctav.NUMERO_CREDITO WHERE ESTADOCAL IN ('C','P') AND ORDENCAL BETWEEN  A.MAXIMO-5 AND a.maximo GROUP BY CTAV.NUMERO_CREDITO) t8 ON t1.numero_credito=t8.numero_credito\r\n"
                             + "LEFT JOIN (SELECT CTAV.NUMERO_CREDITO, round(avg(CTAV.DIASMORACAL)) mora_promedio_3 FROM COOPCREA.CRED_TABLA_AMORTIZA_VARIABLE ctav INNER JOIN aux3 a  ON a.numero_credito=ctav.NUMERO_CREDITO WHERE ESTADOCAL IN ('C','P') AND ORDENCAL BETWEEN A.MAXIMO-2 AND a.maximo GROUP BY CTAV.NUMERO_CREDITO) t9 ON t1.numero_credito=t9.numero_credito\r\n"
                             + "LEFT JOIN aux5 t18 ON t18.numero_credito=t1.NUMERO_credito\r\n"
                             + "LEFT JOIN (SELECT * FROM (\r\n"
                             + "  SELECT numero_credito, nvl(round(nvl(a.capitalcal,0)+nvl(a.interescal,0)+nvl(a.moracal,0)+nvl(a.rubroscal,0)+nvl(a.GESTION_COBRO,0)+nvl(a.interes_1,0),2),0) AS valor_cuota,\r\n"
                             + "    ROW_NUMBER() OVER (PARTITION BY numero_credito ORDER BY ordencal asc) AS rn\r\n"
                             + "  FROM coopcrea.cred_tabla_amortiza_variable a WHERE estadocal='P' ) ranked_data \r\n"
                             + "WHERE rn = 1\r\n"
                             + ") t15\r\n"
                             + "ON t1.numero_credito=t15.numero_credito\r\n"
                             + "LEFT JOIN aux1_2 t1_2 ON t1.numero_credito=t1_2.numero_credito\r\n"
                             + ") t1\r\n"
                             + "LEFT JOIN aux5 t18\r\n"
                             + "ON t18.numero_credito=t1.NUMERO_credito\r\n"
                             + "WHERE t1.fecha_cuota IN (to_date('" + fechaActual + "','yyyy/mm/dd'),to_date('" + fechaConsulta3 + "','yyyy/mm/dd'),to_date('" + fechaConsulta5 + "','yyyy/mm/dd'))\r\n"
                             + "AND t1.canal_actual !='JUDICIAL'\r\n"
                             + "AND (t1.mora_promedio_3>=30 OR t1.descripcion_estado='NOVADA')");
             ResultSet rs = ps.executeQuery()) {
            System.out.println(rs);
            while (rs.next()) {
                datosEmailContacto datosMail = new datosEmailContacto();
                datosMail.setDireccionCorreo(rs.getString("EMAIL"));
                datosMail.setFechaPago(rs.getDate("FECHA_CUOTA"));
                datosMail.setTotal(rs.getBigDecimal("VALOR_CUOTA"));
                datosMail.setNombres(rs.getString("NOMBRES"));
                datosMail.setNumeroCredito(rs.getInt("NUMERO_CREDITO"));
                datosMail.setNumeroCelular(rs.getString("CELULAR_SOCIO"));
                datosMail.setCodigoSocio(rs.getInt("CODIGO_SOCIO"));
                datosMail.setRefinanciado("");
                resp.add(datosMail);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return resp;
    }

    public List<datosEmailContacto> getCreditosMail_15_29(String fechaConsulta4) {
        StringBuilder sb = new StringBuilder();
        List<datosEmailContacto> resp = new ArrayList<>();

        try (Connection connection = dataSource.getConnection();
             PreparedStatement ps =
                     connection.prepareStatement("WITH  aux1 AS (\r\n"
                             + "SELECT \r\n"
                             + "cred.codigo_socio  \r\n"
                             + "    , cred.NUMERO_CREDITO \r\n"
                             + "    , CRED.fecha_credito\r\n"
                             + "    , CRED.estado_cred\r\n"
                             + "    , cred.CODIGO_GRUPO\r\n"
                             + "    , cred.CODIGO_PRODUCTO\r\n"
                             + "        , CRED.CREDITO_REESTRUCTURADO\r\n"
                             + "FROM CRED_CREDITOS CRED\r\n"
                             + "WHERE cred.estado_cred IN ('L','C')\r\n"
                             + "), aux2 AS (\r\n"
                             + "SELECT \r\n"
                             + "CODIGO_PERSONA AS CODIGO_SOCIO,\r\n"
                             + "NUMERO AS CELULAR\r\n"
                             + "FROM VIMACOOP.PERS_TELEFONOS_MOVIL\r\n"
                             + "WHERE principal='1'\r\n"
                             + "), aux6 AS (\r\n"
                             + " SELECT\r\n"
                             + " t6.codigo_persona,\r\n"
                             + " (t6.NOMBRES || ' ' || APELLIDO_PATERNO) AS nombres\r\n"
                             + " FROM VIMACOOP.pers_personas_naturales t6\r\n"
                             + "), aux7 AS (\r\n"
                             + "SELECT t7.codigo_persona, t7.CORREO_ELECTRONICO AS EMAIL \r\n"
                             + "FROM VIMACOOP.pers_correos_electronicos t7 \r\n"
                             + "), aux5 AS (\r\n"
                             + "SELECT NUMERO_CREDITO,count(NUMERO_CREDITO) AS nro\r\n"
                             + "FROM coopcrea.CRED_CAB_COSTOS_JUDICIALES \r\n"
                             + "WHERE CJ_ESTADO='P'\r\n"
                             + "GROUP BY NUMERO_CREDITO\r\n"
                             + "), aux AS (\r\n"
                             + "SELECT\r\n"
                             + "ch.numero_credito,\r\n"
                             + "CC.CODIGO_SOCIO,\r\n"
                             + "cc.codigo_grupo,\r\n"
                             + "cc.codigo_producto,\r\n"
                             + "CASE \r\n"
                             + "    WHEN cc.credito_reestructurado='N' THEN 'ORIGINAL' \r\n"
                             + "    WHEN cc.credito_reestructurado='V' THEN 'NOVADA' \r\n"
                             + "    WHEN cc.credito_reestructurado='E' THEN 'REESTRUCTURADA' \r\n"
                             + "    WHEN cc.credito_reestructurado='F' THEN 'REFINANCIADA'\r\n"
                             + "    WHEN cc.credito_reestructurado='F' THEN 'RECOMPRA'\r\n"
                             + "    WHEN cc.credito_reestructurado='F' THEN 'PAGADA'\r\n"
                             + "    ELSE '-' END AS descripcion_estado,\r\n"
                             + "max(ch.DIASMORACAL) AS diasmora,\r\n"
                             + "round(SUM (case when ch.DIASMORACAL>=1 then nvl(capitalcal,0)+nvl(interescal,0)+nvl(moracal,0)+nvl(rubroscal,0)+nvl(GESTION_COBRO,0)+nvl(interes_1,0) else 0 end),2) AS vencido_448\r\n"
                             + "FROM coopcrea.CRED_TABLA_AMORTIZA_VARIABLE CH\r\n"
                             + "INNER JOIN aux1 cc\r\n"
                             + "on ch.NUMERO_CREDITO=cc.NUMERO_CREDITO\r\n"
                             + "WHERE ch.ESTADOCAL IN ('P')\r\n"
                             + "GROUP BY \r\n"
                             + "ch.numero_credito,\r\n"
                             + "CC.CODIGO_SOCIO,\r\n"
                             + "cc.codigo_grupo,\r\n"
                             + "cc.codigo_producto,\r\n"
                             + "cc.credito_reestructurado\r\n"
                             + ")\r\n"
                             + ", aux3 AS (\r\n"
                             + "SELECT \r\n"
                             + "NUMERO_CREDITO,\r\n"
                             + "max(ORDENCAL) maximo \r\n"
                             + "FROM CRED_TABLA_AMORTIZA_VARIABLE\r\n"
                             + "WHERE ESTADOCAL IN ('C','P')\r\n"
                             + "AND trunc(FECFINCAL)<=TRUNC(SYSDATE)\r\n"
                             + "GROUP BY NUMERO_CREDITO\r\n"
                             + "), aux1_2 AS (\r\n"
                             + "SELECT \r\n"
                             + "NUMERO_CREDITO,\r\n"
                             + "min(ordencal) AS orden_minimo,\r\n"
                             + "min(a.FECFINCAL) fecha_minima\r\n"
                             + "FROM COOPCREA.CRED_TABLA_AMORTIZA_VARIABLE a \r\n"
                             + "WHERE\r\n"
                             + "a.ESTADOCAL='P'\r\n"
                             + "GROUP BY NUMERO_CREDITO\r\n"
                             + ")\r\n"
                             + "SELECT \r\n"
                             + "t1.*,\r\n"
                             + "('Coop. CREA: Socio(a) ' || t1.nombres || ' le informamos que su credito vence el ' || t1.fecha_cuota || ', por ' || t1.VALOR_CUOTA || '. Agradecemos su pago puntual.') as formula\r\n"
                             + "FROM (\r\n"
                             + "SELECT \r\n"
                             + "t1.numero_credito,\r\n"
                             + "T1.CODIGO_SOCIO,\r\n"
                             + "t4.celular AS celular_socio,\r\n"
                             + "t6.nombres,\r\n"
                             + "t7.email,\r\n"
                             + "t1.diasmora AS diasmora_actual,\r\n"
                             + "T1.VENCIDO_448 AS VALOR_VENCIDO,\r\n"
                             + "t1.descripcion_estado,\r\n"
                             + "CASE WHEN t18.nro IS null AND t1.diasmora BETWEEN 1 AND 8 THEN 'CONTACT-CENTER'\r\n"
                             + "WHEN t18.nro IS NULL AND t1.diasmora BETWEEN 9 AND 110 THEN 'PREJUDICIAL'\r\n"
                             + "WHEN t18.nro>0 THEN 'JUDICIAL'\r\n"
                             + "ELSE 'N/D' END AS canal_actual, \r\n"
                             + "(SELECT min(a.FECFINCAL) FROM COOPCREA.CRED_TABLA_AMORTIZA_VARIABLE a WHERE a.DIASMORACAL=t1.diasmora AND a.NUMERO_CREDITO=t1.numero_credito AND a.ESTADOCAL='P') fecha_cuota,\r\n"
                             + "CASE WHEN t8.mora_promedio_6 IS NULL THEN -1 ELSE t8.mora_promedio_6 END AS mora_promedio_6,\r\n"
                             + "CASE WHEN t9.mora_promedio_3 IS NULL THEN -1 ELSE t9.mora_promedio_3 END AS mora_promedio_3,\r\n"
                             + "CASE WHEN t1_2.fecha_minima>TRUNC(SYSDATE) THEN (SELECT a.TOTAL FROM coopcrea.CRED_TABLA_AMORTIZA_CONTRATADA a WHERE a.NUMERO_CREDITO=t1.numero_credito AND a.orden=T1_2.orden_minimo) ELSE t15.valor_cuota END AS valor_cuota\r\n"
                             + "FROM aux t1\r\n"
                             + "LEFT JOIN aux2 t4 ON t1.codigo_socio=t4.codigo_socio\r\n"
                             + "LEFT JOIN aux6 t6 ON t1.codigo_socio = t6.codigo_persona\r\n"
                             + "LEFT JOIN aux7 t7 ON t1.codigo_socio = t7.codigo_persona\r\n"
                             + "LEFT JOIN (SELECT  CTAV.NUMERO_CREDITO, round(avg(CTAV.DIASMORACAL)) mora_promedio_6 FROM COOPCREA.CRED_TABLA_AMORTIZA_VARIABLE ctav INNER JOIN aux3 a  ON a.numero_credito=ctav.NUMERO_CREDITO WHERE ESTADOCAL IN ('C','P') AND ORDENCAL BETWEEN  A.MAXIMO-5 AND a.maximo GROUP BY CTAV.NUMERO_CREDITO) t8 ON t1.numero_credito=t8.numero_credito\r\n"
                             + "LEFT JOIN (SELECT CTAV.NUMERO_CREDITO, round(avg(CTAV.DIASMORACAL)) mora_promedio_3 FROM COOPCREA.CRED_TABLA_AMORTIZA_VARIABLE ctav INNER JOIN aux3 a  ON a.numero_credito=ctav.NUMERO_CREDITO WHERE ESTADOCAL IN ('C','P') AND ORDENCAL BETWEEN A.MAXIMO-2 AND a.maximo GROUP BY CTAV.NUMERO_CREDITO) t9 ON t1.numero_credito=t9.numero_credito\r\n"
                             + "LEFT JOIN aux5 t18 ON t18.numero_credito=t1.NUMERO_credito\r\n"
                             + "LEFT JOIN (SELECT * FROM (\r\n"
                             + "  SELECT numero_credito, nvl(round(nvl(a.capitalcal,0)+nvl(a.interescal,0)+nvl(a.moracal,0)+nvl(a.rubroscal,0)+nvl(a.GESTION_COBRO,0)+nvl(a.interes_1,0),2),0) AS valor_cuota,\r\n"
                             + "    ROW_NUMBER() OVER (PARTITION BY numero_credito ORDER BY ordencal asc) AS rn\r\n"
                             + "  FROM coopcrea.cred_tabla_amortiza_variable a WHERE estadocal='P' ) ranked_data \r\n"
                             + "WHERE rn = 1\r\n"
                             + ") t15\r\n"
                             + "ON t1.numero_credito=t15.numero_credito\r\n"
                             + "LEFT JOIN aux1_2 t1_2 ON t1.numero_credito=t1_2.numero_credito\r\n"
                             + ") t1\r\n"
                             + "LEFT JOIN aux5 t18\r\n"
                             + "ON t18.numero_credito=t1.NUMERO_credito\r\n"
                             + "WHERE t1.fecha_cuota IN (to_date('" + fechaConsulta4 + "','yyyy/mm/dd'))\r\n"
                             + "AND t1.canal_actual !='JUDICIAL'\r\n"
                             + "AND t1.mora_promedio_3 BETWEEN 15 AND 20");
             ResultSet rs = ps.executeQuery()) {
            System.out.println(rs);
            while (rs.next()) {
                datosEmailContacto datosMail = new datosEmailContacto();
                datosMail.setDireccionCorreo(rs.getString("EMAIL"));
                datosMail.setFechaPago(rs.getDate("FECHA_CUOTA"));
                datosMail.setTotal(rs.getBigDecimal("VALOR_CUOTA"));
                datosMail.setNombres(rs.getString("NOMBRES"));
                datosMail.setNumeroCredito(rs.getInt("NUMERO_CREDITO"));
                datosMail.setNumeroCelular(rs.getString("CELULAR_SOCIO"));
                datosMail.setCodigoSocio(rs.getInt("CODIGO_SOCIO"));
                datosMail.setRefinanciado("");
                resp.add(datosMail);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return resp;
    }

    public List<datosEmailContacto> getCreditosMail_5_14(String fechaActual) {
        StringBuilder sb = new StringBuilder();
        List<datosEmailContacto> resp = new ArrayList<>();

        try (Connection connection = dataSource.getConnection();
             PreparedStatement ps =
                     connection.prepareStatement("WITH  aux1 AS (\r\n"
                             + "SELECT \r\n"
                             + "cred.codigo_socio  \r\n"
                             + "    , cred.NUMERO_CREDITO \r\n"
                             + "    , CRED.fecha_credito\r\n"
                             + "    , CRED.estado_cred\r\n"
                             + "    , cred.CODIGO_GRUPO\r\n"
                             + "    , cred.CODIGO_PRODUCTO\r\n"
                             + "        , CRED.CREDITO_REESTRUCTURADO\r\n"
                             + "FROM CRED_CREDITOS CRED\r\n"
                             + "WHERE cred.estado_cred IN ('L','C')\r\n"
                             + "), aux2 AS (\r\n"
                             + "SELECT \r\n"
                             + "CODIGO_PERSONA AS CODIGO_SOCIO,\r\n"
                             + "NUMERO AS CELULAR\r\n"
                             + "FROM VIMACOOP.PERS_TELEFONOS_MOVIL\r\n"
                             + "WHERE principal='1'\r\n"
                             + "), aux6 AS (\r\n"
                             + " SELECT\r\n"
                             + " t6.codigo_persona,\r\n"
                             + " (t6.NOMBRES || ' ' || APELLIDO_PATERNO) AS nombres\r\n"
                             + " FROM VIMACOOP.pers_personas_naturales t6\r\n"
                             + "), aux7 AS (\r\n"
                             + "SELECT t7.codigo_persona, t7.CORREO_ELECTRONICO AS EMAIL \r\n"
                             + "FROM VIMACOOP.pers_correos_electronicos t7 \r\n"
                             + "), aux5 AS (\r\n"
                             + "SELECT NUMERO_CREDITO,count(NUMERO_CREDITO) AS nro\r\n"
                             + "FROM coopcrea.CRED_CAB_COSTOS_JUDICIALES \r\n"
                             + "WHERE CJ_ESTADO='P'\r\n"
                             + "GROUP BY NUMERO_CREDITO\r\n"
                             + "), aux AS (\r\n"
                             + "SELECT\r\n"
                             + "ch.numero_credito,\r\n"
                             + "CC.CODIGO_SOCIO,\r\n"
                             + "cc.codigo_grupo,\r\n"
                             + "cc.codigo_producto,\r\n"
                             + "CASE \r\n"
                             + "    WHEN cc.credito_reestructurado='N' THEN 'ORIGINAL' \r\n"
                             + "    WHEN cc.credito_reestructurado='V' THEN 'NOVADA' \r\n"
                             + "    WHEN cc.credito_reestructurado='E' THEN 'REESTRUCTURADA' \r\n"
                             + "    WHEN cc.credito_reestructurado='F' THEN 'REFINANCIADA'\r\n"
                             + "    WHEN cc.credito_reestructurado='F' THEN 'RECOMPRA'\r\n"
                             + "    WHEN cc.credito_reestructurado='F' THEN 'PAGADA'\r\n"
                             + "    ELSE '-' END AS descripcion_estado,\r\n"
                             + "max(ch.DIASMORACAL) AS diasmora,\r\n"
                             + "round(SUM (case when ch.DIASMORACAL>=1 then nvl(capitalcal,0)+nvl(interescal,0)+nvl(moracal,0)+nvl(rubroscal,0)+nvl(GESTION_COBRO,0)+nvl(interes_1,0) else 0 end),2) AS vencido_448\r\n"
                             + "FROM coopcrea.CRED_TABLA_AMORTIZA_VARIABLE CH\r\n"
                             + "INNER JOIN aux1 cc\r\n"
                             + "on ch.NUMERO_CREDITO=cc.NUMERO_CREDITO\r\n"
                             + "WHERE ch.ESTADOCAL IN ('P')\r\n"
                             + "GROUP BY \r\n"
                             + "ch.numero_credito,\r\n"
                             + "CC.CODIGO_SOCIO,\r\n"
                             + "cc.codigo_grupo,\r\n"
                             + "cc.codigo_producto,\r\n"
                             + "cc.credito_reestructurado\r\n"
                             + ")\r\n"
                             + ", aux3 AS (\r\n"
                             + "SELECT \r\n"
                             + "NUMERO_CREDITO,\r\n"
                             + "max(ORDENCAL) maximo \r\n"
                             + "FROM CRED_TABLA_AMORTIZA_VARIABLE\r\n"
                             + "WHERE ESTADOCAL IN ('C','P')\r\n"
                             + "AND trunc(FECFINCAL)<=TRUNC(SYSDATE)\r\n"
                             + "GROUP BY NUMERO_CREDITO\r\n"
                             + "), aux1_2 AS (\r\n"
                             + "SELECT \r\n"
                             + "NUMERO_CREDITO,\r\n"
                             + "min(ordencal) AS orden_minimo,\r\n"
                             + "min(a.FECFINCAL) fecha_minima\r\n"
                             + "FROM COOPCREA.CRED_TABLA_AMORTIZA_VARIABLE a \r\n"
                             + "WHERE\r\n"
                             + "a.ESTADOCAL='P'\r\n"
                             + "GROUP BY NUMERO_CREDITO\r\n"
                             + ")\r\n"
                             + "SELECT \r\n"
                             + "t1.*,\r\n"
                             + "('Coop. CREA: Socio(a) ' || t1.nombres || ' le informamos que su credito vence el ' || t1.fecha_cuota || ', por ' || t1.VALOR_CUOTA || '. Agradecemos su pago puntual.') as formula\r\n"
                             + "FROM (\r\n"
                             + "SELECT \r\n"
                             + "t1.numero_credito,\r\n"
                             + "T1.CODIGO_SOCIO,\r\n"
                             + "t4.celular AS celular_socio,\r\n"
                             + "t6.nombres,\r\n"
                             + "t7.email,\r\n"
                             + "t1.diasmora AS diasmora_actual,\r\n"
                             + "T1.VENCIDO_448 AS VALOR_VENCIDO,\r\n"
                             + "t1.descripcion_estado,\r\n"
                             + "CASE WHEN t18.nro IS null AND t1.diasmora BETWEEN 1 AND 8 THEN 'CONTACT-CENTER'\r\n"
                             + "WHEN t18.nro IS NULL AND t1.diasmora BETWEEN 9 AND 110 THEN 'PREJUDICIAL'\r\n"
                             + "WHEN t18.nro>0 THEN 'JUDICIAL'\r\n"
                             + "ELSE 'N/D' END AS canal_actual, \r\n"
                             + "(SELECT min(a.FECFINCAL) FROM COOPCREA.CRED_TABLA_AMORTIZA_VARIABLE a WHERE a.DIASMORACAL=t1.diasmora AND a.NUMERO_CREDITO=t1.numero_credito AND a.ESTADOCAL='P') fecha_cuota,\r\n"
                             + "CASE WHEN t8.mora_promedio_6 IS NULL THEN -1 ELSE t8.mora_promedio_6 END AS mora_promedio_6,\r\n"
                             + "CASE WHEN t9.mora_promedio_3 IS NULL THEN -1 ELSE t9.mora_promedio_3 END AS mora_promedio_3,\r\n"
                             + "CASE WHEN t1_2.fecha_minima>TRUNC(SYSDATE) THEN (SELECT a.TOTAL FROM coopcrea.CRED_TABLA_AMORTIZA_CONTRATADA a WHERE a.NUMERO_CREDITO=t1.numero_credito AND a.orden=T1_2.orden_minimo) ELSE t15.valor_cuota END AS valor_cuota\r\n"
                             + "FROM aux t1\r\n"
                             + "LEFT JOIN aux2 t4 ON t1.codigo_socio=t4.codigo_socio\r\n"
                             + "LEFT JOIN aux6 t6 ON t1.codigo_socio = t6.codigo_persona\r\n"
                             + "LEFT JOIN aux7 t7 ON t1.codigo_socio = t7.codigo_persona\r\n"
                             + "LEFT JOIN (SELECT  CTAV.NUMERO_CREDITO, round(avg(CTAV.DIASMORACAL)) mora_promedio_6 FROM COOPCREA.CRED_TABLA_AMORTIZA_VARIABLE ctav INNER JOIN aux3 a  ON a.numero_credito=ctav.NUMERO_CREDITO WHERE ESTADOCAL IN ('C','P') AND ORDENCAL BETWEEN  A.MAXIMO-5 AND a.maximo GROUP BY CTAV.NUMERO_CREDITO) t8 ON t1.numero_credito=t8.numero_credito\r\n"
                             + "LEFT JOIN (SELECT CTAV.NUMERO_CREDITO, round(avg(CTAV.DIASMORACAL)) mora_promedio_3 FROM COOPCREA.CRED_TABLA_AMORTIZA_VARIABLE ctav INNER JOIN aux3 a  ON a.numero_credito=ctav.NUMERO_CREDITO WHERE ESTADOCAL IN ('C','P') AND ORDENCAL BETWEEN A.MAXIMO-2 AND a.maximo GROUP BY CTAV.NUMERO_CREDITO) t9 ON t1.numero_credito=t9.numero_credito\r\n"
                             + "LEFT JOIN aux5 t18 ON t18.numero_credito=t1.NUMERO_credito\r\n"
                             + "LEFT JOIN (SELECT * FROM (\r\n"
                             + "  SELECT numero_credito, nvl(round(nvl(a.capitalcal,0)+nvl(a.interescal,0)+nvl(a.moracal,0)+nvl(a.rubroscal,0)+nvl(a.GESTION_COBRO,0)+nvl(a.interes_1,0),2),0) AS valor_cuota,\r\n"
                             + "    ROW_NUMBER() OVER (PARTITION BY numero_credito ORDER BY ordencal asc) AS rn\r\n"
                             + "  FROM coopcrea.cred_tabla_amortiza_variable a WHERE estadocal='P' ) ranked_data \r\n"
                             + "WHERE rn = 1\r\n"
                             + ") t15\r\n"
                             + "ON t1.numero_credito=t15.numero_credito\r\n"
                             + "LEFT JOIN aux1_2 t1_2 ON t1.numero_credito=t1_2.numero_credito\r\n"
                             + ") t1\r\n"
                             + "LEFT JOIN aux5 t18\r\n"
                             + "ON t18.numero_credito=t1.NUMERO_credito\r\n"
                             + "WHERE t1.fecha_cuota IN (to_date('" + fechaActual + "','yyyy/mm/dd'))\r\n"
                             + "AND t1.canal_actual !='JUDICIAL'\r\n"
                             + "AND t1.mora_promedio_3 BETWEEN 0 AND 14");
             ResultSet rs = ps.executeQuery()) {
            System.out.println(rs);
            while (rs.next()) {
                datosEmailContacto datosMail = new datosEmailContacto();
                datosMail.setDireccionCorreo(rs.getString("EMAIL"));
                datosMail.setFechaPago(rs.getDate("FECHA_CUOTA"));
                datosMail.setTotal(rs.getBigDecimal("VALOR_CUOTA"));
                datosMail.setNombres(rs.getString("NOMBRES"));
                datosMail.setNumeroCredito(rs.getInt("NUMERO_CREDITO"));
                datosMail.setNumeroCelular(rs.getString("CELULAR_SOCIO"));
                datosMail.setCodigoSocio(rs.getInt("CODIGO_SOCIO"));
                datosMail.setRefinanciado("");
                resp.add(datosMail);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return resp;
    }

    public List<datosEmailContacto> getCreditosMail30Ven() {
        StringBuilder sb = new StringBuilder();
        List<datosEmailContacto> resp = new ArrayList<>();

        try (Connection connection = dataSource.getConnection();
             PreparedStatement ps =
                     connection.prepareStatement("WITH  aux1 AS (\r\n"
                             + "SELECT \r\n"
                             + "cred.codigo_socio  \r\n"
                             + "    , cred.NUMERO_CREDITO \r\n"
                             + "    , CRED.fecha_credito\r\n"
                             + "    , CRED.estado_cred\r\n"
                             + "    , cred.CODIGO_GRUPO\r\n"
                             + "    , cred.CODIGO_PRODUCTO\r\n"
                             + "        , CRED.CREDITO_REESTRUCTURADO\r\n"
                             + "FROM CRED_CREDITOS CRED\r\n"
                             + "WHERE cred.estado_cred IN ('L','C')\r\n"
                             + "), aux2 AS (\r\n"
                             + "SELECT \r\n"
                             + "CODIGO_PERSONA AS CODIGO_SOCIO,\r\n"
                             + "NUMERO AS CELULAR\r\n"
                             + "FROM VIMACOOP.PERS_TELEFONOS_MOVIL\r\n"
                             + "WHERE principal='1'\r\n"
                             + "), aux6 AS (\r\n"
                             + " SELECT\r\n"
                             + " t6.codigo_persona,\r\n"
                             + " (t6.NOMBRES || ' ' || APELLIDO_PATERNO) AS nombres\r\n"
                             + " FROM VIMACOOP.pers_personas_naturales t6\r\n"
                             + "), aux7 AS (\r\n"
                             + "SELECT t7.codigo_persona, t7.CORREO_ELECTRONICO AS EMAIL \r\n"
                             + "FROM VIMACOOP.pers_correos_electronicos t7 \r\n"
                             + "), aux5 AS (\r\n"
                             + "SELECT NUMERO_CREDITO,count(NUMERO_CREDITO) AS nro\r\n"
                             + "FROM coopcrea.CRED_CAB_COSTOS_JUDICIALES \r\n"
                             + "WHERE CJ_ESTADO='P'\r\n"
                             + "GROUP BY NUMERO_CREDITO\r\n"
                             + "), aux AS (\r\n"
                             + "SELECT\r\n"
                             + "ch.numero_credito,\r\n"
                             + "CC.CODIGO_SOCIO,\r\n"
                             + "cc.codigo_grupo,\r\n"
                             + "cc.codigo_producto,\r\n"
                             + "CASE \r\n"
                             + "    WHEN cc.credito_reestructurado='N' THEN 'ORIGINAL' \r\n"
                             + "    WHEN cc.credito_reestructurado='V' THEN 'NOVADA' \r\n"
                             + "    WHEN cc.credito_reestructurado='E' THEN 'REESTRUCTURADA' \r\n"
                             + "    WHEN cc.credito_reestructurado='F' THEN 'REFINANCIADA'\r\n"
                             + "    WHEN cc.credito_reestructurado='F' THEN 'RECOMPRA'\r\n"
                             + "    WHEN cc.credito_reestructurado='F' THEN 'PAGADA'\r\n"
                             + "    ELSE '-' END AS descripcion_estado,\r\n"
                             + "max(ch.DIASMORACAL) AS diasmora,\r\n"
                             + "round(SUM (case when ch.DIASMORACAL>=1 then nvl(capitalcal,0)+nvl(interescal,0)+nvl(moracal,0)+nvl(rubroscal,0)+nvl(GESTION_COBRO,0)+nvl(interes_1,0) else 0 end),2) AS vencido_448\r\n"
                             + "FROM coopcrea.CRED_TABLA_AMORTIZA_VARIABLE CH\r\n"
                             + "INNER JOIN aux1 cc\r\n"
                             + "on ch.NUMERO_CREDITO=cc.NUMERO_CREDITO\r\n"
                             + "WHERE ch.ESTADOCAL IN ('P')\r\n"
                             + "GROUP BY \r\n"
                             + "ch.numero_credito,\r\n"
                             + "CC.CODIGO_SOCIO,\r\n"
                             + "cc.codigo_grupo,\r\n"
                             + "cc.codigo_producto,\r\n"
                             + "cc.credito_reestructurado\r\n"
                             + ")\r\n"
                             + ", aux3 AS (\r\n"
                             + "SELECT \r\n"
                             + "NUMERO_CREDITO,\r\n"
                             + "max(ORDENCAL) maximo \r\n"
                             + "FROM CRED_TABLA_AMORTIZA_VARIABLE\r\n"
                             + "WHERE ESTADOCAL IN ('C','P')\r\n"
                             + "AND trunc(FECFINCAL)<=TRUNC(SYSDATE)\r\n"
                             + "GROUP BY NUMERO_CREDITO\r\n"
                             + "), aux1_2 AS (\r\n"
                             + "SELECT \r\n"
                             + "NUMERO_CREDITO,\r\n"
                             + "min(ordencal) AS orden_minimo,\r\n"
                             + "min(a.FECFINCAL) fecha_minima\r\n"
                             + "FROM COOPCREA.CRED_TABLA_AMORTIZA_VARIABLE a \r\n"
                             + "WHERE\r\n"
                             + "a.ESTADOCAL='P'\r\n"
                             + "GROUP BY NUMERO_CREDITO\r\n"
                             + ")\r\n"
                             + "SELECT \r\n"
                             + "t1.*,\r\n"
                             + "('Coop. CREA: Socio(a) ' || t1.nombres || ' le informamos que su credito vencio el ' || t1.fecha_cuota || ', por ' || t1.valor_cuota || '. Agradecemos su pago.') as formula\r\n"
                             + "FROM (\r\n"
                             + "SELECT \r\n"
                             + "t1.numero_credito,\r\n"
                             + "T1.CODIGO_SOCIO,\r\n"
                             + "t4.celular AS celular_socio,\r\n"
                             + "t6.nombres,\r\n"
                             + "t7.email,\r\n"
                             + "t1.diasmora AS diasmora_actual,\r\n"
                             + "T1.VENCIDO_448 AS VALOR_VENCIDO,\r\n"
                             + "t1.descripcion_estado,\r\n"
                             + "CASE WHEN t18.nro IS null AND t1.diasmora BETWEEN 1 AND 8 THEN 'CONTACT-CENTER'\r\n"
                             + "WHEN t18.nro IS NULL AND t1.diasmora BETWEEN 9 AND 110 THEN 'PREJUDICIAL'\r\n"
                             + "WHEN t18.nro>0 THEN 'JUDICIAL'\r\n"
                             + "ELSE 'N/D' END AS canal_actual, \r\n"
                             + "(SELECT min(a.FECFINCAL) FROM COOPCREA.CRED_TABLA_AMORTIZA_VARIABLE a WHERE a.DIASMORACAL=t1.diasmora AND a.NUMERO_CREDITO=t1.numero_credito AND a.ESTADOCAL='P') fecha_cuota,\r\n"
                             + "CASE WHEN t8.mora_promedio_6 IS NULL THEN -1 ELSE t8.mora_promedio_6 END AS mora_promedio_6,\r\n"
                             + "CASE WHEN t9.mora_promedio_3 IS NULL THEN -1 ELSE t9.mora_promedio_3 END AS mora_promedio_3,\r\n"
                             + "CASE WHEN t1_2.fecha_minima>=TRUNC(SYSDATE) THEN (SELECT a.TOTAL FROM coopcrea.CRED_TABLA_AMORTIZA_CONTRATADA a WHERE a.NUMERO_CREDITO=t1.numero_credito AND a.orden=T1_2.orden_minimo) ELSE t15.valor_cuota END AS valor_cuota\r\n"
                             + "FROM aux t1\r\n"
                             + "LEFT JOIN aux2 t4 ON t1.codigo_socio=t4.codigo_socio\r\n"
                             + "LEFT JOIN aux6 t6 ON t1.codigo_socio = t6.codigo_persona\r\n"
                             + "LEFT JOIN aux7 t7 ON t1.codigo_socio = t7.codigo_persona\r\n"
                             + "LEFT JOIN (SELECT  CTAV.NUMERO_CREDITO, round(avg(CTAV.DIASMORACAL)) mora_promedio_6 FROM COOPCREA.CRED_TABLA_AMORTIZA_VARIABLE ctav INNER JOIN aux3 a  ON a.numero_credito=ctav.NUMERO_CREDITO WHERE ESTADOCAL IN ('C','P') AND ORDENCAL BETWEEN  A.MAXIMO-5 AND a.maximo GROUP BY CTAV.NUMERO_CREDITO) t8 ON t1.numero_credito=t8.numero_credito\r\n"
                             + "LEFT JOIN (SELECT CTAV.NUMERO_CREDITO, round(avg(CTAV.DIASMORACAL)) mora_promedio_3 FROM COOPCREA.CRED_TABLA_AMORTIZA_VARIABLE ctav INNER JOIN aux3 a  ON a.numero_credito=ctav.NUMERO_CREDITO WHERE ESTADOCAL IN ('C','P') AND ORDENCAL BETWEEN A.MAXIMO-2 AND a.maximo GROUP BY CTAV.NUMERO_CREDITO) t9 ON t1.numero_credito=t9.numero_credito\r\n"
                             + "LEFT JOIN aux5 t18 ON t18.numero_credito=t1.NUMERO_credito\r\n"
                             + "LEFT JOIN (SELECT * FROM (\r\n"
                             + "  SELECT numero_credito, nvl(round(nvl(a.capitalcal,0)+nvl(a.interescal,0)+nvl(a.moracal,0)+nvl(a.rubroscal,0)+nvl(a.GESTION_COBRO,0)+nvl(a.interes_1,0),2),0) AS valor_cuota,\r\n"
                             + "    ROW_NUMBER() OVER (PARTITION BY numero_credito ORDER BY ordencal asc) AS rn\r\n"
                             + "  FROM coopcrea.cred_tabla_amortiza_variable a WHERE estadocal='P' ) ranked_data \r\n"
                             + "WHERE rn = 1\r\n"
                             + ") t15\r\n"
                             + "ON t1.numero_credito=t15.numero_credito\r\n"
                             + "LEFT JOIN aux1_2 t1_2 ON t1.numero_credito=t1_2.numero_credito\r\n"
                             + ") t1\r\n"
                             + "LEFT JOIN aux5 t18\r\n"
                             + "ON t18.numero_credito=t1.NUMERO_credito\r\n"
                             + "WHERE t1.canal_actual !='JUDICIAL'\r\n"
                             + "AND ((t1.DIASMORA_ACTUAL >= 30) OR (T1.DIASMORA_ACTUAL >= 1 AND T1.DESCRIPCION_ESTADO = 'NOVADA'))");
             ResultSet rs = ps.executeQuery()) {
            System.out.println(rs);
            while (rs.next()) {
                datosEmailContacto datosMail = new datosEmailContacto();
                datosMail.setDireccionCorreo(rs.getString("EMAIL"));
                datosMail.setFechaPago(rs.getDate("FECHA_CUOTA"));
                datosMail.setTotal(rs.getBigDecimal("VALOR_CUOTA"));
                datosMail.setNombres(rs.getString("NOMBRES"));
                datosMail.setNumeroCredito(rs.getInt("NUMERO_CREDITO"));
                datosMail.setNumeroCelular(rs.getString("CELULAR_SOCIO"));
                datosMail.setCodigoSocio(rs.getInt("CODIGO_SOCIO"));
                datosMail.setRefinanciado("");
                resp.add(datosMail);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return resp;
    }

    public List<datosEmailContacto> getCreditosMail_15_29_Ven() {
        StringBuilder sb = new StringBuilder();
        List<datosEmailContacto> resp = new ArrayList<>();

        try (Connection connection = dataSource.getConnection();
             PreparedStatement ps =
                     connection.prepareStatement("WITH  aux1 AS (\r\n"
                             + "SELECT \r\n"
                             + "cred.codigo_socio  \r\n"
                             + "    , cred.NUMERO_CREDITO \r\n"
                             + "    , CRED.fecha_credito\r\n"
                             + "    , CRED.estado_cred\r\n"
                             + "    , cred.CODIGO_GRUPO\r\n"
                             + "    , cred.CODIGO_PRODUCTO\r\n"
                             + "        , CRED.CREDITO_REESTRUCTURADO\r\n"
                             + "FROM CRED_CREDITOS CRED\r\n"
                             + "WHERE cred.estado_cred IN ('L','C')\r\n"
                             + "), aux2 AS (\r\n"
                             + "SELECT \r\n"
                             + "CODIGO_PERSONA AS CODIGO_SOCIO,\r\n"
                             + "NUMERO AS CELULAR\r\n"
                             + "FROM VIMACOOP.PERS_TELEFONOS_MOVIL\r\n"
                             + "WHERE principal='1'\r\n"
                             + "), aux6 AS (\r\n"
                             + " SELECT\r\n"
                             + " t6.codigo_persona,\r\n"
                             + " (t6.NOMBRES || ' ' || APELLIDO_PATERNO) AS nombres\r\n"
                             + " FROM VIMACOOP.pers_personas_naturales t6\r\n"
                             + "), aux7 AS (\r\n"
                             + "SELECT t7.codigo_persona, t7.CORREO_ELECTRONICO AS EMAIL \r\n"
                             + "FROM VIMACOOP.pers_correos_electronicos t7 \r\n"
                             + "), aux5 AS (\r\n"
                             + "SELECT NUMERO_CREDITO,count(NUMERO_CREDITO) AS nro\r\n"
                             + "FROM coopcrea.CRED_CAB_COSTOS_JUDICIALES \r\n"
                             + "WHERE CJ_ESTADO='P'\r\n"
                             + "GROUP BY NUMERO_CREDITO\r\n"
                             + "), aux AS (\r\n"
                             + "SELECT\r\n"
                             + "ch.numero_credito,\r\n"
                             + "CC.CODIGO_SOCIO,\r\n"
                             + "cc.codigo_grupo,\r\n"
                             + "cc.codigo_producto,\r\n"
                             + "CASE \r\n"
                             + "    WHEN cc.credito_reestructurado='N' THEN 'ORIGINAL' \r\n"
                             + "    WHEN cc.credito_reestructurado='V' THEN 'NOVADA' \r\n"
                             + "    WHEN cc.credito_reestructurado='E' THEN 'REESTRUCTURADA' \r\n"
                             + "    WHEN cc.credito_reestructurado='F' THEN 'REFINANCIADA'\r\n"
                             + "    WHEN cc.credito_reestructurado='F' THEN 'RECOMPRA'\r\n"
                             + "    WHEN cc.credito_reestructurado='F' THEN 'PAGADA'\r\n"
                             + "    ELSE '-' END AS descripcion_estado,\r\n"
                             + "max(ch.DIASMORACAL) AS diasmora,\r\n"
                             + "round(SUM (case when ch.DIASMORACAL>=1 then nvl(capitalcal,0)+nvl(interescal,0)+nvl(moracal,0)+nvl(rubroscal,0)+nvl(GESTION_COBRO,0)+nvl(interes_1,0) else 0 end),2) AS vencido_448\r\n"
                             + "FROM coopcrea.CRED_TABLA_AMORTIZA_VARIABLE CH\r\n"
                             + "INNER JOIN aux1 cc\r\n"
                             + "on ch.NUMERO_CREDITO=cc.NUMERO_CREDITO\r\n"
                             + "WHERE ch.ESTADOCAL IN ('P')\r\n"
                             + "GROUP BY \r\n"
                             + "ch.numero_credito,\r\n"
                             + "CC.CODIGO_SOCIO,\r\n"
                             + "cc.codigo_grupo,\r\n"
                             + "cc.codigo_producto,\r\n"
                             + "cc.credito_reestructurado\r\n"
                             + ")\r\n"
                             + ", aux3 AS (\r\n"
                             + "SELECT \r\n"
                             + "NUMERO_CREDITO,\r\n"
                             + "max(ORDENCAL) maximo \r\n"
                             + "FROM CRED_TABLA_AMORTIZA_VARIABLE\r\n"
                             + "WHERE ESTADOCAL IN ('C','P')\r\n"
                             + "AND trunc(FECFINCAL)<=TRUNC(SYSDATE)\r\n"
                             + "GROUP BY NUMERO_CREDITO\r\n"
                             + "), aux1_2 AS (\r\n"
                             + "SELECT \r\n"
                             + "NUMERO_CREDITO,\r\n"
                             + "min(ordencal) AS orden_minimo,\r\n"
                             + "min(a.FECFINCAL) fecha_minima\r\n"
                             + "FROM COOPCREA.CRED_TABLA_AMORTIZA_VARIABLE a \r\n"
                             + "WHERE\r\n"
                             + "a.ESTADOCAL='P'\r\n"
                             + "GROUP BY NUMERO_CREDITO\r\n"
                             + ")\r\n"
                             + "SELECT \r\n"
                             + "t1.*,\r\n"
                             + "('Coop. CREA: Socio(a) ' || t1.nombres || ' le informamos que su credito vencio el ' || t1.fecha_cuota || ', por ' || t1.valor_cuota || '. Agradecemos su pago.') as formula\r\n"
                             + "FROM (\r\n"
                             + "SELECT \r\n"
                             + "t1.numero_credito,\r\n"
                             + "T1.CODIGO_SOCIO,\r\n"
                             + "t4.celular AS celular_socio,\r\n"
                             + "t6.nombres,\r\n"
                             + "t7.email,\r\n"
                             + "t1.diasmora AS diasmora_actual,\r\n"
                             + "T1.VENCIDO_448 AS VALOR_VENCIDO,\r\n"
                             + "t1.descripcion_estado,\r\n"
                             + "CASE WHEN t18.nro IS null AND t1.diasmora BETWEEN 1 AND 8 THEN 'CONTACT-CENTER'\r\n"
                             + "WHEN t18.nro IS NULL AND t1.diasmora BETWEEN 9 AND 110 THEN 'PREJUDICIAL'\r\n"
                             + "WHEN t18.nro>0 THEN 'JUDICIAL'\r\n"
                             + "ELSE 'N/D' END AS canal_actual, \r\n"
                             + "(SELECT min(a.FECFINCAL) FROM COOPCREA.CRED_TABLA_AMORTIZA_VARIABLE a WHERE a.DIASMORACAL=t1.diasmora AND a.NUMERO_CREDITO=t1.numero_credito AND a.ESTADOCAL='P') fecha_cuota,\r\n"
                             + "CASE WHEN t8.mora_promedio_6 IS NULL THEN -1 ELSE t8.mora_promedio_6 END AS mora_promedio_6,\r\n"
                             + "CASE WHEN t9.mora_promedio_3 IS NULL THEN -1 ELSE t9.mora_promedio_3 END AS mora_promedio_3,\r\n"
                             + "CASE WHEN t1_2.fecha_minima>=TRUNC(SYSDATE) THEN (SELECT a.TOTAL FROM coopcrea.CRED_TABLA_AMORTIZA_CONTRATADA a WHERE a.NUMERO_CREDITO=t1.numero_credito AND a.orden=T1_2.orden_minimo) ELSE t15.valor_cuota END AS valor_cuota\r\n"
                             + "FROM aux t1\r\n"
                             + "LEFT JOIN aux2 t4 ON t1.codigo_socio=t4.codigo_socio\r\n"
                             + "LEFT JOIN aux6 t6 ON t1.codigo_socio = t6.codigo_persona\r\n"
                             + "LEFT JOIN aux7 t7 ON t1.codigo_socio = t7.codigo_persona\r\n"
                             + "LEFT JOIN (SELECT  CTAV.NUMERO_CREDITO, round(avg(CTAV.DIASMORACAL)) mora_promedio_6 FROM COOPCREA.CRED_TABLA_AMORTIZA_VARIABLE ctav INNER JOIN aux3 a  ON a.numero_credito=ctav.NUMERO_CREDITO WHERE ESTADOCAL IN ('C','P') AND ORDENCAL BETWEEN  A.MAXIMO-5 AND a.maximo GROUP BY CTAV.NUMERO_CREDITO) t8 ON t1.numero_credito=t8.numero_credito\r\n"
                             + "LEFT JOIN (SELECT CTAV.NUMERO_CREDITO, round(avg(CTAV.DIASMORACAL)) mora_promedio_3 FROM COOPCREA.CRED_TABLA_AMORTIZA_VARIABLE ctav INNER JOIN aux3 a  ON a.numero_credito=ctav.NUMERO_CREDITO WHERE ESTADOCAL IN ('C','P') AND ORDENCAL BETWEEN A.MAXIMO-2 AND a.maximo GROUP BY CTAV.NUMERO_CREDITO) t9 ON t1.numero_credito=t9.numero_credito\r\n"
                             + "LEFT JOIN aux5 t18 ON t18.numero_credito=t1.NUMERO_credito\r\n"
                             + "LEFT JOIN (SELECT * FROM (\r\n"
                             + "  SELECT numero_credito, nvl(round(nvl(a.capitalcal,0)+nvl(a.interescal,0)+nvl(a.moracal,0)+nvl(a.rubroscal,0)+nvl(a.GESTION_COBRO,0)+nvl(a.interes_1,0),2),0) AS valor_cuota,\r\n"
                             + "    ROW_NUMBER() OVER (PARTITION BY numero_credito ORDER BY ordencal asc) AS rn\r\n"
                             + "  FROM coopcrea.cred_tabla_amortiza_variable a WHERE estadocal='P' ) ranked_data \r\n"
                             + "WHERE rn = 1\r\n"
                             + ") t15\r\n"
                             + "ON t1.numero_credito=t15.numero_credito\r\n"
                             + "LEFT JOIN aux1_2 t1_2 ON t1.numero_credito=t1_2.numero_credito\r\n"
                             + ") t1\r\n"
                             + "LEFT JOIN aux5 t18\r\n"
                             + "ON t18.numero_credito=t1.NUMERO_credito\r\n"
                             + "WHERE t1.canal_actual !='JUDICIAL'\r\n"
                             + "AND t1.DIASMORA_ACTUAL BETWEEN 15 AND 29");
             ResultSet rs = ps.executeQuery()) {
            System.out.println(rs);
            while (rs.next()) {
                datosEmailContacto datosMail = new datosEmailContacto();
                datosMail.setDireccionCorreo(rs.getString("EMAIL"));
                datosMail.setFechaPago(rs.getDate("FECHA_CUOTA"));
                datosMail.setTotal(rs.getBigDecimal("VALOR_CUOTA"));
                datosMail.setNombres(rs.getString("NOMBRES"));
                datosMail.setNumeroCredito(rs.getInt("NUMERO_CREDITO"));
                datosMail.setNumeroCelular(rs.getString("CELULAR_SOCIO"));
                datosMail.setCodigoSocio(rs.getInt("CODIGO_SOCIO"));
                datosMail.setRefinanciado("");
                resp.add(datosMail);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return resp;
    }

    public List<datosEmailContacto> getCreditosMail_5_14_Ven() {
        StringBuilder sb = new StringBuilder();
        List<datosEmailContacto> resp = new ArrayList<>();

        try (Connection connection = dataSource.getConnection();
             PreparedStatement ps =
                     connection.prepareStatement("WITH  aux1 AS (\r\n"
                             + "SELECT \r\n"
                             + "cred.codigo_socio  \r\n"
                             + "    , cred.NUMERO_CREDITO \r\n"
                             + "    , CRED.fecha_credito\r\n"
                             + "    , CRED.estado_cred\r\n"
                             + "    , cred.CODIGO_GRUPO\r\n"
                             + "    , cred.CODIGO_PRODUCTO\r\n"
                             + "        , CRED.CREDITO_REESTRUCTURADO\r\n"
                             + "FROM CRED_CREDITOS CRED\r\n"
                             + "WHERE cred.estado_cred IN ('L','C')\r\n"
                             + "), aux2 AS (\r\n"
                             + "SELECT \r\n"
                             + "CODIGO_PERSONA AS CODIGO_SOCIO,\r\n"
                             + "NUMERO AS CELULAR\r\n"
                             + "FROM VIMACOOP.PERS_TELEFONOS_MOVIL\r\n"
                             + "WHERE principal='1'\r\n"
                             + "), aux6 AS (\r\n"
                             + " SELECT\r\n"
                             + " t6.codigo_persona,\r\n"
                             + " (t6.NOMBRES || ' ' || APELLIDO_PATERNO) AS nombres\r\n"
                             + " FROM VIMACOOP.pers_personas_naturales t6\r\n"
                             + "), aux7 AS (\r\n"
                             + "SELECT t7.codigo_persona, t7.CORREO_ELECTRONICO AS EMAIL \r\n"
                             + "FROM VIMACOOP.pers_correos_electronicos t7 \r\n"
                             + "), aux5 AS (\r\n"
                             + "SELECT NUMERO_CREDITO,count(NUMERO_CREDITO) AS nro\r\n"
                             + "FROM coopcrea.CRED_CAB_COSTOS_JUDICIALES \r\n"
                             + "WHERE CJ_ESTADO='P'\r\n"
                             + "GROUP BY NUMERO_CREDITO\r\n"
                             + "), aux AS (\r\n"
                             + "SELECT\r\n"
                             + "ch.numero_credito,\r\n"
                             + "CC.CODIGO_SOCIO,\r\n"
                             + "cc.codigo_grupo,\r\n"
                             + "cc.codigo_producto,\r\n"
                             + "CASE \r\n"
                             + "    WHEN cc.credito_reestructurado='N' THEN 'ORIGINAL' \r\n"
                             + "    WHEN cc.credito_reestructurado='V' THEN 'NOVADA' \r\n"
                             + "    WHEN cc.credito_reestructurado='E' THEN 'REESTRUCTURADA' \r\n"
                             + "    WHEN cc.credito_reestructurado='F' THEN 'REFINANCIADA'\r\n"
                             + "    WHEN cc.credito_reestructurado='F' THEN 'RECOMPRA'\r\n"
                             + "    WHEN cc.credito_reestructurado='F' THEN 'PAGADA'\r\n"
                             + "    ELSE '-' END AS descripcion_estado,\r\n"
                             + "max(ch.DIASMORACAL) AS diasmora,\r\n"
                             + "round(SUM (case when ch.DIASMORACAL>=1 then nvl(capitalcal,0)+nvl(interescal,0)+nvl(moracal,0)+nvl(rubroscal,0)+nvl(GESTION_COBRO,0)+nvl(interes_1,0) else 0 end),2) AS vencido_448\r\n"
                             + "FROM coopcrea.CRED_TABLA_AMORTIZA_VARIABLE CH\r\n"
                             + "INNER JOIN aux1 cc\r\n"
                             + "on ch.NUMERO_CREDITO=cc.NUMERO_CREDITO\r\n"
                             + "WHERE ch.ESTADOCAL IN ('P')\r\n"
                             + "GROUP BY \r\n"
                             + "ch.numero_credito,\r\n"
                             + "CC.CODIGO_SOCIO,\r\n"
                             + "cc.codigo_grupo,\r\n"
                             + "cc.codigo_producto,\r\n"
                             + "cc.credito_reestructurado\r\n"
                             + ")\r\n"
                             + ", aux3 AS (\r\n"
                             + "SELECT \r\n"
                             + "NUMERO_CREDITO,\r\n"
                             + "max(ORDENCAL) maximo \r\n"
                             + "FROM CRED_TABLA_AMORTIZA_VARIABLE\r\n"
                             + "WHERE ESTADOCAL IN ('C','P')\r\n"
                             + "AND trunc(FECFINCAL)<=TRUNC(SYSDATE)\r\n"
                             + "GROUP BY NUMERO_CREDITO\r\n"
                             + "), aux1_2 AS (\r\n"
                             + "SELECT \r\n"
                             + "NUMERO_CREDITO,\r\n"
                             + "min(ordencal) AS orden_minimo,\r\n"
                             + "min(a.FECFINCAL) fecha_minima\r\n"
                             + "FROM COOPCREA.CRED_TABLA_AMORTIZA_VARIABLE a \r\n"
                             + "WHERE\r\n"
                             + "a.ESTADOCAL='P'\r\n"
                             + "GROUP BY NUMERO_CREDITO\r\n"
                             + ")\r\n"
                             + "SELECT \r\n"
                             + "t1.*,\r\n"
                             + "('Coop. CREA: Socio(a) ' || t1.nombres || ' le informamos que su credito vencio el ' || t1.fecha_cuota || ', por ' || t1.valor_cuota || '. Agradecemos su pago.') as formula\r\n"
                             + "FROM (\r\n"
                             + "SELECT \r\n"
                             + "t1.numero_credito,\r\n"
                             + "T1.CODIGO_SOCIO,\r\n"
                             + "t4.celular AS celular_socio,\r\n"
                             + "t6.nombres,\r\n"
                             + "t7.email,\r\n"
                             + "t1.diasmora AS diasmora_actual,\r\n"
                             + "T1.VENCIDO_448 AS VALOR_VENCIDO,\r\n"
                             + "t1.descripcion_estado,\r\n"
                             + "CASE WHEN t18.nro IS null AND t1.diasmora BETWEEN 1 AND 8 THEN 'CONTACT-CENTER'\r\n"
                             + "WHEN t18.nro IS NULL AND t1.diasmora BETWEEN 9 AND 110 THEN 'PREJUDICIAL'\r\n"
                             + "WHEN t18.nro>0 THEN 'JUDICIAL'\r\n"
                             + "ELSE 'N/D' END AS canal_actual, \r\n"
                             + "(SELECT min(a.FECFINCAL) FROM COOPCREA.CRED_TABLA_AMORTIZA_VARIABLE a WHERE a.DIASMORACAL=t1.diasmora AND a.NUMERO_CREDITO=t1.numero_credito AND a.ESTADOCAL='P') fecha_cuota,\r\n"
                             + "CASE WHEN t8.mora_promedio_6 IS NULL THEN -1 ELSE t8.mora_promedio_6 END AS mora_promedio_6,\r\n"
                             + "CASE WHEN t9.mora_promedio_3 IS NULL THEN -1 ELSE t9.mora_promedio_3 END AS mora_promedio_3,\r\n"
                             + "CASE WHEN t1_2.fecha_minima>=TRUNC(SYSDATE) THEN (SELECT a.TOTAL FROM coopcrea.CRED_TABLA_AMORTIZA_CONTRATADA a WHERE a.NUMERO_CREDITO=t1.numero_credito AND a.orden=T1_2.orden_minimo) ELSE t15.valor_cuota END AS valor_cuota\r\n"
                             + "FROM aux t1\r\n"
                             + "LEFT JOIN aux2 t4 ON t1.codigo_socio=t4.codigo_socio\r\n"
                             + "LEFT JOIN aux6 t6 ON t1.codigo_socio = t6.codigo_persona\r\n"
                             + "LEFT JOIN aux7 t7 ON t1.codigo_socio = t7.codigo_persona\r\n"
                             + "LEFT JOIN (SELECT  CTAV.NUMERO_CREDITO, round(avg(CTAV.DIASMORACAL)) mora_promedio_6 FROM COOPCREA.CRED_TABLA_AMORTIZA_VARIABLE ctav INNER JOIN aux3 a  ON a.numero_credito=ctav.NUMERO_CREDITO WHERE ESTADOCAL IN ('C','P') AND ORDENCAL BETWEEN  A.MAXIMO-5 AND a.maximo GROUP BY CTAV.NUMERO_CREDITO) t8 ON t1.numero_credito=t8.numero_credito\r\n"
                             + "LEFT JOIN (SELECT CTAV.NUMERO_CREDITO, round(avg(CTAV.DIASMORACAL)) mora_promedio_3 FROM COOPCREA.CRED_TABLA_AMORTIZA_VARIABLE ctav INNER JOIN aux3 a  ON a.numero_credito=ctav.NUMERO_CREDITO WHERE ESTADOCAL IN ('C','P') AND ORDENCAL BETWEEN A.MAXIMO-2 AND a.maximo GROUP BY CTAV.NUMERO_CREDITO) t9 ON t1.numero_credito=t9.numero_credito\r\n"
                             + "LEFT JOIN aux5 t18 ON t18.numero_credito=t1.NUMERO_credito\r\n"
                             + "LEFT JOIN (SELECT * FROM (\r\n"
                             + "  SELECT numero_credito, nvl(round(nvl(a.capitalcal,0)+nvl(a.interescal,0)+nvl(a.moracal,0)+nvl(a.rubroscal,0)+nvl(a.GESTION_COBRO,0)+nvl(a.interes_1,0),2),0) AS valor_cuota,\r\n"
                             + "    ROW_NUMBER() OVER (PARTITION BY numero_credito ORDER BY ordencal asc) AS rn\r\n"
                             + "  FROM coopcrea.cred_tabla_amortiza_variable a WHERE estadocal='P' ) ranked_data \r\n"
                             + "WHERE rn = 1\r\n"
                             + ") t15\r\n"
                             + "ON t1.numero_credito=t15.numero_credito\r\n"
                             + "LEFT JOIN aux1_2 t1_2 ON t1.numero_credito=t1_2.numero_credito\r\n"
                             + ") t1\r\n"
                             + "LEFT JOIN aux5 t18\r\n"
                             + "ON t18.numero_credito=t1.NUMERO_credito\r\n"
                             + "WHERE t1.canal_actual !='JUDICIAL'\r\n"
                             + "AND t1.DIASMORA_ACTUAL BETWEEN 5 AND 14");
             ResultSet rs = ps.executeQuery()) {
            System.out.println(rs);
            while (rs.next()) {
                datosEmailContacto datosMail = new datosEmailContacto();
                datosMail.setDireccionCorreo(rs.getString("EMAIL"));
                datosMail.setFechaPago(rs.getDate("FECHA_CUOTA"));
                datosMail.setTotal(rs.getBigDecimal("VALOR_CUOTA"));
                datosMail.setNombres(rs.getString("NOMBRES"));
                datosMail.setNumeroCredito(rs.getInt("NUMERO_CREDITO"));
                datosMail.setNumeroCelular(rs.getString("CELULAR_SOCIO"));
                datosMail.setCodigoSocio(rs.getInt("CODIGO_SOCIO"));
                datosMail.setRefinanciado("");
                resp.add(datosMail);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return resp;
    }


    public List<smsEnvio> getSaldos() {
        StringBuilder sb = new StringBuilder();
        List<smsEnvio> resp = new ArrayList<>();

        try (Connection connection = dataSource.getConnection();
             PreparedStatement ps =
                     connection.prepareStatement("WITH  aux1 AS (\r\n"
                             + "SELECT \r\n"
                             + "cred.codigo_socio  \r\n"
                             + "    , cred.NUMERO_CREDITO \r\n"
                             + "    , CRED.fecha_credito\r\n"
                             + "    , CRED.estado_cred\r\n"
                             + "    , cred.CODIGO_GRUPO\r\n"
                             + "    , cred.CODIGO_PRODUCTO\r\n"
                             + "        , CRED.CREDITO_REESTRUCTURADO\r\n"
                             + "FROM CRED_CREDITOS CRED\r\n"
                             + "WHERE cred.estado_cred IN ('L','C')\r\n"
                             + "), aux2 AS (\r\n"
                             + "SELECT \r\n"
                             + "CODIGO_PERSONA AS CODIGO_SOCIO,\r\n"
                             + "NUMERO AS CELULAR\r\n"
                             + "FROM VIMACOOP.PERS_TELEFONOS_MOVIL\r\n"
                             + "WHERE principal='1'\r\n"
                             + "), aux6 AS (\r\n"
                             + " SELECT\r\n"
                             + " t6.codigo_persona,\r\n"
                             + " (t6.NOMBRES || ' ' || APELLIDO_PATERNO) AS nombres\r\n"
                             + " FROM VIMACOOP.pers_personas_naturales t6\r\n"
                             + "), aux5 AS (\r\n"
                             + "SELECT NUMERO_CREDITO,count(NUMERO_CREDITO) AS nro\r\n"
                             + "FROM coopcrea.CRED_CAB_COSTOS_JUDICIALES \r\n"
                             + "WHERE CJ_ESTADO='P'\r\n"
                             + "GROUP BY NUMERO_CREDITO\r\n"
                             + "), aux AS (\r\n"
                             + "SELECT\r\n"
                             + "ch.numero_credito,\r\n"
                             + "CC.CODIGO_SOCIO,\r\n"
                             + "cc.codigo_grupo,\r\n"
                             + "cc.codigo_producto,\r\n"
                             + "CASE \r\n"
                             + "    WHEN cc.credito_reestructurado='N' THEN 'ORIGINAL' \r\n"
                             + "    WHEN cc.credito_reestructurado='V' THEN 'NOVADA' \r\n"
                             + "    WHEN cc.credito_reestructurado='E' THEN 'REESTRUCTURADA' \r\n"
                             + "    WHEN cc.credito_reestructurado='F' THEN 'REFINANCIADA'\r\n"
                             + "    WHEN cc.credito_reestructurado='F' THEN 'RECOMPRA'\r\n"
                             + "    WHEN cc.credito_reestructurado='F' THEN 'PAGADA'\r\n"
                             + "    ELSE '-' END AS descripcion_estado,\r\n"
                             + "max(ch.DIASMORACAL) AS diasmora,\r\n"
                             + "round(SUM (case when ch.DIASMORACAL>=1 then nvl(capitalcal,0)+nvl(interescal,0)+nvl(moracal,0)+nvl(rubroscal,0)+nvl(GESTION_COBRO,0)+nvl(interes_1,0) else 0 end),2) AS vencido_448\r\n"
                             + "FROM coopcrea.CRED_TABLA_AMORTIZA_VARIABLE CH\r\n"
                             + "INNER JOIN aux1 cc\r\n"
                             + "on ch.NUMERO_CREDITO=cc.NUMERO_CREDITO\r\n"
                             + "WHERE ch.ESTADOCAL IN ('P')\r\n"
                             + "GROUP BY \r\n"
                             + "ch.numero_credito,\r\n"
                             + "CC.CODIGO_SOCIO,\r\n"
                             + "cc.codigo_grupo,\r\n"
                             + "cc.codigo_producto,\r\n"
                             + "cc.credito_reestructurado\r\n"
                             + ")\r\n"
                             + ", aux3 AS (\r\n"
                             + "SELECT \r\n"
                             + "NUMERO_CREDITO,\r\n"
                             + "max(ORDENCAL) maximo \r\n"
                             + "FROM CRED_TABLA_AMORTIZA_VARIABLE\r\n"
                             + "WHERE ESTADOCAL IN ('C','P')\r\n"
                             + "AND trunc(FECFINCAL)<=TRUNC(SYSDATE)\r\n"
                             + "GROUP BY NUMERO_CREDITO\r\n"
                             + "), aux1_2 AS (\r\n"
                             + "SELECT \r\n"
                             + "NUMERO_CREDITO,\r\n"
                             + "min(ordencal) AS orden_minimo,\r\n"
                             + "min(a.FECFINCAL) fecha_minima\r\n"
                             + "FROM COOPCREA.CRED_TABLA_AMORTIZA_VARIABLE a \r\n"
                             + "WHERE\r\n"
                             + "a.ESTADOCAL='P'\r\n"
                             + "GROUP BY NUMERO_CREDITO\r\n"
                             + ")\r\n"
                             + "SELECT \r\n"
                             + "t1.*,\r\n"
                             + "('Coop. CREA: Socio(a) ' || t1.nombres || ' le informamos que su credito mantiene un saldo pendiente de ' || t1.valor_cuota || '. Agradecemos su pago.') as formula\r\n"
                             + "FROM (\r\n"
                             + "SELECT \r\n"
                             + "t1.numero_credito,\r\n"
                             + "T1.CODIGO_SOCIO,\r\n"
                             + "t4.celular AS celular_socio,\r\n"
                             + "t6.nombres,\r\n"
                             + "t1.diasmora AS diasmora_actual,\r\n"
                             + "T1.VENCIDO_448 AS VALOR_VENCIDO,\r\n"
                             + "t1.descripcion_estado,\r\n"
                             + "CASE WHEN t18.nro IS null AND t1.diasmora BETWEEN 1 AND 8 THEN 'CONTACT-CENTER'\r\n"
                             + "WHEN t18.nro IS NULL AND t1.diasmora BETWEEN 9 AND 110 THEN 'PREJUDICIAL'\r\n"
                             + "WHEN t18.nro>0 THEN 'JUDICIAL'\r\n"
                             + "ELSE 'N/D' END AS canal_actual, \r\n"
                             + "(SELECT min(a.FECFINCAL) FROM COOPCREA.CRED_TABLA_AMORTIZA_VARIABLE a WHERE a.DIASMORACAL=t1.diasmora AND a.NUMERO_CREDITO=t1.numero_credito AND a.ESTADOCAL='P') fecha_cuota,\r\n"
                             + "CASE WHEN t8.mora_promedio_6 IS NULL THEN -1 ELSE t8.mora_promedio_6 END AS mora_promedio_6,\r\n"
                             + "CASE WHEN t9.mora_promedio_3 IS NULL THEN -1 ELSE t9.mora_promedio_3 END AS mora_promedio_3,\r\n"
                             + "CASE WHEN t1_2.fecha_minima>TRUNC(SYSDATE) THEN (SELECT a.TOTAL FROM coopcrea.CRED_TABLA_AMORTIZA_CONTRATADA a WHERE a.NUMERO_CREDITO=t1.numero_credito AND a.orden=T1_2.orden_minimo) ELSE t15.valor_cuota END AS valor_cuota\r\n"
                             + "FROM aux t1\r\n"
                             + "LEFT JOIN aux2 t4 ON t1.codigo_socio=t4.codigo_socio\r\n"
                             + "LEFT JOIN aux6 t6 ON t1.codigo_socio = t6.codigo_persona\r\n"
                             + "LEFT JOIN (SELECT  CTAV.NUMERO_CREDITO, round(avg(CTAV.DIASMORACAL)) mora_promedio_6 FROM COOPCREA.CRED_TABLA_AMORTIZA_VARIABLE ctav INNER JOIN aux3 a  ON a.numero_credito=ctav.NUMERO_CREDITO WHERE ESTADOCAL IN ('C','P') AND ORDENCAL BETWEEN  A.MAXIMO-5 AND a.maximo GROUP BY CTAV.NUMERO_CREDITO) t8 ON t1.numero_credito=t8.numero_credito\r\n"
                             + "LEFT JOIN (SELECT CTAV.NUMERO_CREDITO, round(avg(CTAV.DIASMORACAL)) mora_promedio_3 FROM COOPCREA.CRED_TABLA_AMORTIZA_VARIABLE ctav INNER JOIN aux3 a  ON a.numero_credito=ctav.NUMERO_CREDITO WHERE ESTADOCAL IN ('C','P') AND ORDENCAL BETWEEN A.MAXIMO-2 AND a.maximo GROUP BY CTAV.NUMERO_CREDITO) t9 ON t1.numero_credito=t9.numero_credito\r\n"
                             + "LEFT JOIN aux5 t18 ON t18.numero_credito=t1.NUMERO_credito\r\n"
                             + "LEFT JOIN (SELECT * FROM (\r\n"
                             + "  SELECT numero_credito, nvl(round(nvl(a.capitalcal,0)+nvl(a.interescal,0)+nvl(a.moracal,0)+nvl(a.rubroscal,0)+nvl(a.GESTION_COBRO,0)+nvl(a.interes_1,0),2),0) AS valor_cuota,\r\n"
                             + "    ROW_NUMBER() OVER (PARTITION BY numero_credito ORDER BY ordencal asc) AS rn\r\n"
                             + "  FROM coopcrea.cred_tabla_amortiza_variable a WHERE estadocal='P' ) ranked_data \r\n"
                             + "WHERE rn = 1\r\n"
                             + ") t15\r\n"
                             + "ON t1.numero_credito=t15.numero_credito\r\n"
                             + "LEFT JOIN aux1_2 t1_2 ON t1.numero_credito=t1_2.numero_credito\r\n"
                             + ") t1\r\n"
                             + "LEFT JOIN aux5 t18\r\n"
                             + "ON t18.numero_credito=t1.NUMERO_credito\r\n"
                             + "WHERE t1.valor_vencido<=30\r\n"
                             + "AND t1.valor_vencido>0\r\n"
                             + "AND canal_actual<>'JUDICIAL'");
             ResultSet rs = ps.executeQuery()) {
            System.out.println(rs);
            while (rs.next()) {
                smsEnvio modelosms = new smsEnvio();
                modelosms.setCelular(rs.getString("CELULAR_SOCIO"));
                modelosms.setFecha(rs.getDate("FECHA_CUOTA"));
                modelosms.setNumero_credito(rs.getInt("NUMERO_CREDITO"));
                modelosms.setTexto(rs.getString("FORMULA"));
                modelosms.setCodigoSocio(rs.getInt("CODIGO_SOCIO"));
                modelosms.setMonto(rs.getBigDecimal("VALOR_CUOTA"));
                modelosms.setRefinanciado("");
                resp.add(modelosms);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return resp;
    }

    public List<datosEmailContacto> getSaldosMail() {
        StringBuilder sb = new StringBuilder();
        List<datosEmailContacto> resp = new ArrayList<>();

        try (Connection connection = dataSource.getConnection();
             PreparedStatement ps =
                     connection.prepareStatement("WITH  aux1 AS (\r\n"
                             + "SELECT \r\n"
                             + "cred.codigo_socio  \r\n"
                             + "    , cred.NUMERO_CREDITO \r\n"
                             + "    , CRED.fecha_credito\r\n"
                             + "    , CRED.estado_cred\r\n"
                             + "    , cred.CODIGO_GRUPO\r\n"
                             + "    , cred.CODIGO_PRODUCTO\r\n"
                             + "        , CRED.CREDITO_REESTRUCTURADO\r\n"
                             + "FROM CRED_CREDITOS CRED\r\n"
                             + "WHERE cred.estado_cred IN ('L','C')\r\n"
                             + "), aux2 AS (\r\n"
                             + "SELECT \r\n"
                             + "CODIGO_PERSONA AS CODIGO_SOCIO,\r\n"
                             + "NUMERO AS CELULAR\r\n"
                             + "FROM VIMACOOP.PERS_TELEFONOS_MOVIL\r\n"
                             + "WHERE principal='1'\r\n"
                             + "), aux6 AS (\r\n"
                             + " SELECT\r\n"
                             + " t6.codigo_persona,\r\n"
                             + " (t6.NOMBRES || ' ' || APELLIDO_PATERNO) AS nombres\r\n"
                             + " FROM VIMACOOP.pers_personas_naturales t6\r\n"
                             + "), aux7 AS (\r\n"
                             + "SELECT t7.codigo_persona, t7.CORREO_ELECTRONICO AS EMAIL \r\n"
                             + "FROM VIMACOOP.pers_correos_electronicos t7 \r\n"
                             + "), aux5 AS (\r\n"
                             + "SELECT NUMERO_CREDITO,count(NUMERO_CREDITO) AS nro\r\n"
                             + "FROM coopcrea.CRED_CAB_COSTOS_JUDICIALES \r\n"
                             + "WHERE CJ_ESTADO='P'\r\n"
                             + "GROUP BY NUMERO_CREDITO\r\n"
                             + "), aux AS (\r\n"
                             + "SELECT\r\n"
                             + "ch.numero_credito,\r\n"
                             + "CC.CODIGO_SOCIO,\r\n"
                             + "cc.codigo_grupo,\r\n"
                             + "cc.codigo_producto,\r\n"
                             + "CASE \r\n"
                             + "    WHEN cc.credito_reestructurado='N' THEN 'ORIGINAL' \r\n"
                             + "    WHEN cc.credito_reestructurado='V' THEN 'NOVADA' \r\n"
                             + "    WHEN cc.credito_reestructurado='E' THEN 'REESTRUCTURADA' \r\n"
                             + "    WHEN cc.credito_reestructurado='F' THEN 'REFINANCIADA'\r\n"
                             + "    WHEN cc.credito_reestructurado='F' THEN 'RECOMPRA'\r\n"
                             + "    WHEN cc.credito_reestructurado='F' THEN 'PAGADA'\r\n"
                             + "    ELSE '-' END AS descripcion_estado,\r\n"
                             + "max(ch.DIASMORACAL) AS diasmora,\r\n"
                             + "round(SUM (case when ch.DIASMORACAL>=1 then nvl(capitalcal,0)+nvl(interescal,0)+nvl(moracal,0)+nvl(rubroscal,0)+nvl(GESTION_COBRO,0)+nvl(interes_1,0) else 0 end),2) AS vencido_448\r\n"
                             + "FROM coopcrea.CRED_TABLA_AMORTIZA_VARIABLE CH\r\n"
                             + "INNER JOIN aux1 cc\r\n"
                             + "on ch.NUMERO_CREDITO=cc.NUMERO_CREDITO\r\n"
                             + "WHERE ch.ESTADOCAL IN ('P')\r\n"
                             + "GROUP BY \r\n"
                             + "ch.numero_credito,\r\n"
                             + "CC.CODIGO_SOCIO,\r\n"
                             + "cc.codigo_grupo,\r\n"
                             + "cc.codigo_producto,\r\n"
                             + "cc.credito_reestructurado\r\n"
                             + ")\r\n"
                             + ", aux3 AS (\r\n"
                             + "SELECT \r\n"
                             + "NUMERO_CREDITO,\r\n"
                             + "max(ORDENCAL) maximo \r\n"
                             + "FROM CRED_TABLA_AMORTIZA_VARIABLE\r\n"
                             + "WHERE ESTADOCAL IN ('C','P')\r\n"
                             + "AND trunc(FECFINCAL)<=TRUNC(SYSDATE)\r\n"
                             + "GROUP BY NUMERO_CREDITO\r\n"
                             + "), aux1_2 AS (\r\n"
                             + "SELECT \r\n"
                             + "NUMERO_CREDITO,\r\n"
                             + "min(ordencal) AS orden_minimo,\r\n"
                             + "min(a.FECFINCAL) fecha_minima\r\n"
                             + "FROM COOPCREA.CRED_TABLA_AMORTIZA_VARIABLE a \r\n"
                             + "WHERE\r\n"
                             + "a.ESTADOCAL='P'\r\n"
                             + "GROUP BY NUMERO_CREDITO\r\n"
                             + ")\r\n"
                             + "SELECT \r\n"
                             + "t1.*,\r\n"
                             + "('Coop. CREA: Socio(a) ' || t1.nombres || ' le informamos que su credito mantiene un saldo pendiente de ' || t1.valor_cuota || '. Agradecemos su pago.') as formula\r\n"
                             + "FROM (\r\n"
                             + "SELECT \r\n"
                             + "t1.numero_credito,\r\n"
                             + "T1.CODIGO_SOCIO,\r\n"
                             + "t4.celular AS celular_socio,\r\n"
                             + "t6.nombres,\r\n"
                             + "t7.email,\r\n"
                             + "t1.diasmora AS diasmora_actual,\r\n"
                             + "T1.VENCIDO_448 AS VALOR_VENCIDO,\r\n"
                             + "t1.descripcion_estado,\r\n"
                             + "CASE WHEN t18.nro IS null AND t1.diasmora BETWEEN 1 AND 8 THEN 'CONTACT-CENTER'\r\n"
                             + "WHEN t18.nro IS NULL AND t1.diasmora BETWEEN 9 AND 110 THEN 'PREJUDICIAL'\r\n"
                             + "WHEN t18.nro>0 THEN 'JUDICIAL'\r\n"
                             + "ELSE 'N/D' END AS canal_actual, \r\n"
                             + "(SELECT min(a.FECFINCAL) FROM COOPCREA.CRED_TABLA_AMORTIZA_VARIABLE a WHERE a.DIASMORACAL=t1.diasmora AND a.NUMERO_CREDITO=t1.numero_credito AND a.ESTADOCAL='P') fecha_cuota,\r\n"
                             + "CASE WHEN t8.mora_promedio_6 IS NULL THEN -1 ELSE t8.mora_promedio_6 END AS mora_promedio_6,\r\n"
                             + "CASE WHEN t9.mora_promedio_3 IS NULL THEN -1 ELSE t9.mora_promedio_3 END AS mora_promedio_3,\r\n"
                             + "CASE WHEN t1_2.fecha_minima>TRUNC(SYSDATE) THEN (SELECT a.TOTAL FROM coopcrea.CRED_TABLA_AMORTIZA_CONTRATADA a WHERE a.NUMERO_CREDITO=t1.numero_credito AND a.orden=T1_2.orden_minimo) ELSE t15.valor_cuota END AS valor_cuota\r\n"
                             + "FROM aux t1\r\n"
                             + "LEFT JOIN aux2 t4 ON t1.codigo_socio=t4.codigo_socio\r\n"
                             + "LEFT JOIN aux6 t6 ON t1.codigo_socio = t6.codigo_persona\r\n"
                             + "LEFT JOIN aux7 t7 ON t1.codigo_socio = t7.codigo_persona\r\n"
                             + "LEFT JOIN (SELECT  CTAV.NUMERO_CREDITO, round(avg(CTAV.DIASMORACAL)) mora_promedio_6 FROM COOPCREA.CRED_TABLA_AMORTIZA_VARIABLE ctav INNER JOIN aux3 a  ON a.numero_credito=ctav.NUMERO_CREDITO WHERE ESTADOCAL IN ('C','P') AND ORDENCAL BETWEEN  A.MAXIMO-5 AND a.maximo GROUP BY CTAV.NUMERO_CREDITO) t8 ON t1.numero_credito=t8.numero_credito\r\n"
                             + "LEFT JOIN (SELECT CTAV.NUMERO_CREDITO, round(avg(CTAV.DIASMORACAL)) mora_promedio_3 FROM COOPCREA.CRED_TABLA_AMORTIZA_VARIABLE ctav INNER JOIN aux3 a  ON a.numero_credito=ctav.NUMERO_CREDITO WHERE ESTADOCAL IN ('C','P') AND ORDENCAL BETWEEN A.MAXIMO-2 AND a.maximo GROUP BY CTAV.NUMERO_CREDITO) t9 ON t1.numero_credito=t9.numero_credito\r\n"
                             + "LEFT JOIN aux5 t18 ON t18.numero_credito=t1.NUMERO_credito\r\n"
                             + "LEFT JOIN (SELECT * FROM (\r\n"
                             + "  SELECT numero_credito, nvl(round(nvl(a.capitalcal,0)+nvl(a.interescal,0)+nvl(a.moracal,0)+nvl(a.rubroscal,0)+nvl(a.GESTION_COBRO,0)+nvl(a.interes_1,0),2),0) AS valor_cuota,\r\n"
                             + "    ROW_NUMBER() OVER (PARTITION BY numero_credito ORDER BY ordencal asc) AS rn\r\n"
                             + "  FROM coopcrea.cred_tabla_amortiza_variable a WHERE estadocal='P' ) ranked_data \r\n"
                             + "WHERE rn = 1\r\n"
                             + ") t15\r\n"
                             + "ON t1.numero_credito=t15.numero_credito\r\n"
                             + "LEFT JOIN aux1_2 t1_2 ON t1.numero_credito=t1_2.numero_credito\r\n"
                             + ") t1\r\n"
                             + "LEFT JOIN aux5 t18\r\n"
                             + "ON t18.numero_credito=t1.NUMERO_credito\r\n"
                             + "WHERE t1.valor_vencido<=30\r\n"
                             + "AND t1.valor_vencido>0\r\n"
                             + "AND canal_actual<>'JUDICIAL'");
             ResultSet rs = ps.executeQuery()) {
            System.out.println(rs);
            while (rs.next()) {
                datosEmailContacto datosMail = new datosEmailContacto();
                datosMail.setDireccionCorreo(rs.getString("EMAIL"));
                datosMail.setFechaPago(rs.getDate("FECHA_CUOTA"));
                datosMail.setTotal(rs.getBigDecimal("VALOR_CUOTA"));
                datosMail.setNombres(rs.getString("NOMBRES"));
                datosMail.setNumeroCredito(rs.getInt("NUMERO_CREDITO"));
                datosMail.setNumeroCelular(rs.getString("CELULAR_SOCIO"));
                datosMail.setCodigoSocio(rs.getInt("CODIGO_SOCIO"));
                datosMail.setRefinanciado("");
                resp.add(datosMail);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return resp;
    }

    public List<smsEnvio> getTC25Prev() {
        StringBuilder sb = new StringBuilder();
        List<smsEnvio> resp = new ArrayList<>();

        try (Connection connection = dataSource.getConnection();
             PreparedStatement ps =
                     connection.prepareStatement("WITH FECHA_TC_NOTI AS (\r\n"
                             + "        SELECT TRUNC(MAX(ttc_fecha_reg)) FECHA_MAX\r\n"
                             + "        from COOPCREA.T_TC_NOTI_MASI_O\r\n"
                             + "),MORA_TC_NOTI AS (\r\n"
                             + "        select\r\n"
                             + "          ttc_identificacion\r\n"
                             + "        , ttc_tipo\r\n"
                             + "        , ttc_monto_total\r\n"
                             + "        , ttc_monto\r\n"
                             + "        , TTC_MONTO_MENSUAL\r\n"
                             + "        , TTC_DIAS\r\n"
                             + "        , TTC_FCHPROCESO\r\n"
                             + "        , to_char(ttc_fecha_ven,'dd/MM/yyyy') ttc_fecha_ven\r\n"
                             + "        , ttc_cod_err\r\n"
                             + "        , TTC_PAGOS_PENDIENTES\r\n"
                             + "        , TTC_TARJETA\r\n"
                             + "        , (case when trunc(TTC_FCHPROCESO) > trunc(ttc_fecha_ven) then 'S' ELSE 'N' end) ES_VENCIDO\r\n"
                             + "        from COOPCREA.T_TC_NOTI_MASI_O\r\n"
                             + "        where (enviado='N' OR enviado is null)\r\n"
                             + "        AND trunc(ttc_fecha_reg) = (SELECT FECHA_MAX FROM FECHA_TC_NOTI)\r\n"
                             + "        and trunc(TTC_FCHPROCESO) = trunc(sysdate) \r\n"
                             + "), celulares AS (\r\n"
                             + "SELECT \r\n"
                             + "codigo_persona,\r\n"
                             + "numero\r\n"
                             + "FROM VIMACOOP.PERS_TELEFONOS_MOVIL\r\n"
                             + "WHERE principal='1'\r\n"
                             + "), correos AS (\r\n"
                             + "SELECT \r\n"
                             + "codigo_persona,\r\n"
                             + "CORREO_ELECTRONICO\r\n"
                             + "FROM VIMACOOP.pers_correos_electronicos \r\n"
                             + "WHERE principal='1'\r\n"
                             + ")\r\n"
                             + "SELECT \r\n"
                             + "a.TTC_DIAS AS dias_mora,\r\n"
                             + "a.ttc_monto AS pago_minimo,\r\n"
                             + "a.TTC_MONTO_MENSUAL AS cuota_total,\r\n"
                             + "a.ttc_monto_total AS deuda_total,\r\n"
                             + "a.TTC_FECHA_VEN AS fecha_vencimiento,\r\n"
                             + "e.numero AS celular,\r\n"
                             + "f.CORREO_ELECTRONICO AS correo,\r\n"
                             + "TTC_TARJETA,\r\n"
                             + "b.codigo_persona,\r\n"
                             + "('Coop. CREA: Socio(a) ' || (UPPER(c.NOMBRES)||' '||UPPER(c.APELLIDO_PATERNO)||' '||UPPER(d.RAZON_SOCIAL)) || ' le informamos que su tarjeta vence el ' || a.TTC_FECHA_VEN || ', por ' || a.TTC_MONTO_MENSUAL || '. Agradecemos su pago puntual.') as formula\r\n"
                             + "FROM MORA_TC_NOTI a\r\n"
                             + "LEFT JOIN VIMACOOP.PERS_PERSONAS b\r\n"
                             + "ON a.ttc_identificacion=b.NUMERO_IDENTIFICACION\r\n"
                             + "LEFT JOIN VIMACOOP.PERS_PERSONAS_NATURALES c\r\n"
                             + "ON b.CODIGO_PERSONA=c.CODIGO_PERSONA\r\n"
                             + "LEFT JOIN VIMACOOP.PERS_PERSONAS_NO_NATURALES d\r\n"
                             + "ON b.CODIGO_PERSONA=d.CODIGO_PERSONA\r\n"
                             + "LEFT JOIN celulares e\r\n"
                             + "ON b.CODIGO_PERSONA=e.codigo_persona\r\n"
                             + "LEFT JOIN correos f\r\n"
                             + "ON b.CODIGO_PERSONA=f.codigo_persona\r\n"
                             + "WHERE a.TTC_DIAS >25 and\r\n"
                             + "a.TTC_TIPO='PM'");
             ResultSet rs = ps.executeQuery()) {
            System.out.println(rs);
            while (rs.next()) {
                smsEnvio modelosms = new smsEnvio();
                modelosms.setCelular(rs.getString("CELULAR"));
                //modelosms.setFecha(rs.getDate("FECHA_VENCIMIENTO"));
                modelosms.setNumero_credito(0);
                modelosms.setTexto(rs.getString("FORMULA"));
                modelosms.setCodigoSocio(rs.getInt("CODIGO_PERSONA"));
                modelosms.setMonto(rs.getBigDecimal("CUOTA_TOTAL"));
                modelosms.setRefinanciado("");
                resp.add(modelosms);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return resp;
    }

    public List<smsEnvio> getTC_15_24_Prev() {
        StringBuilder sb = new StringBuilder();
        List<smsEnvio> resp = new ArrayList<>();

        try (Connection connection = dataSource.getConnection();
             PreparedStatement ps =
                     connection.prepareStatement("WITH FECHA_TC_NOTI AS (\r\n"
                             + "        SELECT TRUNC(MAX(ttc_fecha_reg)) FECHA_MAX\r\n"
                             + "        from COOPCREA.T_TC_NOTI_MASI_O\r\n"
                             + "),MORA_TC_NOTI AS (\r\n"
                             + "        select\r\n"
                             + "          ttc_identificacion\r\n"
                             + "        , ttc_tipo\r\n"
                             + "        , ttc_monto_total\r\n"
                             + "        , ttc_monto\r\n"
                             + "        , TTC_MONTO_MENSUAL\r\n"
                             + "        , TTC_DIAS\r\n"
                             + "        , TTC_FCHPROCESO\r\n"
                             + "        , to_char(ttc_fecha_ven,'dd/MM/yyyy') ttc_fecha_ven\r\n"
                             + "        , ttc_cod_err\r\n"
                             + "        , TTC_PAGOS_PENDIENTES\r\n"
                             + "        , TTC_TARJETA\r\n"
                             + "        , (case when trunc(TTC_FCHPROCESO) > trunc(ttc_fecha_ven) then 'S' ELSE 'N' end) ES_VENCIDO\r\n"
                             + "        from COOPCREA.T_TC_NOTI_MASI_O\r\n"
                             + "        where (enviado='N' OR enviado is null)\r\n"
                             + "        AND trunc(ttc_fecha_reg) = (SELECT FECHA_MAX FROM FECHA_TC_NOTI)\r\n"
                             + "        and trunc(TTC_FCHPROCESO) = trunc(sysdate) \r\n"
                             + "), celulares AS (\r\n"
                             + "SELECT \r\n"
                             + "codigo_persona,\r\n"
                             + "numero\r\n"
                             + "FROM VIMACOOP.PERS_TELEFONOS_MOVIL\r\n"
                             + "WHERE principal='1'\r\n"
                             + "), correos AS (\r\n"
                             + "SELECT \r\n"
                             + "codigo_persona,\r\n"
                             + "CORREO_ELECTRONICO\r\n"
                             + "FROM VIMACOOP.pers_correos_electronicos \r\n"
                             + "WHERE principal='1'\r\n"
                             + ")\r\n"
                             + "SELECT \r\n"
                             + "a.TTC_DIAS AS dias_mora,\r\n"
                             + "a.ttc_monto AS pago_minimo,\r\n"
                             + "a.TTC_MONTO_MENSUAL AS cuota_total,\r\n"
                             + "a.ttc_monto_total AS deuda_total,\r\n"
                             + "a.TTC_FECHA_VEN AS fecha_vencimiento,\r\n"
                             + "e.numero AS celular,\r\n"
                             + "f.CORREO_ELECTRONICO AS correo,\r\n"
                             + "TTC_TARJETA,\r\n"
                             + "b.codigo_persona,\r\n"
                             + "('Coop. CREA: Socio(a) ' || (UPPER(c.NOMBRES)||' '||UPPER(c.APELLIDO_PATERNO)||' '||UPPER(d.RAZON_SOCIAL)) || ' le informamos que su tarjeta vence el ' || a.TTC_FECHA_VEN || ', por ' || a.TTC_MONTO_MENSUAL || '. Agradecemos su pago puntual.') as formula\r\n"
                             + "FROM MORA_TC_NOTI a\r\n"
                             + "LEFT JOIN VIMACOOP.PERS_PERSONAS b\r\n"
                             + "ON a.ttc_identificacion=b.NUMERO_IDENTIFICACION\r\n"
                             + "LEFT JOIN VIMACOOP.PERS_PERSONAS_NATURALES c\r\n"
                             + "ON b.CODIGO_PERSONA=c.CODIGO_PERSONA\r\n"
                             + "LEFT JOIN VIMACOOP.PERS_PERSONAS_NO_NATURALES d\r\n"
                             + "ON b.CODIGO_PERSONA=d.CODIGO_PERSONA\r\n"
                             + "LEFT JOIN celulares e\r\n"
                             + "ON b.CODIGO_PERSONA=e.codigo_persona\r\n"
                             + "LEFT JOIN correos f\r\n"
                             + "ON b.CODIGO_PERSONA=f.codigo_persona\r\n"
                             + "WHERE a.TTC_DIAS BETWEEN 15 and 24 and\r\n"
                             + "a.TTC_TIPO='PM'");
             ResultSet rs = ps.executeQuery()) {
            System.out.println(rs);
            while (rs.next()) {
                smsEnvio modelosms = new smsEnvio();
                modelosms.setCelular(rs.getString("CELULAR"));
                //modelosms.setFecha(rs.getDate("FECHA_VENCIMIENTO"));
                modelosms.setNumero_credito(0);
                modelosms.setTexto(rs.getString("FORMULA"));
                modelosms.setCodigoSocio(rs.getInt("CODIGO_PERSONA"));
                modelosms.setMonto(rs.getBigDecimal("CUOTA_TOTAL"));
                modelosms.setRefinanciado("");
                resp.add(modelosms);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return resp;
    }

    public List<smsEnvio> getTC_5_14_Prev() {
        StringBuilder sb = new StringBuilder();
        List<smsEnvio> resp = new ArrayList<>();

        try (Connection connection = dataSource.getConnection();
             PreparedStatement ps =
                     connection.prepareStatement("WITH FECHA_TC_NOTI AS (\r\n"
                             + "        SELECT TRUNC(MAX(ttc_fecha_reg)) FECHA_MAX\r\n"
                             + "        from COOPCREA.T_TC_NOTI_MASI_O\r\n"
                             + "),MORA_TC_NOTI AS (\r\n"
                             + "        select\r\n"
                             + "          ttc_identificacion\r\n"
                             + "        , ttc_tipo\r\n"
                             + "        , ttc_monto_total\r\n"
                             + "        , ttc_monto\r\n"
                             + "        , TTC_MONTO_MENSUAL\r\n"
                             + "        , TTC_DIAS\r\n"
                             + "        , TTC_FCHPROCESO\r\n"
                             + "        , to_char(ttc_fecha_ven,'dd/MM/yyyy') ttc_fecha_ven\r\n"
                             + "        , ttc_cod_err\r\n"
                             + "        , TTC_PAGOS_PENDIENTES\r\n"
                             + "        , TTC_TARJETA\r\n"
                             + "        , (case when trunc(TTC_FCHPROCESO) > trunc(ttc_fecha_ven) then 'S' ELSE 'N' end) ES_VENCIDO\r\n"
                             + "        from COOPCREA.T_TC_NOTI_MASI_O\r\n"
                             + "        where (enviado='N' OR enviado is null)\r\n"
                             + "        AND trunc(ttc_fecha_reg) = (SELECT FECHA_MAX FROM FECHA_TC_NOTI)\r\n"
                             + "        and trunc(TTC_FCHPROCESO) = trunc(sysdate) \r\n"
                             + "), celulares AS (\r\n"
                             + "SELECT \r\n"
                             + "codigo_persona,\r\n"
                             + "numero\r\n"
                             + "FROM VIMACOOP.PERS_TELEFONOS_MOVIL\r\n"
                             + "WHERE principal='1'\r\n"
                             + "), correos AS (\r\n"
                             + "SELECT \r\n"
                             + "codigo_persona,\r\n"
                             + "CORREO_ELECTRONICO\r\n"
                             + "FROM VIMACOOP.pers_correos_electronicos \r\n"
                             + "WHERE principal='1'\r\n"
                             + ")\r\n"
                             + "SELECT \r\n"
                             + "a.TTC_DIAS AS dias_mora,\r\n"
                             + "a.ttc_monto AS pago_minimo,\r\n"
                             + "a.TTC_MONTO_MENSUAL AS cuota_total,\r\n"
                             + "a.ttc_monto_total AS deuda_total,\r\n"
                             + "a.TTC_FECHA_VEN AS fecha_vencimiento,\r\n"
                             + "e.numero AS celular,\r\n"
                             + "f.CORREO_ELECTRONICO AS correo,\r\n"
                             + "TTC_TARJETA,\r\n"
                             + "b.codigo_persona,\r\n"
                             + "('Coop. CREA: Socio(a) ' || (UPPER(c.NOMBRES)||' '||UPPER(c.APELLIDO_PATERNO)||' '||UPPER(d.RAZON_SOCIAL)) || ' le informamos que su tarjeta vence el ' || a.TTC_FECHA_VEN || ', por ' || a.TTC_MONTO_MENSUAL || '. Agradecemos su pago puntual.') as formula\r\n"
                             + "FROM MORA_TC_NOTI a\r\n"
                             + "LEFT JOIN VIMACOOP.PERS_PERSONAS b\r\n"
                             + "ON a.ttc_identificacion=b.NUMERO_IDENTIFICACION\r\n"
                             + "LEFT JOIN VIMACOOP.PERS_PERSONAS_NATURALES c\r\n"
                             + "ON b.CODIGO_PERSONA=c.CODIGO_PERSONA\r\n"
                             + "LEFT JOIN VIMACOOP.PERS_PERSONAS_NO_NATURALES d\r\n"
                             + "ON b.CODIGO_PERSONA=d.CODIGO_PERSONA\r\n"
                             + "LEFT JOIN celulares e\r\n"
                             + "ON b.CODIGO_PERSONA=e.codigo_persona\r\n"
                             + "LEFT JOIN correos f\r\n"
                             + "ON b.CODIGO_PERSONA=f.codigo_persona\r\n"
                             + "WHERE a.TTC_DIAS BETWEEN 5 and 14 and\r\n"
                             + "a.TTC_TIPO='PM'");
             ResultSet rs = ps.executeQuery()) {
            System.out.println(rs);
            while (rs.next()) {
                smsEnvio modelosms = new smsEnvio();
                modelosms.setCelular(rs.getString("CELULAR"));
                //modelosms.setFecha(rs.getDate("FECHA_VENCIMIENTO"));
                modelosms.setNumero_credito(0);
                modelosms.setTexto(rs.getString("FORMULA"));
                modelosms.setCodigoSocio(rs.getInt("CODIGO_PERSONA"));
                modelosms.setMonto(rs.getBigDecimal("CUOTA_TOTAL"));
                modelosms.setRefinanciado("");
                resp.add(modelosms);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return resp;
    }

    public List<smsEnvio> getTC25Ven() {
        StringBuilder sb = new StringBuilder();
        List<smsEnvio> resp = new ArrayList<>();

        try (Connection connection = dataSource.getConnection();
             PreparedStatement ps =
                     connection.prepareStatement("WITH FECHA_TC_NOTI AS (\r\n"
                             + "        SELECT TRUNC(MAX(ttc_fecha_reg)) FECHA_MAX\r\n"
                             + "        from COOPCREA.T_TC_NOTI_MASI_O\r\n"
                             + "),MORA_TC_NOTI AS (\r\n"
                             + "        select\r\n"
                             + "          ttc_identificacion\r\n"
                             + "        , ttc_tipo\r\n"
                             + "        , ttc_monto_total\r\n"
                             + "        , ttc_monto\r\n"
                             + "        , TTC_MONTO_MENSUAL\r\n"
                             + "        , TTC_DIAS\r\n"
                             + "        , TTC_FCHPROCESO\r\n"
                             + "        , ttc_fecha_ven\r\n"
                             + "        , ttc_cod_err\r\n"
                             + "        , TTC_PAGOS_PENDIENTES\r\n"
                             + "        , TTC_TARJETA\r\n"
                             + "        , (case when trunc(TTC_FCHPROCESO) > trunc(ttc_fecha_ven) then 'S' ELSE 'N' end) ES_VENCIDO\r\n"
                             + "        from COOPCREA.T_TC_NOTI_MASI_O\r\n"
                             + "        where (enviado='N' OR enviado is null)\r\n"
                             + "        AND trunc(ttc_fecha_reg) = (SELECT FECHA_MAX FROM FECHA_TC_NOTI)\r\n"
                             + "        and trunc(TTC_FCHPROCESO) = trunc(sysdate) \r\n"
                             + "), celulares AS (\r\n"
                             + "SELECT \r\n"
                             + "codigo_persona,\r\n"
                             + "numero\r\n"
                             + "FROM VIMACOOP.PERS_TELEFONOS_MOVIL\r\n"
                             + "WHERE principal='1'\r\n"
                             + "), correos AS (\r\n"
                             + "SELECT \r\n"
                             + "codigo_persona,\r\n"
                             + "CORREO_ELECTRONICO\r\n"
                             + "FROM VIMACOOP.pers_correos_electronicos \r\n"
                             + "WHERE principal='1'\r\n"
                             + ")\r\n"
                             + "SELECT \r\n"
                             + "a.TTC_DIAS AS dias_mora,\r\n"
                             + "a.ttc_monto AS pago_minimo,\r\n"
                             + "a.TTC_MONTO_MENSUAL AS cuota_total,\r\n"
                             + "a.ttc_monto_total AS deuda_total,\r\n"
                             + "a.TTC_FECHA_VEN AS fecha_vencimiento,\r\n"
                             + "e.numero AS celular,\r\n"
                             + "f.CORREO_ELECTRONICO AS correo,\r\n"
                             + "TTC_TARJETA,\r\n"
                             + "b.codigo_persona,\r\n"
                             + "('Coop. CREA: Socio(a) ' || (UPPER(c.NOMBRES)||' '||UPPER(c.APELLIDO_PATERNO)||' '||UPPER(d.RAZON_SOCIAL)) || ' le informamos que su tarjeta vencio el ' || a.TTC_FECHA_VEN || ', por ' || a.TTC_MONTO_MENSUAL || '. Agradecemos su pago.') as formula\r\n"
                             + "FROM MORA_TC_NOTI a\r\n"
                             + "LEFT JOIN VIMACOOP.PERS_PERSONAS b\r\n"
                             + "ON a.ttc_identificacion=b.NUMERO_IDENTIFICACION\r\n"
                             + "LEFT JOIN VIMACOOP.PERS_PERSONAS_NATURALES c\r\n"
                             + "ON b.CODIGO_PERSONA=c.CODIGO_PERSONA\r\n"
                             + "LEFT JOIN VIMACOOP.PERS_PERSONAS_NO_NATURALES d\r\n"
                             + "ON b.CODIGO_PERSONA=d.CODIGO_PERSONA\r\n"
                             + "LEFT JOIN celulares e\r\n"
                             + "ON b.CODIGO_PERSONA=e.codigo_persona\r\n"
                             + "LEFT JOIN correos f\r\n"
                             + "ON b.CODIGO_PERSONA=f.codigo_persona\r\n"
                             + "WHERE a.TTC_DIAS >25 and\r\n"
                             + "a.TTC_TIPO='PR'");
             ResultSet rs = ps.executeQuery()) {
            System.out.println(rs);
            while (rs.next()) {
                smsEnvio modelosms = new smsEnvio();
                modelosms.setCelular(rs.getString("CELULAR"));
                modelosms.setFecha(rs.getDate("FECHA_VENCIMIENTO"));
                modelosms.setNumero_credito(0);
                modelosms.setTexto(rs.getString("FORMULA"));
                modelosms.setCodigoSocio(rs.getInt("CODIGO_PERSONA"));
                modelosms.setMonto(rs.getBigDecimal("CUOTA_TOTAL"));
                modelosms.setRefinanciado("");
                resp.add(modelosms);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return resp;
    }

    public List<smsEnvio> getTC_15_24_Ven() {
        StringBuilder sb = new StringBuilder();
        List<smsEnvio> resp = new ArrayList<>();

        try (Connection connection = dataSource.getConnection();
             PreparedStatement ps =
                     connection.prepareStatement("WITH FECHA_TC_NOTI AS (\r\n"
                             + "        SELECT TRUNC(MAX(ttc_fecha_reg)) FECHA_MAX\r\n"
                             + "        from COOPCREA.T_TC_NOTI_MASI_O\r\n"
                             + "),MORA_TC_NOTI AS (\r\n"
                             + "        select\r\n"
                             + "          ttc_identificacion\r\n"
                             + "        , ttc_tipo\r\n"
                             + "        , ttc_monto_total\r\n"
                             + "        , ttc_monto\r\n"
                             + "        , TTC_MONTO_MENSUAL\r\n"
                             + "        , TTC_DIAS\r\n"
                             + "        , TTC_FCHPROCESO\r\n"
                             + "        , ttc_fecha_ven\r\n"
                             + "        , ttc_cod_err\r\n"
                             + "        , TTC_PAGOS_PENDIENTES\r\n"
                             + "        , TTC_TARJETA\r\n"
                             + "        , (case when trunc(TTC_FCHPROCESO) > trunc(ttc_fecha_ven) then 'S' ELSE 'N' end) ES_VENCIDO\r\n"
                             + "        from COOPCREA.T_TC_NOTI_MASI_O\r\n"
                             + "        where (enviado='N' OR enviado is null)\r\n"
                             + "        AND trunc(ttc_fecha_reg) = (SELECT FECHA_MAX FROM FECHA_TC_NOTI)\r\n"
                             + "        and trunc(TTC_FCHPROCESO) = trunc(sysdate) \r\n"
                             + "), celulares AS (\r\n"
                             + "SELECT \r\n"
                             + "codigo_persona,\r\n"
                             + "numero\r\n"
                             + "FROM VIMACOOP.PERS_TELEFONOS_MOVIL\r\n"
                             + "WHERE principal='1'\r\n"
                             + "), correos AS (\r\n"
                             + "SELECT \r\n"
                             + "codigo_persona,\r\n"
                             + "CORREO_ELECTRONICO\r\n"
                             + "FROM VIMACOOP.pers_correos_electronicos \r\n"
                             + "WHERE principal='1'\r\n"
                             + ")\r\n"
                             + "SELECT \r\n"
                             + "a.TTC_DIAS AS dias_mora,\r\n"
                             + "a.ttc_monto AS pago_minimo,\r\n"
                             + "a.TTC_MONTO_MENSUAL AS cuota_total,\r\n"
                             + "a.ttc_monto_total AS deuda_total,\r\n"
                             + "a.TTC_FECHA_VEN AS fecha_vencimiento,\r\n"
                             + "e.numero AS celular,\r\n"
                             + "f.CORREO_ELECTRONICO AS correo,\r\n"
                             + "TTC_TARJETA,\r\n"
                             + "b.codigo_persona,\r\n"
                             + "('Coop. CREA: Socio(a) ' || (UPPER(c.NOMBRES)||' '||UPPER(c.APELLIDO_PATERNO)||' '||UPPER(d.RAZON_SOCIAL)) || ' le informamos que su tarjeta vencio el ' || a.TTC_FECHA_VEN || ', por ' || a.TTC_MONTO_MENSUAL || '. Agradecemos su pago.') as formula\r\n"
                             + "FROM MORA_TC_NOTI a\r\n"
                             + "LEFT JOIN VIMACOOP.PERS_PERSONAS b\r\n"
                             + "ON a.ttc_identificacion=b.NUMERO_IDENTIFICACION\r\n"
                             + "LEFT JOIN VIMACOOP.PERS_PERSONAS_NATURALES c\r\n"
                             + "ON b.CODIGO_PERSONA=c.CODIGO_PERSONA\r\n"
                             + "LEFT JOIN VIMACOOP.PERS_PERSONAS_NO_NATURALES d\r\n"
                             + "ON b.CODIGO_PERSONA=d.CODIGO_PERSONA\r\n"
                             + "LEFT JOIN celulares e\r\n"
                             + "ON b.CODIGO_PERSONA=e.codigo_persona\r\n"
                             + "LEFT JOIN correos f\r\n"
                             + "ON b.CODIGO_PERSONA=f.codigo_persona\r\n"
                             + "WHERE a.TTC_DIAS BETWEEN 15 and 24 and\r\n"
                             + "a.TTC_TIPO='PR'");
             ResultSet rs = ps.executeQuery()) {
            System.out.println(rs);
            while (rs.next()) {
                smsEnvio modelosms = new smsEnvio();
                modelosms.setCelular(rs.getString("CELULAR"));
                modelosms.setFecha(rs.getDate("FECHA_VENCIMIENTO"));
                modelosms.setNumero_credito(0);
                modelosms.setTexto(rs.getString("FORMULA"));
                modelosms.setCodigoSocio(rs.getInt("CODIGO_PERSONA"));
                modelosms.setMonto(rs.getBigDecimal("CUOTA_TOTAL"));
                modelosms.setRefinanciado("");
                resp.add(modelosms);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return resp;
    }

    public List<smsEnvio> getTC_5_14_Ven() {
        StringBuilder sb = new StringBuilder();
        List<smsEnvio> resp = new ArrayList<>();

        try (Connection connection = dataSource.getConnection();
             PreparedStatement ps =
                     connection.prepareStatement("WITH FECHA_TC_NOTI AS (\r\n"
                             + "        SELECT TRUNC(MAX(ttc_fecha_reg)) FECHA_MAX\r\n"
                             + "        from COOPCREA.T_TC_NOTI_MASI_O\r\n"
                             + "),MORA_TC_NOTI AS (\r\n"
                             + "        select\r\n"
                             + "          ttc_identificacion\r\n"
                             + "        , ttc_tipo\r\n"
                             + "        , ttc_monto_total\r\n"
                             + "        , ttc_monto\r\n"
                             + "        , TTC_MONTO_MENSUAL\r\n"
                             + "        , TTC_DIAS\r\n"
                             + "        , TTC_FCHPROCESO\r\n"
                             + "        , ttc_fecha_ven\r\n"
                             + "        , ttc_cod_err\r\n"
                             + "        , TTC_PAGOS_PENDIENTES\r\n"
                             + "        , TTC_TARJETA\r\n"
                             + "        , (case when trunc(TTC_FCHPROCESO) > trunc(ttc_fecha_ven) then 'S' ELSE 'N' end) ES_VENCIDO\r\n"
                             + "        from COOPCREA.T_TC_NOTI_MASI_O\r\n"
                             + "        where (enviado='N' OR enviado is null)\r\n"
                             + "        AND trunc(ttc_fecha_reg) = (SELECT FECHA_MAX FROM FECHA_TC_NOTI)\r\n"
                             + "        and trunc(TTC_FCHPROCESO) = trunc(sysdate) \r\n"
                             + "), celulares AS (\r\n"
                             + "SELECT \r\n"
                             + "codigo_persona,\r\n"
                             + "numero\r\n"
                             + "FROM VIMACOOP.PERS_TELEFONOS_MOVIL\r\n"
                             + "WHERE principal='1'\r\n"
                             + "), correos AS (\r\n"
                             + "SELECT \r\n"
                             + "codigo_persona,\r\n"
                             + "CORREO_ELECTRONICO\r\n"
                             + "FROM VIMACOOP.pers_correos_electronicos \r\n"
                             + "WHERE principal='1'\r\n"
                             + ")\r\n"
                             + "SELECT \r\n"
                             + "a.TTC_DIAS AS dias_mora,\r\n"
                             + "a.ttc_monto AS pago_minimo,\r\n"
                             + "a.TTC_MONTO_MENSUAL AS cuota_total,\r\n"
                             + "a.ttc_monto_total AS deuda_total,\r\n"
                             + "a.TTC_FECHA_VEN AS fecha_vencimiento,\r\n"
                             + "e.numero AS celular,\r\n"
                             + "f.CORREO_ELECTRONICO AS correo,\r\n"
                             + "TTC_TARJETA,\r\n"
                             + "b.codigo_persona,\r\n"
                             + "('Coop. CREA: Socio(a) ' || (UPPER(c.NOMBRES)||' '||UPPER(c.APELLIDO_PATERNO)||' '||UPPER(d.RAZON_SOCIAL)) || ' le informamos que su tarjeta vencio el ' || a.TTC_FECHA_VEN || ', por ' || a.TTC_MONTO_MENSUAL || '. Agradecemos su pago.') as formula\r\n"
                             + "FROM MORA_TC_NOTI a\r\n"
                             + "LEFT JOIN VIMACOOP.PERS_PERSONAS b\r\n"
                             + "ON a.ttc_identificacion=b.NUMERO_IDENTIFICACION\r\n"
                             + "LEFT JOIN VIMACOOP.PERS_PERSONAS_NATURALES c\r\n"
                             + "ON b.CODIGO_PERSONA=c.CODIGO_PERSONA\r\n"
                             + "LEFT JOIN VIMACOOP.PERS_PERSONAS_NO_NATURALES d\r\n"
                             + "ON b.CODIGO_PERSONA=d.CODIGO_PERSONA\r\n"
                             + "LEFT JOIN celulares e\r\n"
                             + "ON b.CODIGO_PERSONA=e.codigo_persona\r\n"
                             + "LEFT JOIN correos f\r\n"
                             + "ON b.CODIGO_PERSONA=f.codigo_persona\r\n"
                             + "WHERE a.TTC_DIAS BETWEEN 5 and 14 and\r\n"
                             + "a.TTC_TIPO='PR'");
             ResultSet rs = ps.executeQuery()) {
            System.out.println(rs);
            while (rs.next()) {
                smsEnvio modelosms = new smsEnvio();
                modelosms.setCelular(rs.getString("CELULAR"));
                modelosms.setFecha(rs.getDate("FECHA_VENCIMIENTO"));
                modelosms.setNumero_credito(0);
                modelosms.setTexto(rs.getString("FORMULA"));
                modelosms.setCodigoSocio(rs.getInt("CODIGO_PERSONA"));
                modelosms.setMonto(rs.getBigDecimal("CUOTA_TOTAL"));
                modelosms.setRefinanciado("");
                resp.add(modelosms);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return resp;
    }

    public List<datosEmailContacto> getTCMail25Ven() {
        StringBuilder sb = new StringBuilder();
        List<datosEmailContacto> resp = new ArrayList<>();

        try (Connection connection = dataSource.getConnection();
             PreparedStatement ps =
                     connection.prepareStatement("WITH FECHA_TC_NOTI AS (\r\n"
                             + "        SELECT TRUNC(MAX(ttc_fecha_reg)) FECHA_MAX\r\n"
                             + "        from COOPCREA.T_TC_NOTI_MASI_O\r\n"
                             + "),MORA_TC_NOTI AS (\r\n"
                             + "        select\r\n"
                             + "          ttc_identificacion\r\n"
                             + "        , ttc_tipo\r\n"
                             + "        , ttc_monto_total\r\n"
                             + "        , ttc_monto\r\n"
                             + "        , TTC_MONTO_MENSUAL\r\n"
                             + "        , TTC_DIAS\r\n"
                             + "        , TTC_FCHPROCESO\r\n"
                             + "        , ttc_fecha_ven\r\n"
                             + "        , ttc_cod_err\r\n"
                             + "        , TTC_PAGOS_PENDIENTES\r\n"
                             + "        , TTC_TARJETA\r\n"
                             + "        , (case when trunc(TTC_FCHPROCESO) > trunc(ttc_fecha_ven) then 'S' ELSE 'N' end) ES_VENCIDO\r\n"
                             + "        from COOPCREA.T_TC_NOTI_MASI_O\r\n"
                             + "        where (enviado='N' OR enviado is null)\r\n"
                             + "        AND trunc(ttc_fecha_reg) = (SELECT FECHA_MAX FROM FECHA_TC_NOTI)\r\n"
                             + "        and trunc(TTC_FCHPROCESO) = trunc(sysdate) \r\n"
                             + "), celulares AS (\r\n"
                             + "SELECT \r\n"
                             + "codigo_persona,\r\n"
                             + "numero\r\n"
                             + "FROM VIMACOOP.PERS_TELEFONOS_MOVIL\r\n"
                             + "WHERE principal='1'\r\n"
                             + "), correos AS (\r\n"
                             + "SELECT \r\n"
                             + "codigo_persona,\r\n"
                             + "CORREO_ELECTRONICO\r\n"
                             + "FROM VIMACOOP.pers_correos_electronicos \r\n"
                             + "WHERE principal='1'\r\n"
                             + ")\r\n"
                             + "SELECT \r\n"
                             + "a.TTC_DIAS AS dias_mora,\r\n"
                             + "a.ttc_monto AS pago_minimo,\r\n"
                             + "a.TTC_MONTO_MENSUAL AS cuota_total,\r\n"
                             + "a.ttc_monto_total AS deuda_total,\r\n"
                             + "a.TTC_FECHA_VEN AS fecha_vencimiento,\r\n"
                             + "e.numero AS celular,\r\n"
                             + "f.CORREO_ELECTRONICO AS correo,\r\n"
                             + "TTC_TARJETA,\r\n"
                             + "b.codigo_persona,\r\n"
                             + "(UPPER(c.NOMBRES)||' '||UPPER(c.APELLIDO_PATERNO)||' '||UPPER(d.RAZON_SOCIAL))  as nombres\r\n"
                             + "FROM MORA_TC_NOTI a\r\n"
                             + "LEFT JOIN VIMACOOP.PERS_PERSONAS b\r\n"
                             + "ON a.ttc_identificacion=b.NUMERO_IDENTIFICACION\r\n"
                             + "LEFT JOIN VIMACOOP.PERS_PERSONAS_NATURALES c\r\n"
                             + "ON b.CODIGO_PERSONA=c.CODIGO_PERSONA\r\n"
                             + "LEFT JOIN VIMACOOP.PERS_PERSONAS_NO_NATURALES d\r\n"
                             + "ON b.CODIGO_PERSONA=d.CODIGO_PERSONA\r\n"
                             + "LEFT JOIN celulares e\r\n"
                             + "ON b.CODIGO_PERSONA=e.codigo_persona\r\n"
                             + "LEFT JOIN correos f\r\n"
                             + "ON b.CODIGO_PERSONA=f.codigo_persona\r\n"
                             + "WHERE a.TTC_DIAS >= 25 and\r\n"
                             + "a.TTC_TIPO='PR'");
             ResultSet rs = ps.executeQuery()) {
            System.out.println(rs);
            while (rs.next()) {
                datosEmailContacto datosMail = new datosEmailContacto();
                datosMail.setDireccionCorreo(rs.getString("CORREO"));
                datosMail.setFechaPago(rs.getDate("FECHA_VENCIMIENTO"));

                datosMail.setTotal(rs.getBigDecimal("CUOTA_TOTAL"));
                datosMail.setNombres(rs.getString("NOMBRES"));
                //datosMail.setNumeroCredito(rs.getInt("NUMERO_CREDITO"));
                datosMail.setNumeroCelular(rs.getString("CELULAR"));
                datosMail.setCodigoSocio(rs.getInt("CODIGO_PERSONA"));
                datosMail.setRefinanciado("");
                resp.add(datosMail);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return resp;
    }

    public List<datosEmailContacto> getTCMail_15_24_Ven() {
        StringBuilder sb = new StringBuilder();
        List<datosEmailContacto> resp = new ArrayList<>();

        try (Connection connection = dataSource.getConnection();
             PreparedStatement ps =
                     connection.prepareStatement("WITH FECHA_TC_NOTI AS (\r\n"
                             + "        SELECT TRUNC(MAX(ttc_fecha_reg)) FECHA_MAX\r\n"
                             + "        from COOPCREA.T_TC_NOTI_MASI_O\r\n"
                             + "),MORA_TC_NOTI AS (\r\n"
                             + "        select\r\n"
                             + "          ttc_identificacion\r\n"
                             + "        , ttc_tipo\r\n"
                             + "        , ttc_monto_total\r\n"
                             + "        , ttc_monto\r\n"
                             + "        , TTC_MONTO_MENSUAL\r\n"
                             + "        , TTC_DIAS\r\n"
                             + "        , TTC_FCHPROCESO\r\n"
                             + "        , ttc_fecha_ven\r\n"
                             + "        , ttc_cod_err\r\n"
                             + "        , TTC_PAGOS_PENDIENTES\r\n"
                             + "        , TTC_TARJETA\r\n"
                             + "        , (case when trunc(TTC_FCHPROCESO) > trunc(ttc_fecha_ven) then 'S' ELSE 'N' end) ES_VENCIDO\r\n"
                             + "        from COOPCREA.T_TC_NOTI_MASI_O\r\n"
                             + "        where (enviado='N' OR enviado is null)\r\n"
                             + "        AND trunc(ttc_fecha_reg) = (SELECT FECHA_MAX FROM FECHA_TC_NOTI)\r\n"
                             + "        and trunc(TTC_FCHPROCESO) = trunc(sysdate) \r\n"
                             + "), celulares AS (\r\n"
                             + "SELECT \r\n"
                             + "codigo_persona,\r\n"
                             + "numero\r\n"
                             + "FROM VIMACOOP.PERS_TELEFONOS_MOVIL\r\n"
                             + "WHERE principal='1'\r\n"
                             + "), correos AS (\r\n"
                             + "SELECT \r\n"
                             + "codigo_persona,\r\n"
                             + "CORREO_ELECTRONICO\r\n"
                             + "FROM VIMACOOP.pers_correos_electronicos \r\n"
                             + "WHERE principal='1'\r\n"
                             + ")\r\n"
                             + "SELECT \r\n"
                             + "a.TTC_DIAS AS dias_mora,\r\n"
                             + "a.ttc_monto AS pago_minimo,\r\n"
                             + "a.TTC_MONTO_MENSUAL AS cuota_total,\r\n"
                             + "a.ttc_monto_total AS deuda_total,\r\n"
                             + "a.TTC_FECHA_VEN AS fecha_vencimiento,\r\n"
                             + "e.numero AS celular,\r\n"
                             + "f.CORREO_ELECTRONICO AS correo,\r\n"
                             + "TTC_TARJETA,\r\n"
                             + "b.codigo_persona,\r\n"
                             + "(UPPER(c.NOMBRES)||' '||UPPER(c.APELLIDO_PATERNO)||' '||UPPER(d.RAZON_SOCIAL))  as nombres\r\n"
                             + "FROM MORA_TC_NOTI a\r\n"
                             + "LEFT JOIN VIMACOOP.PERS_PERSONAS b\r\n"
                             + "ON a.ttc_identificacion=b.NUMERO_IDENTIFICACION\r\n"
                             + "LEFT JOIN VIMACOOP.PERS_PERSONAS_NATURALES c\r\n"
                             + "ON b.CODIGO_PERSONA=c.CODIGO_PERSONA\r\n"
                             + "LEFT JOIN VIMACOOP.PERS_PERSONAS_NO_NATURALES d\r\n"
                             + "ON b.CODIGO_PERSONA=d.CODIGO_PERSONA\r\n"
                             + "LEFT JOIN celulares e\r\n"
                             + "ON b.CODIGO_PERSONA=e.codigo_persona\r\n"
                             + "LEFT JOIN correos f\r\n"
                             + "ON b.CODIGO_PERSONA=f.codigo_persona\r\n"
                             + "WHERE a.TTC_DIAS BETWEEN 15 and 24 and\r\n"
                             + "a.TTC_TIPO='PR'");
             ResultSet rs = ps.executeQuery()) {
            System.out.println(rs);
            while (rs.next()) {
                datosEmailContacto datosMail = new datosEmailContacto();
                datosMail.setDireccionCorreo(rs.getString("CORREO"));
                datosMail.setFechaPago(rs.getDate("FECHA_VENCIMIENTO"));
                datosMail.setTotal(rs.getBigDecimal("CUOTA_TOTAL"));
                datosMail.setNombres(rs.getString("NOMBRES"));
                //datosMail.setNumeroCredito(rs.getInt("NUMERO_CREDITO"));
                datosMail.setNumeroCelular(rs.getString("CELULAR"));
                datosMail.setCodigoSocio(rs.getInt("CODIGO_PERSONA"));
                datosMail.setRefinanciado("");
                resp.add(datosMail);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return resp;
    }

    public List<datosEmailContacto> getTCMail_5_14_Ven() {
        StringBuilder sb = new StringBuilder();
        List<datosEmailContacto> resp = new ArrayList<>();

        try (Connection connection = dataSource.getConnection();
             PreparedStatement ps =
                     connection.prepareStatement("WITH FECHA_TC_NOTI AS (\r\n"
                             + "        SELECT TRUNC(MAX(ttc_fecha_reg)) FECHA_MAX\r\n"
                             + "        from COOPCREA.T_TC_NOTI_MASI_O\r\n"
                             + "),MORA_TC_NOTI AS (\r\n"
                             + "        select\r\n"
                             + "          ttc_identificacion\r\n"
                             + "        , ttc_tipo\r\n"
                             + "        , ttc_monto_total\r\n"
                             + "        , ttc_monto\r\n"
                             + "        , TTC_MONTO_MENSUAL\r\n"
                             + "        , TTC_DIAS\r\n"
                             + "        , TTC_FCHPROCESO\r\n"
                             + "        , ttc_fecha_ven\r\n"
                             + "        , ttc_cod_err\r\n"
                             + "        , TTC_PAGOS_PENDIENTES\r\n"
                             + "        , TTC_TARJETA\r\n"
                             + "        , (case when trunc(TTC_FCHPROCESO) > trunc(ttc_fecha_ven) then 'S' ELSE 'N' end) ES_VENCIDO\r\n"
                             + "        from COOPCREA.T_TC_NOTI_MASI_O\r\n"
                             + "        where (enviado='N' OR enviado is null)\r\n"
                             + "        AND trunc(ttc_fecha_reg) = (SELECT FECHA_MAX FROM FECHA_TC_NOTI)\r\n"
                             + "        and trunc(TTC_FCHPROCESO) = trunc(sysdate) \r\n"
                             + "), celulares AS (\r\n"
                             + "SELECT \r\n"
                             + "codigo_persona,\r\n"
                             + "numero\r\n"
                             + "FROM VIMACOOP.PERS_TELEFONOS_MOVIL\r\n"
                             + "WHERE principal='1'\r\n"
                             + "), correos AS (\r\n"
                             + "SELECT \r\n"
                             + "codigo_persona,\r\n"
                             + "CORREO_ELECTRONICO\r\n"
                             + "FROM VIMACOOP.pers_correos_electronicos \r\n"
                             + "WHERE principal='1'\r\n"
                             + ")\r\n"
                             + "SELECT \r\n"
                             + "a.TTC_DIAS AS dias_mora,\r\n"
                             + "a.ttc_monto AS pago_minimo,\r\n"
                             + "a.TTC_MONTO_MENSUAL AS cuota_total,\r\n"
                             + "a.ttc_monto_total AS deuda_total,\r\n"
                             + "a.TTC_FECHA_VEN AS fecha_vencimiento,\r\n"
                             + "e.numero AS celular,\r\n"
                             + "f.CORREO_ELECTRONICO AS correo,\r\n"
                             + "TTC_TARJETA,\r\n"
                             + "b.codigo_persona,\r\n"
                             + "(UPPER(c.NOMBRES)||' '||UPPER(c.APELLIDO_PATERNO)||' '||UPPER(d.RAZON_SOCIAL))  as nombres\r\n"
                             + "FROM MORA_TC_NOTI a\r\n"
                             + "LEFT JOIN VIMACOOP.PERS_PERSONAS b\r\n"
                             + "ON a.ttc_identificacion=b.NUMERO_IDENTIFICACION\r\n"
                             + "LEFT JOIN VIMACOOP.PERS_PERSONAS_NATURALES c\r\n"
                             + "ON b.CODIGO_PERSONA=c.CODIGO_PERSONA\r\n"
                             + "LEFT JOIN VIMACOOP.PERS_PERSONAS_NO_NATURALES d\r\n"
                             + "ON b.CODIGO_PERSONA=d.CODIGO_PERSONA\r\n"
                             + "LEFT JOIN celulares e\r\n"
                             + "ON b.CODIGO_PERSONA=e.codigo_persona\r\n"
                             + "LEFT JOIN correos f\r\n"
                             + "ON b.CODIGO_PERSONA=f.codigo_persona\r\n"
                             + "WHERE a.TTC_DIAS BETWEEN 5 and 14 and\r\n"
                             + "a.TTC_TIPO='PR'");
             ResultSet rs = ps.executeQuery()) {
            System.out.println(rs);
            while (rs.next()) {
                datosEmailContacto datosMail = new datosEmailContacto();
                datosMail.setDireccionCorreo(rs.getString("CORREO"));
                datosMail.setFechaPago(rs.getDate("FECHA_VENCIMIENTO"));
                datosMail.setTotal(rs.getBigDecimal("CUOTA_TOTAL"));
                datosMail.setNombres(rs.getString("NOMBRES"));
                //datosMail.setNumeroCredito(rs.getInt("NUMERO_CREDITO"));
                datosMail.setNumeroCelular(rs.getString("CELULAR"));
                datosMail.setCodigoSocio(rs.getInt("CODIGO_PERSONA"));
                datosMail.setRefinanciado("");
                resp.add(datosMail);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return resp;
    }
    ////////////////////////////////////////////////////////////////////////////////////////////////////////////////


    public List<JSONObject> getTCPinExpiration(String fecha) {
        StringBuilder sb = new StringBuilder();
        List<JSONObject> resp = new ArrayList<>();


        try (Connection connection = dataSource.getConnection();
             PreparedStatement ps =
                     connection.prepareStatement(" SELECT TNM.* \n" +
                             ", PC.CORREO_ELECTRONICO  \n " +
                             ", PTM.NUMERO " +
                             "FROM COOPCREA.T_TC_NOTI_MASI_O TNM\n" +
                             "INNER JOIN VIMACOOP.PERS_PERSONAS P ON P.NUMERO_IDENTIFICACION =TNM.TTC_IDENTIFICACION \n" +
                             "INNER JOIN VIMACOOP.PERS_CORREOS_ELECTRONICOS PC ON PC.CODIGO_PERSONA =P.CODIGO_PERSONA \n " +
                             "INNER JOIN VIMACOOP.PERS_TELEFONOS_MOVIL PTM ON PTM.CODIGO_PERSONA =P.CODIGO_PERSONA \n" +
                             "WHERE TNM.TTC_TIPO='PC' AND TNM.ENVIADO <> 'S' \n" +
                             "AND TRUNC(TNM.TTC_FCHPROCESO)=TRUNC(to_date('" + fecha + "','yyyy-MM-dd')) \n " +
                             "AND PTM.PRINCIPAL ='1' \n" +
                             "ORDER BY TNM.TTC_FECHA_REG DESC");
             ResultSet rs = ps.executeQuery()) {
            System.out.println(rs);
            while (rs.next()) {
                JSONObject json = new JSONObject();
                json.put("TTC_IDENTIFICACION", rs.getString("TTC_IDENTIFICACION"));
                json.put("TTC_NOMBRECLIENTE", rs.getString("TTC_NOMBRECLIENTE"));
                json.put("CORREO_ELECTRONICO", rs.getString("CORREO_ELECTRONICO"));
                json.put("TTC_ID", rs.getString("TTC_ID"));
                json.put("TTC_CUENTA", rs.getString("TTC_CUENTA"));
                json.put("TTC_TARJETA", rs.getString("TTC_TARJETA"));
                json.put("NUMERO", rs.getString("NUMERO"));
                resp.add(json);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return resp;
    }


    @Transactional
    public boolean updateTCPinExpiration(Integer id, Integer cuenta, String tarjeta, String identificacion, String fecha, String estado, String observacion) {

        try {

            String sql = " UPDATE COOPCREA.T_TC_NOTI_MASI_O TNM\n" +
                    "SET  TNM.ENVIADO='" + estado + "', TNM.FECHA_ACTUALIZA= SYSDATE , TNM.TTC_OBSERVACIONES='" + observacion + "'\n" +
                    "WHERE TNM.TTC_ID=" + id + " AND TNM.TTC_CUENTA=" + cuenta + " AND TNM.TTC_TARJETA='" + tarjeta + "' AND TNM.TTC_TIPO='PC' \n" +
                    "AND TNM.TTC_IDENTIFICACION='" + identificacion + "' AND TRUNC(TNM.TTC_FCHPROCESO)=TRUNC(to_date('" + fecha + "','yyyy-MM-dd'))";
            LOG.info(sql);
            int rowsAffected = em.createNativeQuery(sql).executeUpdate();
            LOG.info(rowsAffected);
            return true;

        } catch (Exception e) {
            LOG.info(e.getMessage());
            //e.printStackTrace();
            return false;
        }

    }


    @Transactional
    public int getCodigoPersona(String identifiacion) {
        try {
            LOG.info("CEDULA");
            LOG.info(identifiacion);
            String sql = "SELECT CODIGO_PERSONA FROM VIMACOOP.PERS_PERSONAS WHERE NUMERO_IDENTIFICACION = " + "'" + identifiacion.trim() + "'";
            Object result = em.createNativeQuery(sql).getSingleResult();
            LOG.info("RESULTADO CODIGO PERSONA");
            LOG.info(result);
            // Convierte el resultado a int
            int codigoPersona = ((Number) result).intValue();
            return codigoPersona;
        } catch (Exception e) {
            LOG.info(e.getMessage());
            //e.printStackTrace();
            return 0;
        }

    }

    @Transactional
    public List<Object[]> getTc_noti_masi(String tipoNotificacion) {
        try {
            LOG.info("TIPO NOTIFICACION");
            LOG.info(tipoNotificacion);
            String sql = "SELECT \n" +
                    "    ttc_identificacion, \n" +
                    "    ttc_tipo, \n" +
                    "    ttc_tipo_IDENTIFICACION, \n" +
                    "    TTC_NOMBRECLIENTE, \n" +
                    "    TO_CHAR(t1.ttc_monto_total, 'FM9999999990.00') AS ttc_monto_total, \n" +
                    "    TO_CHAR(t1.ttc_monto, 'FM9999999990.00') AS ttc_monto, \n" +
                    "    TTC_DIAS, \n" +
                    "    TTC_FCHPROCESO, \n" +
                    "    TO_CHAR(ttc_fecha_ven, 'dd/MM/yyyy') AS ttc_fecha_ven, \n" +
                    "    ttc_cod_err,\n" +
                    "    CASE \n" +
                    "        WHEN TRUNC(TTC_FCHPROCESO) > TRUNC(ttc_fecha_ven) THEN 'S' \n" +
                    "        ELSE 'N' \n" +
                    "    END AS ES_VENCIDO, \n" +
                    "    TO_CHAR(t1.ttc_monto_mensual, 'FM9999999990.00') AS ttc_monto_mensual,\n" +
                    "    pce.CORREO_ELECTRONICO,\n" +
                    "    ptm.NUMERO, \n" +
                    "    ptm.CODIGO_PERSONA, \n" +
                    "    t1.TTC_TARJETA \n" +
                    "FROM \n" +
                    "    COOPCREA.T_TC_NOTI_MASI_O t1\n" +
                    "INNER JOIN \n" +
                    "\t VIMACOOP.PERS_PERSONAS pp ON pp.NUMERO_IDENTIFICACION =t1.TTC_IDENTIFICACION \n" +
                    "INNER JOIN \n" +
                    "\t VIMACOOP.PERS_CORREOS_ELECTRONICOS pce ON pce.CODIGO_PERSONA  =pp.CODIGO_PERSONA \n" +
                    "INNER JOIN \n" +
                    "\t VIMACOOP.PERS_TELEFONOS_MOVIL ptm ON ptm.CODIGO_PERSONA  =pp.CODIGO_PERSONA \n" +
                    "WHERE \n" +
                    "    (enviado = 'N' OR enviado IS NULL)\n" +
                    "    AND TRUNC(ttc_fecha_reg) BETWEEN (\n" +
                    "        SELECT TRUNC(LAST_DAY(SYSDATE), 'MM') FROM DUAL\n" +
                    "    ) AND (\n" +
                    "        SELECT TRUNC(LAST_DAY(SYSDATE)) FROM DUAL\n" +
                    "    )\n" +
                    "    AND TRUNC(TTC_FCHPROCESO) = TRUNC(SYSDATE)\n" +
                    "    AND TTC_TIPO = " + "'" + tipoNotificacion + "'" +
                    "    AND pce.PRINCIPAL ='1' " + 
                    "    AND ptm.PRINCIPAL ='1' " + 
                    "    AND ptm.ESTADO='1' ";
            List<Object[]> results = em.createNativeQuery(sql).getResultList();
//            if(results==null){
//                results = new ArrayList<>();
//            }
            //LOG.info("RESULTADO");
            LOG.info(results.size());
            // Convierte el resultado a int

            return results;
        } catch (Exception e) {
            LOG.info(e.getMessage());
            //e.printStackTrace();
            return null;
        }

    }

    @Transactional
    public Object getDateTC() {
        try {
            LOG.info("FECHA");
            String sql = "select to_char(sysdate, 'dd') dia,to_char(sysdate, 'mm') mes,to_char(sysdate, 'yyyy') anio from dual";
            Object result = em.createNativeQuery(sql).getSingleResult();
            return result;
        } catch (Exception e) {
            LOG.info(e.getMessage());
            //e.printStackTrace();
            return null;
        }

    }

    @Transactional
    public List<tc_ciclo_de_facturacion> getTc_ciclo_de_facturacion() {
        try {
            String sql = "SELECT * FROM COOPCREA.Tc_ciclo_facturacion WHERE SYSDATE > Tcic_FechaCorte+1 ORDER BY Tcic_FechaCorte DESC FETCH FIRST 1 ROW ONLY";
            List<tc_ciclo_de_facturacion> ListResponse = em.createNativeQuery(sql, tc_ciclo_de_facturacion.class).getResultList();
            return ListResponse;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    @Transactional
    public  int  saveTcNotificacionesPrevMora(TcNotificacionesPrevMora data) {
        LOG.info("GUARDAR NOTIFICACIONES PREV MORA");
        try {
            em.persist(data);

            return 1;

        } catch (Exception e) {
            //e.printStackTrace();
            return 0;
        }

    }

    public String getTcMask(String tarjeta) {
        StringBuilder sb = new StringBuilder();
        // List<JSONObject> resp=new ArrayList<>();
        String existe;
        try (Connection connection = dataSource.getConnection();
             PreparedStatement ps =
                     connection.prepareStatement(" select\n" +
                             "* from(\n" +
                             "select \n" +
                             "    TARJETAREAL_MASK\n" +
                             "from coopcrea.tc_maestro_tarjetas_credito\n" +
                             "where ta_tarjeta = '" + tarjeta + "'" +
                             "order by to_date(fechaproceso, 'YYYYMMDD') desc\n" +
                             ") a\n" +
                             "where rownum = 1");
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                existe = rs.getString("TARJETAREAL_MASK");
                return existe;
            }

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return null;
    }
    
    /////////////////////////	METODOS PARA NOTIFICACIONES DE CREDITO PREVENTIVO Y VENCIDO	/////////////////////////	
    /////////////////////////	BERNARDO CUZCO												/////////////////////////	
    /////////////////////////	FECHA: VIERNES 04 DE OCTUBRE 2024							/////////////////////////		
    //////////////////////////////////////////////////	/////////////////////////	/////////////////////////
    
    ///////////////////////		JPA QUARKUS			//////////////////////////////////
    @Retry(maxRetries = 3, delay = 2000) // Reintenta 3 veces con 2s de espera    
    @Transactional
    public List<TParametrizaNotificacionCartera> getDataNivelRiesgoCredito(String canal, String tipoRiesgo, String mensajeAbierto) {
    	List<TParametrizaNotificacionCartera> listaResultados = null;
    	String sql = "select nr.nivel_riesgo, nr.tipo_riesgo, nr.numero_dias, nr.descripcion_mensaje_sms_mail \r\n"
    			+"from coopcrea.t_parametriza_notificacion_cartera nr \r\n"
    			+"where nr.estado='ACT' and nr.canal = ? and nr.tipo_riesgo=? and nr.mensaje_abierto= ? \r\n"
    			+"order by nr.ID_NOTIFICA ";
    	
    	String finalQuery = sql.replaceFirst("\\?", "'" + canal + "'")
                .replaceFirst("\\?", "'" + tipoRiesgo + "'")
                .replaceFirst("\\?", "'" + mensajeAbierto + "'");
        
        Log.info("*** Ejecutando getDataNivelRiesgoCredito EMAIL*****: \n"+finalQuery);
        try {
	        Query query = em.createNativeQuery(sql);
	        query.setParameter(1, canal);
	        query.setParameter(2, tipoRiesgo);
	        query.setParameter(3, mensajeAbierto);
	        
	        @SuppressWarnings("unchecked")
	        List<Object[]> resultados = query.getResultList();

	        return resultados.stream()
	            .map(obj -> {
	            	TParametrizaNotificacionCartera notificacion = new TParametrizaNotificacionCartera();
	                
	            	notificacion.setNivelRiesgo(obj[0]!=null ? obj[0].toString():"");
	            	notificacion.setTipoRiesgo(obj[1]!=null ? obj[1].toString():"");
	            	notificacion.setNumeroDias(new BigDecimal(obj[2].toString()));
	            	notificacion.setDescripcionMensajeSmsMail(obj[3]!=null ? obj[3].toString():"");
	            	
	                return notificacion;
	                
	            })
	            .collect(Collectors.toList());
	        
		    } catch (Exception e) {
		        Log.error("Error en getDataNivelRiesgoCredito: ", e);
		    }
        return listaResultados;        
    }
    
    @Retry(maxRetries = 3, delay = 2000) // Reintenta 3 veces con 2s de espera
    @Transactional
    public int getFinFeriado(String fecha) {
        Log.info("**** INGRESA CONSULTA FIN DE FERIADO getFinFeriado ***");

        String sql = "SELECT COUNT(*) FROM mdt_pagoservicios.MDT_FIN_SEMANA_FERIADOS WHERE trunc(fecha) = TO_DATE(:fecha, 'YYYY-MM-DD')";

        int existe = 0;
        try {
            Query query = em.createNativeQuery(sql);
            query.setParameter("fecha", fecha);            

            Object result = query.getSingleResult();
            if (result != null) {
                existe = ((Number) result).intValue();
            }

        } catch (Exception e) {
            Log.error("Error en getFinFeriado: ", e);
        }
        return existe;
    }

    @Retry(maxRetries = 3, delay = 2000) // Reintenta 3 veces con 2s de espera
    @Transactional
    public List<TEnvioNotificaCreditoSmsEmail> getDataCreditoPreventivos(String fecha, String nivelRiesgo, String diasPrev, String textoEnvio,
    														  String canalEnvio, String tipoNotificacion) {
    	
    	List<TEnvioNotificaCreditoSmsEmail> lstEnvioNotifica = new ArrayList<>();
    	String sql = "SELECT DISTINCT cc.codigo_socio,A.NUMERO_CREDITO, A.TOTAL, SYSDATE AS FECHA_ACTUAL, cc.codigo_sucursal, \r\n"
    			+ "PP.NUMERO_IDENTIFICACION, CASE WHEN PP.CODIGO_TIPO_PERSONA=1 THEN PPN.APELLIDO_PATERNO||' '||PPN.APELLIDO_MATERNO||' '||PPN.NOMBRES ELSE PPNN.RAZON_SOCIAL END AS NOMBRES, \r\n"
    			+ "(select nvl((select tlfm.numero \r\n"
    			+ "            from  VIMACOOP.Pers_Telefonos_Movil tlfm \r\n"
    			+ "            where codigo_persona     =  p.codigo_persona \r\n"
    			+ "            and tlfm.numero_registro = ( select max(numero_registro) \r\n"
    			+ "                                        from VIMACOOP.Pers_Telefonos_Movil \r\n"
    			+ "                                        where codigo_persona = p.codigo_persona and PRINCIPAL = 1 AND ESTADO = 1)),'9999999999') \r\n"
    			+ "    from  VIMACOOP.pers_personas p \r\n"
    			+ "    left join VIMACOOP.Pers_Personas_Naturales pn on pn.codigo_persona = p.codigo_persona \r\n"
    			+ "    left join VIMACOOP.Pers_Personas_no_Naturales pnn on pnn.codigo_persona = p.codigo_persona \r\n"
    			+ " where p.codigo_persona = cc.codigo_socio) AS CELULAR_SOCIO, \r\n"
    			+ "(select nvl(( select correo_electronico \r\n"
    			+ "              from VIMACOOP.pers_correos_electronicos \r\n"
    			+ "              where codigo_persona = p.codigo_persona \r\n"
    			+ "              and numero_registro = (select max(numero_registro) from VIMACOOP.pers_correos_electronicos \r\n"
    			+ "                                     where codigo_persona = p.codigo_persona and PRINCIPAL = 1  AND ESTADO = 1)),'.') as email \r\n"
    			+ "    from  VIMACOOP.pers_personas p \r\n"
    			+ "    left join VIMACOOP.Pers_Personas_Naturales pn on pn.codigo_persona = p.codigo_persona \r\n"
    			+ "    left join VIMACOOP.Pers_Personas_no_Naturales pnn on pnn.codigo_persona = p.codigo_persona \r\n"
    			+ " where p.codigo_persona = cc.codigo_socio) AS EMAIL, \r\n"
    			+ "'0' as diasmoracal, \r\n"
    			+ "A.FECHACUOTA AS FECHA_CUOTA \r\n"    			
    			+ " FROM ( \r\n"
    			+ "SELECT * FROM (\r\n"
    			+ "SELECT DISTINCT cc.NUMERO_CREDITO, cc.CODIGO_SOCIO, TRUNC(ctav.FECFINCAL) as FECHACUOTA,\r\n"
    			+ "CASE \r\n"
    			+ "	WHEN EXISTS (SELECT DISTINCT 1 FROM COOPCREA.CRED_CREDITOS_ALIVIO cca WHERE cc.numero_credito = cca.numero_credito) THEN\r\n"
    			+ "		NVL((SELECT round(nvl(capital_nuevo,0)+nvl(interes_nuevo,0)+nvl(interes_1_nuevo,0)+nvl(Mora_Nuevo,0)+nvl(rubros_nuevo,0)+nvl(gestion_cobro_nuevo,0),2) TOTAL FROM COOPCREA.CRED_TABLA_REPROGRAMA ctr \r\n"
    			+ "				WHERE CTR.NUMERO_CREDITO = CC.NUMERO_CREDITO AND CTR.ORDENCAL = CTAV.ORDENCAL AND ctr.ESTADO = 'I' AND CTR.ESTADO_ACTUAL = 'P'),\r\n"
    			+ "		(SELECT round(TOTALCAL,2) TOTAL FROM COOPCREA.CRED_TABLA_REPROGRAMA ctr WHERE CTR.NUMERO_CREDITO = CC.NUMERO_CREDITO AND CTR.ORDENCAL = CTAV.ORDENCAL AND ctr.ESTADO = 'I' FETCH FIRST 1 ROW ONLY ))\r\n"
    			+ "	WHEN EXISTS (SELECT DISTINCT 1 FROM COOPCREA.CRED_TAB_AMORT_ANT_CAPITAL cca WHERE cc.numero_credito = cca.numero_credito) THEN\r\n"
    			+ "		(SELECT TOTALCAL FROM (\r\n"
    			+ "			SELECT TOTALCAL, ROW_NUMBER() OVER (PARTITION BY CC.NUMERO_CREDITO ORDER BY CC.NUMERO_CREDITO DESC) AS NUMERO_FILA\r\n"
    			+ "				FROM COOPCREA.CRED_TAB_AMORT_ANT_CAPITAL ctr \r\n"
    			+ "				LEFT JOIN  (SELECT NUMERO_CREDITO, MAX(FECHA) AS FECHA FROM COOPCREA.CRED_CABECERA_PAGOS_CREDITO GROUP BY NUMERO_CREDITO) ccpc ON CCPC.NUMERO_CREDITO =  ctr.NUMERO_CREDITO \r\n"
    			+ "				WHERE CTR.NUMERO_CREDITO = CC.NUMERO_CREDITO AND CTR.ORDENCAL = CTAV.ORDENCAL ) WHERE NUMERO_FILA = 1\r\n"
    			+ "		)\r\n"
    			+ "	WHEN EXISTS (SELECT DISTINCT 1 FROM COOPCREA.CRED_TABLA_REPROGRAMA cca WHERE cc.numero_credito = cca.numero_credito AND NUM_ACTUALIZA = 0) THEN\r\n"
    			+ "		(SELECT round(CAPITALCAL +nvl(interes_nuevo,0)+nvl(Mora_Nuevo,0)+nvl(gestion_cobro_nuevo,0)+nvl(ctac.RUBROS ,0),2) TOTAL \r\n"
    			+ "			FROM COOPCREA.CRED_TABLA_REPROGRAMA ctr \r\n"
    			+ "			LEFT JOIN COOPCREA.CRED_TABLA_AMORTIZA_CONTRATADA ctac ON ctac.NUMERO_CREDITO = CTR.NUMERO_CREDITO AND ctac.ORDEN = ctr.ORDENCAL  \r\n"
    			+ "			WHERE CTR.NUMERO_CREDITO = CC.NUMERO_CREDITO AND CTR.ORDENCAL = CTAV.ORDENCAL AND ctr.ESTADO = 'I' )\r\n"
    			+ "	WHEN EXISTS (SELECT DISTINCT 1 FROM COOPCREA.CRED_TABLA_REPROGRAMA cca WHERE cc.numero_credito = cca.numero_credito AND NUM_ACTUALIZA = 1) THEN\r\n"
    			+ "		(SELECT round(nvl(CAPITAL_NUEVO,0)+nvl(INTERES_1_NUEVO,0) + nvl(interes_nuevo,0)+nvl(Mora_Nuevo,0)+nvl(gestion_cobro_nuevo,0)+nvl(ctr.RUBROS_NUEVO ,0),2) TOTAL\r\n"
    			+ "			FROM COOPCREA.CRED_TABLA_REPROGRAMA ctr \r\n"
    			+ "			LEFT JOIN COOPCREA.CRED_TABLA_AMORTIZA_CONTRATADA ctac ON ctac.NUMERO_CREDITO = CTR.NUMERO_CREDITO AND ctac.ORDEN = ctr.ORDENCAL  \r\n"
    			+ "			WHERE CTR.NUMERO_CREDITO = CC.NUMERO_CREDITO AND CTR.ORDENCAL = CTAV.ORDENCAL AND ctr.ESTADO = 'I' )			\r\n"
    			+ "	WHEN EXISTS (SELECT DISTINCT 1 FROM COOPCREA.CRED_TABLA_REPROGRAMA cca WHERE cc.numero_credito = cca.numero_credito AND NUM_ACTUALIZA = 99 AND NVL(TOTALCAL,0) > 0 AND NVL(CAPITAL_NUEVO,0)>0) THEN\r\n"
    			+ "		(SELECT TOTALCAL TOTAL\r\n"
    			+ "			FROM COOPCREA.CRED_TABLA_REPROGRAMA ctr   \r\n"
    			+ "			WHERE CTR.NUMERO_CREDITO = CC.NUMERO_CREDITO AND CTR.ORDENCAL = CTAV.ORDENCAL AND NUM_ACTUALIZA = 99 AND ctr.ESTADO = 'I' )						\r\n"
    			+ "	WHEN EXISTS (SELECT DISTINCT 1 FROM COOPCREA.CRED_TABLA_REPROGRAMA cca WHERE cc.numero_credito = cca.numero_credito AND NUM_ACTUALIZA = 2 AND NVL(CAPITAL_NUEVO,0) > 0) THEN\r\n"
    			+ "		(SELECT round(nvl(CAPITAL_NUEVO,0)+nvl(INTERES_1_NUEVO,0) + nvl(interes_nuevo,0)+nvl(Mora_Nuevo,0)+nvl(gestion_cobro_nuevo,0)+nvl(ctr.RUBROS_NUEVO ,0),2) TOTAL\r\n"
    			+ "			FROM COOPCREA.CRED_TABLA_REPROGRAMA ctr   \r\n"
    			+ "			WHERE CTR.NUMERO_CREDITO = CC.NUMERO_CREDITO AND CTR.ORDENCAL = CTAV.ORDENCAL AND NUM_ACTUALIZA = 2 AND ctr.ESTADO = 'I' AND CTR.ESTADO_ACTUAL = 'P')									\r\n"
    			+ "	ELSE  \r\n"
    			+ "		(SELECT TOTAL FROM COOPCREA.CRED_TABLA_AMORTIZA_CONTRATADA ctr WHERE CTR.NUMERO_CREDITO = CC.NUMERO_CREDITO AND CTR.ORDEN = CTAV.ORDENCAL)\r\n"
    			+ "END AS TOTAL\r\n"
    			+ "FROM COOPCREA.CRED_CREDITOS cc \r\n"
    			+ "LEFT JOIN COOPCREA.CRED_TABLA_AMORTIZA_VARIABLE ctav ON ctav.numero_credito = cc.numero_credito\r\n"
    			+ "WHERE \r\n"
    			+ "cc.ESTADO_CRED  ='L'\r\n"
    			+ "AND TRUNC(ctav.FECFINCAL - ?) = TRUNC(SYSDATE)\r\n"
    			+ "AND ctav.ESTADOCAL = 'P'\r\n"
    			+ "AND  (SELECT sum(DIASMORACAL)  FROM COOPCREA.CRED_TABLA_AMORTIZA_VARIABLE WHERE NUMERO_CREDITO = cc.numero_credito AND ESTADOCAL= 'P' GROUP BY NUMERO_CREDITO) = 0\r\n"
    			+ "AND cc.JUDICIAL != 'S' \r\n"
    			+ ")a WHERE TOTAL != '' OR  TOTAL IS NOT NULL ) A \r\n"
    			+ "left join coopcrea.cred_creditos cc on cc.numero_credito=a.numero_credito \r\n"
    			+ "LEFT JOIN VIMACOOP.PERS_PERSONAS PP ON PP.CODIGO_PERSONA = cc.CODIGO_SOCIO \r\n"
    			+ "LEFT JOIN VIMACOOP.PERS_PERSONAS_NATURALES PPN ON PPN.CODIGO_PERSONA = cc.CODIGO_SOCIO \r\n"
    			+ "LEFT JOIN VIMACOOP.PERS_PERSONAS_NO_NATURALES PPNN ON  PPNN.CODIGO_PERSONA = cc.CODIGO_SOCIO \r\n"
    			+ "LEFT JOIN VIMACOOP.PERS_TELEFONOS_MOVIL PTM ON ptm.codigo_persona = cc.CODIGO_SOCIO \r\n"
    			+ "LEFT JOIN VIMACOOP.PERS_CORREOS_ELECTRONICOS PCE ON PCE.CODIGO_PERSONA = cc.CODIGO_SOCIO \r\n"
    			+ "INNER JOIN ANALISIS.cred_historial_nivel_riesgo r on a.numero_credito = r.numero_credito \r\n"
    			+ "WHERE r.categoria_riesgo= ? AND TRUNC(r.fecha_corte) = (SELECT MAX(TRUNC(FECHA_CORTE)) FROM ANALISIS.cred_historial_nivel_riesgo) \r\n"
    			+ "				AND A.NUMERO_CREDITO NOT IN ( \r\n"
    			+ "				SELECT DISTINCT B.NUMERO_CREDITO \r\n"
    			+ "				FROM COOPCREA.CRED_CREDITOS A \r\n"
    			+ "				LEFT JOIN COOPCREA.CRED_TABLA_AMORTIZA_VARIABLE B ON A.NUMERO_CREDITO = B.NUMERO_CREDITO \r\n"
    			+ "				WHERE \r\n"
    			+ "				A.ESTADO_CRED in ('L') \r\n"
    			+ "				AND B.ESTADOCAL IN ('P') \r\n"
    			+ "				AND B.CODIGO_EMPRESA=1 \r\n"
    			+ "				AND A.JUDICIAL != 'S' \r\n"
    			+ "				AND b.diasmoracal >= 1 )";
    	
    	
    	try {
    		
    		String finalQuery = sql.replaceFirst("\\?", "'" + diasPrev + "'")
                    .replaceFirst("\\?", "'" + nivelRiesgo + "'");
	        
	        Log.info("*** Ejecutando consulta*****: \n"+finalQuery);
	        
	        Query query = em.createNativeQuery(sql);
	        query.setParameter(1, diasPrev);
	        query.setParameter(2, nivelRiesgo);	        
	        
	        @SuppressWarnings("unchecked")
	        List<Object[]> resultados = query.getResultList();

	        return resultados.stream()
	            .map(obj -> {
	                TEnvioNotificaCreditoSmsEmail notificacion = new TEnvioNotificaCreditoSmsEmail();
	                
	                notificacion.setCodigoSocio(new BigDecimal(obj[0].toString()));
	                notificacion.setNumeroCredito(new BigDecimal(obj[1].toString()));
	                notificacion.setValorCuota(new BigDecimal(obj[2].toString()));
	                notificacion.setFechaEnvio((java.util.Date) obj[3]);
	                notificacion.setIdentificacion(obj[5].toString());
	                notificacion.setNombresSocio(obj[6].toString());
	                notificacion.setCelular(obj[7].toString());
	                notificacion.setEmail(obj[8].toString());
	                notificacion.setDiasMora(new BigDecimal(obj[9].toString()));
	                notificacion.setFechaCuota((java.util.Date) obj[10]);
	                notificacion.setCanalEnvio(canalEnvio);
	                notificacion.setTipoNotificacion(tipoNotificacion);
	                notificacion.setEstadoNotficacion("");
	                notificacion.setNivelRiesgo(nivelRiesgo);
	                notificacion.setNroDiaPrevio(new BigDecimal(diasPrev));
	                return notificacion;
	                
	            })
	            .collect(Collectors.toList());
	    
		    } catch (Exception e) {
		        Log.error("Error en getDataCreditoPreventivos: ", e);
		    }
        return lstEnvioNotifica;    	
    }
    
    @Retry(maxRetries = 3, delay = 2000) // Reintenta 3 veces con 2s de espera
    @Transactional
    public List<TEnvioNotificaCreditoSmsEmail> getDataCreditoVencidosSMS(String fecha, String nivelRiesgo, String diasPrev, String textoEnvio,
			  String canalEnvio, String tipoNotificacion) {

		List<TEnvioNotificaCreditoSmsEmail> lstEnvioNotifica = new ArrayList<>();			
		String signoVencidos = "=";
		if (diasPrev.equals("20")) {
			signoVencidos = ">=";
		}
		
		String sql = "SELECT res2.*, SYSDATE AS FECHA_ACTUAL FROM (\r\n"
				+ "SELECT CODIGO_SOCIO, NUMERO_CREDITO,NUMERO_IDENTIFICACION, NOMBRES,CELULAR_SOCIO,EMAIL,\r\n"
				+ "MAX(diasmoracal) AS DIAS_MORA,\r\n"
				+ "sum(TOTAL) AS TOTAL\r\n"
				+ "FROM (\r\n"
				+ "SELECT DISTINCT  a.CODIGO_SOCIO, B.NUMERO_CREDITO, ROUND((B.CAPITALCAL + B.INTERESCAL + B.GESTION_COBRO + B.INTERES_1 + B.RUBROSCAL + B.MORACAL),2) AS TOTAL,\r\n"
				+ "PP.NUMERO_IDENTIFICACION, CASE WHEN PP.CODIGO_TIPO_PERSONA=1 THEN PPN.APELLIDO_PATERNO||' '||PPN.APELLIDO_MATERNO||' '||PPN.NOMBRES \r\n"
				+ "ELSE PPNN.RAZON_SOCIAL END AS NOMBRES, \r\n"
				+ "(select nvl((select tlfm.numero \r\n"
				+ "            from  VIMACOOP.Pers_Telefonos_Movil tlfm\r\n"
				+ "            where codigo_persona     =  p.codigo_persona\r\n"
				+ "            and tlfm.numero_registro = ( select max(numero_registro)\r\n"
				+ "                                        from VIMACOOP.Pers_Telefonos_Movil\r\n"
				+ "                                        where codigo_persona = p.codigo_persona and PRINCIPAL = 1 AND ESTADO = 1)),'9999999999')\r\n"
				+ "    from  VIMACOOP.pers_personas p \r\n"
				+ "    left join VIMACOOP.Pers_Personas_Naturales pn on pn.codigo_persona = p.codigo_persona\r\n"
				+ "    left join VIMACOOP.Pers_Personas_no_Naturales pnn on pnn.codigo_persona = p.codigo_persona\r\n"
				+ " where p.codigo_persona = a.codigo_socio) AS CELULAR_SOCIO, \r\n"
				+ "(select nvl(( select correo_electronico \r\n"
				+ "              from VIMACOOP.pers_correos_electronicos\r\n"
				+ "              where codigo_persona = p.codigo_persona\r\n"
				+ "              and numero_registro = (select max(numero_registro) from VIMACOOP.pers_correos_electronicos\r\n"
				+ "                                     where codigo_persona = p.codigo_persona and PRINCIPAL = 1 AND ESTADO = 1)),'.') as email   \r\n"
				+ "    from  VIMACOOP.pers_personas p \r\n"
				+ "    left join VIMACOOP.Pers_Personas_Naturales pn on pn.codigo_persona = p.codigo_persona\r\n"
				+ "    left join VIMACOOP.Pers_Personas_no_Naturales pnn on pnn.codigo_persona = p.codigo_persona\r\n"
				+ " where p.codigo_persona = a.codigo_socio) AS EMAIL, "
				+ "b.diasmoracal\r\n"
				+ "FROM COOPCREA.CRED_CREDITOS A\r\n"
				+ "LEFT JOIN COOPCREA.CRED_TABLA_AMORTIZA_VARIABLE B ON A.NUMERO_CREDITO = B.NUMERO_CREDITO \r\n"
				+ "LEFT JOIN VIMACOOP.PERS_PERSONAS PP ON PP.CODIGO_PERSONA = A.CODIGO_SOCIO\r\n"
				+ "LEFT JOIN VIMACOOP.PERS_PERSONAS_NATURALES PPN ON PPN.CODIGO_PERSONA = A.CODIGO_SOCIO\r\n"
				+ "LEFT JOIN VIMACOOP.PERS_PERSONAS_NO_NATURALES PPNN ON  PPNN.CODIGO_PERSONA = A.CODIGO_SOCIO\r\n"
				+ "LEFT JOIN VIMACOOP.PERS_TELEFONOS_MOVIL PTM ON ptm.codigo_persona = A.CODIGO_SOCIO\r\n"
				+ "LEFT JOIN VIMACOOP.PERS_CORREOS_ELECTRONICOS PCE ON PCE.CODIGO_PERSONA = A.CODIGO_SOCIO\r\n"
				+ "WHERE \r\n"
				+ "A.ESTADO_CRED in ('L')\r\n"
				+ "AND B.ESTADOCAL NOT IN ('A')\r\n"
				+ "AND B.CODIGO_EMPRESA=1\r\n"
				+ "AND B.ESTADOCAL = 'P'\r\n"
				+ "AND A.JUDICIAL != 'S' \r\n"
				+ "AND b.diasmoracal >= 1\r\n"
				+ ") res \r\n"				
				+ "GROUP BY CODIGO_SOCIO, NUMERO_CREDITO,NUMERO_IDENTIFICACION, NOMBRES,CELULAR_SOCIO,EMAIL\r\n"
				+ ")res2\r\n"
				+ "INNER JOIN ANALISIS.cred_historial_nivel_riesgo r on res2.numero_credito = r.numero_credito \r\n"
				+ "WHERE DIAS_MORA "+signoVencidos+" ? \r\n"
				+ "and r.categoria_riesgo= ? \r\n"
				+ "and res2.CELULAR_SOCIO not in ('0990077030','0989310498') \r\n"
				+ "AND TRUNC(r.fecha_corte) = (SELECT MAX(TRUNC(FECHA_CORTE)) FROM ANALISIS.cred_historial_nivel_riesgo) ";
			
			try {
	    		
	    		String finalQuery = sql.replaceFirst("\\?", "'" + diasPrev + "'")
	                    .replaceFirst("\\?", "'" + nivelRiesgo + "'");
		        
		        Log.info("*** Ejecutando consulta*****: \n"+finalQuery);
		        
		        Query query = em.createNativeQuery(sql);
		        query.setParameter(1, diasPrev);		        
		        query.setParameter(2, nivelRiesgo);	        
		        
		        @SuppressWarnings("unchecked")
		        List<Object[]> resultados = query.getResultList();

		        return resultados.stream()
		            .map(obj -> {
		                TEnvioNotificaCreditoSmsEmail notificacion = new TEnvioNotificaCreditoSmsEmail();
		                
		                notificacion.setCodigoSocio(new BigDecimal(obj[0].toString()));
		                notificacion.setNumeroCredito(new BigDecimal(obj[1].toString()));		                
		                notificacion.setIdentificacion(obj[2].toString());
		                notificacion.setNombresSocio(obj[3].toString());
		                notificacion.setCelular(obj[4].toString());
		                notificacion.setEmail(obj[5].toString());
		                notificacion.setDiasMora(new BigDecimal(obj[6].toString()));
		                notificacion.setValorCuota(new BigDecimal(obj[7].toString()));
		                notificacion.setFechaEnvio((java.util.Date) obj[8]);
		                notificacion.setCanalEnvio(canalEnvio);
		                notificacion.setTipoNotificacion(tipoNotificacion);
		                notificacion.setEstadoNotficacion("");
		                notificacion.setNivelRiesgo(nivelRiesgo);
		                notificacion.setNroDiaPrevio(new BigDecimal(diasPrev));
		                return notificacion;
		                
		            })
		            .collect(Collectors.toList());
		    
			    } catch (Exception e) {
			        Log.error("Error en getDataCreditoPreventivos: ", e);
			    }
	        return lstEnvioNotifica;
		
	}
    
    @Retry(maxRetries = 3, delay = 2000) // Reintenta 3 veces con 2s de espera
    @Transactional
    public List<TEnvioNotificaCreditoSmsEmail> getDataCreditoVencidosEMAIL(String canalEnvio, String tipoNotificacion) {    	
    	List<TEnvioNotificaCreditoSmsEmail> lstEnvioNotifica = new ArrayList<>();			
		
		String sql = "SELECT res2.*, SYSDATE AS FECHA_ACTUAL FROM (\r\n"
				+ "SELECT CODIGO_SOCIO, NUMERO_CREDITO,NUMERO_IDENTIFICACION, NOMBRES,\r\n"
				+ "CELULAR_SOCIO,\r\n"
				+ "EMAIL, \r\n"
				+ "JUDICIAL,\r\n"
				+ "MAX(diasmoracal) AS diasmoracal,\r\n"
				+ "sum(TOTAL) AS TOTAL\r\n"
				+ "FROM (\r\n"
				+ "SELECT DISTINCT  a.CODIGO_SOCIO, B.NUMERO_CREDITO, a.judicial, ROUND((NVL(B.CAPITALCAL,0) + NVL(B.INTERESCAL,0) + NVL(B.GESTION_COBRO,0) + NVL(B.INTERES_1,0) + NVL(B.RUBROSCAL,0) + NVL(B.MORACAL,0)),2) AS TOTAL, \r\n"
				+ "PP.NUMERO_IDENTIFICACION, CASE WHEN PP.CODIGO_TIPO_PERSONA=1 THEN PPN.APELLIDO_PATERNO||' '||PPN.APELLIDO_MATERNO||' '||PPN.NOMBRES \r\n"
				+ "ELSE PPNN.RAZON_SOCIAL END AS NOMBRES, \r\n"
				+ "PTM.NUMERO AS CELULAR_SOCIO, \r\n"
				+ "PCE.CORREO_ELECTRONICO AS EMAIL, b.diasmoracal \r\n"
				+ "FROM COOPCREA.CRED_CREDITOS A\r\n"
				+ "LEFT JOIN COOPCREA.CRED_TABLA_AMORTIZA_VARIABLE B ON A.NUMERO_CREDITO = B.NUMERO_CREDITO \r\n"
				+ "LEFT JOIN VIMACOOP.PERS_PERSONAS PP ON PP.CODIGO_PERSONA = A.CODIGO_SOCIO\r\n"
				+ "LEFT JOIN VIMACOOP.PERS_PERSONAS_NATURALES PPN ON PPN.CODIGO_PERSONA = A.CODIGO_SOCIO\r\n"
				+ "LEFT JOIN VIMACOOP.PERS_PERSONAS_NO_NATURALES PPNN ON  PPNN.CODIGO_PERSONA = A.CODIGO_SOCIO\r\n"
				+ "LEFT JOIN VIMACOOP.PERS_TELEFONOS_MOVIL PTM ON ptm.codigo_persona = A.CODIGO_SOCIO\r\n"
				+ "LEFT JOIN VIMACOOP.PERS_CORREOS_ELECTRONICOS PCE ON PCE.CODIGO_PERSONA = A.CODIGO_SOCIO\r\n"
				+ "WHERE \r\n"
				+ "A.ESTADO_CRED in ('L')\r\n"
				+ "--AND B.ESTADOCAL NOT IN ('A')\r\n"
				+ "AND B.CODIGO_EMPRESA=1\r\n"
				+ "AND B.ESTADOCAL = 'P'\r\n"
				+ "AND b.diasmoracal >= 1					\r\n"
				+ "AND A.JUDICIAL !='S' \r\n"
				+ "AND b.diasmoracal >= 1 \r\n"
				+ "AND A.JUDICIAL !='S' \r\n"
				+ "AND PCE.PRINCIPAL = 1 AND PCE.ESTADO = 1 \r\n"
				+ "AND PTM.PRINCIPAL = 1 AND PTM.ESTADO = 1 \r\n"
				+ "AND UPPER(pce.correo_electronico) NOT IN ('DREISANCHEZ95@YAHOO.COM') \r\n"
				+ ") res \r\n"
				+ "GROUP BY CODIGO_SOCIO, NUMERO_CREDITO,NUMERO_IDENTIFICACION, NOMBRES,CELULAR_SOCIO,EMAIL, JUDICIAL\r\n"
				+ ")res2\r\n"
				+ "WHERE diasmoracal > 1 ";
		
		try {
    		
    		String finalQuery = sql;	        
	        Log.info("*** Ejecutando consulta EMAIL VENCIDOS*****: \n"+finalQuery);	        
	        Query query = em.createNativeQuery(sql);	        
	        
	        @SuppressWarnings("unchecked")
	        List<Object[]> resultados = query.getResultList();

	        return resultados.stream()
	            .map(obj -> {
	                TEnvioNotificaCreditoSmsEmail notificacion = new TEnvioNotificaCreditoSmsEmail();
	                
	                notificacion.setCodigoSocio(new BigDecimal(obj[0].toString()));
	                notificacion.setNumeroCredito(new BigDecimal(obj[1].toString()));		                
	                notificacion.setIdentificacion(obj[2].toString());
	                notificacion.setNombresSocio(obj[3].toString());
	                notificacion.setCelular(obj[4].toString());
	                notificacion.setEmail(obj[5].toString());
	                notificacion.setDiasMora(new BigDecimal(obj[7].toString()));
	                notificacion.setValorCuota(new BigDecimal(obj[8].toString()));
	                notificacion.setFechaEnvio((java.util.Date) obj[9]);
	                notificacion.setCanalEnvio(canalEnvio);
	                notificacion.setTipoNotificacion(tipoNotificacion);
	                notificacion.setEstadoNotficacion("");
	                notificacion.setNivelRiesgo("");
	                notificacion.setNroDiaPrevio(BigDecimal.ZERO);
	                return notificacion;
	                
	            })
	            .collect(Collectors.toList());
	    
		    } catch (Exception e) {
		        Log.error("Error en getDataCreditoPreventivos: ", e);
		    }
        return lstEnvioNotifica;
	}  
    
    @Transactional
    public  int  saveCreditoNotificacionesPrevVencido(TEnvioNotificaCreditoSmsEmail data) {
        LOG.info("GUARDAR NOTIFICACIONES CREDITO PREV VENCIDO EMAIL");
        try {
            em.persist(data);
            return 1;

        } catch (Exception e) {
            e.printStackTrace();
            return 0;
        }
    }
    
    @Transactional
    public  int  saveCreditoNotificacionesPrevVencidoSMS(TEnvioNotificaCreditoSmsEmail data) {
    	LOG.info("GUARDAR NOTIFICACIONES CREDITO PREV VENCIDO SMS");
        try {
            em.persist(data);
            return 1;

        } catch (Exception e) {
            e.printStackTrace();
            return 0;
        }
    }    
    
/*    @Transactional
    public List<TEnvioNotificaCreditoSmsEmail> findCreditoNotificacionesByStatus(String fecEnvio) {
        LOG.info("BUSCAR NOTIFICACIONES CREDITO POR STATUS");
        try {
            return em.createQuery(
                    "SELECT t FROM COOPCREA.TEnvioNotificaCreditoSmsEmail t " +
                    "WHERE trunc(fecha_envio)=:varFechaEnvio and estado_notficacion is null  ", 
                    TEnvioNotificaCreditoSmsEmail.class)
                    .setParameter("varFechaEnvio", fecEnvio)
                    .getResultList();
        } catch (Exception e) {
            LOG.error("Error al buscar notificaciones de crédito: ", e);
            return new ArrayList<>(); // Retornar una lista vacía en caso de error
        }
    }
*/
    @Transactional
    public List<TEnvioNotificaCreditoSmsEmail> findCreditoNotificacionesByStatus(String fecEnvio) {
        LOG.info("BUSCAR NOTIFICACIONES CREDITO POR STATUS");
        try {
            return em.createNativeQuery(
                    "SELECT * FROM COOPCREA.T_ENVIO_NOTIFICA_CREDITO_SMS_EMAIL " +
                    "WHERE trunc(fecha_envio)=:varFechaEnvio and estado_notficacion is null  ", 
                    TEnvioNotificaCreditoSmsEmail.class)
                    .setParameter("varFechaEnvio", fecEnvio)
                    .getResultList();
        } catch (Exception e) {
            LOG.error("Error al buscar notificaciones de crédito: ", e);
            return new ArrayList<>(); // Retornar una lista vacía en caso de error
        }
    }
    
    @Transactional
    public void actualizarCampos(Long id, String estadoNoti, String idRespuestaEmail) {
    	
        String jpql = "UPDATE COOPCREA.TEnvioNotificaCreditoSmsEmail d SET d.estadoNotficacion = :estadoNoti, d.idRespuestaEmail = :idRespuestaEmail WHERE d.idSecuencia = :id";
        Query query = em.createQuery(jpql);
        query.setParameter("estadoNoti", estadoNoti);
        query.setParameter("idRespuestaEmail", idRespuestaEmail);
        query.setParameter("id", id);

        int filasActualizadas = query.executeUpdate();
        if (filasActualizadas == 0) {
            throw new IllegalArgumentException("No se encontró la entidad con ID: " + id);
        }else {
        	LOG.info("Se grabo existoasmetne: "+id);
        }
    }
    
    
    public List<TEnvioNotificaCreditoSmsEmail> findNotificacionesCreditoVencidoEMAIL(String fecEnvio, String tipoNoti) {
        LOG.info("BUSCAR NOTIFICACIONES CREDITO POR TIPO NOTIFICACION");
        try {
            return em.createNativeQuery(
                    "SELECT * FROM COOPCREA.T_ENVIO_NOTIFICA_CREDITO_SMS_EMAIL " +
                    "WHERE TRUNC(FECHA_ENVIO) = :varFechaEnvio " +
                    "AND ESTADO_NOTFICACION IS NULL " +
                    "AND TIPO_NOTIFICACION = :tipoNoti", 
                    TEnvioNotificaCreditoSmsEmail.class)
                    .setParameter("varFechaEnvio", fecEnvio)
                    .setParameter("tipoNoti", tipoNoti)
                    .getResultList();
        } catch (Exception e) {
            LOG.error("Error al buscar notificaciones de crédito: ", e);
            return new ArrayList<>(); // Retornar una lista vacía en caso de error
        }
    }
    
    @Transactional
    public List<TEnvioNotificaCreditoSmsEmail> findNumeroCreditoByFecha(String fecEnvio, String tipoNoti, String numeroCredito) {
        LOG.info("BUSCAR NOTIFICACIONES CREDITO POR NUMERO CREDITO: "+numeroCredito);
        try {
            return em.createNativeQuery(
                    "SELECT * FROM COOPCREA.T_ENVIO_NOTIFICA_CREDITO_SMS_EMAIL " +
                    "WHERE TRUNC(FECHA_ENVIO) = :varFechaEnvio "+ 
                    "AND NUMERO_CREDITO = :varNumCredito " +
                    "AND ESTADO_NOTFICACION IS NULL " +
                    "AND TIPO_NOTIFICACION = :tipoNoti", 
                    TEnvioNotificaCreditoSmsEmail.class)
                    .setParameter("varFechaEnvio", fecEnvio)
                    .setParameter("varNumCredito", numeroCredito)
                    .setParameter("tipoNoti", tipoNoti)
                    .getResultList();
        } catch (Exception e) {
            LOG.error("Error al buscar notificaciones de crédito: ", e);
            return new ArrayList<>(); // Retornar una lista vacía en caso de error
        }
    }
    
    
    @Transactional
    public void saveNotificacionesBatch(List<TEnvioNotificaCreditoSmsEmail> datos) {
    	try {
    		for (int i = 0; i < datos.size(); i++) {
    			em.merge(datos.get(i));
                // Manejar el batch size para evitar sobrecarga
                if (i % 20 == 0) { 
                    em.flush();
                    em.clear();
                }
            }
            em.flush(); // Asegurar que los datos restantes se persistan
            em.clear();
    	}catch (Exception e) {
            e.printStackTrace();
        }
        
    }

}
