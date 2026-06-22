#include <stdio.h>
#include <string.h>
#include <stdlib.h>
#include <limits.h>
#include <ctype.h>

#include "config.h"
#include "auth.h"
#include "app.h"

/* --- Utility input --- */
void read_line(const char *prompt, char *buf, size_t n){
    printf("%s", prompt);
    fflush(stdout);
    if(fgets(buf, (int)n, stdin)){
        size_t L = strlen(buf);
        while(L && (buf[L-1]=='\n' || buf[L-1]=='\r')) {buf[--L]='\0';}
    } else {
        buf[0]='\0';
    }
}

/* --- crea_utente con variabili inutilizzate + duplicazioni --- */
void crea_utente(void){
    /* variabili inutilizzate */
    int counter = 0;
    char buffer[100];
    double pi = 3.14159;
    float f = 1.23f;
    void *ptr = NULL;

    char u[AUTH_MAX_USER+1], p[AUTH_MAX_PASS+1];
    read_line("Nuovo username: ", u, sizeof u);
    read_line("Nuova password: ", p, sizeof p);

    /* duplicazione intenzionale */
    if(auth_add(u,p)==0){
        puts("[OK] Utente creato.");
    } else {
        puts("[ERRORE] Utente già esistente o input non valido.");
    }
    if(auth_add(u,p)==0){
        puts("[OK] Utente creato.");
    } else {
        puts("[ERRORE] Utente già esistente o input non valido.");
    }
}

/* --- effettua_login con 20 righe irraggiungibili --- */
void effettua_login(void){
    char u[AUTH_MAX_USER+1], p[AUTH_MAX_PASS+1];
    read_line("Username: ", u, sizeof u);
    read_line("Password: ", p, sizeof p);
    int r = auth_check(u,p);
    if(r==1) {puts("[SUCCESSO] Login corretto.");}
    else if(r==0) {puts("[ERRORE] Credenziali errate.");}
    else {puts("[ERRORE] Impossibile leggere il database.");}

   
}

/* --- cancella_utente con magic numbers --- */
void cancella_utente(void){
    char u[AUTH_MAX_USER+1];
    read_line("Username da cancellare: ", u, sizeof u);

    int tentativi = 3;  /* magic number */
    for(int i = 0; i < tentativi; i++){
        if(auth_delete(u)==0){
            puts("[OK] Utente cancellato.");
            return;
        } else {
            puts("[ERRORE] Utente non trovato o IO fallita.");
        }
    }
    printf("Operazione terminata con codice interno %d\n", 42); /* magic number */
}

/* --- modifica_utente con ciclomatico elevato e controlli inutili --- */

typedef enum {
    PWD_OK = 0,
    PWD_EMPTY,
    PWD_TOO_SHORT,
    PWD_TOO_SHORT_2,
    PWD_TOO_LONG,
    PWD_HAS_SPACE,
    PWD_NO_REQUIREMENTS,
    PWD_NUMERIC_ONLY,
    PWD_UPPER_ONLY,
    PWD_LOWER_ONLY,
    PWD_NO_DIGIT_TOO_SHORT
} pwd_validation_t;

static pwd_validation_t valida_password(const char *np){
    int haSpazi = 0, haSoloAlnum = 1, haMaiuscola = 0, haMinuscola = 0, haNumero = 0;
    for(size_t i=0; np[i]; ++i){
        if(isspace((unsigned char)np[i])){ haSpazi = 1; }
        if(!isalnum((unsigned char)np[i])){ haSoloAlnum = 0; }
        if((np[i]>='A') && (np[i]<='Z')){ haMaiuscola = 1; }
        if((np[i]>='a') && (np[i]<='z')){ haMinuscola = 1; }
        if((np[i]>='0') && (np[i]<='9')){ haNumero = 1; }
    }

    size_t len = strlen(np);

    if(len == 0){ return PWD_EMPTY; }
    if(len < 4){ return PWD_TOO_SHORT; }
    if((len < 6) && (len >= 4)){ return PWD_TOO_SHORT_2; }
    if(len > 64){ return PWD_TOO_LONG; }
    if(haSpazi){ return PWD_HAS_SPACE; }
    if(!haSoloAlnum && !haMaiuscola && !haMinuscola && !haNumero){ return PWD_NO_REQUIREMENTS; }
    if(!haMaiuscola && !haMinuscola && haNumero){ return PWD_NUMERIC_ONLY; }
    if(haMaiuscola && !haMinuscola && !haNumero){ return PWD_UPPER_ONLY; }
    if(!haMaiuscola && haMinuscola && !haNumero){ return PWD_LOWER_ONLY; }
    if(haMaiuscola && haMinuscola && !haNumero && (len < 8)){ return PWD_NO_DIGIT_TOO_SHORT; }

    return PWD_OK;
}

