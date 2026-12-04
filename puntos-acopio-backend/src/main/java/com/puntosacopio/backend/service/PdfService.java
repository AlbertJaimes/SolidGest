package com.puntosacopio.backend.service;

import com.lowagie.text.*;
import com.lowagie.text.pdf.*;
import com.puntosacopio.backend.entity.*;
import com.puntosacopio.backend.repository.InventarioRepository;
import com.puntosacopio.backend.repository.NecesidadRepository;
import com.puntosacopio.backend.repository.PuntoAcopioRepository;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.math.BigDecimal;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

// Ruta: src/main/java/com/puntosacopio/backend/service/PdfService.java
//
// Genera los informes en PDF con formato de INFORME formal:
//   - Encabezado con el logo de SolidGest y el nombre del informe (en TODAS las páginas)
//   - "Ficha de control": punto, responsable, fecha y hora de generación y código único
//   - Resumen con indicadores y tabla de detalle con filas alternadas
//   - Pie de página con la fecha de generación, el código y "Página X de Y"
//
// La fecha y el código existen para tener CONTROL: si alguien imprime un
// informe y semanas después lo compara con otro, puede saber cuál es más
// reciente y a qué momento corresponde la información.
@Service
public class PdfService {

    private final PuntoAcopioRepository puntoAcopioRepository;
    private final InventarioRepository inventarioRepository;
    private final NecesidadRepository necesidadRepository;

    // --- Constantes de estilo (los mismos colores de la plataforma web) ---
    private static final Color TEAL = new Color(27, 58, 63);
    private static final Color AMBAR = new Color(226, 163, 59);
    private static final Color TEXTO = new Color(23, 36, 42);
    private static final Color TEXTO_SUAVE = new Color(74, 90, 94);
    private static final Color LINEA = new Color(211, 217, 213);
    private static final Color FONDO_ETIQUETA = new Color(239, 242, 240);
    private static final Color FILA_ALTERNA = new Color(247, 249, 248);

    // IMPORTANTE: usamos la zona horaria de Colombia de forma explícita.
    // Cuando el backend se despliegue en Render, el servidor trabaja en UTC
    // (5 horas de diferencia) y los informes saldrían con la hora equivocada
    private static final ZoneId ZONA_COLOMBIA = ZoneId.of("America/Bogota");
    private static final DateTimeFormatter FORMATO_FECHA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
    private static final DateTimeFormatter FORMATO_CODIGO = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss");

    public PdfService(PuntoAcopioRepository puntoAcopioRepository,
                      InventarioRepository inventarioRepository,
                      NecesidadRepository necesidadRepository) {
        this.puntoAcopioRepository = puntoAcopioRepository;
        this.inventarioRepository = inventarioRepository;
        this.necesidadRepository = necesidadRepository;
    }

    // Interfaz pequeña para pasarle al armador del PDF "el contenido" del informe
    private interface Cuerpo {
        void agregar(Document documento) throws DocumentException;
    }

    // ============================================
    // INFORME DE INVENTARIO
    // ============================================
    @Transactional(readOnly = true)
    public byte[] generarInformeInventario(Long usuarioId) {
        PuntoAcopio punto = buscarPuntoDelResponsable(usuarioId);

        List<Inventario> items = inventarioRepository.findAll().stream()
                .filter(i -> i.getPunto().getId().equals(punto.getId()))
                .toList();

        return construirInforme("Informe de Inventario", "INV", punto, documento -> {

            documento.add(seccion("Resumen"));
            PdfPTable resumen = new PdfPTable(1);
            resumen.setWidthPercentage(100);
            resumen.addCell(indicador(String.valueOf(items.size()), "Referencias en inventario"));
            documento.add(separador(resumen));

            documento.add(seccion("Detalle del inventario"));
            if (items.isEmpty()) {
                documento.add(parrafoNota("Este punto aún no tiene inventario registrado."));
                return;
            }

            PdfPTable tabla = new PdfPTable(4);
            tabla.setWidthPercentage(100);
            tabla.setWidths(new float[]{3, 3, 2, 2});
            tabla.setHeaderRows(1); // el encabezado se repite si la tabla pasa a otra página

            encabezadoTabla(tabla, "Suministro", "Presentación", "Cantidad", "Equivalente");

            int fila = 0;
            for (Inventario item : items) {
                PresentacionSuministro pres = item.getPresentacion();
                tabla.addCell(celda(pres.getSuministro().getNombre(), fila, Element.ALIGN_LEFT, false));
                tabla.addCell(celda(pres.getNombre(), fila, Element.ALIGN_LEFT, false));
                tabla.addCell(celda(numero(item.getCantidad()) + " " + pres.getUnidad().getAbreviatura(),
                        fila, Element.ALIGN_RIGHT, false));
                tabla.addCell(celda(numero(item.getCantidadBase()) + " "
                        + pres.getSuministro().getUnidadBase().getAbreviatura(), fila, Element.ALIGN_RIGHT, false));
                fila++;
            }
            documento.add(tabla);
        });
    }

