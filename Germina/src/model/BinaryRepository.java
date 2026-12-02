package model;
import java.util.ArrayList;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.List;

public class BinaryRepository implements IRepository {
    private ArrayList<Cultivo> cultivos;
    private File fichero;
    private boolean datosPrevios;

    public BinaryRepository() {
        this.cultivos = new ArrayList<>();
        this.fichero = new File(System.getProperty("user.home"), "germina.bin");
        this.datosPrevios = false;
    }

    @Override
    public void cargar() throws RepositoryException{
        if (!fichero.exists()) {
            this.cultivos = new ArrayList<>();
            this.datosPrevios = false;
            return;
        }

        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(fichero))) {
            Object obj = ois.readObject();
            if (!(obj instanceof List)) {
                throw new RepositoryException("El fichero binario no contiene una lista válida.");
            }
            List<?> listaLeida = (List<?>) obj;
            ArrayList<Cultivo> cargados = new ArrayList<>();
            for (Object elemento : listaLeida) {
                if (elemento instanceof Cultivo) {
                    cargados.add((Cultivo) elemento);
                }
            }
            this.cultivos = cargados;
            this.datosPrevios = true;
        } catch (IOException e) {
            throw new RepositoryException("Error al leer " + fichero.getAbsolutePath() + ": " + e.getMessage(), e);
        } catch (ClassNotFoundException e) {
            throw new RepositoryException("Error al deserializar los datos: " + e.getMessage(), e);
        }
    }
    
    @Override
    public void guardar() throws RepositoryException{
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(fichero))) {
            oos.writeObject(cultivos);
        } catch (IOException e) {
            throw new RepositoryException("Error al guardar " + fichero.getAbsolutePath() + ": " + e.getMessage(), e);
        }
    }

    @Override
    public Cultivo agregarCultivo(Cultivo c) throws RepositoryException{
        if (c == null || c.getId() == null){
            throw new RepositoryException("Cultivo no válido");
        }
        cultivos.add(c);
        return c;
    }

    @Override
    public void eliminarCultivo(Cultivo c) throws RepositoryException{
        if (c == null || c.getId() == null){
            throw new RepositoryException("Cultivo no válido");
        }
        for (int i=0;i<cultivos.size(); i++){
            if(cultivos.get(i).getId().equals(c.getId())){
                cultivos.remove(i);
                return;
            }
        }
        throw new RepositoryException("Cultivo no encontrado");
    }

    @Override
    public void modificarCultivo(Cultivo c) throws RepositoryException {
        if (c==null || c.getId() == null) {
            throw new RepositoryException("Cultivo no válido");
        }
        for (int i=0;i<cultivos.size(); i++){
            if(cultivos.get(i).getId().equals(c.getId())){
                cultivos.set(i, c);
                return;
            }
        }
        throw new RepositoryException("Cultivo no encontrado");
    }

    @Override
    public ArrayList<Cultivo> getTodosLosCultivos() throws RepositoryException {
        return new ArrayList<>(cultivos);
    }

    @Override
    public boolean hayDatos(){
        return datosPrevios;
    }
}