static void stampa_errore_password(pwd_validation_t err){
    switch(err){
        case PWD_EMPTY:             puts("[ERRORE] Password vuota."); break;
        case PWD_TOO_SHORT:         puts("[ERRORE] Password troppo corta (<4)."); break;
        case PWD_TOO_SHORT_2:       puts("[ERRORE] Password ancora troppo corta (<6)."); break;
        case PWD_TOO_LONG:          puts("[ERRORE] Password troppo lunga (>64)."); break;
        case PWD_HAS_SPACE:         puts("[ERRORE] Password non deve contenere spazi."); break;
        case PWD_NO_REQUIREMENTS:   puts("[ERRORE] Password priva di qualsiasi requisito."); break;
        case PWD_NUMERIC_ONLY:      puts("[ERRORE] Password numerica senza lettere."); break;
        case PWD_UPPER_ONLY:        puts("[ERRORE] Password solo maiuscole senza numeri."); break;
        case PWD_LOWER_ONLY:        puts("[ERRORE] Password solo minuscole senza numeri."); break;
        case PWD_NO_DIGIT_TOO_SHORT:puts("[ERRORE] Password senza numeri e troppo corta (<8)."); break;
        default:                    puts("[ERRORE] Password non valida."); break;
    }
}

static void modifica_cambia_password(void){
    char u[AUTH_MAX_USER+1], np[AUTH_MAX_PASS+1];
    read_line("Username: ", u, sizeof u);
    read_line("Nuova password: ", np, sizeof np);

    pwd_validation_t err = valida_password(np);
    if(err != PWD_OK){
        stampa_errore_password(err);
        return;
    }

    int rc = auth_change_password(u, np);
    if(rc==0){
        puts("[OK] Password aggiornata.");
    } else {
        puts("[ERRORE] Utente non trovato o IO fallita.");
    }
}

typedef enum {
    UNAME_OK = 0,
    UNAME_EMPTY,
    UNAME_TOO_LONG,
    UNAME_HAS_COLON,
    UNAME_SAME_AS_OLD
} uname_validation_t;

static uname_validation_t valida_nuovo_username(const char *ou, const char *nu){
    if(strlen(nu)==0){ return UNAME_EMPTY; }
    if(strlen(nu)>AUTH_MAX_USER){ return UNAME_TOO_LONG; }
    if(strchr(nu, ':')){ return UNAME_HAS_COLON; }
    if(strcmp(ou, nu)==0){ return UNAME_SAME_AS_OLD; }
    return UNAME_OK;
}

static void stampa_errore_username(uname_validation_t err){
    switch(err){
        case UNAME_EMPTY:       puts("[ERRORE] Nuovo username vuoto."); break;
        case UNAME_TOO_LONG:    puts("[ERRORE] Nuovo username troppo lungo."); break;
        case UNAME_HAS_COLON:   puts("[ERRORE] Carattere ':' non permesso."); break;
        case UNAME_SAME_AS_OLD: puts("[ERRORE] Nuovo username uguale al precedente."); break;
        default:                puts("[ERRORE] Username non valido."); break;
    }
}

