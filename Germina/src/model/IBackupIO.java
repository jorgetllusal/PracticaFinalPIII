package model;
import java.util.List;

public interface IBackupIO {
    void exportarCultivos(List<Cultivo> cultivos, String fichero) throws BackupIOException;
    List<Cultivo> importarCultivos(String fichero) throws BackupIOException;
    String getDescripcion();
}