    // ============================================
    // INFORME DE NECESIDADES
    // ============================================
    @Transactional(readOnly = true)
    public byte[] generarInformeNecesidades(Long usuarioId) {
        PuntoAcopio punto = buscarPuntoDelResponsable(usuarioId);

        // Solo las ACTIVAS, ordenadas de la más urgente a la menos urgente
        List<Necesidad> necesidades = necesidadRepository.findAll().stream()
                .filter(n -> n.getPunto().getId().equals(punto.getId())
                        && n.getEstado() == EstadoNecesidad.ACTIVA)
                .sorted((a, b) -> pesoPrioridad(b.getPrioridad()) - pesoPrioridad(a.getPrioridad()))
                .toList();

        return construirInforme("Informe de Necesidades Activas", "NEC", punto, documento -> {

            long urgentes = necesidades.stream().filter(n -> n.getPrioridad() == PrioridadNecesidad.URGENTE).count();
            long altas = necesidades.stream().filter(n -> n.getPrioridad() == PrioridadNecesidad.ALTA).count();

            documento.add(seccion("Resumen"));
            PdfPTable resumen = new PdfPTable(3);
            resumen.setWidthPercentage(100);
            resumen.addCell(indicador(String.valueOf(necesidades.size()), "Necesidades activas"));
            resumen.addCell(indicador(String.valueOf(urgentes), "Urgentes"));
            resumen.addCell(indicador(String.valueOf(altas), "Prioridad alta"));
            documento.add(separador(resumen));

            documento.add(seccion("Detalle de necesidades"));
            if (necesidades.isEmpty()) {
                documento.add(parrafoNota("Este punto no tiene necesidades activas registradas."));
                return;
            }

            PdfPTable tabla = new PdfPTable(4);
            tabla.setWidthPercentage(100);
            tabla.setWidths(new float[]{3.2f, 1.8f, 1.5f, 3});
            tabla.setHeaderRows(1);

            encabezadoTabla(tabla, "Suministro / Presentación", "Cantidad", "Prioridad", "Descripción");

            int fila = 0;
            for (Necesidad n : necesidades) {
                PresentacionSuministro pres = n.getPresentacion();
                tabla.addCell(celda(pres.getSuministro().getNombre() + " - " + pres.getNombre(),
                        fila, Element.ALIGN_LEFT, false));
                tabla.addCell(celda(numero(n.getCantidadNecesaria()) + " " + pres.getUnidad().getAbreviatura(),
                        fila, Element.ALIGN_RIGHT, false));
                tabla.addCell(celdaPrioridad(n.getPrioridad(), fila));
                tabla.addCell(celda(n.getDescripcion() != null && !n.getDescripcion().isBlank()
                        ? n.getDescripcion() : "-", fila, Element.ALIGN_LEFT, false));
                fila++;
            }
            documento.add(tabla);
        });
    }

