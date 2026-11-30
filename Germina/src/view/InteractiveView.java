package view;
import java.sql.Date;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;
import model.Cultivo;
import model.Familia;
import model.HuertoException;
import model.RepositoryException;

public class InteractiveView extends BaseView{
    private Scanner sc;
    private DateTimeFormatter formatoFecha;

    public InteractiveView() {
        this.sc = new Scanner(System.in);
        this.formatoFecha = DateTimeFormatter.ofPattern("dd/mm/yyyy");
    }

    @Override
    public void iniciar(){
        boolean salir = false;
        while (!salir){
            System.out.println("\n=== Germina ===");
            System.out.println("1. Nuevo cultivo");
            System.out.println("2. Listar todos los cultivos");
            System.out.println("0. Salir");

            int op = leerEnteroEnRango("Elige una opcion: ", 0, 2);
            switch (op){
                case 1:
                    nuevoCultivo();
                    break;
                case 2:
                    modificarCultivo();
                    break;
                case 0:
                    controlador.finalizar();
                    salir = true;
                    break;
                default: 
                    mostrarError("Opcion no valida");
                    break;
            }
        }
    }

    @Override
    public void mostrarMensaje(String mensaje){
        System.out.println("[INFO] " + mensaje);
    }

    @Override
    public void mostrarError(String mensaje){
        System.out.println("[ERROR] " + mensaje);
    }

    @Override
    public void finalizar(){
        System.out.println("Saiendo de Germina.");
    }

    private void nuevoCultivo(){

    }

    private void listarTodos(){

    }

    private Familia pedirFamilia(){

    }

    private String leerTextoNoVacio(String mensaje){

    }

    private int leerEnteroEnRango(String mensaje, int min, int max){

    }

    private LocalDate leerFecha(String mensaje){
        
    }
}
