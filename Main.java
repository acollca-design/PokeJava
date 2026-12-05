// PokeJava (nintendo no me demandes)
import java.util.Scanner;
import java.util.Random;



// Datos de partida
int playerCh = -1;
    int playerHealth = -1;
    int playerEnergy = -1;

int enemyCh = -1;
    int enemyHealth = -1;
    int enemyEnergy = -1;


// Datos personaje
    String name = "";

    String line1 = "";
    String line2 = "";
    String line3 = "";
    String line4 = "";
    String line5 = "";

    // Ataques
    int common1 = 0;
    int common2 = 0;
    int specialDamage = 0;

    // Estadisticas
    int defense = 0;
    int attack = 0;
    int speed = 0;
    int health = 0;
    int energy = 0;


// Datos de ataque
String attackName = "";
int damage;
int consumedEnergy;
int precision;


// Datos de objetos
String objectName = "";
String objectDesc = "";



void main(String[] args) {
    mainMenu(); // logo juego
    inicioJuego(); // solicitar personaje
    enemyCharacter(); // escoger el personaje rival
    preBattle(); // enseñar la intro del combate
    combateChecks(); // bucle principal de la partida
        // combate(), enemyAI()...
    endOfTheRoad();
}



// ============================
// === FUNCIONES AUXILIARES === 
// (las que se usan mucho y son cortas, puramente lógica)

public void sleep(long total) {
    // This is the biggest chapuza ever made
    long bruh = 0;
    for(long i = 0; i < total; i++){
        bruh += i;
    }
    if (bruh == -1) {System.out.println("lol");}
}

public int scanNum(int max, int min) {
    Scanner scan = new Scanner(System.in);
    int input = scan.nextInt();
    while (input < min || input > max) {
        System.out.print("Esa opción no existe. Elige 1, 2 o 3: ");
        input = scan.nextInt();
    }
    //scan.close();
    return input;
}

public void clean(){
    for(int i = 0; i < 20; i++){
        System.out.println();
    }
}


public void ataque(int id, int tipo) {
    Random rand = new Random();

    int idAtacante;
    int idDefensor;
    if (tipo == 1) {
        idAtacante = playerCh;
        idDefensor = enemyCh;
    } else {
        idAtacante = enemyCh;
        idDefensor = playerCh;
    }
    personajes(idAtacante);
    String nombreAtacante = name;
    int atkAtacante = attack;
    int maxEnergiaAtacante = energy;
    //int idEspecial = specialDamage;

    personajes(idDefensor);
    String nombreDefensor = name;
    int defDefensor = defense;

    double modDefensa = 1.0;



    if (tipo == 1) {
        playerEnergy = playerEnergy - consumedEnergy;
        if (playerEnergy > maxEnergiaAtacante) {
            playerEnergy = maxEnergiaAtacante;
        }
        if (playerEnergy < 0) {
            playerEnergy = 0;
        }
    } else {
        enemyEnergy = enemyEnergy - consumedEnergy;
        if (enemyEnergy > maxEnergiaAtacante) {
            enemyEnergy = maxEnergiaAtacante;
        }
        if (enemyEnergy < 0) {
            enemyEnergy = 0;
        }
    }

    System.out.print(nombreAtacante + " usa " + attackName + "... ");

    int tiradaPrecision = rand.nextInt(1, 101);
    if (tiradaPrecision > precision) {
        System.out.println("¡Falló!");
        return;
    }

    double danoCalculado = damage + (atkAtacante * 0.3) - ((defDefensor * modDefensa) * 0.25);

    int tiradaCritico = rand.nextInt(1, 101);
    if (tiradaCritico <= 10) {
        danoCalculado = danoCalculado * 1.5;
        System.out.print("¡GOLPE CRÍTICO! ");
    }

    int danoFinal = (int) Math.round(danoCalculado);
    if (danoFinal < 5) {
        danoFinal = 5;
    }

    System.out.println("Inflige " + danoFinal + " de daño a " + nombreDefensor + ".");

    if (tipo == 1) {
        enemyHealth = enemyHealth - danoFinal;
        if (enemyHealth < 0) {
            enemyHealth = 0;
        }
    } else {
        playerHealth = playerHealth - danoFinal;
        if (playerHealth < 0) {
            playerHealth = 0;
        }
    }
}

