public class HiloCorredor extends Thread {
    private final Pista pista ;
    private final Corredor corredor;

    public HiloCorredor(Pista pista , Corredor corredor){
        super(corredor.nombre);
        this.corredor = corredor;
        this.pista = pista;
    }
    // al ser hilo 
    @Override
    public void run() {
        try {
            while (pista.avanzar(corredor)) {
                Thread.sleep(pista.pausa(corredor));
                
            }
            
        } catch (Exception e) {
            Thread.currentThread().interrupt();
        }
    }


    
}
