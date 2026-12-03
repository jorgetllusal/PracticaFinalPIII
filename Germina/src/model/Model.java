package model;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Collections;
import java.util.Comparator;
import java.util.UUID;

public class Model {
    private IRepository repositorio;
    private boolean guardarOperacion;
    private IBackupIO exportador;

    public Model(IRepository repositorio, boolean guardarOperacion, IBackupIO exportador) {
        this.repositorio = repositorio;
        this.guardarOperacion = guardarOperacion;
        this.exportador = exportador;
    }

    public static String normalizarBancal(String bancal){
        if (bancal == null) {
            return "";
        }
        return bancal.trim().toUpperCase();
    }

    public Cultivo agregarCultivo(String especie, Familia familia, String bancal, LocalDate fechaSiembra, int diasHastaCosecha, int riegoCadaDias) throws HuertoException, RepositoryException {
        String bancalN = normalizarBancal(bancal);
        validarDatosCultivo(especie, familia, bancalN, fechaSiembra, diasHastaCosecha, riegoCadaDias);
        
        Cultivo nuevo = new Cultivo(especie.trim(), familia, bancalN, fechaSiembra, diasHastaCosecha, riegoCadaDias);
        generarTareas(nuevo);
        Cultivo guardado = repositorio.agregarCultivo(nuevo);
        guardarSiToca();
        return guardado;
    }

    public List<Cultivo> getCultivosOrdenadorPorFecha() throws RepositoryException {
        ArrayList<Cultivo> lista = repositorio.getTodosLosCultivos();
        Collections.sort(lista, new Comparator<Cultivo>(){
            @Override
            public int compare(Cultivo c1, Cultivo c2) {
                return c2.getFechaSiembra().compareTo(c1.getFechaSiembra());
            }
        });
        return lista;
    }

    private void validarDatosCultivo(String especie, Familia familia, String bancalN, LocalDate fechaSiembra, int diasHastaCosecha, int riegoCadaDias) throws HuertoException, RepositoryException {
        if (especie == null || especie.trim().isEmpty()) {
            throw new HuertoException("No puede estar vacío");
        }
        if (familia == null) {
            throw new HuertoException("No puede estar vacío");
        }
        if (bancalN.isEmpty()) {
            throw new HuertoException("No puede estar vacío");
        }
        if (fechaSiembra == null) {
            throw new HuertoException("No puede estar vacío");
        }
        if (diasHastaCosecha < 1 || diasHastaCosecha > 730) {
            throw new HuertoException("Debe estar entre 1 y 730");
        }
        if (riegoCadaDias < 1 || riegoCadaDias > diasHastaCosecha) {
            throw new HuertoException("Debe estar entre 1 y "+ diasHastaCosecha);
        }
    }

    public List<String> getBancales() throws RepositoryException{
        ArrayList<String> bancales = new ArrayList<>();
        for (Cultivo c : repositorio.getTodosLosCultivos()){
            String b = c.getBancal();
            if (b !=null && !b.isEmpty() && !bancales.contains(b)){
                bancales.add(b);
            }
            Collections.sort(bancales);
            return bancales;
        }
        return bancales;
    }

    public List<Cultivo> getCultivosPorBancal(String bancal) throws RepositoryException{
        String bancalN = normalizarBancal(bancal);
        ArrayList<Cultivo> resultado = new ArrayList<>();
        for (Cultivo c : getCultivosOrdenadorPorFecha()){
            if (bancalN.equals(c.getBancal())){
                resultado.add(c);
            }
        }
        return resultado;
    }

    public Cultivo getCultivoPorId(UUID cultivoId) throws HuertoException, RepositoryException{
        if (cultivoId == null){
            throw new HuertoException("No válido");
        }
        for(Cultivo c : repositorio.getTodosLosCultivos()){
            if(cultivoId.equals(c.getId())){
                ordenarTareas(c.getTareas());
                return c;
            }
        }
        throw new HuertoException("No se encuentra el cultivo");
    }

    public void eliminarCultivo(UUID cultivoId) throws HuertoException, RepositoryException{
        Cultivo c = getCultivoPorId(cultivoId);
        repositorio.eliminarCultivo(c);
        guardarSiToca();
    }

