// PokeJava (nintendo no me demandes)

/*
 * ============================================================================
 * PROYECTO: POKEJAVA (Aventura / Torneo de combates en texto)
 * AUTORES: Aaron Coll y Christian Vico
 * ============================================================================
 * 
 * PLANIFICACIÓN (PASO 1):
 * 
 * 1. ¿De qué va el juego?
 * PokeJava es un juego de combates por turnos en consola inspirado en Pokémon.
 * El jugador elige entre 5 personajes con arte ASCII y estadísticas propias
 * para enfrentarse a un rival aleatorio gestionado por la IA en modo Clásico
 * (un combate) o Infinito (rondas consecutivas hasta caer derrotado).
 * 
 * 2. ¿Cómo es una partida? ¿Qué decide el jugador?
 * Tras decidir si quiere ver el tutorial, el jugador escoge el modo de juego
 * (Clásico o Infinito) y selecciona su personaje. En cada turno del combate
 * consulta las barras de vida y energía y decide entre tres acciones:
 *   - Atacar: elegir entre 2 ataques comunes o su ataque especial.
 *   - Objeto: usar pociones de vida o bebida energética (con % de acierto).
 *   - No hacer nada: descansar para recuperar 15 puntos extra de energía.
 * Tras el turno del jugador ataca la IA y ambos regeneran 20 de energía.
 * 
 * 3. ¿Qué datos se piden al usuario? Tipos y valores no válidos:
 *   - Texto (String): confirmación del tutorial (S/N), avanzar tras tutorial
 *     y repetir partida (S/N). No válidos: cualquier letra distinta de S o N.
 *   - Enteros (int): modo de juego (1-2), personaje (1-5), acción en combate
 *     (1-3), ataque (1-3) y objeto (1-3). No válidos: números enteros fuera
 *     del rango permitido en cada menú (validados mediante bucle while).
 *   - Decimales: no se solicitan decimales al usuario.
 * 
 * 4. ¿Cómo se gana y cómo se pierde?
 *   - Se gana: reduciendo la vida (enemyHealth) o la energía (enemyEnergy) del
 *     rival a 0 o menos mientras el jugador sigue con vida y energía. En modo
 *     Infinito permite avanzar a la siguiente ronda curando mitad de vida y
 *     20 puntos de energía.
 *   - Se pierde: si la vida (playerHealth) o la energía (playerEnergy) del
 *     jugador llegan a 0 o menos.
 *   - Empate: si ambos caen a 0 en el mismo turno (muerte súbita / infarto).
 * 
 * 5. ¿Cómo y dónde incluimos los requisitos? (9 de 10 cumplidos):
 *   - Texto + .equals() (Req. 2): en main() para el tutorial y volver a jugar.
 *   - Validación (Req. 3): función scanNum(max, min) con bucle while.
 *   - switch (Req. 4): en main(), combatController(), showAttackMenu() y datos.
 *   - if / else if / else >= 3 ramas (Req. 5): en combatController() y doRest().
 *   - Operadores && y || (Req. 6): en combatController(), scanNum() y main().
 *   - if anidado (Req. 7): en enemyAI() y objectData().
 *   - Bucles for y while / do-while (Req. 8): for en startGame() y mainLogo();
 *     while en scanNum() y lifeBars(); do-while en main() y combatController().
 *   - 4+ funciones propias con parámetros y return (Req. 9): scanNum(),
 *     showAttackMenu(), characterData(), doAttack(), lifeBars(), etc.
 *   - Random (Req. 10): en doAttack() (precisión y crítico), enemyCharacter()
 *     y objectData() (probabilidad de éxito de los objetos).
 * ============================================================================
 */


import java.util.Scanner;
import java.util.Random;
Scanner scan = new Scanner(System.in);


// Datos de partida
    int gamePlayedRounds = 0;
    boolean gameEnemyCritical = false;
    boolean gamePlayerCritical = false;
    boolean gamePlayerArchievement = false;

