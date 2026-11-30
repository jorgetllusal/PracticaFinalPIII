package model;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Collections;
import java.util.Comparator;

public class Model {
    private IRepository repositorio;

    public Model(IRepository repositorio) {
        this.repositorio = repositorio;
    }

    public static String normalizarBancal(String bancal){

    }

    public Cultivo agregarCultivo(String especie, Familia familia, String bancal, LocalDate fechaSiembra, int diasHastaCosecha, int riegoCadaDias) throws HuertoException, RepositoryException {

    }

    public List<Cultivo> getCultivosOrdenadorPorFecha() throws RepositoryException {

    }

    private void validarDatosCultivo(String especie, Familia familia, String bancal, LocalDate fechaSiembra, int diasHastaCosecha, int riegoCadaDias) throws HuertoException, RepositoryException {
        
    }
}