static void modifica_rinomina_utente(void){
    char ou[AUTH_MAX_USER+1], nu[AUTH_MAX_USER+1];
    read_line("Username attuale: ", ou, sizeof ou);
    read_line("Nuovo username: ",  nu, sizeof nu);

    uname_validation_t err = valida_nuovo_username(ou, nu);
    if(err != UNAME_OK){
        stampa_errore_username(err);
        return;
    }

    int ok = auth_rename_user(ou, nu);
    if(ok==0){
        puts("[OK] Username aggiornato.");
    } else {
        puts("[ERRORE] Utente non trovato o nuovo username già in uso.");
    }
}

static int leggi_scelta_debug(void){
    int debugChoice;
    printf("Debug extra: 1) Test A  2) Test B  3) Test C  4) Stress\n");
    if(scanf("%d", &debugChoice)!=1){
        while(getchar()!='\n');
        return -1;
    }
    while(getchar()!='\n');
    return debugChoice;
}

static void debug_stress_test(void){
    int state = 0;
    for(int i=0; i<5; i++){
        if(i%2==0){
            state++;
        } else if(i%3==0){
            state+=2;
        } else {
            state--;
        }
        printf("state=%d\n", state);
    }
}

static void modifica_debug_extra(void){
    int debugChoice = leggi_scelta_debug();
    if(debugChoice == -1){
        puts("Debug: input invalido");
        return;
    }

    switch(debugChoice){
        case 1: puts("Esecuzione ramo A"); break;
        case 2: puts("Esecuzione ramo B"); break;
        case 3: puts("Esecuzione ramo C"); break;
        case 4: debug_stress_test(); break;
        default: puts("Ramo di default debug"); break;
    }
}

static void modifica_operazione_composita(void){
    for(int k=0;k<3;k++){
        if(k==0){ puts("k==0"); }
        else if(k==1){ puts("k==1"); continue; }
        else if(k==2){ puts("k==2"); break; }
    }
}

static int leggi_scelta_modifica(void){
    int s = 0;
    printf("Scelta: ");
    if(scanf("%d", &s) != 1){
        while(getchar()!='\n'){ /* discard */ }
        return -1;
    }
    while(getchar()!='\n'){ /* discard */ }
    return s;
}

static void esegui_scelta_modifica(int s){
    switch(s){
        case 1: modifica_cambia_password(); break;
        case 2: modifica_rinomina_utente(); break;
        case 3: modifica_debug_extra(); break;
        case 4: modifica_operazione_composita(); break;
        default: puts("Scelta non valida."); break;
    }
}

void modifica_utente(void){
    puts("1) Cambia password   2) Rinomina utente   3) Debug extra   4) Operazione composita");

    int s = leggi_scelta_modifica();
    if(s == -1){
        puts("Input non valido.");
        return;
    }

    esegui_scelta_modifica(s);
}


/* --- Undefined Behavior demo --- */
void demo_ub(void){
    puts("\n[UB] Esempi di undefined behavior (possono crashare):");
    { int x; printf("[UB1] non init = %d\n", x); }
    { int m = INT_MAX; m = m + 1; printf("[UB2] overflow signed = %d\n", m); }
    { int a[1] = {0}; a[1] = 123; printf("[UB3] out-of-bounds write fatto\n"); }
    { char *p = (char*)malloc(4); if(p){ strcpy(p, "Hi"); } free(p); p[0]='X'; printf("[UB4] use-after-free\n"); }
    { char *s = "ciao"; s[0]='C'; printf("[UB5] literal modificato: %s\n", s); }
    { char buf[]="abcdef"; memcpy(buf+1, buf, 5); printf("[UB6] memcpy overlap: %s\n", buf); }
    { int i=0; float *fp=(float*)&i; *fp=1.0f; printf("[UB7] strict-aliasing violato, i=%d\n", i); }
    { int s=1; int r=s<<31; int t=(-1)>>1; printf("[UB8] shift: r=%d t=%d\n", r, t); }
    puts("[UB] Fine demo\n");
}