    public void modificarCultivo(UUID cultivoId, String especie, Familia familia, String bancal, LocalDate fechaSiembra, int diasHastaCosecha, int riegoCadaDias) throws HuertoException, RepositoryException{
        Cultivo c = getCultivoPorId(cultivoId);
        String bancalN = normalizarBancal(bancal);
        validarDatosCultivo(especie, familia, bancalN, fechaSiembra, diasHastaCosecha, riegoCadaDias);
        

        String especieL = especie.trim();
        boolean debeRegenerar = !c.getEspecie().equals(especieL) || !c.getFechaSiembra().equals(fechaSiembra) || c.getDiasHastaCosecha() != diasHastaCosecha || c.getRiegoCadaDias() != riegoCadaDias;
        
        c.setEspecie(especieL);
        c.setFamilia(familia);
        c.setBancal(bancalN);
        c.setFechaSiembra(fechaSiembra);
        c.setDiasHastaCosecha(diasHastaCosecha);
        c.setRiegoCadaDias(riegoCadaDias);

        if (debeRegenerar) regenerarTareas(c);

        sincronizarEstadoCosecha(c);
        ordenarTareas(c.getTareas());
        repositorio.modificarCultivo(c);
        guardarSiToca();
    }

    public LocalDate hoy(){
        return LocalDate.now();
    }

    public void generarTareas(Cultivo cultivo){
        LocalDate siembra = cultivo.getFechaSiembra();
        int diasCosecha = cultivo.getDiasHastaCosecha();
        int cadaDias = cultivo.getRiegoCadaDias();
        String especie = cultivo.getEspecie();

        List<Tarea> tareas = cultivo.getTareas();
        tareas.add(new Tarea(TipoTarea.SIEMBRA, siembra, "Siembra de " + especie, true));
        
        for(int dia = cadaDias; dia < diasCosecha; dia += cadaDias){
            tareas.add(new Tarea(TipoTarea.RIEGO, siembra.plusDays(dia), "Riego de " + especie, true));
        }

        tareas.add(new Tarea(TipoTarea.ABONADO, siembra.plusDays(diasCosecha/2), "Abonado de " + especie, true));
        tareas.add(new Tarea(TipoTarea.COSECHA, cultivo.getFechaCosecha(), "Cosecha de " + especie, true));

        ordenarTareas(tareas);
    }

    private void ordenarTareas(List<Tarea> tareas){
        Collections.sort(tareas, new Comparator<Tarea>(){
            @Override
            public int compare(Tarea t1, Tarea t2){
                return t1.getFecha().compareTo(t2.getFecha());
            }
        });
    }

    public Tarea agregarTareaManual(UUID cultivoId, TipoTarea tipo, LocalDate fecha, String descripcion)
            throws HuertoException, RepositoryException {
        Cultivo c = getCultivoPorId(cultivoId);
        validarDatosTarea(tipo, fecha, descripcion);

        Tarea nueva = new Tarea(tipo, fecha, descripcion.trim(), false);
        c.getTareas().add(nueva);
        ordenarTareas(c.getTareas());
        repositorio.modificarCultivo(c);
        guardarSiToca();
        return nueva;
    }

    public void cambiarEstadoTarea(UUID cultivoId, UUID tareaId, boolean completada)
            throws HuertoException, RepositoryException {
        Cultivo c = getCultivoPorId(cultivoId);
        Tarea t = buscarTareaEnCultivo(c, tareaId);

        t.setCompletada(completada);
        sincronizarEstadoCosecha(c);
        repositorio.modificarCultivo(c);
        guardarSiToca();
    }

    private void validarDatosTarea(TipoTarea tipo, LocalDate fecha, String descripcion)
            throws HuertoException {
        if (tipo == null) {
            throw new HuertoException("Debe haber tipo de tarea");
        }
        if (fecha == null) {
            throw new HuertoException("Debe haber fecha");
        }
        if (descripcion == null || descripcion.trim().isEmpty()) {
            throw new HuertoException("Debe haber descipcion");
        }
    }

    private Tarea buscarTareaEnCultivo(Cultivo c, UUID tareaId) throws HuertoException {
        if (tareaId == null) {
            throw new HuertoException("Id incorrecto");
        }
        for (Tarea t : c.getTareas()) {
            if (tareaId.equals(t.getId())) {
                return t;
            }
        }
        throw new HuertoException("La tarea no es del cultivo");
    }

