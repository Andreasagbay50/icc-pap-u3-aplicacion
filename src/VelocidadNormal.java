import java.util.concurrent.ThreadLocalRandom;

public class VelocidadNormal implements Velocidad {

    @Override
    public long pausa() {
        return ThreadLocalRandom.current().nextLong(60,160);
    }

    
}