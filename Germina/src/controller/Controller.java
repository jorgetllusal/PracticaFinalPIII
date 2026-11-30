package controller;
import model.Model;
import view.BaseView;

public class Controller {
    private BaseView vista;

    public Controller(Model modelo, BaseView vista){
        this.vista = vista;
    }

    public void iniciar(){
        vista.iniciar();
    }

    public void finalizar(){
        vista.finalizar();
    }
}
