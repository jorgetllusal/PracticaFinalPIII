package model;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

public class Tarea implements Serializable {
    private static final long serialVersionUID = 1L;

    private UUID id;
    private TipoTarea tipo;
    private LocalDate fecha;
    private String descripcion;
    private boolean completada;
    private boolean generada;

    public Tarea(TipoTarea tipo, LocalDate fecha, String descripcion, boolean completada, boolean generada){
        this.id = UUID.randomUUID();
        this.tipo = tipo;
        this.fecha = fecha;
        this.descripcion = descripcion;
        this.completada = false;
        this.generada = generada;
    }

    public UUID getId(){
        return id;
    }

    public TipoTarea getTipo(){
        return tipo;
    }

    public LocalDate getFecha(){
        return fecha;
    }

    public String getDescripcion(){
        return descripcion;
    }

    public boolean isCompletada(){
        return completada;
    }

    public boolean isGenerada(){
        return generada;
    }

    public void setId(UUID id){
        this.id = id;
    }

    public void setTipo(TipoTarea tipo){
        this.tipo = tipo;
    }

    public void setFecha(LocalDate fecha){
        this.fecha = fecha;
    }

    public void setDescripcion(String descripcion){
        this.descripcion = descripcion;
    }

    public void setCompleatada(boolean completada){
        this.completada = completada;
    }

    public void setGenerada(boolean generada){
        this.generada = generada;
    }

    public boolean isAtrasada(LocalDate hoy){
        return !completada  && fecha != null && hoy != null && fecha.isBefore(hoy);
    }

    @Override
    public boolean equals(Object o){
        if (this == o) return true;
        if (!(o instanceof Tarea tarea)) return false;
        return Objects.equals(id, tarea.id);
    }

    @Override
    public int hashCode(){
        return Objects.hash(id);
    }
}