    private void sincronizarEstadoCosecha(Cultivo c) {
        boolean cosechado = false;
        for (Tarea t : c.getTareas()) {
            if (t.getTipo() == TipoTarea.COSECHA && t.isCompletada()) {
                cosechado = true;
                break;
            }
        }
        c.setCosechado(cosechado);
    }

    public void modificarTarea(UUID cultivoId, UUID tareaId, TipoTarea tipo, LocalDate fecha, String descripcion) throws HuertoException, RepositoryException{
        Cultivo c = getCultivoPorId(cultivoId);
        Tarea t = buscarTareaEnCultivo(c, tareaId);
        validarDatosTarea(tipo, fecha, descripcion);

        t.setTipo(tipo);
        t.setFecha(fecha);
        t.setDescripcion(descripcion.trim());

        sincronizarEstadoCosecha(c);
        ordenarTareas(c.getTareas());
        repositorio.modificarCultivo(c);
        guardarSiToca();
    }

    public void eliminarTarea(UUID cultivoId, UUID tareaId) throws HuertoException, RepositoryException{
        Cultivo c = getCultivoPorId(cultivoId);
        Tarea t = buscarTareaEnCultivo(c, tareaId);

        c.getTareas().remove(t);
        sincronizarEstadoCosecha(c);
        repositorio.modificarCultivo(c);
        guardarSiToca();
    }

    private void regenerarTareas(Cultivo cultivo){
        List<Tarea> tareas = cultivo.getTareas();

        for (int i = tareas.size() - 1; i >= 0; i--) {
            Tarea t = tareas.get(i);
            if (t.isGenerada() && !t.isCompletada()) {
                tareas.remove(i);
            }
        }

        boolean siembraCompletada = false;
        boolean abonadoCompletado = false;
        boolean cosechaCompletada = false;
        ArrayList<LocalDate> riegosCompletados = new ArrayList<>();

        for (Tarea t : tareas) {
            if (!t.isCompletada()) {
                continue;
            }
            if (t.getTipo() == TipoTarea.SIEMBRA) {
                siembraCompletada = true;
            } else if (t.getTipo() == TipoTarea.ABONADO) {
                abonadoCompletado = true;
            } else if (t.getTipo() == TipoTarea.COSECHA) {
                cosechaCompletada = true;
            } else if (t.getTipo() == TipoTarea.RIEGO) {
                riegosCompletados.add(t.getFecha());
            }
        }

        LocalDate siembra = cultivo.getFechaSiembra();
        int diasCosecha = cultivo.getDiasHastaCosecha();
        int cadaDias = cultivo.getRiegoCadaDias();
        String especie = cultivo.getEspecie();

        if (!siembraCompletada) {
            tareas.add(new Tarea(TipoTarea.SIEMBRA, siembra, "Siembra de " + especie, true));
        }

        for (int dia = cadaDias; dia < diasCosecha; dia += cadaDias) {
            LocalDate fechaRiego = siembra.plusDays(dia);
            if (!riegosCompletados.contains(fechaRiego)) {
                tareas.add(new Tarea(TipoTarea.RIEGO, fechaRiego, "Riego de " + especie, true));
            }
        }

        if (!abonadoCompletado) {
            tareas.add(new Tarea(TipoTarea.ABONADO, siembra.plusDays(diasCosecha / 2),
                    "Abonado de " + especie, true));
        }

        if (!cosechaCompletada) {
            tareas.add(new Tarea(TipoTarea.COSECHA, cultivo.getFechaCosecha(),
                    "Cosecha de " + especie, true));
        }

        ordenarTareas(tareas);
    }

    public int cargarDatos() throws RepositoryException {
        repositorio.cargar();
        if (!repositorio.hayDatosPrevios()) {
            return -1;
        }
        return repositorio.getTodosLosCultivos().size();
    }

    public void guardarDatos() throws RepositoryException {
        repositorio.guardar();
    }

    private void guardarSiToca() throws RepositoryException{
        if(guardarOperacion){
            repositorio.guardar();
        }
    }

    public String getDescripcionExportador(){
        return exportador.getDescripcion();
    }

    public void exportarCultivos(String fichero) throws BackupIOException, RepositoryException{
        List<Cultivo> todos = repositorio.getTodosLosCultivos();
        exportador.exportarCultivos(todos, fichero);
    }

