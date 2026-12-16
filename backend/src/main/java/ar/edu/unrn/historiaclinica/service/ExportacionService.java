package ar.edu.unrn.historiaclinica.service;

import ar.edu.unrn.historiaclinica.model.*;
import ar.edu.unrn.historiaclinica.repository.*;
import com.lowagie.text.Document;
import com.lowagie.text.Font;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfWriter;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ExportacionService {
    public enum Formato {
        PDF("application/pdf"), CSV("text/csv;charset=UTF-8"), XLS("application/vnd.ms-excel");

        private final String contentType;

        Formato(String contentType) {
            this.contentType = contentType;
        }

        public String contentType() {
            return contentType;
        }
    }

    static final List<String> COLUMNAS = List.of("Tipo de registro", "Fecha", "Profesional", "Detalle");

    private final PacienteService pacientes;
    private final EvolucionRepository evoluciones;
    private final EstudioLaboratorioRepository laboratorios;
    private final ImagenRepository imagenes;
    private final PrescripcionRepository prescripciones;

    public ExportacionService(PacienteService pacientes, EvolucionRepository evoluciones,
                              EstudioLaboratorioRepository laboratorios, ImagenRepository imagenes,
                              PrescripcionRepository prescripciones) {
        this.pacientes = pacientes;
        this.evoluciones = evoluciones;
        this.laboratorios = laboratorios;
        this.imagenes = imagenes;
        this.prescripciones = prescripciones;
    }

    @Transactional(readOnly = true)
    public byte[] exportar(String pacienteId, Formato formato) {
        Paciente paciente = pacientes.obtener(pacienteId);
        List<List<String>> filas = filas(paciente);
        return switch (formato) {
            case CSV -> csv(filas);
            case XLS -> xls(filas);
            case PDF -> pdf(paciente, filas);
        };
    }

    private List<List<String>> filas(Paciente paciente) {
        List<List<String>> filas = new ArrayList<>();
        paciente.getRestricciones().forEach(r -> filas.add(List.of("Restricción", r.getFecha().toString(),
                r.getProfesional().getNombreCompleto(), r.getTipo() + ": " + r.getDescripcion())));
        evoluciones.findByPacienteOrderByCreadaEnDesc(paciente).forEach(e -> filas.add(List.of("Evolución",
                e.getCreadaEn().toString(), e.getProfesional().getNombreCompleto(),
                e.getTexto() + " (peso: " + e.getPeso() + " kg)")));
        laboratorios.findByPacienteOrderByFechaDesc(paciente).forEach(l -> filas.add(List.of("Laboratorio",
                l.getFecha().toString(), l.getProfesional().getNombreCompleto(),
                l.getNombre() + ": " + l.getResultados().stream()
                        .map(r -> r.getParametro() + " = " + r.getValor()).collect(Collectors.joining(", ")))));
        imagenes.findByPacienteOrderByFechaDesc(paciente).forEach(i -> filas.add(List.of("Imagen",
                i.getFecha().toString(), i.getProfesional().getNombreCompleto(), i.getDescripcion())));
        prescripciones.findByPacienteOrderByFechaDesc(paciente).forEach(p -> filas.add(List.of("Prescripción",
                p.getFecha().toString(), p.getProfesional().getNombreCompleto(),
                p.getMedicamento() + " " + p.getDosis() + " " + p.getUnidad() + ", " + p.getFrecuencia()
                        + ". " + p.getIndicacion())));
        return filas;
    }

    private byte[] csv(List<List<String>> filas) {
        StringBuilder sb = new StringBuilder("﻿");
        sb.append(linea(COLUMNAS));
        filas.forEach(f -> sb.append(linea(f)));
        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }

    private String linea(List<String> celdas) {
        return celdas.stream().map(ExportacionService::celdaCsv).collect(Collectors.joining(",")) + "\r\n";
    }

    /** Escapa comillas y neutraliza valores que una planilla interpretaría como fórmula. */
    static String celdaCsv(String valor) {
        String seguro = valor.matches("(?s)^[=+\\-@\\t\\r].*") ? "'" + valor : valor;
        return '"' + seguro.replace("\"", "\"\"") + '"';
    }

    private byte[] xls(List<List<String>> filas) {
        try (HSSFWorkbook libro = new HSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet hoja = libro.createSheet("Historia clínica");
            escribir(hoja.createRow(0), COLUMNAS);
            for (int i = 0; i < filas.size(); i++) {
                escribir(hoja.createRow(i + 1), filas.get(i));
            }
            libro.write(out);
            return out.toByteArray();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private void escribir(Row fila, List<String> celdas) {
        for (int i = 0; i < celdas.size(); i++) {
            fila.createCell(i).setCellValue(celdas.get(i));
        }
    }

    private byte[] pdf(Paciente paciente, List<List<String>> filas) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Document documento = new Document();
        PdfWriter.getInstance(documento, out);
        documento.open();
        documento.add(new Paragraph("Historia clínica", new Font(Font.HELVETICA, 16, Font.BOLD)));
        documento.add(new Paragraph(paciente.getNombre() + " " + paciente.getApellido()
                + " - DNI " + paciente.getDni()));
        for (List<String> fila : filas) {
            documento.add(new Paragraph(" "));
            documento.add(new Paragraph(fila.get(0) + " - " + fila.get(1) + " - " + fila.get(2),
                    new Font(Font.HELVETICA, 10, Font.BOLD)));
            documento.add(new Paragraph(fila.get(3), new Font(Font.HELVETICA, 10)));
        }
        documento.close();
        return out.toByteArray();
    }
}