public void enemyAI() {
    // https://i.redd.it/0qd13jgn1zb91.jpg

/*  int health = enemyHealth;
    int energy = enemyEnergy;
    int character = enemyCh; */

    personajes(enemyCh);

    Random random = new Random();

    // Tiene el jugador poca vida?
    if (playerHealth <= 20){
        ataque(2, 2);
    } else {
        // Tengo full energía?
        if (enemyEnergy >= energy) {
            ataque(3, 2);
        } else {
            // Estoy en peligro?
            if (enemyHealth < health * 0.35) {
                // Tengo bastante energía?
                if (energy >= 20){
                    int randomL = random.nextInt(1, 2);
                    int ataqueId = (randomL == 1) ? common1 : common2;
                    ataque(ataqueId, 2);
                } else {
                    // int randomL = random.nextInt(1, 2);
                    // usar objeto
                }
            } else {
                if (energy >= 20){
                    int randomL = random.nextInt(1, 2);
                    int ataqueId = (randomL == 1) ? common1 : common2;
                    ataque(ataqueId, 2);
                } else {
                    // descansar / recuperar energía 
                    // (no sé si no hacer nada o con objeto)
                }
            }
        }
    }
}



// ============================
// ===  FUNCIONES DE MENU   === 
// (son más largas y procesan lógica)

public void inicioJuego() {
    
    // Comenzar con la presentación de los personajes y permitir escoger uno
    System.out.println(" -------------------------------------");
    System.out.println(" ---> Elije tu personaje (número) <---");
    System.out.println(" -------------------------------------");
    sleep(1000000000L);
    for(int i = 1; i <= personajes(0); i++){
        // Carga personaje
        personajes(i);
        System.out.println();

        // Imprimir personaje
        System.out.println(i + ". " + name);

        System.out.println(line1);
        System.out.println(line2);
        System.out.println(line3);
        System.out.println(line4);
        System.out.println(line5);
    }

    playerCh = scanNum(personajes(0),1);
    personajes(playerCh);
    clean();
    System.out.println("--> Has escogido a " + name);
}


public void enemyCharacter() {
    Random random = new Random();
    enemyCh = random.nextInt(1, personajes(0));
    sleep(1000000000L);
    personajes(enemyCh);
    System.out.println("¡¡ Vas a luchar contra " + name + " !!");
}

public void preBattle(){
    personajes(playerCh); playerHealth = health; playerEnergy = (energy / 3) * 2;
    personajes(enemyCh); enemyHealth = health; enemyEnergy = (energy / 3) * 2;

    System.out.println();
    personajes(playerCh); System.out.print(line1); System.out.print("     ╔╗  ╔╗╔═══╗     "); personajes(enemyCh); System.out.println(line1);
    personajes(playerCh); System.out.print(line2); System.out.print("     ║╚╗╔╝║║╔═╗║     "); personajes(enemyCh); System.out.println(line2);
    personajes(playerCh); System.out.print(line3); System.out.print("     ╚╗║║╔╝║╚══╗     "); personajes(enemyCh); System.out.println(line3);
    personajes(playerCh); System.out.print(line4); System.out.print("      ║╚╝║ ╚══╗║     "); personajes(enemyCh); System.out.println(line4);
    personajes(playerCh); System.out.print(line5); System.out.print("      ╚╗╔╝ ║╚═╝║     "); personajes(enemyCh); System.out.println(line5);
    sleep(10000000000L);
    clean();
}

