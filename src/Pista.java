import java.util.List;
import java.awt.Color;
import java.util.ArrayList;

public class Pista {
    
    public static final int LADO=28;

    private final int meta;
    private final List<Corredor> corredores;
    private String ganador;
    private boolean iniciada;

    private int secuencia;

    public int meta(){
        return meta;
    }


    public Pista(int meta){
        this.meta=meta;
        corredores= new ArrayList<>();
    }

    public synchronized void agregar(Corredor c){
        if(iniciada){
            throw new IllegalStateException("Carrera Iniciada");

        }
        corredores.add(c);
    }
    public synchronized void iniciar(){
        if(iniciada){
            return ;
        }
        iniciada=true;
        for(Corredor c: corredores)
            new HiloCorredor(this, c).start();
        

    }

    public synchronized boolean avanzar(Corredor c){
        if(ganador != null)
            return false;
        
        c.x=Math.min(meta - LADO,c.x + c.paso());

        if(c.x + LADO >= meta){
            ganador=c.nombre;
        }
        return ganador== null;

    }
    public synchronized long pausa(Corredor c){
        return c.pausa();
    }

    public record Estado(String nombre,int x, Color color){
    }
    public record Vista(List<Estado> corredores, String ganador) {
    }

    public synchronized Vista vista(){
        return new Vista(corredores.stream().map(c -> new Estado(c.nombre,c.x,c.color)).toList(),ganador);

        //Stream -> flujo de datos, recorre tdos los datos es un for each
        //.map-- > voy a mapear
        //Funcion lambda es un return 
        //To list-->crea una lista 
    }
    public synchronized void clonar(String nombre){
        if(!iniciada || ganador !=null){
            return ;
        }
        for (Corredor c : corredores) {
            if(c.nombre.equals(nombre)){
                //CLONADO LA INSTANCIA DE UN CORREDOR DE LA INFO QUE ESTA DENTRO DEL HILO
                Corredor clone=c.copiar(nombre + " - " + (++secuencia));
                corredores.add(clone);

                //Nuevo hilo con la info del corrador clonado
                new HiloCorredor(this, clone).start();

                return ;//Porque ya encontre y porque estaria modificando el iterable.
            }

            
        }


    }
    public void reiniciar(){
        ganador = null ;
        iniciada = false;
        secuencia = 0 ;
        corredores.clear();
        corredores.add(new Corredor("A", 0, Color.BLUE));
        corredores.add(new Corredor("B", 0, Color.YELLOW));

        iniciar();

    }
}