    // ============================================
    // ARMADOR COMÚN: encabezado, ficha de control, pie y cierre
    // ============================================
    // Recibe lo que cambia entre informes (título, prefijo del código y el
    // cuerpo) y se encarga de todo lo que es igual en ambos
    private byte[] construirInforme(String tituloInforme, String prefijoCodigo,
                                    PuntoAcopio punto, Cuerpo cuerpo) {

        // Momento de generación: se calcula UNA sola vez, para que la ficha,
        // el código y el pie de página muestren exactamente la misma fecha
        ZonedDateTime ahora = ZonedDateTime.now(ZONA_COLOMBIA);
        String fechaTexto = ahora.format(FORMATO_FECHA_HORA);
        // Código de control, ej: INV-20261107-182301-P7  (tipo-fecha-hora-punto)
        String codigo = prefijoCodigo + "-" + ahora.format(FORMATO_CODIGO) + "-P" + punto.getId();

        // Se construye en memoria (sin archivos temporales en el servidor)
        ByteArrayOutputStream salida = new ByteArrayOutputStream();

        try {
            // Márgenes: arriba 100pt para dejar espacio al encabezado con el logo
            Document documento = new Document(PageSize.A4, 40, 40, 100, 56);
            PdfWriter writer = PdfWriter.getInstance(documento, salida);
            writer.setPageEvent(new EncabezadoYPie(tituloInforme, codigo, fechaTexto, cargarLogo()));
            documento.open();

            // Título y subtítulo del informe
            Paragraph titulo = new Paragraph(tituloInforme, new Font(Font.HELVETICA, 20, Font.BOLD, TEAL));
            titulo.setSpacingAfter(2);
            documento.add(titulo);
            Paragraph sub = new Paragraph(punto.getNombre(), new Font(Font.HELVETICA, 11, Font.NORMAL, TEXTO_SUAVE));
            sub.setSpacingAfter(14);
            documento.add(sub);

            documento.add(fichaDeControl(punto, fechaTexto, codigo));
            cuerpo.agregar(documento);

            // Nota de cierre
            Paragraph nota = parrafoNota("Este informe refleja la información registrada en SolidGest al momento de su "
                    + "generación (" + fechaTexto + ", hora de Colombia). Para consultar datos más recientes, "
                    + "genere un nuevo informe.");
            nota.setSpacingBefore(18);
            documento.add(nota);

            documento.close();

        } catch (DocumentException e) {
            // Se convierte en excepción de negocio para que GlobalExceptionHandler la maneje
            throw new RuntimeException("Error al generar el PDF: " + e.getMessage());
        }

        return salida.toByteArray();
    }

    // --- Ficha de control: tabla de 2 columnas (etiqueta / valor) ---
    private PdfPTable fichaDeControl(PuntoAcopio punto, String fechaTexto, String codigo) throws DocumentException {
        Usuario resp = punto.getResponsable();
        Ubicacion u = punto.getUbicacion();
        String direccion = u != null
                ? u.getDireccion() + ", " + u.getMunicipio() + ", " + u.getDepartamento()
                : "-";

        PdfPTable ficha = new PdfPTable(2);
        ficha.setWidthPercentage(100);
        ficha.setWidths(new float[]{1.6f, 4});

        filaFicha(ficha, "Punto de acopio", punto.getNombre(), false);
        filaFicha(ficha, "Dirección", direccion, false);
        filaFicha(ficha, "Responsable", resp.getNombre() + " " + resp.getApellido(), false);
        // Estas dos filas son las de CONTROL, por eso van resaltadas en negrita
        filaFicha(ficha, "Fecha y hora de generación", fechaTexto, true);
        filaFicha(ficha, "Código del informe", codigo, true);
        return ficha;
    }

    private void filaFicha(PdfPTable tabla, String etiqueta, String valor, boolean destacar) {
        PdfPCell c1 = new PdfPCell(new Phrase(etiqueta, new Font(Font.HELVETICA, 8.5f, Font.BOLD, TEXTO_SUAVE)));
        c1.setBackgroundColor(FONDO_ETIQUETA);
        PdfPCell c2 = new PdfPCell(new Phrase(valor,
                new Font(Font.HELVETICA, 9.5f, destacar ? Font.BOLD : Font.NORMAL, TEXTO)));
        for (PdfPCell c : new PdfPCell[]{c1, c2}) {
            c.setPadding(6);
            c.setBorderColor(LINEA);
            c.setBorderWidth(0.6f);
            tabla.addCell(c);
        }
    }

    // --- Elementos visuales reutilizables ---

    // Título de sección con una línea ámbar debajo
    private Paragraph seccion(String texto) {
        Paragraph p = new Paragraph(texto.toUpperCase(), new Font(Font.HELVETICA, 9.5f, Font.BOLD, TEAL));
        p.setSpacingBefore(18);
        p.setSpacingAfter(7);
        return p;
    }

    // Caja con un número grande y su descripción (para el resumen)
    private PdfPCell indicador(String valor, String etiqueta) {
        Paragraph contenido = new Paragraph();
        contenido.add(new Chunk(valor + "\n", new Font(Font.HELVETICA, 20, Font.BOLD, TEAL)));
        contenido.add(new Chunk(etiqueta, new Font(Font.HELVETICA, 8, Font.BOLD, TEXTO_SUAVE)));
        PdfPCell c = new PdfPCell(contenido);
        c.setPadding(9);
        c.setBorderColor(LINEA);
        c.setBorderWidth(0.6f);
        c.setBorderWidthTop(2.5f);
        c.setBorderColorTop(AMBAR);
        return c;
    }

