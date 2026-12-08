package ui.gui;

import model.AporteCientifico;
import model.AreaConocimiento;
import model.Cientifico;
import model.TipoAporte;
import org.junit.jupiter.api.Test;

import javax.swing.table.TableRowSorter;
import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

class CientificoTableModelTest {

    private static Cientifico cientifico(String id, String nombre) {
        return new Cientifico(id, nombre, "Nacionalidad", LocalDate.of(1900, 1, 1), null,
                AreaConocimiento.FISICA, "Síntesis", List.of(
                new AporteCientifico("a-1", "Aporte", "Descripción", 1905, TipoAporte.TEORIA)));
    }

    @Test
    void columnasYNombreDeColumna() {
        CientificoTableModel model = new CientificoTableModel();

        assertEquals(6, model.getColumnCount());
        assertEquals("ID", model.getColumnName(0));
        assertEquals("Nombre", model.getColumnName(1));
        assertEquals("Área", model.getColumnName(3));
        assertEquals("Aportes", model.getColumnName(5));
    }

    @Test
    void setCientificos_actualizaFilasYNotificaUnaVez() {
        CientificoTableModel model = new CientificoTableModel();
        AtomicInteger eventos = new AtomicInteger();
        model.addTableModelListener(e -> eventos.incrementAndGet());

        model.setCientificos(List.of(cientifico("id-1", "Uno"), cientifico("id-2", "Dos")));

        assertEquals(2, model.getRowCount());
        assertEquals(1, eventos.get());
    }

    @Test
    void isCellEditable_siempreFalse() {
        CientificoTableModel model = new CientificoTableModel();
        model.setCientificos(List.of(cientifico("id-1", "Uno")));

        for (int columna = 0; columna < model.getColumnCount(); columna++) {
            assertFalse(model.isCellEditable(0, columna));
        }
    }

    @Test
    void getValueAt_exponeLosCamposDelCientifico() {
        CientificoTableModel model = new CientificoTableModel();
        model.setCientificos(List.of(cientifico("id-1", "Marie Curie")));

        assertEquals("id-1", model.getValueAt(0, 0));
        assertEquals("Marie Curie", model.getValueAt(0, 1));
        assertEquals("Nacionalidad", model.getValueAt(0, 2));
        assertEquals("Física", model.getValueAt(0, 3));
        assertEquals(LocalDate.of(1900, 1, 1), model.getValueAt(0, 4));
        assertEquals(1, model.getValueAt(0, 5));
    }

    @Test
    void getCientificoAt_devuelveLaEntidadDeLaFila() {
        CientificoTableModel model = new CientificoTableModel();
        Cientifico einstein = cientifico("id-1", "Einstein");
        model.setCientificos(List.of(einstein));

        assertSame(einstein, model.getCientificoAt(0));
        assertThrows(IndexOutOfBoundsException.class, () -> model.getCientificoAt(1));
    }

    @Test
    void getColumnClass_tipaLasColumnasParaOrdenarCorrectamente() {
        CientificoTableModel model = new CientificoTableModel();

        assertEquals(String.class, model.getColumnClass(0));
        assertEquals(LocalDate.class, model.getColumnClass(4));
        assertEquals(Integer.class, model.getColumnClass(5));
    }

    @Test
    void columnaAportes_ordenaComoNumeroNoComoTexto() {
        CientificoTableModel model = new CientificoTableModel();
        model.setCientificos(List.of(cientificoConAportes("id-10", 10), cientificoConAportes("id-2", 2)));
        TableRowSorter<CientificoTableModel> sorter = new TableRowSorter<>(model);

        sorter.toggleSortOrder(5);

        assertEquals("id-2", model.getCientificoAt(sorter.convertRowIndexToModel(0)).getId());
        assertEquals("id-10", model.getCientificoAt(sorter.convertRowIndexToModel(1)).getId());
    }

    private static Cientifico cientificoConAportes(String id, int cantidad) {
        List<AporteCientifico> aportes = new java.util.ArrayList<>();
        for (int i = 0; i < cantidad; i++) {
            aportes.add(new AporteCientifico(id + "-a" + i, "Aporte " + i, "Descripción", 1900,
                    TipoAporte.TEORIA));
        }
        return new Cientifico(id, "Nombre " + id, "Nacionalidad", LocalDate.of(1900, 1, 1), null,
                AreaConocimiento.FISICA, "Síntesis", aportes);
    }
}
