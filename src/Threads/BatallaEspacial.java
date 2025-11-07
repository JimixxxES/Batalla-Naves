package Threads;

import java.util.ArrayList;
import java.util.List;

public class BatallaEspacial {
    private static final int MAX_TIRADAS = 200;
    private static final Object lock = new Object();
    private static int tiradaActual = 0;
    private static boolean batallaActiva = true;
    private static List<NaveEstelar> naves = new ArrayList<>();
    
    public static void main(String[] args) {
        System.out.println("=== INICIANDO BATALLA ESPACIAL ===");
        
        NaveEstelar naveZorg = new NaveEstelar("Zorg", lock);
        NaveEstelar naveBlip = new NaveEstelar("Blip", lock);
        
        naves.add(naveZorg);
        naves.add(naveBlip);
        
        Thread hiloZorg = new Thread(naveZorg);
        Thread hiloBlip = new Thread(naveBlip);
        
        // Iniciar la batalla
        hiloZorg.start();
        hiloBlip.start();
        
        // Esperar a que termine el tiempo de batalla
        try {
            Thread.sleep(MAX_TIRADAS * 100);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        
        // Finalizar batalla
        synchronized(lock) {
            batallaActiva = false;
            lock.notifyAll();
        }
        
        // Esperar a que las naves terminen
        try {
            hiloZorg.join();
            hiloBlip.join();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        
        determinarGanador();
        
        System.out.println("=== BATALLA ESPACIAL CONCLUIDA ===");
    }
    
    private static void determinarGanador() {
        NaveEstelar ganador = naves.get(0);
        for (NaveEstelar nave : naves) {
            if (nave.getDistanciaRecorrida() > ganador.getDistanciaRecorrida()) {
                ganador = nave;
            }
        }
        System.out.println("Esta batalla la ha ganado Nave " + ganador.getCivilizacion());
    }
    
    public static boolean isBatallaActiva() {
        return batallaActiva;
    }
    
    public static int getTiradaActual() {
        return tiradaActual;
    }
    
    public static void incrementarTirada() {
        tiradaActual++;
    }
    
    public static int getMaxTiradas() {
        return MAX_TIRADAS;
    }
}
