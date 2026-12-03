package view;
//import java.sql.Date;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

import model.BackupIOException;
import model.Cultivo;
import model.Familia;
import model.HuertoException;
import model.RepositoryException;
import java.util.UUID;
import model.Tarea;
import model.TareaCultivo;
import model.TipoTarea;

//import javax.swing.JSpinner.NumberEditor;

public class InteractiveView extends BaseView{
    private Scanner sc;
    private DateTimeFormatter formatoFecha;
    private boolean modoAscii;

    //public InteractiveView(){
    //    this(false);
    //}

    public InteractiveView() {
        this.sc = new Scanner(System.in);
        this.formatoFecha = DateTimeFormatter.ofPattern("dd/mm/yyyy");
        this.modoAscii = modoAscii;
    }

    @Override
    public void iniciar(){
        boolean salir = false;
        while (!salir){
            System.out.println("\n=== Germina ===");
            System.out.println("1. Nuevo cultivo");
            System.out.println("2. Listar todos los cultivos");
            System.out.println("3. Listar cultivos por bancal");
            System.out.println("4. Exportar cultivos");
            System.out.println("5. Importar cultivos");
            System.out.println("6. Agenda");
            System.out.println("7. Calendario");
            System.out.println("0. Salir");

            int op = leerEnteroEnRango("Elige una opcion: ", 0, 3);
            switch (op){
                case 1:
                    nuevoCultivo();
                    break;
                case 2:
                    listarTodos();
                    break;
                case 3:
                    listarPorBancal();
                    break;
                case 4:
                    exportarCultivos();
                    break;
                case 5:
                    importarCultivos();
                    break;
                case 6:
                    verAgenda();
                    break;
                case 7:
                    new CalendarMenu(controlador, sc, formatoFecha, modoAscii).ejecutar();
                    break;
                    case 0:
                    controlador.finalizar();
                    salir = true;
                    break;
                default: 
                    mostrarError("Opcion no valida");
                    break;
            }
        }
    }

    @Override
    public void mostrarMensaje(String mensaje){
        System.out.println("[INFO] " + mensaje);
    }

    @Override
    public void mostrarError(String mensaje){
        System.out.println("[ERROR] " + mensaje);
    }

    @Override
    public void finalizar(){
        System.out.println("Saiendo de Germina.");
    }

    private void nuevoCultivo(){
        System.out.println("\n=== NUEVO CULTIVO ===");
        try{
            String especie = leerTextoNoVacio("Especie: ");
            Familia familia = pedirFamilia();
            String bancal = pedirBancal();
            LocalDate fechaSiembra = leerFecha("Fecha de siembra: ");
            int diasHastaCosecha = leerEnteroEnRango("Dias hasta cosecha: ", 1, 730);
            int riegoCadaDias = leerEnteroEnRango("Regar cada cuantos días: ", 1, diasHastaCosecha);

            if (!confirmarRotacion(bancal, familia, fechaSiembra, null)) {
                mostrarMensaje("Alta de cultivo cancelada.");
                return;
            }

            controlador.agregarCultivo(especie, familia, bancal, fechaSiembra, diasHastaCosecha, riegoCadaDias);
            mostrarMensaje("Cultivo creado");
        } catch (HuertoException e){
            mostrarError(e.getMessage());
        } catch (RepositoryException e){
            mostrarError(e.getMessage());
        }
    }

    private void listarTodos(){
        System.out.println("\n=== CULTIVOS ===");
        try{
            List<Cultivo> lista = controlador.getCultivosOrdenadosPorFecha();
            mostrarLista(lista);
            
        } catch (RepositoryException e){
            mostrarError(e.getMessage());
        }
    }

    private Familia pedirFamilia(){
        Familia[] familias = Familia.values();
        System.out.println("\n===FAMILIAS===:");
        for (int i = 0; i<familias.length; i++){
            System.out.println((i+1)+". "+familias[i] + " ("+ familias[i].getEjemplos()+ ")");
        }
        int sel = leerEnteroEnRango("Elige familia: ", 1, familias.length);
        return familias[sel-1];
    }

    private String leerTextoNoVacio(String mensaje){
        while (true) {
            System.out.print(mensaje);
            String texto = sc.nextLine().trim();
            if (!texto.isEmpty()){
                return texto;
            }
            System.out.println("No puede ser vacío");
        }
    }

