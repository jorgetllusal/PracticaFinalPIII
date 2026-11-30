package model;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

public class Cultivo implements Serializable {
    private static final long serialVersionUID = 1L;

    private UUID id;
    private String especie;
    private Familia familia;
    private String bancal;
    private LocalDate fechaSiembra;
    private int diasHastaCosecha;
    private int riegoCadaDias;
    private boolean cosechado;
    private List<Tarea> tareas;
}
