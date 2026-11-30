package controller;
import model.Model;
import view.BaseView;

public class Controller {
    private Model modelo;
    private BaseView vista;

    public Controller(Model modelo, BaseView vista){
        this.modelo = modelo;
        this.vista = vista;
    }

    public void iniciar(){
        vista.iniciar();
    }

    public void finalizar(){
        vista.finalizar();
    }
}