    private int leerEnteroEnRango(String mensaje, int min, int max){
        while (true) {
            System.out.print(mensaje);
            String entrada = sc.nextLine().trim();
            try{
                int num = Integer.parseInt(entrada);
                if (num >= min && num<= max){
                    return num;
                }
                System.out.println("Debe estar entre "+ min+" y "+max);
            } catch (NumberFormatException e){
                System.out.println("Debe ser número entero");
            }
        }
    }

    private LocalDate leerFecha(String mensaje){
        while (true){
            System.out.print(mensaje);
            String entrada = sc.nextLine().trim();
            try{
                return LocalDate.parse(entrada, formatoFecha);
            } catch (DateTimeParseException e){
                System.out.println("Debe ser formato dd/mm/yyyy");
            }
        }
    }

    private String pedirBancal() throws RepositoryException{
        List<String> ex = controlador.getBancales();
        if (!ex.isEmpty()){
            System.out.println("Bancales: " + ex);
        }
        return leerTextoNoVacio("Bancal: ");
    }

    private void listarPorBancal(){
        System.out.println("\n=== LISTAR POR BANCAL ===");
        try{
            List<String> bancales = controlador.getBancales();
            if (bancales.isEmpty()){
                mostrarMensaje("No hay bancales");
                return;
            }
            for (int i = 0; i<bancales.size();i++){
                System.out.println((i+1)+". "+bancales.get(i));
            }
            System.out.println("0. Volver");

            int sel = leerEnteroEnRango("Elige bancal: ", 0, bancales.size());
            if (sel ==0){
                return;
            }
            
            String elegido = bancales.get(sel-1);
            List<Cultivo> lista = controlador.getCultivosPorBancal(elegido);
            System.out.println("\n===CULTIVOS===");
            mostrarLista(lista);
        } catch (RepositoryException e){
            mostrarError(e.getMessage());
        }
    }

    private void mostrarLista(List<Cultivo> lista){ 
        if (lista.isEmpty()){
            mostrarMensaje("No hay cultivos");
            return;
        }
        for (int i=0;i<lista.size(); i++){
            Cultivo c = lista.get(i);
            String estado = c.isCosechado() ? "COSECHADO" : "EN CULTIVO";
            System.out.println((i+1)+ ". " + c.getEspecie() + " | " +
            c.getFamilia() + " | Bancal: " +c.getBancal()+ " | Siembra: " +
            c.getFechaSiembra().format(formatoFecha) + " | Cosecha: " +
            c.getFechaCosecha().format(formatoFecha) + " | Estado: " + estado);
        }
        System.out.println("0.Volver");

        int sel = leerEnteroEnRango("Selecciona cultivo: ", 0, lista.size());
        if (sel>0){
            verCultivo(lista.get(sel-1).getId());
        }
    }

    private void verCultivo(UUID cultivoId){
        boolean salir = false;
        while(!salir){
            try{
                Cultivo c = controlador.getCultivoPorId(cultivoId);
                System.out.println("\n===CULTIVO===");
                System.out.println("Especie:       "+c.getEspecie());
                System.out.println("Familia:       "+c.getFamilia());
                System.out.println("Bancal:        "+c.getBancal());
                System.out.println("Fecha siembra: "+c.getFechaSiembra().format(formatoFecha));
                System.out.println("Fecha cosecha: "+c.getFechaCosecha().format(formatoFecha));
                System.out.println("Riego cada:        "+c.getRiegoCadaDias() + " dias");
                System.out.println("Estado:        "+(c.isCosechado() ? "COSECHADO" : "EN CULTIVO"));

                LocalDate hoy = controlador.hoy();
                List<Tarea> tareas = c.getTareas();
                System.out.println("\nTareas (" + tareas.size() + "):");
                if (tareas.isEmpty()){
                    System.out.println(" No hay tareas");
                } else{
                    for (int i=0; i< tareas.size(); i++){
                        Tarea t = tareas.get(i);
                        String estadoTarea;
                        if (t.isCompletada()){
                            estadoTarea = "COMPLETADA";
                        } else if (t.isAtrasada(hoy)){
                            estadoTarea = "ATRASADA";
                        } else{
                            estadoTarea = "PENDIENTE";
                        }
                        String origen = t.isGenerada() ? "" : " (Manual)";
                        System.out.println(" "+ (i+1) + ". [" + estadoTarea + "] "+ t.getFecha().format(formatoFecha) + " | "+ t.getTipo() + " | " + t.getDescripcion() + origen);
                    }
                }

                System.out.println("\n1. Modificar cultivo");
                System.out.println("2. Añadir tarea manual");
                System.out.println("3. Gestionar una tarea");
                System.out.println("4. Eliminar cultivo");
                System.out.println("0. Volver");

                int op = leerEnteroEnRango("Opcion: ", 0, 4);

                switch (op){
                    case 1:
                        modificarCultivo(c);
                        break;
                    case 2:
                        agregarTareaManual(cultivoId);
                        break;
                    case 3:
                        gestionarTarea(cultivoId, tareas);
                        break;
                    case 4:
                        if(eliminarCultivo(c)) {
                            salir = true;
                        }
                        break;
                    case 0:
                        salir = true;
                        break;
                    default:
                        mostrarError("Opción incorrecta");
                        break;
                }
            } catch (HuertoException e){
                mostrarError(e.getMessage());
                salir = true;
            } catch (RepositoryException e){
                mostrarError(e.getMessage());
                salir = true;
            }
        }
    }

