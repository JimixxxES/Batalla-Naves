package Threads;

import java.util.Random;

public class NaveEstelar implements Runnable {
    private String civilizacion;
    private int posicion;
    private Object lock;
    private Random random;
    private int distanciaRecorrida;
    
    public NaveEstelar(String civilizacion, Object lock) {
        this.civilizacion = civilizacion;
        this.posicion = 0;
        this.lock = lock;
        this.random = new Random();
        this.distanciaRecorrida = 0;
    }
    
    @Override
    public void run() {
        while (BatallaEspacial.isBatallaActiva()) {
            synchronized(lock) {
                if (!BatallaEspacial.isBatallaActiva()) {
                    break;
                }
                
                // Avanzar en la batalla
                int avance = random.nextInt(50) + 1;
                distanciaRecorrida += avance;
                BatallaEspacial.incrementarTirada();
                int tirada = BatallaEspacial.getTiradaActual();
                
                if (tirada <= BatallaEspacial.getMaxTiradas()) {
                    System.out.println("Nave " + civilizacion + ": Tirada " + tirada + 
                                     " - He avanzado " + avance + " metros! | Total: " + 
                                     distanciaRecorrida + " metros");
                }
                
                // Notificar a la otra nave
                lock.notifyAll();
                
                // Esperar turno si la batalla sigue activa
                if (BatallaEspacial.isBatallaActiva() && 
                    BatallaEspacial.getTiradaActual() < BatallaEspacial.getMaxTiradas()) {
                    try {
                        lock.wait();
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                }
            }
            
            // Pequeña pausa para simular tiempo de procesamiento
            try {
                Thread.sleep(50);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
        
        synchronized(lock) {
            System.out.println("Nave " + civilizacion + ": Batalla espacial concluida.");
        }
    }
    
    public int getDistanciaRecorrida() {
        return distanciaRecorrida;
    }
    
    public String getCivilizacion() {
        return civilizacion;
    }
}
