package view;
import controller.Controller;
import es.usal.progiii.tools.Esdia;
import es.usal.progiii.calendar.ConsoleCalendar;
import es.usal.progiii.calendar.EventStyle;
import model.Cultivo;
import model.RepositoryException;
import model.Tarea;
import model.TareaCultivo;
import model.TipoTarea;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import java.util.Scanner;

public class CalendarMenu {
    private ConsoleCalendar calendario;
    private LocalDate referencia;
    private String filtroBancal;
    private TipoTarea filtroTipo;

    private Controller controlador;
    private Scanner sc;
    private DateTimeFormatter formatoFecha;
    private boolean vistaMensual;

    public CalendarMenu(Controller controlador, Scanner sc, DateTimeFormatter formatoFecha, boolean modoAscii){
        this.calendario = new ConsoleCalendar();
        this.calendario.setModoAscii(modoAscii);
        this.controlador = controlador;
        this.sc = sc;
        this.formatoFecha = formatoFecha;
        this.referencia = controlador.hoy();
        this.filtroBancal = null;
        this.filtroTipo = nullM
        this.vistaMensual = true;
    }

    public void ejecutar(){
        boolean voler = false;
        while (!salir){
            dibujarCalendario();
            System.out.println("\n===CALENDARIO===");
            System.out.println("1. Vista mensual");
            System.out.println("2. Vista semanal");
            System.out.println("3. Anterior");
            System.out.println("4. Siguiente");
            System.out.println("5. Ir a una fecha");
            System.out.println("6. Volver a hoy");
            System.out.println("7. Filtrar por bancal");
            System.out.println("8. Filtrar por tipo de tarea");
            System.out.println("9. Quitar filtros");
            System.out.println("0. Volver al menú");

            int opcion = leerEnteroEnRango("Opción: ", 0, 6);
            switch (opcion) {
                case 1:
                    vistaMensual = true;
                    break;
                case 2:
                    vistaMensual = false;
                    break;
                case 3:
                    referencia = vistaMensual ? referencia.minusMonths(1) : referencia.minusWeeks(1);
                    break;
                case 4:
                    referencia = vistaMensual ? referencia.plusMonths(1) : referencia.plusWeeks(1);
                    break;
                case 5:
                    referencia = leerFecha("Fecha: ");
                    break;
                case 6:
                    referencia = controlador.hoy();
                    break;
                case 7:
                    seleccionarFiltroBanca();
                    break;
                case 8:
                    seleccionarFiltroTipo();
                    break;
                case 9:
                    filtroBancal = null;
                    filtroTipo = null;
                    break;
                case 0:
                    salir = true;
                    break;
                default:
                    System.out.println("Opcion incorrecta");
                    break;
            }
        }
    }

    private void dibujarCalendario(){
        LocalDate hoy = controlador.hoy();
        LocalDate desde;
        LocalDate hasta;

        if (vistaMensual) {
            YearMonth mes = YearMonth.from(referencia);
            desde = mes.atDay(1);
            hasta = mes.atEndOfMonth();
        } else {
            desde = referencia.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
            hasta = desde.plusDays(6);
        }

        calendario.limpiarEventos();
        calendario.setHoy(hoy);
        calendario.setSubtitulo(construirSubtitulo());

        try {
            List<TareaCultivo> tareas = controlador.getTareas(desde, hasta, filtroBancal, filtroTipo);
            for (TareaCultivo tc : tareas) {
                Tarea t = tc.getTarea();
                Cultivo c = tc.getCultivo();

                EventStyle estilo;
                if (t.isCompletada()) {
                    estilo = EventStyle.COMPLETADO;
                } else if (t.isAtrasada(hoy)) {
                    estilo = EventStyle.ATRASADO;
                } else {
                    estilo = EventStyle.NORMAL;
                }

                String texto = t.getTipo() + " " + c.getEspecie() + " (" + c.getBancal() + ")";
                calendario.agregarEvento(t.getFecha(), texto, estilo);
            }

            System.out.println();
            if (vistaMensual) {
                calendario.imprimirMes(YearMonth.from(referencia));
            } else {
                calendario.imprimirSemana(referencia);
            }
        } catch (RepositoryException e) {
            System.out.println("No cargaron las tareas: " + e.getMessage());
        }
    }

    private int leerEnteroEnRango(String mensaje, int min, int max) {
        while (true) {
            System.out.print(mensaje);
            String entrada = sc.nextLine().trim();
            try {
                int num = Integer.parseInt(entrada);
                if (num >= min && num <= max) {
                    return num;
                }
                System.out.println("Numero entre " + min +" y " + max);
            } catch (NumberFormatException e) {
                System.out.println("Debe ser entero");
            }
        }
    }

    private LocalDate leerFecha(String mensaje) {
        while (true) {
            System.out.print(mensaje);
            String entrada = sc.nextLine().trim();
            try {
                return LocalDate.parse(entrada, formatoFecha);
            } catch (DateTimeParseException e) {
                System.out.println("Debe ser dd/mm/yyyy.");
            }
        }
    }

    private String construirSubtitulo() {
        String bancalTxt = (filtroBancal == null) ? "todos" : filtroBancal;
        String tipoTxt = (filtroTipo == null) ? "todos" : filtroTipo.name();
        return "Bancal: " + bancalTxt + " | Tipo: " + tipoTxt;
    }

    private void seleccionarFiltroBancal() {
        try {
            List<String> bancales = controlador.getBancales();
            if (bancales.isEmpty()) {
                System.out.println("No hay bancales");
                return;
            }
            System.out.println("\nBancales:");
            System.out.println("0. Todos");
            for (int i = 0; i < bancales.size(); i++) {
                System.out.println((i + 1) + ". " + bancales.get(i));
            }
            int sel = leerEnteroEnRango("Elige bancal: ", 0, bancales.size());
            if (sel == 0) {
                filtroBancal = null;
            } else {
                filtroBancal = bancales.get(sel - 1);
            }
        } catch (RepositoryException e) {
            System.out.println("No hay bancales: " + e.getMessage());
        }
    }

    private void seleccionarFiltroTipo() {
        TipoTarea[] tipos = TipoTarea.values();
        System.out.println("\nTipos de tarea:");
        System.out.println("0. Todos");
        for (int i = 0; i < tipos.length; i++) {
            System.out.println((i + 1) + ". " + tipos[i]);
        }
        int sel = leerEnteroEnRango("Elige tipo: ", 0, tipos.length);
        if (sel == 0) {
            filtroTipo = null;
        } else {
            filtroTipo = tipos[sel - 1];
        }
    }
}
