package model;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Collections;
import java.util.Comparator;
import java.util.UUID;

public class Model {
    private IRepository repositorio;

    public Model(IRepository repositorio) {
        this.repositorio = repositorio;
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
        return repositorio.agregarCultivo(nuevo);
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
                return c;
            }
        }
        throw new HuertoException("No se encuentra el cultivo");
    }

    public void eliminarCultivo(UUID cultivoId) throws HuertoException, RepositoryException{
        Cultivo c = getCultivoPorId(cultivoId);
        repositorio.eliminarCultivo(c);
    }

    public void modificarCultivo(UUID cultivoId, String especie, Familia familia, String bancal, LocalDate fechaSiembra, int diasHastaCosecha, int riegoCadaDias) throws HuertoException, RepositoryException{
        Cultivo c = getCultivoPorId(cultivoId);
        String bancalN = normalizarBancal(bancal);
        validarDatosCultivo(especie, familia, bancalN, fechaSiembra, diasHastaCosecha, riegoCadaDias);
        
        c.setEspecie(especie.trim());
        c.setFamilia(familia);
        c.setBancal(bancalN);
        c.setFechaSiembra(fechaSiembra);
        c.setDiasHastaCosecha(diasHastaCosecha);
        c.setRiegoCadaDias(riegoCadaDias);

        repositorio.modificarCultivo(c);
    }
}
