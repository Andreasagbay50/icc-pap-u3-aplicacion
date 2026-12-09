import java.awt.Color;
import java.util.concurrent.ThreadLocalRandom;


public class Corredor {
    final String nombre;
    final Color color;
    int x;
    private final Velocidad normal = new VelocidadNormal();

    private  Velocidad velocidad = normal;

    public Corredor(String nombre,int x, Color color){
        this.nombre=nombre;
        this.x=x;
        this.color=color;
    }
    public int paso(){
        return ThreadLocalRandom.current().nextInt(3,12);

    }
    public long pausa(){
       // return ThreadLocalRandom.current().nextInt(60,160);
       return velocidad.pausa();
        
    }
     //En lugar de implementar la interface Clonable
    /**
     * 
     * Patron prototype para clopnar mi corredor en un meotdo explicito
     * 
     */
    public Corredor copiar(String name){
         return new Corredor(name, this.x, this.color);

    }
    public void acelerar(boolean activo){
        velocidad = activo ? new VelocidadRapida(normal) : normal ;
        

    }
}