boolean gameInfiniteMode = false;
    int gameInfiniteWins = 0;

// Datos de jugadores
int playerCh = -1;
    int playerHealth = -1;
    int playerEnergy = -1;

int enemyCh = -1;
    int enemyHealth = -1;
    int enemyEnergy = -1;


// Datos personaje
    String chName = "";

    String chLine1 = "";
    String chLine2 = "";
    String chLine3 = "";
    String chLine4 = "";
    String chLine5 = "";

    // Ataques
    int chCommon1 = 0;
    int chCommon2 = 0;
    int chSpecialDamage = 0;
    String chSpecialName = "";

    // Estadisticas
    int chDefense = 0;
    int chAttack = 0;
    int chSpeed = 0;
    int chHealth = 0;
    int chEnergy = 0;


// Datos de ataque
String attackName = "";
    int attackDamage = 0;
    int attackConsumedEnergy = 0;
    int attackPrecision = 0;


// Datos de objetos
String objectName = "";
    String objectDesc = "";



void main(String[] args) {
    boolean loop = false;
    boolean tutorial = false;
    int gamemode = 0;

    mainLogo();
    System.out.println("Hola, sabes jugar? (S/N)  ");
    tutorial = (scan.next().toLowerCase().equals("n")) ? true:false;
    if (tutorial){
        showExplanation();
        clean();
    } else {
        clean();
        System.out.println("Guay entonces, empecemos directamente");
    }
    sleep(50000000L);
    

    do {
        mainLogo();
        System.out.println("=== Modo de juego ===");
        System.out.print("1 --> Clasico"); System.out.println(" | un combate");
        System.out.print("2 --> Infinito"); System.out.println(" | combate hasta que no puedas más");
        gamemode = scanNum(2, 1);
        clean();

        switch (gamemode) {
            case 1:
                gameInfiniteMode = false;
                mainLogo(); // logo juego
                startGame(); // solicitar personaje
                enemyCharacter(); // escoger el personaje rival
                preBattle(); // enseñar la intro del combate
                combatController(); // bucle principal de la partida
                    // combate(), enemyAI()...
                sleep(1000000000L); endOfTheRoad();
                break;

            case 2:
                gameInfiniteMode = true;
                mainLogo(); // logo juego
                sleep(1000000000L);
                startGame(); // solicitar personaje

                enemyCharacter(); // escoger el personaje rival
                preBattle(); // enseñar la intro del combate
                combatController(); // bucle principal de la partida
                 // combate(), enemyAI()...

                while (!(playerEnergy <= 0 || playerHealth <= 0)) {
                    gameInfiniteWins++;

                    System.out.println("=== PokeJava Infinite Mode ===");
                    System.out.println("---> R O N D A  " + (gameInfiniteWins + 1));
                    
                    enemyCharacter(); // escoger el personaje rival
                    preBattle(); // enseñar la intro del combate
                    combatController(); // bucle principal de la partida
                }

                sleep(1000000000L); endOfTheRoad();
                break;
        }

        System.out.println();
        System.out.println("Play again? S / N");
        loop = (scan.next().toLowerCase().equals("s")) ? true:false;
    } while (loop);    




    scan.close();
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
    int input = scan.nextInt();
    while (input < min || input > max) {
        System.out.print("Esa opción no existe. Elige 1, 2 o 3: ");
        input = scan.nextInt();
    }
    //scan.close();
    return input;
}

public void clean(){
    for(int i = 0; i < 90; i++){
        System.out.println();
    }
}