    // Deja un espacio debajo de una tabla de indicadores
    private PdfPTable separador(PdfPTable tabla) {
        tabla.setSpacingAfter(4);
        return tabla;
    }

    private Paragraph parrafoNota(String texto) {
        return new Paragraph(texto, new Font(Font.HELVETICA, 8.5f, Font.ITALIC, TEXTO_SUAVE));
    }

    private void encabezadoTabla(PdfPTable tabla, String... titulos) {
        Font f = new Font(Font.HELVETICA, 8.5f, Font.BOLD, Color.WHITE);
        for (String t : titulos) {
            PdfPCell c = new PdfPCell(new Phrase(t.toUpperCase(), f));
            c.setBackgroundColor(TEAL);
            c.setBorderColor(TEAL);
            c.setPadding(7);
            // Los encabezados de las columnas numéricas se alinean igual que sus datos
            c.setHorizontalAlignment(t.equals("Cantidad") || t.equals("Equivalente")
                    ? Element.ALIGN_RIGHT : Element.ALIGN_LEFT);
            tabla.addCell(c);
        }
    }

    // Celda de datos con filas alternadas (cebra) para leer mejor en papel
    private PdfPCell celda(String texto, int fila, int alineacion, boolean negrita) {
        PdfPCell c = new PdfPCell(new Phrase(texto,
                new Font(Font.HELVETICA, 9, negrita ? Font.BOLD : Font.NORMAL, TEXTO)));
        c.setPadding(6);
        c.setHorizontalAlignment(alineacion);
        c.setBorderColor(LINEA);
        c.setBorderWidth(0.5f);
        if (fila % 2 == 1) c.setBackgroundColor(FILA_ALTERNA);
        return c;
    }

    // Celda de prioridad: urgente en rojo y alta en ámbar, para que resalte aun impreso en papel
    private PdfPCell celdaPrioridad(PrioridadNecesidad prioridad, int fila) {
        Color fondo = null, texto = TEXTO_SUAVE;
        if (prioridad == PrioridadNecesidad.URGENTE) { fondo = new Color(248, 215, 208); texto = new Color(150, 50, 33); }
        else if (prioridad == PrioridadNecesidad.ALTA) { fondo = new Color(250, 236, 205); texto = new Color(138, 95, 18); }

        String nombre = prioridad.name().charAt(0) + prioridad.name().substring(1).toLowerCase();
        PdfPCell c = new PdfPCell(new Phrase(nombre, new Font(Font.HELVETICA, 9, Font.BOLD, texto)));
        c.setPadding(6);
        c.setBorderColor(LINEA);
        c.setBorderWidth(0.5f);
        if (fondo != null) c.setBackgroundColor(fondo);
        else if (fila % 2 == 1) c.setBackgroundColor(FILA_ALTERNA);
        return c;
    }

    // Peso para ordenar prioridades: mayor número = más urgente
    private int pesoPrioridad(PrioridadNecesidad p) {
        return switch (p) {
            case URGENTE -> 4;
            case ALTA -> 3;
            case MEDIA -> 2;
            case BAJA -> 1;
        };
    }

    // 25.000 -> "25"; 2.50 -> "2.5" (sin ceros sobrantes)
    private String numero(BigDecimal valor) {
        return valor == null ? "0" : valor.stripTrailingZeros().toPlainString();
    }

    private PuntoAcopio buscarPuntoDelResponsable(Long usuarioId) {
        return puntoAcopioRepository.findAll().stream()
                .filter(p -> p.getResponsable().getId().equals(usuarioId))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Aún no has registrado tu punto de acopio"));
    }

    // Lee el logo desde src/main/resources/img/logo-solidgest.png.
    // Si por alguna razón no se encuentra, el informe se genera igual
    // (con el nombre en texto) en vez de fallar
    private Image cargarLogo() {
        try (InputStream in = new ClassPathResource("img/logo-solidgest.png").getInputStream()) {
            Image logo = Image.getInstance(in.readAllBytes());
            logo.scaleToFit(138, 34);
            return logo;
        } catch (Exception e) {
            return null;
        }
    }