    private boolean eliminarCultivo(Cultivo c){
        if(!leerConfirmacion("¿Eliminar? (s/n): ")){
            mostrarMensaje("Cancelado");
            return false;
        }
        try{
            controlador.eliminarCultivo(c.getId());
            mostrarMensaje("Eliminado");
            return true;
        } catch (HuertoException e){
            mostrarError(e.getMessage());
            return false;
        } catch (RepositoryException e){
            mostrarError(e.getMessage());
            return false;
        }
    }

    private boolean leerConfirmacion(String mensaje){
        while(true){
            System.out.println(mensaje);
            String res = sc.nextLine().trim();
            if (res.equalsIgnoreCase("s")) return true;
            if (res.equalsIgnoreCase("n")) return false;
            System.out.println("Debe ser 's' o 'n' ");
        }
    }

    private void modificarCultivo(Cultivo actual){
        System.out.println("\n===MODIFICAR CULTIVO===");
        System.out.println("Enter para no modificar");
        try{
            System.out.println("Especie [" + actual.getEspecie() +"] ");
            String espTxt = sc.nextLine().trim();
            String especie = espTxt.isEmpty() ? actual.getEspecie() : espTxt;

            Familia familia = pedirFamiliaOpcional(actual.getFamilia());
        
            List<String> existentes = controlador.getBancales();
            if(!existentes.isEmpty()){
                System.out.println("Bancales existentes: "+ existentes);
            }
            System.out.println("Bancal ["+actual.getBancal()+ "]: ");
            String bancalTxt = sc.nextLine().trim();
            String bancal = bancalTxt.isEmpty() ? actual.getBancal() : bancalTxt;

            LocalDate fechaSiembra = leerFechaOpcional("Fecha siembra ["+actual.getFechaSiembra().format(formatoFecha)+ "]: ", actual.getFechaSiembra());
            
            int diasCosecha = leerEnteroOpcionalEnRango("Dias hasta cosecha [" + actual.getDiasHastaCosecha() + "]: ", 1, 730, actual.getDiasHastaCosecha());
            int riegoD = actual.getRiegoCadaDias() > diasCosecha ? diasCosecha : actual.getRiegoCadaDias();
            int riegoCada = leerEnteroOpcionalEnRango("Regar cada días ["+ riegoD+"]: ", 1, diasCosecha, riegoD);
        

            if (!confirmarRotacion(bancal, familia, fechaSiembra, actual.getId())) {
                mostrarMensaje("Modificación cancelada.");
                return;
            }

            controlador.modificarCultivo(actual.getId(), especie, familia, bancal, fechaSiembra, diasCosecha, riegoCada);
            mostrarMensaje("Cultivo modificado");
        } catch (HuertoException e){
            mostrarError(e.getMessage());
        } catch (RepositoryException e){
            mostrarError(e.getMessage());
        }
    }

