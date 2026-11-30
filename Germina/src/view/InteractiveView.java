package view;

public class InteractiveView extends BaseView{
    @Override
    public void iniciar(){
        mostrarMensaje("Germina iniciado.");
        controlador.finalizar();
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
}
