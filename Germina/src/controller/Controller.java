package controller;
import model.Model;
import view.BaseView;
import java.time.LocalDate;
import java.util.List;
import model.Cultivo;
import model.Familia;
import model.HuertoException;
import model.RepositoryException;
import java.util.UUID;

public class Controller {
    private Model modelo;
    private BaseView vista;

    public Controller(Model modelo, BaseView vista){
        this.modelo = modelo;
        this.vista = vista;
    }

    public void iniciar(){
        vista.iniciar();
    }

    public void finalizar(){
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
}
