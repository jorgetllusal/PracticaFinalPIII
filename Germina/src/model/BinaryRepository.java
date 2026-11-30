package model;
import java.util.ArrayList;

public class BinaryRepository implements IRepository {
    private ArrayList<Cultivo> cultivos;

    public BinaryRepository() {
        this.cultivos = new ArrayList<>();
    }

    @Override
    public void cargar() throws RepositoryException{
        //
    }
    
    @Override
    public void guardar() throws RepositoryException{
        //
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
}
