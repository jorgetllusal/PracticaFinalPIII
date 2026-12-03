package controller;
import model.Model;
import view.BaseView;
import java.time.LocalDate;
import java.util.List;

import model.BackupIOException;
import model.Cultivo;
import model.Familia;
import model.HuertoException;
import model.RepositoryException;
import model.Tarea;
import model.TareaCultivo;
import model.TipoTarea;
import model.Tarea;
import model.TipoTarea;

import java.util.UUID;
import java.util.prefs.BackingStoreException;

public class Controller {
    private Model modelo;
    private BaseView vista;

    public Controller(Model modelo, BaseView vista){
        this.modelo = modelo;
        this.vista = vista;
    }

    public void iniciar(){
        try {
            int cargados = modelo.cargarDatos();
            if (cargados < 0) {
                vista.mostrarMensaje("No se han encontrado datos previos. Parece la primera ejecución.");
            } else {
                vista.mostrarMensaje("Se han cargado " + cargados + " cultivo(s).");
            }
        } catch (RepositoryException e) {
            vista.mostrarError("No se pudieron cargar los datos previos: " + e.getMessage());
        }
        vista.iniciar();
    }

    public void finalizar(){
        try {
            modelo.guardarDatos();
            vista.mostrarMensaje("Datos guardados correctamente.");
        } catch (RepositoryException e) {
            vista.mostrarError("Error al guardar los datos: " + e.getMessage());
        }
        vista.finalizar();
    }

    public Cultivo agregarCultivo(String especie, Familia familia, String bancal, LocalDate fechaSiembra, int diasHastaCosecha, int riegoCadaDias) throws HuertoException, RepositoryException{
        return modelo.agregarCultivo(especie, familia, bancal, fechaSiembra, diasHastaCosecha, riegoCadaDias);
    }

    public List<Cultivo> getCultivosOrdenadosPorFecha() throws RepositoryException {
        return modelo.getCultivosOrdenadorPorFecha();
    }

    public List<String> getBancales() throws RepositoryException {
        return modelo.getBancales();
    }

    public List<Cultivo> getCultivosPorBancal(String bancal) throws RepositoryException{
        return modelo.getCultivosPorBancal(bancal);
    }

    public Cultivo getCultivoPorId(UUID cultivoId) throws HuertoException, RepositoryException{
        return modelo.getCultivoPorId(cultivoId);
    }

    public void eliminarCultivo(UUID cultivoId) throws HuertoException, RepositoryException{
        modelo.eliminarCultivo(cultivoId);
    }

    public void modificarCultivo(UUID cultivoId, String especie, Familia familia, String bancal, LocalDate fechaSiembra, int diasHastaCosecha, int riegoCadaDias) throws HuertoException, RepositoryException{
        modelo.modificarCultivo(cultivoId, especie, familia, bancal, fechaSiembra, diasHastaCosecha, riegoCadaDias);
    }

    public LocalDate hoy(){
        return modelo.hoy();
    }

    public Tarea agregarTareaManual(UUID cultivoId, TipoTarea tipo, LocalDate fecha, String descripcion)
            throws HuertoException, RepositoryException {
        return modelo.agregarTareaManual(cultivoId, tipo, fecha, descripcion);
    }

    public void cambiarEstadoTarea(UUID cultivoId, UUID tareaId, boolean completada)
            throws HuertoException, RepositoryException {
        modelo.cambiarEstadoTarea(cultivoId, tareaId, completada);
    }

    public void modificarTarea(UUID cultivoId, UUID tareaId, TipoTarea tipo,
                               LocalDate fecha, String descripcion)
            throws HuertoException, RepositoryException {
        modelo.modificarTarea(cultivoId, tareaId, tipo, fecha, descripcion);
    }

    public void eliminarTarea(UUID cultivoId, UUID tareaId)
            throws HuertoException, RepositoryException {
        modelo.eliminarTarea(cultivoId, tareaId);
    }

    public String getDescripcionExportador(){
        return modelo.getDescripcionExportador();
    }

    public void exportarCultivos(String fichero) throws BackupIOException, RepositoryException{
        modelo.exportarCultivos(fichero);
    }

    public int importarCultivos(String fichero) throws BackupIOException, RepositoryException, HuertoException{
        return modelo.importarCultivos(fichero);
    }

    public List<Cultivo> getConflictosRotacion(String bancal, Familia familia, LocalDate fechaSiembra, UUID idExcluir) throws RepositoryException {
        return modelo.getConflictosRotacion(bancal, familia, fechaSiembra, idExcluir);
    }

    public List<TareaCultivo> getAgenda() throws RepositoryException {
        return modelo.getAgenda();
    }

    public List<TareaCultivo> getTareas(LocalDate desde, LocalDate hasta, String bancal, TipoTarea tipo) throws RepositoryException{
        return modelo.getTareas(desde, hasta, bancal, tipo);
    }
}