public void combateChecks(){
    boolean end = false;
    do {
        // Time to play

        // Player turn
        int player = combate();
        switch (player) { // Acciones del usuario
            case 0:
                break;
            case 1: // Ataque
                combateMenuAtaque(); // Mostrar menú de ataques
                int opcionAtaque = scanNum(ataques(0), 1);
                clean();
                ataque(opcionAtaque, 1);
                break;
            case 2: // Objetos
                combateMenuObjetos(); // Mostrar menú de objetos
                int opcionObjeto = scanNum(objetos(0, false), 1);
                clean();
                objetos(opcionObjeto, true);
                break;
            case 3: // NADA
                clean();
                System.out.println("Decides descansar un poco...");
                playerEnergy += 10;
                break;
        }

        // AI turn
        enemyAI();


        enemyEnergy += 20;
        playerEnergy += 20;


        // Secutity checks / death - end conditions
        // Muerte por energía
        if (enemyEnergy <= 0 && playerEnergy <= 0){
            System.out.println("Os dio un infarto");
            end = true;
        }
        else if (enemyEnergy <= 0) {
            System.out.println("Al enemigo le dio un infarto");
            end = true;
        }
        else if (playerEnergy <= 0) {
            System.out.println("Te dio un infarto");
            end = true;
        }

        // Muerte por vida
        if (enemyHealth <= 0 && playerHealth <= 0){
            System.out.println("Os dio un infarto");
            end = true;
        }
        else if (enemyHealth <= 0) {
            System.out.println("Al enemigo le dio un infarto");
            end = true;
        }
        else if (playerHealth <= 0) {
            System.out.println("Te dio un infarto");
            end = true;
        }

    } while (!end);


}

public int combate(){
    System.out.println("========================================");
    personajes(enemyCh);

    System.out.println("RIVAL: " + name);
    lifeBars(health, enemyHealth, "■"); System.out.print(" "); System.out.println(enemyHealth + " / " + health);
    lifeBars(energy, enemyEnergy, "*"); System.out.print(" "); System.out.println(enemyEnergy + " / " + energy);
    
    if (enemyHealth < 20 || enemyEnergy < 20) {deform();}
    System.out.println(line1);
    System.out.println(line2);
    System.out.println(line3);
    System.out.println(line4);
    System.out.println(line5);

    System.out.println("----------------------------------------");
    personajes(playerCh);

    System.out.println("TÚ: " + name);
    lifeBars(health, playerHealth, "■"); System.out.print(" "); System.out.println(playerHealth + " / " + health);
    lifeBars(energy, playerEnergy, "*"); System.out.print(" "); System.out.println(playerEnergy + " / " + energy);

    if (playerHealth < 20 || playerEnergy < 20) {deform();}
    System.out.println(line1);
    System.out.println(line2);
    System.out.println(line3);
    System.out.println(line4);
    System.out.println(line5);

    System.out.println("========================================");

    System.out.print("1. Atacar  "); System.out.print(" | "); System.out.print("2. Objeto  "); System.out.print(" | "); System.out.print("3. No hacer nada  ");
    System.out.println();
    System.out.print("----------  "); System.out.print("   "); System.out.print("----------  "); System.out.print("   "); System.out.print("------------  ");

    System.out.print("--> "); int opcion = scanNum(3,0);
    System.out.println();
    return opcion;
}
public void lifeBars(int baseHealth, int actualHeath, String icon){
    int parts = baseHealth / 10;
    int i = 0;

    System.out.print("[");
    while (i < actualHeath){
        i += parts;
        System.out.print(icon);
    }
    while (i < baseHealth){
        i += parts;
        System.out.print("-");
    }
    System.out.print("]");
}
public void deform(){
    line1 = "  " + line1;
    line2 = "" + line2;
    line3 = " " + line3;
    line4 = "" + line4;
    line5 = " " + line5;
}

public void combateMenuAtaque() {
    personajes(playerCh);
    ataques(common1);
    System.out.println("1. " + attackName + " | Daño: " + damage + " | Energía: -" + consumedEnergy);
    ataques(common2);
    System.out.println("2. " + attackName + " | Daño: " + damage + " | Energía: -" + consumedEnergy);
    // ataques(special); Special attack is not defined on the ataques main list
    System.out.println("3. " + name + " thing" + " | Daño: " + damage + " | Energía: -" + consumedEnergy);
    
}

public void combateMenuObjetos() {
    for (int i = 1; i < objetos(0, false); i++){
        objetos(i, false);
        System.out.println(i + ". " + objectName);
        System.out.println(objectDesc);
    }
}

public void endOfTheRoad(){
    System.out.println();
    System.out.println("=== THE END. ===");
    System.out.println("It has been a good run"); // Actually not, i have to change this tomorrow so it checks the game stats
}



// ============================
// ===        DATOS         === 
// (almacenan a los personajes, logos, ataques, etc. No tienen lógica)