    // ============================================
    // ENCABEZADO Y PIE DE PÁGINA (se dibujan en cada página)
    // ============================================
    private static class EncabezadoYPie extends PdfPageEventHelper {

        private final String tituloInforme;
        private final String codigo;
        private final String fechaTexto;
        private final Image logo;
        private PdfTemplate totalPaginas; // espacio reservado para el "Y" de "Página X de Y"
        private BaseFont fuente;

        EncabezadoYPie(String tituloInforme, String codigo, String fechaTexto, Image logo) {
            this.tituloInforme = tituloInforme;
            this.codigo = codigo;
            this.fechaTexto = fechaTexto;
            this.logo = logo;
        }

        // Al abrir el documento reservamos el espacio del total de páginas:
        // todavía no sabemos cuántas serán, se completa en onCloseDocument
        @Override
        public void onOpenDocument(PdfWriter writer, Document document) {
            try {
                fuente = BaseFont.createFont(BaseFont.HELVETICA, BaseFont.WINANSI, false);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            totalPaginas = writer.getDirectContent().createTemplate(24, 12);
        }

        @Override
        public void onEndPage(PdfWriter writer, Document document) {
            PdfContentByte cb = writer.getDirectContent();
            float izq = document.left();
            float der = document.right();
            float arriba = document.getPageSize().getTop() - 30;

            // ---- Encabezado: logo a la izquierda, tipo de informe a la derecha ----
            if (logo != null) {
                logo.setAbsolutePosition(izq, arriba - 34);
                try { cb.addImage(logo); } catch (DocumentException ignored) { }
            } else {
                texto(cb, "SolidGest", izq, arriba - 22, 18, true, TEAL, Element.ALIGN_LEFT);
            }
            texto(cb, tituloInforme.toUpperCase(), der, arriba - 14, 8.5f, true, TEAL, Element.ALIGN_RIGHT);
            texto(cb, "Gestión de puntos de acopio de ayuda humanitaria", der, arriba - 27, 8, false, TEXTO_SUAVE, Element.ALIGN_RIGHT);

            // Línea ámbar bajo el encabezado
            cb.setColorStroke(AMBAR);
            cb.setLineWidth(2f);
            cb.moveTo(izq, arriba - 44);
            cb.lineTo(der, arriba - 44);
            cb.stroke();

            // ---- Pie: fecha y código a la izquierda, paginación a la derecha ----
            cb.setColorStroke(LINEA);
            cb.setLineWidth(0.7f);
            cb.moveTo(izq, 44);
            cb.lineTo(der, 44);
            cb.stroke();

            texto(cb, "Generado el " + fechaTexto + "   |   Código: " + codigo, izq, 31, 7.5f, false, TEXTO_SUAVE, Element.ALIGN_LEFT);

            // "Página X de " + el total (el total se inserta como plantilla al cerrar).
            // Primero calculamos dónde empieza el total (pegado al margen derecho)
            // y escribimos "Página X de " justo a su izquierda
            String parte = "Página " + writer.getPageNumber() + " de ";
            float anchoParte = fuente.getWidthPoint(parte, 7.5f);
            float xTotal = der - 12;
            texto(cb, parte, xTotal - anchoParte, 31, 7.5f, false, TEXTO_SUAVE, Element.ALIGN_LEFT);
            cb.addTemplate(totalPaginas, xTotal, 29);
        }

        // Al cerrar ya se conoce el total real de páginas: lo escribimos en la plantilla
        @Override
        public void onCloseDocument(PdfWriter writer, Document document) {
            totalPaginas.beginText();
            totalPaginas.setFontAndSize(fuente, 7.5f);
            totalPaginas.setColorFill(TEXTO_SUAVE);
            totalPaginas.setTextMatrix(0, 2);
            totalPaginas.showText(String.valueOf(writer.getPageNumber() - 1));
            totalPaginas.endText();
        }

        // Dibuja una línea de texto en una posición exacta de la página
        private void texto(PdfContentByte cb, String contenido, float x, float y, float tamano,
                           boolean negrita, Color color, int alineacion) {
            try {
                BaseFont bf = negrita
                        ? BaseFont.createFont(BaseFont.HELVETICA_BOLD, BaseFont.WINANSI, false)
                        : fuente;
                cb.beginText();
                cb.setFontAndSize(bf, tamano);
                cb.setColorFill(color);
                cb.showTextAligned(alineacion, contenido, x, y, 0);
                cb.endText();
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    }
}