    public int importarCultivos(String fichero) throws BackupIOException, RepositoryException, HuertoException{
        List<Cultivo> leidos = exportador.importarCultivos(fichero);
        ArrayList<UUID> idsE = new ArrayList<>();
        for (Cultivo actual : repositorio.getTodosLosCultivos()) {
            idsE.add(actual.getId());
        }

        int importados = 0;
        for (Cultivo c : leidos) {
            if (c == null || c.getId() == null) {
                continue;
            }
            if (idsE.contains(c.getId())) {
                continue;
            }

            String bancalN = normalizarBancal(c.getBancal());
            validarDatosCultivo(c.getEspecie(), c.getFamilia(), bancalN, c.getFechaSiembra(), c.getDiasHastaCosecha(), c.getRiegoCadaDias());
            c.setEspecie(c.getEspecie().trim());
            c.setBancal(bancalN);
            ordenarTareas(c.getTareas());
            sincronizarEstadoCosecha(c);

            repositorio.agregarCultivo(c);
            idsE.add(c.getId());
            importados++;
        }

        if (importados > 0) {
            guardarSiToca();
        }
        return importados;
    }

    public List<Cultivo> getConflictosRotacion(String bancal, Familia familia, LocalDate fechaSiembra, UUID idExcluir) throws RepositoryException {
        ArrayList<Cultivo> conflictos = new ArrayList<>();
        if (familia == null || familia == Familia.OTRAS || fechaSiembra == null) {
            return conflictos;
        }

        String bancalNorm = normalizarBancal(bancal);
        if (bancalNorm.isEmpty()) {
            return conflictos;
        }

        LocalDate limiteInferior = fechaSiembra.minusYears(3);
        LocalDate limiteSuperior = fechaSiembra.plusYears(3);

        for (Cultivo existente : repositorio.getTodosLosCultivos()) {
            if (idExcluir != null && idExcluir.equals(existente.getId())) {
                continue;
            }
            if (existente.getFamilia() == familia && bancalNorm.equals(existente.getBancal()) && existente.getFechaSiembra().isAfter(limiteInferior) && existente.getFechaSiembra().isBefore(limiteSuperior)) {
                conflictos.add(existente);
            }
        }
        return conflictos;
    }

    public List<TareaCultivo> getAgenda() throws RepositoryException {
        LocalDate limite = hoy().plusDays(7);
        ArrayList<TareaCultivo> agenda = new ArrayList<>();

        for (Cultivo c : repositorio.getTodosLosCultivos()) {
            for (Tarea t : c.getTareas()) {
                if (!t.isCompletada() && !t.getFecha().isAfter(limite)) {
                    agenda.add(new TareaCultivo(c, t));
                }
            }
        }

        Collections.sort(agenda, new Comparator<TareaCultivo>() {
            @Override
            public int compare(TareaCultivo tc1, TareaCultivo tc2) {
                return tc1.getTarea().getFecha().compareTo(tc2.getTarea().getFecha());
            }
        });

        return agenda;
    }

    public List<TareaCultivo> getTareas(LocalDate desde, LocalDate hasta, String bancal, TipoTarea tipo) throws RepositoryException{
        String bancalNorm = null;
        if (bancal != null && !bancal.trim().isEmpty()) {
            bancalNorm = normalizarBancal(bancal);
        }

        ArrayList<TareaCultivo> resultado = new ArrayList<>();
        for (Cultivo c : repositorio.getTodosLosCultivos()) {
            if (bancalNorm != null && !bancalNorm.equals(c.getBancal())) {
                continue;
            }
            for (Tarea t : c.getTareas()) {
                if (tipo != null && t.getTipo() != tipo) {
                    continue;
                }
                if (desde != null && t.getFecha().isBefore(desde)) {
                    continue;
                }
                if (hasta != null && t.getFecha().isAfter(hasta)) {
                    continue;
                }
                resultado.add(new TareaCultivo(c, t));
            }
        }

        Collections.sort(resultado, new Comparator<TareaCultivo>() {
            @Override
            public int compare(TareaCultivo tc1, TareaCultivo tc2) {
                return tc1.getTarea().getFecha().compareTo(tc2.getTarea().getFecha());
            }
        });
        return resultado;
    }
}
