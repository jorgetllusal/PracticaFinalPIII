package app;
import controller.Controller;
import model.Model;
import view.BaseView;
import view.InteractiveView;

public class App {
    public static void main(String[] args) throws Exception {
        Model modelo = new Model();
        BaseView vista = new InteractiveView();
        Controller controlador = new Controller(modelo, vista);
        vista.setControlador(controlador);

        controlador.iniciar();
    }
}
