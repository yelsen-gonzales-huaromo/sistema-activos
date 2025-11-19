package pe.edu.unasam.activos.modules.reportes.service;

import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import org.springframework.stereotype.Service;
import pe.edu.unasam.activos.modules.reportes.dto.ReporteDTO;

import java.io.ByteArrayOutputStream;
import java.util.Map;

@Service
public class PdfReporteService {

    public byte[] export(ReporteDTO dto) {
        try {
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            Document doc = new Document(PageSize.A4);
            PdfWriter.getInstance(doc, bos);
            doc.open();

            doc.add(new Paragraph(dto.getTitulo() != null ? dto.getTitulo() : "Reporte"));
            doc.add(new Paragraph(" "));

            if (dto.getResumen() != null && !dto.getResumen().isEmpty()) {
                doc.add(new Paragraph("Resumen"));
                PdfPTable t = new PdfPTable(3);
                t.addCell("Indicador");
                t.addCell("Valor");
                t.addCell("Hint");
                dto.getResumen().forEach(s -> {
                    t.addCell(s.getLabel());
                    t.addCell(String.valueOf(s.getValue()));
                    t.addCell(s.getHint() != null ? s.getHint() : "");
                });
                doc.add(t);
                doc.add(new Paragraph(" "));
            }

            if (dto.getTabla() != null && !dto.getTabla().isEmpty()) {
                doc.add(new Paragraph("Datos"));
                Map<String, Object> first = dto.getTabla().get(0);
                PdfPTable t = new PdfPTable(first.keySet().size());
                first.keySet().forEach(k -> t.addCell(k));
                dto.getTabla().forEach(row -> row.values().forEach(v -> t.addCell(v == null ? "" : String.valueOf(v))));
                doc.add(t);
            }

            doc.close();
            return bos.toByteArray();
        } catch (DocumentException e) {
            throw new RuntimeException("Error exportando PDF: " + e.getMessage(), e);
        }
    }
}
