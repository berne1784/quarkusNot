package crea.fin.ec.consumo;

import crea.fin.ec.models.smsEnvio;
import crea.fin.ec.repositories.CoopcreaRepository;
import org.apache.commons.io.FileUtils;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.jboss.logging.Logger;
import org.json.JSONObject;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.io.*;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;

@ApplicationScoped
public class ReadFile {
    private static final Logger LOG = Logger.getLogger(ReadFile.class);

    @Inject
    CoopcreaRepository coopcreaRepository;

    public List<smsEnvio> read(JSONObject jsonData) throws IOException, ParseException {
        LOG.info("INGRESA readFile");
        System.out.println("readFile");
        JSONObject data=  jsonData.getJSONObject("campos_documento");
        System.out.println(data);
        LOG.info(data);
        // OBTENER FECHA ACTUAL
        DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        Date fechahoy = new Date();
        String dateG = dateFormat.format(fechahoy);
        String codigoReferencia = String.valueOf(System.currentTimeMillis());
        //JSONObject jsonData = new JSONObject(data);


        String excelFilePath = jsonData.getJSONObject("mensaje").getString("url_archivo");
        List<smsEnvio> resp=new ArrayList<>();

        try (FileInputStream fis = new FileInputStream(excelFilePath);
             Workbook workbook = new XSSFWorkbook(fis)) {
            DataFormatter dataFormatter = new DataFormatter(); // Crear un DataFormatter
            Sheet sheet = workbook.getSheetAt(0); // Lee la primera hoja del libro

            // Leer la primera fila para obtener los nombres de las columnas
            Row headerRow = sheet.getRow(0);
            Map<String, Integer> columnMap = new HashMap<>();

            for (Cell cell : headerRow) {
                String columnName = dataFormatter.formatCellValue(cell);
                columnMap.put(columnName, cell.getColumnIndex());
            }


            for (Row row : sheet) {
                // Saltar la fila del encabezado
                if (row.getRowNum() == 0) continue;
                String mensaje=jsonData.getJSONObject("mensaje").getString("texto");
                for (Map.Entry<String, Object> object : data.toMap().entrySet()) {
                    // Nombre del objeto
//                    System.out.println(object.getKey());
//                    System.out.println(object.getValue());
                    String campoCompleto = dataFormatter.formatCellValue(row.getCell(columnMap.get(object.getKey())));
                    if(campoCompleto.length()> (Integer) object.getValue()){
                        campoCompleto=campoCompleto.substring(0, (Integer) object.getValue());
                    }

//                    System.out.println(campoCompleto);
                    mensaje=mensaje.replace("["+object.getKey()+"]", campoCompleto);
//                    System.out.println(mensaje);
                }

                int codigo=coopcreaRepository.getCodigoPersona(dataFormatter.formatCellValue(row.getCell(columnMap.get("IDENTIFICACION"))));
                LOG.info("CEDULAAAAAA");
                LOG.info(codigo);
                if(codigo!=0){
                    smsEnvio modelosms = new smsEnvio();
                    modelosms.setCelular(dataFormatter.formatCellValue(row.getCell(columnMap.get("CELULAR"))));
                    modelosms.setFecha(new java.sql.Date(fechahoy.getTime()));
                    modelosms.setCodigoSocio(codigo);
                    modelosms.setTexto(mensaje);
                    //modelosms.setNumero_credito(rs.getInt("NUMERO_CREDITO"));
                    //modelosms.setMonto(rs.getBigDecimal("TOTAL"));
                    //modelosms.setRefinanciado(rs.getString("REFINANCIADO"));
                    resp.add(modelosms);
                }



                //String valorColumna1 = dataFormatter.formatCellValue(row.getCell(columnMap.get("IDENTIFICACION")));
                //String valorColumna2 = dataFormatter.formatCellValue(row.getCell(columnMap.get("celular")));
                // Añade más columnas según sea necesario

              //  System.out.println("Valor de NombreColumna1: " + valorColumna1);
              //  System.out.println("Valor de NombreColumna2: " + valorColumna2);

            }

        } catch (IOException e) {
            e.printStackTrace();
        }


        return resp;
    }

    public String fillDocumentFields(JSONObject data, String html) throws URISyntaxException, IOException {
//        data=data.replace("[name]", nombre);
//        //System.out.println(data);
//        data=data.replace("[body]", cuerpo);
//        //System.out.println(data);

        Map<String, Object> sourceData = new HashMap<>();
       // System.out.println("obtenemos la fuente de datos");
        for (Map.Entry<String, Object> object : data.toMap().entrySet()) {
            // Nombre del objeto
            //System.out.println(object.getKey());
            //System.out.println(object.getValue());
            //nombre = object.getKey();
            // Inicialmente el objeto es una lista que tiene un Map.
            //valores = getMap(object.getValue());
            //sourceData.put(object.getKey(),object.getValue());
            html=html.replace("["+object.getKey()+"]", object.getValue().toString());
        }

        return html;
    }

    public String readDocument(String path) throws IOException {
        //String bodyEmail = new String(Files.readAllBytes(Paths.get(getClass().getClassLoader().getResource("BodyHTML.html").toURI())));
        String contenido= FileUtils.readFileToString(new File(path), StandardCharsets.UTF_8);
        // String bodyEmail =  new String(Files.readAllBytes(Path.of(path)));

        //System.out.println(bodyEmail);
        return contenido;
    }


}
