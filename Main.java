// JavaMon (nintendo no me demandes)

import java.util.Scanner;


String personajeJugador = "";

// Parámetros del personaje
String line1 = "";
String line2 = "";
String line3 = "";
String line4 = "";
String line5 = "";

void main(String[] args) {
    
    inicioJuego();


    
}


public void inicioJuego() {
    Scanner scan = new Scanner(System.in);
    // Comenzar con la presentación de los personajes y permitir escoger uno
    for(int i = 1; i <= 2; i++){
        // Carga personaje
        cargarPersonaje(i);

        // Imprimir personaje
        System.out.println(line1);
        System.out.println(line2);
        System.out.println(line3);
        System.out.println(line4);
        System.out.println(line5);
    }
    personajeJugador = scan.next();

    scan.close();
}

public void cargarPersonaje(int indice){
    switch (indice){
        case 1: // Roca
            line1 = "   [========]";
            line2 = "   | (O) (O)|";
            line3 = "   [========]";
            line4 = "";
            line5 = "";
            break;

        case 2: // Gato
            line1 = "     /\\_/\\";
            line2 = "    ( o.o )";
            line3 = "     > ^ <";
            line4 = "";
            line5 = "";
            break;
    }
}