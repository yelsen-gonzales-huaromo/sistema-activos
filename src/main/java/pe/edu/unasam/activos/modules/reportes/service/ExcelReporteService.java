package pe.edu.unasam.activos.modules.reportes.service;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import pe.edu.unasam.activos.modules.reportes.dto.ReporteDTO;

import java.io.ByteArrayOutputStream;
import java.util.Map;

@Service
public class ExcelReporteService {

    public byte[] export(ReporteDTO dto) {
        try (Workbook wb = new XSSFWorkbook()) {
            // Hoja de resumen
            Sheet resumen = wb.createSheet("Resumen");
            int r = 0;
            Row title = resumen.createRow(r++);
            title.createCell(0).setCellValue(dto.getTitulo());

            if (dto.getResumen() != null) {
                Row header = resumen.createRow(r++);
                header.createCell(0).setCellValue("Indicador");
                header.createCell(1).setCellValue("Valor");
                header.createCell(2).setCellValue("Hint");
                for (var s : dto.getResumen()) {
                    Row row = resumen.createRow(r++);
                    row.createCell(0).setCellValue(s.getLabel());
                    row.createCell(1).setCellValue(String.valueOf(s.getValue()));
                    row.createCell(2).setCellValue(s.getHint() != null ? s.getHint() : "");
                }
            }

            // Hoja de datos (tabla)
            Sheet datos = wb.createSheet("Datos");
            int d = 0;
            if (dto.getTabla() != null && !dto.getTabla().isEmpty()) {
                // Cabeceras por claves del primer mapa
                Map<String, Object> first = dto.getTabla().get(0);
                Row head = datos.createRow(d++);
                int c = 0;
                for (String k : first.keySet()) {
                    head.createCell(c++).setCellValue(k);
                }
                for (Map<String, Object> rowMap : dto.getTabla()) {
                    Row row = datos.createRow(d++);
                    c = 0;
                    for (Object v : rowMap.values()) {
                        Cell cell = row.createCell(c++);
                        if (v == null) {
                            cell.setCellValue("");
                        } else if (v instanceof Number) {
                            cell.setCellValue(((Number) v).doubleValue());
                        } else {
                            cell.setCellValue(String.valueOf(v));
                        }
                    }
                }
            } else {
                Row info = datos.createRow(d++);
                info.createCell(0).setCellValue("Sin datos disponibles");
            }

            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            wb.write(bos);
            return bos.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Error exportando Excel: " + e.getMessage(), e);
        }
    }
}