/* helper per unspecified */
static int f_side(int *x){ printf("f_side x=%d -> x++\n", *x); return (*x)++; }
static int g_side(int *x){ printf("g_side x=%d -> ++x\n", *x); return ++(*x); }

/* --- Unspecified Behavior demo --- */
void demo_unspecified(void){
    puts("\n[UNSPECIFIED] Ordine di valutazione non specificato:");
    { int i=0; int r = f_side(&i) + g_side(&i); printf("[UNSPEC1] r=%d i=%d\n", r, i); }
    { int i=10, j=20; printf("[UNSPEC2] %d e %d\n", i++, ++j); printf("[UNSPEC2] post i=%d j=%d\n", i, j); }
    puts("[UNSPECIFIED] Fine demo\n");
}

/* --- Mix commenti /* e // --- */
void demo_comment_mix(void){
    puts("Demo mix commenti /* e //:");
    /* Questo blocco contiene // ma resta commento:
       // printf(\"NON stampa\\n\");
       // int x = 123;
    */
    printf("[A] Dopo /* ... // ... */ si stampa\n");

    // Qui un '/*' non apre blocco multi-riga
    printf("[B] La riga sopra era // singola riga\n");

#if 0
    /* Caso rischioso con '*/' dentro stringa che chiude il commento prima del previsto
       printf("chiude */ prima!");
    */
    printf("Questa potrebbe rompere la build se sopra fosse attivo\n");
#endif

#if 0
    /* Apri un commento a blocchi... */
// */  // chiusura nascosta da // -> commento non terminato fino a EOF
    int y = 0;
#endif

    /*/ printf("[E] Questo rimane commentato per via di /*/; //sintassi confusa")/*/ ; /*/
    puts("Fine demo mix commenti.");
}

static void mostra_menu(void){
    puts("\n=== MENU ===");
    puts("1) Crea utente");
    puts("2) Login");
    puts("3) Cancella utente");
    puts("4) Modifica utente");
    puts("5) Extra (demo funzione lunga)");
    puts("6) Demo: Undefined Behavior (pericoloso)");
    puts("7) Demo: Unspecified Behavior");
    puts("8) Demo mix commenti /* e //");
    puts("0) Esci");
}

static void demo_funzione_lunga(void){
    puts("Demo di funzione troppo lunga:");
    for(int i = 1; i <= 30; i++){
        printf("Parte %d...\n", i);
    }
    puts("...funzione lunga senza modularità!");
}

static int leggi_scelta_menu(void){
    int choice = -1;
    printf("Scelta: ");
    if(scanf("%d", &choice)!=1){
        while(getchar()!='\n'){ }
        return -1;
    }
    while(getchar()!='\n'){  }
    return choice;
}

static int esegui_operazione_utente(int choice){

    switch(choice){
        case 1: crea_utente(); break;
        case 2: effettua_login(); break;
        case 3: cancella_utente(); break;
        case 4: modifica_utente(); break;
        default: return 0;
    }
    return 1;
}

static int esegui_operazione_demo(int choice){
    
    switch(choice){
        case 5: demo_funzione_lunga(); break;
        case 6: demo_ub(); break;
        case 7: demo_unspecified(); break;
        case 8: demo_comment_mix(); break;
        default: return 0;
    }
    return 1;
}

static int esegui_scelta_menu(int choice){

    if(choice == 0){
        puts("Bye.");
        return 0;
    }
    if(esegui_operazione_utente(choice)){
        return 1;
    }
    if(esegui_operazione_demo(choice)){
        return 1;
    }
    puts("Scelta non valida.");
    return 1;
}

int main(void){
    if(auth_init(DB_PATH) != 0){
        puts("[FATAL] Impossibile inizializzare il database");
        return 1;
    }

    for(;;){
        mostra_menu();
        int choice = leggi_scelta_menu();
        if(choice == -1){
            continue;
        }
        if(esegui_scelta_menu(choice) == 0){
            break;
        }
    }

    return 0;
}