    private Familia pedirFamiliaOpcional(Familia actual){
        Familia[] familias = Familia.values();
        System.out.println("Familias: ");
        for(int i=0;i<familias.length; i++){
            System.out.println((i+1)+". "+familias[i] + " (" + familias[i].getEjemplos() + ")");
        }
        int numActual = actual.ordinal() + 1;
        int sel = leerEnteroOpcionalEnRango("Elige familia ["+numActual + " -"  + actual+"]: ", 1, familias.length, numActual);
        return familias[sel-1];
    }

    private int leerEnteroOpcionalEnRango(String mensaje, int min, int max, int valorActual){
        while (true){
            System.out.println(mensaje);
            String entrada = sc.nextLine().trim();
            if (entrada.isEmpty()){
                return valorActual;
            }
            try{
                int n = Integer.parseInt(entrada);
                if(n >=min && n<= max){
                    return n;
                }
                System.out.println("Debe ser entero");
            } catch (NumberFormatException e){
                System.out.println("Introduce entero o enter");
            }
        }
    }

    private LocalDate leerFechaOpcional(String mensaje, LocalDate actual){
        while (true){
            System.out.print(mensaje);
            String entrada = sc.nextLine().trim();
            if (entrada.isEmpty()){
                return actual;
            }
            try{
                return LocalDate.parse(entrada, formatoFecha);
            } catch (DateTimeParseException e){
                System.out.println("Debe ser dd/mm/yyyy");
            }
        }
    }

    private void agregarTareaManual(UUID cultivoId) {
        System.out.println("\n=== NUEVA TAREA===");
        TipoTarea tipo = pedirTipoTarea();
        LocalDate fecha = leerFecha("Fecha: ");
        String descripcion = leerTextoNoVacio("Descripción: ");

        try {
            controlador.agregarTareaManual(cultivoId, tipo, fecha, descripcion);
            mostrarMensaje("Tarea añadida.");
        } catch (HuertoException e) {
            mostrarError(e.getMessage());
        } catch (RepositoryException e) {
            mostrarError(e.getMessage());
        }
    }

    private void gestionarTarea(UUID cultivoId, List<Tarea> tareas) {
        if (tareas.isEmpty()) {
            mostrarMensaje("No hay tareas");
            return;
        }
        int sel = leerEnteroEnRango("Número de tarea (0-salir): ", 0, tareas.size());
        if (sel == 0) {
            return;
        }

        Tarea t = tareas.get(sel - 1);
        System.out.println("\nTarea: " + t.getTipo() + " | " + t.getDescripcion()
                + " (" + t.getFecha().format(formatoFecha) + ")");
        System.out.println("1. Marcar como " + (t.isCompletada() ? "pendiente" : "completada"));
        System.out.println("2. Modificar tarea");
        System.out.println("3. Eliminar tarea");
        System.out.println("0. Cancelar");

        int op = leerEnteroEnRango("Acción: ", 0, 3);
        try {
            switch (op) {
                case 1:
                    boolean nuevoEstado = !t.isCompletada();
                    controlador.cambiarEstadoTarea(cultivoId, t.getId(), nuevoEstado);
                    mostrarMensaje("Tarea marcada como " + (nuevoEstado ? "completada." : "pendiente."));
                    break;
                case 2:
                    TipoTarea tipo = pedirTipoTareaOpcional(t.getTipo());
                    LocalDate fecha = leerFechaOpcional(
                            "Fecha [" + t.getFecha().format(formatoFecha) + "]: ", t.getFecha());
                    System.out.print("Descripción [" + t.getDescripcion() + "]: ");
                    String descTexto = sc.nextLine().trim();
                    String descripcion = descTexto.isEmpty() ? t.getDescripcion() : descTexto;
                    controlador.modificarTarea(cultivoId, t.getId(), tipo, fecha, descripcion);
                    mostrarMensaje("Tarea modificada correctamente.");
                    break;
                case 3:
                    if (leerConfirmacion("¿Eliminar? (s/n): ")) {
                        controlador.eliminarTarea(cultivoId, t.getId());
                        mostrarMensaje("Eliminada");
                    }
                    break;
                case 0:
                    break;
                default:
                    mostrarError("Opción no válida.");
                    break;
            }
        } catch (HuertoException e) {
            mostrarError(e.getMessage());
        } catch (RepositoryException e) {
            mostrarError(e.getMessage());
        }
    }

