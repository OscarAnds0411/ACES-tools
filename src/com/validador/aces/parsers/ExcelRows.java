package com.validador.aces.parsers;

import java.util.Iterator;
import java.util.Optional;

import org.dhatim.fastexcel.reader.Cell;
import org.dhatim.fastexcel.reader.CellType;
import org.dhatim.fastexcel.reader.Row;

/**
 * Utilidades de los parsers para recorrer filas y leer celdas sin depender de
 * su tipo, con mensajes de error que dicen dónde falló la lectura (número de
 * fila de Excel, base 1, como lo ve el usuario).
 */
final class ExcelRows {

    private ExcelRows() {}

    /**
     * Siguiente fila del recorrido, o {@code null} si no hay más. Si la hoja no se
     * puede leer (por ejemplo, una celda con un tipo desconocido), lanza una
     * {@link ParseException} que dice después de qué fila ocurrió: la fila que
     * falla aún no se leyó, así que no se conoce su número.
     *
     * @param rows        recorrido de la hoja
     * @param sheetName   hoja que se lee (para el mensaje)
     * @param lastRowRead número de la última fila leída bien, o 0 si ninguna
     */
    static Row next(Iterator<Row> rows, String sheetName, int lastRowRead) throws ParseException {
        try {
            return rows.hasNext() ? rows.next() : null;
        } catch (RuntimeException e) {
            throw new ParseException("No se pudo leer la hoja \"" + sheetName + "\" "
                + (lastRowRead > 0 ? "después de la fila " + lastRowRead : "desde su primera fila")
                + ": " + describe(e), e);
        }
    }

    /** Error al procesar una fila ya leída: el mensaje dice cuál. */
    static ParseException rowError(String sheetName, Row row, RuntimeException e) {
        return new ParseException("No se pudo procesar la fila " + row.getRowNum() + " de la hoja \""
            + sheetName + "\": " + describe(e), e);
    }

    /**
     * Texto de la celda sea cual sea su tipo (texto, número, fórmula, booleano o
     * error), o {@code null} si la celda no existe. Para celdas de texto devuelve lo
     * mismo que {@code Row.getCellAsString}, que en cambio falla con cualquier otro
     * tipo.
     */
    static String text(Row row, int index) {
        return row.getOptionalCell(index).map(Cell::getText).orElse(null);
    }

    /** @return {@code true} si la celda tiene una fórmula sin valor calculado guardado en el archivo */
    static boolean isFormulaWithoutValue(Row row, int index) {
        Optional<Cell> cell = row.getOptionalCell(index);
        return cell.isPresent() && cell.get().getType() == CellType.FORMULA
            && cell.get().getText().trim().isEmpty();
    }

    private static String describe(Throwable e) {
        String message = e.getMessage();
        return message != null && !message.trim().isEmpty() ? message : e.getClass().getSimpleName();
    }
}
