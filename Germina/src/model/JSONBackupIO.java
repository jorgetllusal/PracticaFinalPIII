package model;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import com.google.gson.TypeAdapter;
import com.google.gson.reflect.TypeToken;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

public class JSONBackupIO implements IBackupIO{
    private Gson gson;

    public JSONBackupIO(){
        this.gson = new GsonBuilder().setPrettyPrinting().registerTypeAdapter(LocalDate.class, new LocalDateAdapter().nullSafe()).create();
    }

    @Override
    public void exportarCultivos(List<Cultivo> cultivos, String nombreFichero) throws BackupIOException {
        File fichero = resolverFichero(nombreFichero);
        try (FileWriter writer = new FileWriter(fichero, StandardCharsets.UTF_8)) {
            gson.toJson(cultivos, writer);
        } catch (IOException e) {
            throw new BackupIOException("Error al escribir el fichero JSON: " + e.getMessage(), e);
        } catch (JsonParseException e) {
            throw new BackupIOException("Error al generar el JSON: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Cultivo> importarCultivos(String nombreFichero) throws BackupIOException {
        File fichero = resolverFichero(nombreFichero);
        if (!fichero.exists() || !fichero.isFile()) {
            throw new BackupIOException("No se encontró el fichero: " + fichero.getAbsolutePath());
        }

        Type tipoLista = new TypeToken<ArrayList<Cultivo>>() {}.getType();
        try (FileReader reader = new FileReader(fichero, StandardCharsets.UTF_8)) {
            List<Cultivo> cultivos = gson.fromJson(reader, tipoLista);
            if (cultivos == null) {
                throw new BackupIOException("El fichero JSON no válido");
            }
            return cultivos;
        } catch (IOException e) {
            throw new BackupIOException("Error al leer el fichero JSON: " + e.getMessage(), e);
        } catch (JsonParseException e) {
            throw new BackupIOException("El formato del JSON no válido: " + e.getMessage(), e);
        } catch (DateTimeParseException e) {
            throw new BackupIOException("Fecha no válida en el JSON: " + e.getMessage(), e);
        }
    }

    @Override
    public String getDescripcion() {
        return "JSON";
    }

    private File resolverFichero(String nombreFichero) throws BackupIOException {
        if (nombreFichero == null || nombreFichero.trim().isEmpty()) {
            throw new BackupIOException("Nombre vacío");
        }
        return new File(System.getProperty("user.home"), nombreFichero.trim());
    }

    private static class LocalDateAdapter extends TypeAdapter<LocalDate> {
        @Override
        public void write(JsonWriter out, LocalDate fecha) throws IOException {
            out.value(fecha.toString());
        }

        @Override
        public LocalDate read(JsonReader in) throws IOException {
            return LocalDate.parse(in.nextString());
        }
    }
    
}
