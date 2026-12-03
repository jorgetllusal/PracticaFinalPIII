package app;
import controller.Controller;
import model.Model;
import view.BaseView;
import view.InteractiveView;
import model.BinaryRepository;
import model.IRepository;
import model.IBackupIO;
import model.JSONBackupIO;

public class App {
    public static void main(String[] args) throws Exception {
        boolean guardarOperacion = false;
        boolean modoAscii = false;

        for (int i = 0; i < args.length; i++) {
            String arg = args[i];
            if ("--save".equals(arg)) {
                if (i + 1 >= args.length) {
                    mostrarUso("each o exit");
                    return;
                }
                String valor = args[i + 1];
                i++;
                if ("each".equalsIgnoreCase(valor)) {
                    guardarOperacion = true;
                } else if ("exit".equalsIgnoreCase(valor)) {
                    guardarOperacion = false;
                } else {
                    mostrarUso("Valor incorrecto");
                    return;
                }
            } else if ("--ascii".equals(arg)){
                modoAscii = true;
            } else {
                mostrarUso("Parámetro desconocido: "+arg);
                return;
            }
        }

        IRepository repositorio = new BinaryRepository();
        IBackupIO exportador = new JSONBackupIO();
        Model modelo = new Model(repositorio, exportador, guardarOperacion);
        BaseView vista = new InteractiveView(modoAscii);
        Controller controlador = new Controller(modelo, vista);
        vista.setControlador(controlador);

        controlador.iniciar();
    }

    private static void mostrarUso(String motivo) {
        System.err.println("Error: " + motivo);
        System.err.println("Uso: java -jar germina.jar [--save each|exit] [--ascii]");
    }
}