public void mainMenu() {
    System.out.println("██████╗  ██████╗ ██╗  ██╗███████╗     ██╗ █████╗ ██╗   ██╗ █████╗ ");
    System.out.println("██╔══██╗██╔═══██╗██║ ██╔╝██╔════╝     ██║██╔══██╗██║   ██║██╔══██╗");
    System.out.println("██████╔╝██║   ██║█████╔╝ █████╗       ██║███████║██║   ██║███████║");
    System.out.println("██╔═══╝ ██║   ██║██╔═██╗ ██╔══╝  ██   ██║██╔══██║╚██╗ ██╔╝██╔══██║");
    System.out.println("██║     ╚██████╔╝██║  ██╗███████╗╚█████╔╝██║  ██║ ╚████╔╝ ██║  ██║");
    System.out.println("╚═╝      ╚═════╝ ╚═╝  ╚═╝╚══════╝ ╚════╝ ╚═╝  ╚═╝  ╚═══╝  ╚═╝  ╚═╝");
    System.out.println();
    sleep(10000000000L);
}

public int personajes(int indice) {
    switch (indice) {
        case 0: // Hace como un lenght
            return 3;
        case 1:
            name = "La Roca";
            line1 = "    .---.__      ";
            line2 = "  /  (O) (O)\\    ";
            line3 = " |    .---.  |   ";
            line4 = "  \\  '-----' /   ";
            line5 = "   '-------'     ";

            common1 = 1;
            common2 = 3;
            specialDamage = 1;

            defense = 95;
            attack = 80;
            speed = 25;
            health = 130;
            energy = 50;
            break;

        case 2:
            name = "Gatoso";
            line1 = "    /\\_____/\\     ";
            line2 = "   /  o   o  \\    ";
            line3 = "  ( ==  ^  == )   ";
            line4 = "   )         (    ";
            line5 = "  (           )   ";

            common1 = 2;
            common2 = 3;
            specialDamage = 2;

            defense = 35;
            attack = 85;
            speed = 100;
            health = 90;
            energy = 120;
            break;

        case 3:
            name = "Turbo";
            line1 = "    _______       ";
            line2 = "  //  ||\\ \\       ";
            line3 = " _//__||_\\ \\___   ";
            line4 = " )  _          )  ";
            line5 = " '-(_)------(_)-' ";

            common1 = 2;
            common2 = 3;
            specialDamage = 3;

            defense = 60;
            attack = 70;
            speed = 75;
            health = 105;
            energy = 150;
    }
    return 0;
}

public int ataques(int indice){
        switch (indice) {
            case 0:
                return 3;
            case 1:
                attackName = "Punch";
                damage = 25;
                consumedEnergy = 20;
                precision = 95;
                break;

            case 2:
                attackName = "Dash";
                damage = 20;
                consumedEnergy = 25;
                precision = 50;
                break;

            case 3:
                attackName = "Kick";
                damage = 15;
                consumedEnergy = 15;
                precision = 60;
                break;

        }
        return 0;
}

public int objetos(int indice, boolean usar){
        switch (indice) {
            case 0:
                return 3;
            case 1:
                objectName = "Pocion Mini";
                objectDesc = "Cura 10 puntos de vida, 50% de que funcione";
                if (usar){
                    Random random = new Random();
                    int suerte = random.nextInt(1, 4);
                    if (suerte == 2 || suerte == 4){
                        playerHealth += 10;
                        System.out.println("Has recuperado 10 de vida!");

                        personajes(playerCh);
                        if (playerHealth > health); {
                            playerHealth = health;
                        }
                        return 1;
                    } else {
                        System.out.println("Skill issue");
                        return 0;
                    }
                }
                break;

            case 2:
                objectName = "Pocion Max";
                objectDesc = "Cura 30 puntos de vida, 20% de que funcione";
                if (usar){
                    Random random = new Random();
                    int suerte = random.nextInt(1, 4);
                    if (suerte == 2 || suerte == 4){
                        playerHealth += 30;
                        System.out.println("Has recuperado 30 de vida!");

                        personajes(playerCh);
                        if (playerHealth > health); {
                            playerHealth = health;
                        }
                        return 1;
                    } else {
                        System.out.println("Skill issue");
                        return 0;
                    }
                }
                break;

        }
        return 0;
}
