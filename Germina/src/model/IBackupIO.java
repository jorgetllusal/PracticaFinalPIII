package model;
import java.util.List;

public class IBackupIO {
    void exportarCultivos(List<Cultivo> cultivos, String fichero) throws BackupIOException;
    List<Cultivo> importarCultivos(String fichero) throws BackupIOException;
    String getDescripcion();
}