public void doAttack(int id, int tipo) {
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
    characterData(idAtacante);
    attackData(id);
    String nombreAtacante = chName;
    int atkAtacante = chAttack;
    int maxEnergiaAtacante = chEnergy;
    //int idEspecial = specialDamage;

    characterData(idDefensor);
    String nombreDefensor = chName;
    int defDefensor = chDefense;

    double modDefensa = 1.0;



    if (tipo == 1) {
        playerEnergy = playerEnergy - attackConsumedEnergy;
        if (playerEnergy > maxEnergiaAtacante) {
            playerEnergy = maxEnergiaAtacante;
        }
        if (playerEnergy < 0) {
            playerEnergy = 0;
        }
    } else {
        enemyEnergy = enemyEnergy - attackConsumedEnergy;
        if (enemyEnergy > maxEnergiaAtacante) {
            enemyEnergy = maxEnergiaAtacante;
        }
        if (enemyEnergy < 0) {
            enemyEnergy = 0;
        }
    }

    System.out.print(nombreAtacante + " usa " + attackName + "... ");

    int tiradaPrecision = rand.nextInt(1, 101);
    if (tiradaPrecision > attackPrecision) {
        System.out.println("¡Falló!");
        return;
    }

    double danoCalculado = attackDamage + (atkAtacante * 0.3) - ((defDefensor * modDefensa) * 0.25);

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

public void doRest(int type){
    if (type == 1) {
        playerEnergy += 15;
        characterData(playerCh);
        System.out.println("Se ha tomado un descanso. " + chName + " recupera 15 puntos extra de energía.");
    }
    else if (type == 2) {
        enemyEnergy += 15;
        characterData(enemyCh);
        System.out.println("Se ha tomado un descanso. " + chName + " recupera 15 puntos extra de energía.");
    } 
    else {

    }
}

public void enemyAI() {
    // https://i.redd.it/0qd13jgn1zb91.jpg
    characterData(enemyCh);
    System.out.print("RIVAL: ");
    Random random = new Random();

    // Tiene el jugador poca vida?
    if (playerHealth <= 20){
        doAttack(2, 2);
    } else {
        // Tengo full energía?
        if (enemyEnergy >= chEnergy) {
            doAttack(3, 2);
        } else {
            // Estoy en peligro?
            if (enemyHealth < chHealth * 0.35) {
                // Tengo bastante energía?
                if (enemyHealth >= 20){
                    // Ataco con algo
                    int randomL = random.nextInt(1, 2 +1);
                    int ataqueId = (randomL == 1) ? chCommon1 : chCommon2;
                    doAttack(ataqueId, 2);
                } else {
                    objectData(3, true, 2);
                }
            } else {
                // Voy bien de energía?
                if (enemyHealth >= 20){
                    // Ataco con algo
                    int randomL = random.nextInt(1, 2 +1);
                    int ataqueId = (randomL == 1) ? chCommon1 : chCommon2;
                    doAttack(ataqueId, 2);
                } else {
                    // Descanso
                    doRest(2);
                }
            }
        }
    }
}



// ============================
// ===  FUNCIONES DE MENU   === 
// (son más largas y procesan lógica)

public void startGame() {
    
    // Comenzar con la presentación de los personajes y permitir escoger uno
    System.out.println(" -------------------------------------");
    System.out.println(" ---> Elije tu personaje (número) <---");
    System.out.println(" -------------------------------------");
    sleep(1000000000L);
    for(int i = 1; i <= characterData(0); i++){
        // Carga personaje
        characterData(i);
        System.out.println();

        // Imprimir personaje
        System.out.println(i + ". " + chName);

        System.out.println(chLine1);
        System.out.println(chLine2);
        System.out.println(chLine3);
        System.out.println(chLine4);
        System.out.println(chLine5);
    }

    playerCh = scanNum(characterData(0),1);
    characterData(playerCh);
    clean();
    System.out.println("--> Has escogido a " + chName);
}


public void enemyCharacter() {
    Random random = new Random();
    enemyCh = random.nextInt(1, characterData(0) +1);
    sleep(1000000000L);
    characterData(enemyCh);
    System.out.println("¡¡ Vas a luchar contra " + chName + " !!");
}

public void preBattle(){
    characterData(enemyCh); 
        enemyHealth = chHealth; 
        enemyEnergy = 40;

    characterData(playerCh); 
        if (gameInfiniteMode && gameInfiniteWins >= 1){
            int HalfLife = chHealth / 2; // λ
            playerHealth = playerHealth + HalfLife;
            if (playerHealth > chHealth) {playerHealth = chHealth;}

            int HalfEnergy = 20;
            playerEnergy = playerEnergy + HalfEnergy;
            if (playerEnergy > chEnergy) {playerEnergy = chEnergy;}
        } else {
            playerHealth = chHealth; 
            playerEnergy = 40;
        }

    System.out.println();
    characterData(playerCh); System.out.print(chLine1); System.out.print("     ╔╗  ╔╗╔═══╗     "); characterData(enemyCh); System.out.println(chLine1);
    characterData(playerCh); System.out.print(chLine2); System.out.print("     ║╚╗╔╝║║╔═╗║     "); characterData(enemyCh); System.out.println(chLine2);
    characterData(playerCh); System.out.print(chLine3); System.out.print("     ╚╗║║╔╝║╚══╗     "); characterData(enemyCh); System.out.println(chLine3);
    characterData(playerCh); System.out.print(chLine4); System.out.print("      ║╚╝║ ╚══╗║     "); characterData(enemyCh); System.out.println(chLine4);
    characterData(playerCh); System.out.print(chLine5); System.out.print("      ╚╗╔╝ ║╚═╝║     "); characterData(enemyCh); System.out.println(chLine5);
    sleep(10000000000L);
    clean();
}

public void combatController(){
    boolean end = false;
    do {
        // Time to play

        // Player turn
        int player = showCombatScreen();
        switch (player) { // Acciones del usuario
            case 0:
                break;
            case 1: // Ataque
                int ataqueId = showAttackMenu(playerCh); // Mostrar menú de ataques
                clean();
                System.out.print("TÚ: ");
                doAttack(ataqueId, 1);
                break;
            case 2: // Objetos
                showObjectsMenu(); // Mostrar menú de objetos
                int opcionObjeto = scanNum(objectData(0, false, 1), 1);
                clean();
                System.out.print("TÚ: ");
                objectData(opcionObjeto, true, 1);
                break;
            case 3: // NADA
                clean();
                System.out.print("TÚ: ");
                doRest(1);
                break;
        }

        // AI turn
        enemyAI();


        enemyEnergy += 20;
        playerEnergy += 20;
        gamePlayedRounds++;


        // Secutity checks / death - end conditions
        // Muerte por energía
        if (enemyEnergy <= 0 && playerEnergy <= 0){
            System.out.println("Os dio un infarto");
            end = true;
        }
        else if (enemyEnergy <= 0) {
            System.out.println("Al enemigo le dio un infarto");
            end = true;
            gamePlayerArchievement = true;
        }
        else if (playerEnergy <= 0) {
            System.out.println("Te dio un infarto...");
            end = true;
        }

        // Muerte por vida
        if (enemyHealth <= 0 && playerHealth <= 0){
            System.out.println("Muerte subita");
            end = true;
        }
        else if (enemyHealth <= 0) {
            System.out.println("El enemigo no aguantó eso");
            end = true;
            gamePlayerArchievement = true;
        }
        else if (playerHealth <= 0) {
            System.out.println("No aguantaste ese golpe...");
            end = true;
        }

    } while (!end);


}

public int showCombatScreen(){

    if (gameInfiniteMode){
        System.out.println("=== PokeJava Infinite Mode ===");
        System.out.println("---> R O N D A  " + (gameInfiniteWins + 1));
    }

    System.out.println("========================================");
    characterData(enemyCh);

    System.out.println("RIVAL: " + chName);
    lifeBars(chHealth, enemyHealth, "■"); System.out.print(" "); System.out.println(enemyHealth + " / " + chHealth);
    lifeBars(chEnergy, enemyEnergy, "*"); System.out.print(" "); System.out.println(enemyEnergy + " / " + chEnergy);
    
    if (enemyHealth < 20 || enemyEnergy < 20) {deform(); gameEnemyCritical = true;}
    System.out.println(chLine1);
    System.out.println(chLine2);
    System.out.println(chLine3);
    System.out.println(chLine4);
    System.out.println(chLine5);

    System.out.println("----------------------------------------");
    characterData(playerCh);

    System.out.println("TÚ: " + chName);
    lifeBars(chHealth, playerHealth, "■"); System.out.print(" "); System.out.println(playerHealth + " / " + chHealth);
    lifeBars(chEnergy, playerEnergy, "*"); System.out.print(" "); System.out.println(playerEnergy + " / " + chEnergy);

    if (playerHealth < 20 || playerEnergy < 20) {deform(); gamePlayerCritical = true;}
    System.out.println(chLine1);
    System.out.println(chLine2);
    System.out.println(chLine3);
    System.out.println(chLine4);
    System.out.println(chLine5);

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
    chLine1 = "  " + chLine1;
    chLine2 = "" + chLine2;
    chLine3 = " " + chLine3;
    chLine4 = "" + chLine4;
    chLine5 = " " + chLine5;
}

public int showAttackMenu(int idCh) {
    characterData(idCh);
    attackData(chCommon1);
    System.out.println("1. " + attackName + " | Daño: " + attackDamage + " | Energía: -" + attackConsumedEnergy + " | Precisión: " + attackPrecision );
    attackData(chCommon2);
    System.out.println("2. " + attackName + " | Daño: " + attackDamage + " | Energía: -" + attackConsumedEnergy + " | Precisión: " + attackPrecision );
    attackData(99);
    System.out.println("3. " + attackName + " | Daño: " + attackDamage + " | Energía: -" + attackConsumedEnergy + " | Precisión: " + attackPrecision );
    
    int opcionAtaque = scanNum(3, 1);

    switch (opcionAtaque) {
        case 1:
            return chCommon1;
        case 2:
            return chCommon2;
        case 3:
            // Special attack is identified with 99
            return 99;
    }
    return -1;
}

public void showObjectsMenu() {
    for (int i = 1; i <= objectData(0, false, 1); i++){
        objectData(i, false,1);
        System.out.println(i + ". " + objectName);
        System.out.println(objectDesc);
    }
}

public void endOfTheRoad(){
    System.out.println();
    System.out.println("=== THE END. ===");
    if (gameInfiniteMode) {System.out.println("Infinite Mode");}

    if (gameInfiniteMode) {
        System.out.println("Has aguantado " + gameInfiniteWins + " combates");
    }


    if ((enemyEnergy <= 0 && playerEnergy <= 0) || (enemyHealth <= 0 && playerHealth <= 0)) {
        System.out.println("Los dos disteis lo mejor de vosotros");
    }
    else if (enemyEnergy <= 0 || enemyHealth <= 0) {
        characterData(enemyCh);
        System.out.println("Quién lo habría dicho, le diste de bien a " + chName);
    }
    else if (playerEnergy <= 0 || playerHealth <= 0) {
        System.out.println("Ha sido duro, has dado lo mejor de tí");
    }
    sleep(5000000000L);

    if (gamePlayedRounds < 10) {
        System.out.println("Más rápido que el rayo");
    }
    else {
        System.out.println("Esta partida ha sido fruto de tu esfuerzo");
    }
    sleep(5000000000L);

    if (gamePlayerCritical && !(playerEnergy <= 0 || playerHealth <= 0)) {
        System.out.println("Te faltó poco para morder el polvo");
    } 
    else if (!(playerEnergy <= 0 || playerHealth <= 0)){
        System.out.println("Ni te despeinaste tio");
    }
    else {
        
    }
    sleep(5000000000L);

    if (gameEnemyCritical && !(playerEnergy <= 0 || playerHealth <= 0)) {
        System.out.println("No diste ninguna piedad a tu enemigo");
    }
    else if (!gameEnemyCritical && !(playerEnergy <= 0 || playerHealth <= 0)) {
        System.out.println("Nadie se esperaba esto");
    }
    sleep(5000000000L);

    System.out.println();
    System.out.println("It has been a good run. GG");
    System.out.println();
}

public void showExplanation() {
    
    System.out.println("Vale, iremos rápido porque esto es aburrido -__-");

    System.out.println("Estas son las secciones que verás al jugar o_L");
    sleep(1000000000L);

    System.out.println("--> Esto son los movimientos que se han producido tras cada turno");
    System.out.print("Turbo usa Dash... ¡Falló!"); System.out.println("                    <--- Primero sale tu movimiento, luego el enemigo");
    System.out.print("La Roca usa Punch... Inflige 34 de daño a Turbo."); System.out.println("   Así puedes entender que está pasando / entender si tu ataque tuvo éxito, etc");
    sleep(1000000000L);


    System.out.println("Este, es el campo de batalla Q_Q");

    System.out.println("========================================");
    System.out.print  ("RIVAL: La Roca"); System.out.println("   <---  Este, es tu enemigo, cárgatelo. FQA: No quieres? bueno cierra el juego entonces"); sleep(10000000L);
    System.out.print  ("[■■■■■■■■■■] 130 / 130"); System.out.println("   <---  La barra de vida, si llega a 0, mueres"); sleep(10000000L);
    System.out.print  ("[*******---] 32 / 50"); System.out.println("   <---  La barra de energía, si llega a 0, mueres también xd"); sleep(10000000L);
    System.out.println("    .---.__      ");
    System.out.println("  /  (O) (O)\\    ");
    System.out.print  (" |    .---.  |   "); System.out.println("         <---  Este es tu enemigo, tienes que odiarle con toda tu alma ");
    System.out.print  ("  \\  '-----' /   "); System.out.println("              Total no existe, no te puede denunciar :D "); 
    System.out.println("   '-------'     "); sleep(10000000L);
    System.out.println("----------------------------------------");
    System.out.println("TÚ: Turbo");
    System.out.println("[■■■■■■■■---] 71 / 105");
    System.out.println("[*******---] 95 / 150");
    System.out.println("    _______       ");
    System.out.print  ("  //  ||\\ \\       "); System.out.println("         <---  Aquí estaría tu personaje ");
    System.out.print  (" _//__||_\\ \\___   "); System.out.println("               Aparecerá lo que tú selecciones ");
    System.out.println(" )  _          )  ");
    System.out.println(" '-(_)------(_)-' ");
    System.out.println("========================================");
    sleep(10000000000L);


    System.out.print("1. Atacar   | 2. Objeto   | 3. No hacer nada  "); System.out.println("    <---  Barra de acciones, cosa tuya el que hacer ");
    System.out.print("----------     ----------     ------------  --> "); System.out.println("        FQA: que hace cada uno? Pues lo que dice ahí papu :V");
    sleep(20000000000L);

    System.out.println("Estás listo...");
    System.out.println("(PD: literalmente pon cualquier cosa y dale al enter)");
    scan.next();
}



// ============================
// ===        DATOS         === 
// (almacenan a los personajes, logos, ataques, etc. No tienen lógica)

public void mainLogo() {
    if (gamePlayerArchievement) {for(int i = 0; i < 22; i++){System.out.print("\u2605" + "  ");} System.out.println();}
    System.out.println("██████╗  ██████╗ ██╗  ██╗███████╗     ██╗ █████╗ ██╗   ██╗ █████╗ ");
    System.out.println("██╔══██╗██╔═══██╗██║ ██╔╝██╔════╝     ██║██╔══██╗██║   ██║██╔══██╗");
    System.out.println("██████╔╝██║   ██║█████╔╝ █████╗       ██║███████║██║   ██║███████║");
    System.out.println("██╔═══╝ ██║   ██║██╔═██╗ ██╔══╝  ██   ██║██╔══██║╚██╗ ██╔╝██╔══██║");
    System.out.println("██║     ╚██████╔╝██║  ██╗███████╗╚█████╔╝██║  ██║ ╚████╔╝ ██║  ██║");
    System.out.println("╚═╝      ╚═════╝ ╚═╝  ╚═╝╚══════╝ ╚════╝ ╚═╝  ╚═╝  ╚═══╝  ╚═╝  ╚═╝");
    if (gameInfiniteMode) {System.out.println("========  I n f i n i t e    M o d e  =========");}
    if (gamePlayerArchievement) {System.out.print(" "); for(int i = 0; i < 21; i++){System.out.print("\u2605" + "  ");} System.out.println();}
    System.out.println();
    sleep(10000000000L);
}

public int characterData(int indice) {
    switch (indice) {
        case 0: // Hace como un lenght
            return 5;
        case 1:
            chName = "La Roca";
            chLine1 = "    .---.__      ";
            chLine2 = "  /  (O) (O)\\    ";
            chLine3 = " |    .---.  |   ";
            chLine4 = "  \\  '-----' /   ";
            chLine5 = "   '-------'     ";

            chCommon1 = 1;
            chCommon2 = 2;
            chSpecialDamage = 46;
            chSpecialName = "Slam Sísmico";

            chDefense = 80;
            chAttack = 70;
            chSpeed = 20;
            chHealth = 180;
            chEnergy = 110;
            break;

        case 2:
            chName = "Gatoso";
            chLine1 = "    /\\_____/\\     ";
            chLine2 = "   /  o   o  \\    ";
            chLine3 = "  ( ==  ^  == )   ";
            chLine4 = "   )         (    ";
            chLine5 = "  (           )   ";

            chCommon1 = 3;
            chCommon2 = 4;
            chSpecialDamage = 49;
            chSpecialName = "Zarpazo Relámpago";

            chDefense = 45;
            chAttack = 75;
            chSpeed = 100;
            chHealth = 160;
            chEnergy = 120;
            break;

        case 3:
            chName = "Turbo";
            chLine1 = "    _______       ";
            chLine2 = "  //  ||\\ \\       ";
            chLine3 = " _//__||_\\ \\___   ";
            chLine4 = " )  _          )  ";
            chLine5 = " '-(_)------(_)-' ";

            chCommon1 = 5;
            chCommon2 = 6;
            chSpecialDamage = 47;
            chSpecialName = "Turbo Overdrive";

            chDefense = 60;
            chAttack = 70;
            chSpeed = 80;
            chHealth = 180;
            chEnergy = 140;
            break;

        case 4:
            chName = "Mago";
            chLine1 = "       /\\       * ";
            chLine2 = "      /  \\      | ";
            chLine3 = "     /____\\     | ";
            chLine4 = "    ( o  o )    | ";
            chLine5 = "    /| == |\\___/  ";

            chCommon1 = 7;
            chCommon2 = 8;
            chSpecialDamage = 65;
            chSpecialName = "Meteoro Arcano";

            chDefense = 40;
            chAttack = 95;
            chSpeed = 55;
            chHealth = 150;
            chEnergy = 150;
            break;

        case 5:
            chName = "Barquito de papel";
            chLine1 = "        /\\        ";
            chLine2 = "       /  \\       ";
            chLine3 = "   ___/____\\___   ";
            chLine4 = "   \\  (o o)    /  ";
            chLine5 = "    \\___^____/    ";

            chCommon1 = 9;
            chCommon2 = 10;
            chSpecialDamage = 58;
            chSpecialName = "Tsunami de Folio";

            chDefense = 40;
            chAttack = 75;
            chSpeed = 90;
            chHealth = 150;
            chEnergy = 130;
            break;
    }
    return 0;
}

public int attackData(int indice){
        switch (indice) {
            case 0:
                return 10;

            case 1:
                attackName = "Puñetazo";
                attackDamage = 8;
                attackConsumedEnergy = 8;
                attackPrecision = 95;
                break;

            case 2:
                attackName = "Cabezazo";
                attackDamage = 16;
                attackConsumedEnergy = 18;
                attackPrecision = 75;
                break;

            case 3:
                attackName = "Arañazo";
                attackDamage = 10;
                attackConsumedEnergy = 6;
                attackPrecision = 95;
                break;

            case 4:
                attackName = "Mordisco";
                attackDamage = 20;
                attackConsumedEnergy = 16;
                attackPrecision = 80;
                break;

            case 5:
                attackName = "Derrape";
                attackDamage = 9;
                attackConsumedEnergy = 8;
                attackPrecision = 90;
                break;

            case 6:
                attackName = "Atropello";
                attackDamage = 18;
                attackConsumedEnergy = 17;
                attackPrecision = 80;
                break;

            case 7:
                attackName = "Chispa";
                attackDamage = 11;
                attackConsumedEnergy = 8;
                attackPrecision = 95;
                break;

            case 8:
                attackName = "Bola de Fuego";
                attackDamage = 25;
                attackConsumedEnergy = 20;
                attackPrecision = 75;
                break;

            case 9:
                attackName = "Tajo de Papel";
                attackDamage = 14;
                attackConsumedEnergy = 7;
                attackPrecision = 95;
                break;

            case 10:
                attackName = "Avión Kamikaze";
                attackDamage = 27;
                attackConsumedEnergy = 17;
                attackPrecision = 75;
                break;

            case 99: // Especial
                attackName = chSpecialName;
                attackDamage = chSpecialDamage;
                attackConsumedEnergy = 100;
                attackPrecision = 100;
        }
        return 0;
}

public int objectData(int indice, boolean usar, int type){
    int actionHealth = 0;
    int actionMaxHealth = 0;
    int actionEnergy = 0;
    int actionMaxEnergy = 0;

    if (type == 1){ // Player
        characterData(playerCh);
        actionHealth = playerHealth;
        actionMaxHealth = chHealth;
        actionEnergy = playerEnergy;
        actionMaxEnergy = chEnergy;
    }
    else if (type == 2) { // AI
        characterData(enemyCh);
        actionHealth = enemyHealth;
        actionMaxHealth = chHealth;
        actionEnergy = enemyEnergy;
        actionMaxEnergy = chEnergy;
    }
    else {}

    
    switch (indice) {
        case 0:
            return 3;
        case 1:
            objectName = "Pocion Mini";
            objectDesc = "Cura 20 puntos de vida, 75% de que funcione";
            if (usar){
                Random random = new Random();
                int suerte = random.nextInt(1, 4 +1);
                if (suerte <= 3){
                    actionHealth += 20;
                    System.out.println("Has recuperado 20 de vida!");
                    actionHealth = Math.min(actionHealth, actionMaxHealth);
                    if (type == 1) { playerHealth = actionHealth; } else { enemyHealth = actionHealth; }
                    return 1;
                } else {
                    System.out.println("Skill issue");
                    return 0;
                }
            }
            break;

        case 2:
            objectName = "Pocion Max";
            objectDesc = "Cura 50 puntos de vida, 35% de que funcione";
            if (usar){
                Random random = new Random();
                int suerte = random.nextInt(1, 4 +1);
                if (suerte <= 3){
                    actionHealth += 20;
                    System.out.println("Has recuperado 20 de vida!");

                    characterData(playerCh);
                    if (actionHealth > actionMaxHealth) {
                        actionHealth = actionMaxHealth;
                    }
                    return 1;
                } else {
                    System.out.println("Skill issue");
                    return 0;
                }
            }
            break;
            
        case 3:
            objectName = "Bebida energética";
            objectDesc = "Recupera 40 puntos de energía, 60% de que funcione";
            if (usar){
                Random random = new Random();
                int suerte = random.nextInt(1, 5 +1);
                if (suerte <= 3){
                    actionEnergy += 40;
                    System.out.println("Has recuperado 25 de energía!");

                    characterData(playerCh);
                    if (actionEnergy > actionMaxEnergy) {
                        actionEnergy = actionMaxEnergy;
                    }
                    return 1;
                } else {
                    System.out.println("Te ha dado un parraque... pero sobrevives");
                    return 0;
                }
            }
            break;

    }
    return 0;
}