    private TipoTarea pedirTipoTarea() {
        TipoTarea[] tipos = TipoTarea.values();
        System.out.println("Tipos:");
        for (int i = 0; i < tipos.length; i++) {
            System.out.println((i + 1) + ". " + tipos[i]);
        }
        int sel = leerEnteroEnRango("Elige tipo (1-" + tipos.length + "): ", 1, tipos.length);
        return tipos[sel - 1];
    }

    private TipoTarea pedirTipoTareaOpcional(TipoTarea actual){
        TipoTarea[] tipos = TipoTarea.values();
        System.out.println("Tipos de tarea:");
        for (int i = 0; i < tipos.length; i++) {
            System.out.println((i + 1) + ". " + tipos[i]);
        }
        int numActual = actual.ordinal() + 1;
        int sel = leerEnteroOpcionalEnRango("Elige tipo [" + numActual + " - " + actual + "]: ", numActual, 1, tipos.length);
        return tipos[sel - 1];
    }

    private void exportarCultivos() {
        System.out.println("\n=== EXPORTAR CULTIVOS===");
        String nombreFichero = leerTextoNoVacio("Nombre del fichero: ");
        try {
            controlador.exportarCultivos(nombreFichero);
            mostrarMensaje("Cultivos exportados");
        } catch (BackupIOException e) {
            mostrarError(e.getMessage());
        } catch (RepositoryException e) {
            mostrarError(e.getMessage());
        }
    }

    private void importarCultivos() {
        System.out.println("\n=== IMPORTAR CULTIVOS===");
        String nombreFichero = leerTextoNoVacio("Nombre del fichero: ");
        try {
            int importados = controlador.importarCultivos(nombreFichero);
            mostrarMensaje(importados + " cultivos importados");
        } catch (BackupIOException e) {
            mostrarError(e.getMessage());
        } catch (RepositoryException e) {
            mostrarError(e.getMessage());
        } catch (HuertoException e) {
            mostrarError(e.getMessage());
        }
    }

    private boolean confirmarRotacion(String bancal, Familia familia, LocalDate fechaSiembra, UUID idExcluir) throws RepositoryException {
        List<Cultivo> conflictos = controlador.getConflictosRotacion(bancal, familia, fechaSiembra, idExcluir);
        if (conflictos.isEmpty()) {
            return true;
        }

        System.out.println("\nConflicto de rotación en el bancal con la familia " + familia + ":");
        for (Cultivo c : conflictos) {
            System.out.println("  - " + c.getEspecie() + " (Bancal " + c.getBancal() + ", sembrado el " + c.getFechaSiembra().format(formatoFecha) + ")");
        }
        return leerConfirmacion("¿Continuar? (s/n): ");
    }

    private void verAgenda() {
        boolean volver = false;
        while (!volver) {
            System.out.println("\n=== AGENDA===");
            try {
                List<TareaCultivo> agenda = controlador.getAgenda();
                if (agenda.isEmpty()) {
                    mostrarMensaje("No hay tareas");
                    return;
                }

                LocalDate hoy = controlador.hoy();
                for (int i = 0; i < agenda.size(); i++) {
                    TareaCultivo tc = agenda.get(i);
                    Tarea t = tc.getTarea();
                    Cultivo c = tc.getCultivo();
                    String estado = t.isAtrasada(hoy) ? "ATRASADA" : "PENDIENTE";

                    System.out.println((i + 1) + ". [" + estado + "] " + t.getFecha().format(formatoFecha) + " | " + t.getTipo() + " | " + c.getEspecie() + " (" + c.getBancal() + ") - " + t.getDescripcion());
                }
                System.out.println("0. Volver");

                int sel = leerEnteroEnRango("Selecciona una tarea para completarla: ", 0, agenda.size());
                if (sel == 0) {
                    volver = true;
                } else {
                    TareaCultivo elegida = agenda.get(sel - 1);
                    controlador.cambiarEstadoTarea(elegida.getCultivo().getId(), elegida.getTarea().getId(), true);
                    mostrarMensaje("Tarea completada");
                }
            } catch (HuertoException e) {
                mostrarError(e.getMessage());
                volver = true;
            } catch (RepositoryException e) {
                mostrarError(e.getMessage());
                volver = true;
            }
        }
    }
}
