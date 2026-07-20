package it.uniroma3.siw;

import it.uniroma3.siw.model.*;
import it.uniroma3.siw.model.Partita.StatoPartita;
import it.uniroma3.siw.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Carica i dati di test all'avvio dell'applicazione.
 * È IDEMPOTENTE: se il DB contiene già dati non inserisce nulla.
 */
@Component
public class DataLoader implements ApplicationRunner {

    @Autowired private UserRepository       userRepository;
    @Autowired private CredentialsRepository credentialsRepository;
    @Autowired private ArbitroRepository    arbitroRepository;
    @Autowired private SquadraRepository    squadraRepository;
    @Autowired private GiocatoreRepository  giocatoreRepository;
    @Autowired private TorneoRepository     torneoRepository;
    @Autowired private PartitaRepository    partitaRepository;
    @Autowired private PasswordEncoder      passwordEncoder;

    @Override
    public void run(ApplicationArguments args) throws Exception {
        // Esegui solo se il DB è vuoto di tornei
        if (torneoRepository.count() > 0) {
            System.out.println("[DataLoader] DB già popolato di tornei, skip.");
            return;
        }
        System.out.println("[DataLoader] Popolo il database con i dati di test...");

        // =====================================================================
        // 1. UTENTI + CREDENZIALI
        // =====================================================================
        creaUtente("Admin",  "Sistema",    "admin@siwcalcio.it",         "admin", "admin", Credentials.ADMIN_ROLE);
        creaUtente("Marco",  "Pellegrini", "marco.pellegrini@gmail.com", "marco", "user",  Credentials.DEFAULT_ROLE);
        creaUtente("Giulia", "Ferretti",   "giulia.ferretti@gmail.com",  "giulia","user",  Credentials.DEFAULT_ROLE);
        creaUtente("Luca",   "Monti",      "luca.monti@libero.it",       "luca",  "user",  Credentials.DEFAULT_ROLE);
        creaUtente("Sara",   "Conti",      "sara.conti@yahoo.it",        "sara",  "user",  Credentials.DEFAULT_ROLE);

        // =====================================================================
        // 2. ARBITRI
        // =====================================================================
        Arbitro orsato    = creaArbitro("Daniele",      "Orsato",           "ARB-001");
        Arbitro guida     = creaArbitro("Marco",        "Guida",            "ARB-002");
        Arbitro doveri    = creaArbitro("Fabrizio",     "Doveri",           "ARB-003");
        Arbitro rocchi    = creaArbitro("Gianluca",     "Rocchi",           "ARB-004");
        Arbitro valeri    = creaArbitro("Paolo",        "Valeri",           "ARB-005");
        Arbitro irrati    = creaArbitro("Massimiliano", "Irrati",           "ARB-006");
        Arbitro giacomelli= creaArbitro("Piero",        "Giacomelli",       "ARB-007");
        Arbitro banti     = creaArbitro("Luca",         "Banti",            "ARB-008");
        Arbitro lapenna   = creaArbitro("Federico",     "La Penna",         "ARB-009");
        Arbitro dimartino = creaArbitro("Antonio",      "Di Martino",       "ARB-010");

        // =====================================================================
        // 3. SQUADRE
        // =====================================================================
        Squadra juve    = creaSquadra("Juventus FC",       "Torino",    1897);
        Squadra milan   = creaSquadra("AC Milan",          "Milano",    1899);
        Squadra inter   = creaSquadra("FC Internazionale", "Milano",    1908);
        Squadra roma    = creaSquadra("AS Roma",           "Roma",      1927);
        Squadra lazio   = creaSquadra("SS Lazio",          "Roma",      1900);
        Squadra napoli  = creaSquadra("SSC Napoli",        "Napoli",    1926);
        Squadra fiorent = creaSquadra("ACF Fiorentina",    "Firenze",   1926);
        Squadra atalanta= creaSquadra("Atalanta BC",       "Bergamo",   1907);
        Squadra torino  = creaSquadra("Torino FC",         "Torino",    1906);
        Squadra udinese = creaSquadra("Udinese Calcio",    "Udine",     1896);
        Squadra bologna = creaSquadra("Bologna FC",        "Bologna",   1909);
        Squadra sassuolo= creaSquadra("US Sassuolo",       "Sassuolo",  1920);
        Squadra verona  = creaSquadra("Hellas Verona",     "Verona",    1903);
        Squadra spezia  = creaSquadra("Spezia Calcio",     "La Spezia", 1906);
        Squadra lecce   = creaSquadra("US Lecce",          "Lecce",     1908);
        Squadra sampdoria= creaSquadra("UC Sampdoria",     "Genova",    1946);
        Squadra genoa   = creaSquadra("Genoa CFC",         "Genova",    1893);
        Squadra empoli  = creaSquadra("Empoli FC",         "Empoli",    1920);
        Squadra salernitana= creaSquadra("US Salernitana", "Salerno",   1919);
        Squadra monza   = creaSquadra("AC Monza",          "Monza",     1912);

        // =====================================================================
        // 4. GIOCATORI
        // =====================================================================
        // Juventus
        creaGiocatore("Wojciech",  "Szczesny",        "1990-04-18", "Portiere",        196.0, juve);
        creaGiocatore("Leonardo",  "Bonucci",          "1987-05-01", "Difensore",       190.0, juve);
        creaGiocatore("Manuel",    "Locatelli",        "1998-01-08", "Centrocampista",  183.0, juve);
        creaGiocatore("Dusan",     "Vlahovic",         "2000-01-28", "Attaccante",      190.0, juve);
        creaGiocatore("Federico",  "Chiesa",           "1997-10-25", "Ala",             175.0, juve);

        // Milan
        creaGiocatore("Mike",      "Maignan",          "1995-07-03", "Portiere",        191.0, milan);
        creaGiocatore("Theo",      "Hernandez",        "1997-10-06", "Difensore",       184.0, milan);
        creaGiocatore("Sandro",    "Tonali",           "2000-05-08", "Centrocampista",  177.0, milan);
        creaGiocatore("Rafael",    "Leao",             "1999-06-10", "Ala",             188.0, milan);
        creaGiocatore("Olivier",   "Giroud",           "1986-09-30", "Attaccante",      192.0, milan);

        // Inter
        creaGiocatore("Andre",     "Onana",            "1996-04-02", "Portiere",        190.0, inter);
        creaGiocatore("Milan",     "Skriniar",         "1995-02-11", "Difensore",       187.0, inter);
        creaGiocatore("Nicolo",    "Barella",          "1997-02-07", "Centrocampista",  172.0, inter);
        creaGiocatore("Lautaro",   "Martinez",         "1997-08-22", "Attaccante",      174.0, inter);
        creaGiocatore("Edin",      "Dzeko",            "1986-03-17", "Attaccante",      188.0, inter);

        // Roma
        creaGiocatore("Rui",       "Patricio",         "1988-02-15", "Portiere",        190.0, roma);
        creaGiocatore("Roger",     "Ibanez",           "1998-11-23", "Difensore",       185.0, roma);
        creaGiocatore("Lorenzo",   "Pellegrini",       "1996-06-19", "Centrocampista",  180.0, roma);
        creaGiocatore("Paulo",     "Dybala",           "1993-11-15", "Trequartista",    177.0, roma);
        creaGiocatore("Tammy",     "Abraham",          "1997-10-02", "Attaccante",      187.0, roma);

        // Lazio
        creaGiocatore("Ivan",      "Provedel",         "1994-03-17", "Portiere",        193.0, lazio);
        creaGiocatore("Alessio",   "Romagnoli",        "1995-01-12", "Difensore",       186.0, lazio);
        creaGiocatore("Sergej",    "Milinkovic-Savic", "1995-02-27", "Centrocampista",  191.0, lazio);
        creaGiocatore("Ciro",      "Immobile",         "1990-02-20", "Attaccante",      185.0, lazio);
        creaGiocatore("Felipe",    "Anderson",         "1993-04-15", "Ala",             182.0, lazio);

        // Napoli
        creaGiocatore("Alex",      "Meret",            "1997-03-22", "Portiere",        190.0, napoli);
        creaGiocatore("Kim",       "Min-jae",          "1996-11-15", "Difensore",       190.0, napoli);
        creaGiocatore("Stanislav", "Lobotka",          "1994-11-25", "Centrocampista",  170.0, napoli);
        creaGiocatore("Victor",    "Osimhen",          "1998-12-29", "Attaccante",      185.0, napoli);
        creaGiocatore("Khvicha",   "Kvaratskhelia",    "2001-02-12", "Ala",             183.0, napoli);

        // Fiorentina
        creaGiocatore("Pietro",    "Terracciano",      "1990-03-08", "Portiere",        188.0, fiorent);
        creaGiocatore("Nikola",    "Milenkovic",       "1997-10-12", "Difensore",       193.0, fiorent);
        creaGiocatore("Rolando",   "Mandragora",       "1997-06-29", "Centrocampista",  182.0, fiorent);
        creaGiocatore("Luka",      "Jovic",            "1997-12-23", "Attaccante",      183.0, fiorent);
        creaGiocatore("Nicolas",   "Gonzalez",         "1998-04-06", "Ala",             181.0, fiorent);

        // Atalanta
        creaGiocatore("Juan",      "Musso",            "1994-05-06", "Portiere",        192.0, atalanta);
        creaGiocatore("Rafael",    "Toloi",            "1990-10-10", "Difensore",       184.0, atalanta);
        creaGiocatore("Teun",      "Koopmeiners",      "1998-02-28", "Centrocampista",  180.0, atalanta);
        creaGiocatore("Gianluca",  "Scamacca",         "1999-01-01", "Attaccante",      195.0, atalanta);
        creaGiocatore("Ademola",   "Lookman",          "1997-10-20", "Ala",             175.0, atalanta);

        // Torino
        creaGiocatore("Vanja",     "Milinkovic-Savic", "1997-02-20", "Portiere",        197.0, torino);
        creaGiocatore("Gleison",   "Bremer",           "1997-03-18", "Difensore",       187.0, torino);
        creaGiocatore("Sasa",      "Lukic",            "1996-08-13", "Centrocampista",  185.0, torino);
        creaGiocatore("Andrea",    "Belotti",          "1993-12-20", "Attaccante",      181.0, torino);
        creaGiocatore("Mergim",    "Vojvoda",          "1995-02-01", "Difensore",       181.0, torino);

        // Udinese
        creaGiocatore("Marco",     "Silvestri",        "1991-03-02", "Portiere",        191.0, udinese);
        creaGiocatore("Nehuen",    "Perez",            "2000-06-28", "Difensore",       183.0, udinese);
        creaGiocatore("Tolgay",    "Arslan",           "1990-08-16", "Centrocampista",  183.0, udinese);
        creaGiocatore("Gerard",    "Deulofeu",         "1994-03-13", "Ala",             170.0, udinese);
        creaGiocatore("Beto",      "Betuncal",         "1998-01-31", "Attaccante",      190.0, udinese);

        // Bologna
        creaGiocatore("Lukasz",    "Skorupski",        "1991-05-05", "Portiere",        188.0, bologna);
        creaGiocatore("Arthur",    "Theate",           "2000-05-25", "Difensore",       186.0, bologna);
        creaGiocatore("Roberto",   "Soriano",          "1991-02-08", "Centrocampista",  182.0, bologna);
        creaGiocatore("Marko",     "Arnautovic",       "1989-04-19", "Attaccante",      192.0, bologna);
        creaGiocatore("Nicolas",   "Dominguez",        "1998-06-28", "Centrocampista",  183.0, bologna);

        // Sassuolo
        creaGiocatore("Andrea",    "Consigli",         "1987-01-27", "Portiere",        192.0, sassuolo);
        creaGiocatore("Gian Marco","Ferrari",          "1992-05-15", "Difensore",       188.0, sassuolo);
        creaGiocatore("Gianluca",  "Raspadori",        "2000-02-18", "Attaccante",      168.0, sassuolo);
        creaGiocatore("Domenico",  "Berardi",          "1994-08-01", "Ala",             175.0, sassuolo);
        creaGiocatore("Hamed",     "Traore",           "2000-02-16", "Centrocampista",  178.0, sassuolo);

        // Verona
        creaGiocatore("Lorenzo",   "Montipo",          "1996-02-01", "Portiere",        190.0, verona);
        creaGiocatore("Davide",    "Faraoni",          "1991-10-25", "Difensore",       178.0, verona);
        creaGiocatore("Adrien",    "Tameze",           "1994-02-05", "Centrocampista",  183.0, verona);
        creaGiocatore("Giovanni",  "Simeone",          "1995-07-05", "Attaccante",      181.0, verona);
        creaGiocatore("Antonin",   "Barak",            "1994-12-03", "Centrocampista",  185.0, verona);

        // Spezia
        creaGiocatore("Ivan",      "Provedel",         "1994-03-17", "Portiere",        193.0, spezia);
        creaGiocatore("Kelvin",    "Amian",            "1999-08-08", "Difensore",       177.0, spezia);
        creaGiocatore("Giulio",    "Maggiore",         "1998-01-25", "Centrocampista",  183.0, spezia);
        creaGiocatore("Daniele",   "Verde",            "1996-09-18", "Ala",             167.0, spezia);
        creaGiocatore("Kevin",     "Agudelo",          "1998-01-25", "Attaccante",      178.0, spezia);

        // Lecce
        creaGiocatore("Wladimiro", "Falcone",          "1995-08-15", "Portiere",        192.0, lecce);
        creaGiocatore("Valentin",  "Gendrey",          "1999-01-31", "Difensore",       181.0, lecce);
        creaGiocatore("Morten",    "Hjulmand",         "1999-06-26", "Centrocampista",  187.0, lecce);
        creaGiocatore("Lorenzo",   "Colombo",          "2002-03-08", "Attaccante",      187.0, lecce);
        creaGiocatore("Gabriel",   "Strefezza",        "1997-05-17", "Ala",             174.0, lecce);

        // Sampdoria
        creaGiocatore("Emil",      "Audero",           "1997-01-18", "Portiere",        192.0, sampdoria);
        creaGiocatore("Alex",      "Ferrari",          "1993-07-01", "Difensore",       185.0, sampdoria);
        creaGiocatore("Tomas",     "Rincon",           "1988-01-16", "Centrocampista",  178.0, sampdoria);
        creaGiocatore("Francesco", "Caputo",           "1987-08-06", "Attaccante",      176.0, sampdoria);
        creaGiocatore("Abdelhamid","Sabiri",           "1996-11-28", "Ala",             181.0, sampdoria);

        // Genoa
        creaGiocatore("Salvatore", "Sirigu",           "1987-01-12", "Portiere",        192.0, genoa);
        creaGiocatore("Mattia",    "Bani",             "1993-09-30", "Difensore",       186.0, genoa);
        creaGiocatore("Milan",     "Badelj",           "1989-02-25", "Centrocampista",  190.0, genoa);
        creaGiocatore("Albert",    "Gudmundsson",      "1997-06-15", "Ala",             183.0, genoa);
        creaGiocatore("Kelvin",    "Yeboah",           "1999-04-01", "Attaccante",      173.0, genoa);

        // Empoli
        creaGiocatore("Guglielmo", "Vicario",          "1996-10-07", "Portiere",        194.0, empoli);
        creaGiocatore("Petar",     "Stojanovic",       "1995-10-07", "Difensore",       179.0, empoli);
        creaGiocatore("Kristjan",  "Asllani",          "2002-03-09", "Centrocampista",  181.0, empoli);
        creaGiocatore("Andrea",    "Pinamonti",        "1999-05-19", "Attaccante",      186.0, empoli);
        creaGiocatore("Filippo",   "Bandinelli",       "1996-06-27", "Centrocampista",  183.0, empoli);

        // Salernitana
        creaGiocatore("Luigi",     "Sepe",             "1991-05-08", "Portiere",        185.0, salernitana);
        creaGiocatore("Frederic",  "Veseli",           "1992-11-20", "Difensore",       179.0, salernitana);
        creaGiocatore("Ederson",   "Lourenco",         "1999-05-07", "Centrocampista",  179.0, salernitana);
        creaGiocatore("Boulaye",   "Dia",              "1996-11-16", "Attaccante",      180.0, salernitana);
        creaGiocatore("Franck",    "Ribery",           "1983-04-07", "Ala",             170.0, salernitana);

        // Monza
        creaGiocatore("Michele",   "Di Gregorio",      "1997-07-20", "Portiere",        192.0, monza);
        creaGiocatore("Pablo",     "Mari",             "1993-08-31", "Difensore",       193.0, monza);
        creaGiocatore("Luca",      "Ciurria",          "1996-04-01", "Centrocampista",  187.0, monza);
        creaGiocatore("Carlos",    "Augusto",          "1999-01-06", "Difensore",       183.0, monza);
        creaGiocatore("Christian", "Gytkjaer",         "1990-05-06", "Attaccante",      191.0, monza);

        // =====================================================================
        // 5. TORNEI
        // =====================================================================
        List<Squadra> tutte = squadraRepository.findAll();

        Torneo serieA2122 = creaTorneo("Serie A 2021/22",          2021, "Campionato 2021-22. Vince il Milan.",                    tutte);
        Torneo serieA2223 = creaTorneo("Serie A 2022/23",          2022, "Campionato 2022-23. Trionfo storico del Napoli.",        tutte);
        Torneo serieA2324 = creaTorneo("Serie A 2023/24",          2023, "Campionato 2023-24. L'Inter vince con 94 punti.",        tutte);
        Torneo coppa2122  = creaTorneo("Coppa Italia 2021/22",     2021, "Coppa Italia 2021-22. Juventus batte l'Inter.",          List.of(juve, inter, milan, fiorent));
        Torneo coppa2223  = creaTorneo("Coppa Italia 2022/23",     2022, "Coppa Italia 2022-23. Inter batte la Fiorentina 2-1.",   List.of(inter, fiorent, juve, lazio));
        Torneo coppa2324  = creaTorneo("Coppa Italia 2023/24",     2023, "Coppa Italia 2023-24. Juventus vince ai rigori.",        List.of(juve, atalanta, inter, lazio));
        Torneo super2022  = creaTorneo("Supercoppa Italiana 2022", 2022, "Inter batte il Milan 3-0 a Riad.",                       List.of(inter, milan));
        Torneo super2023  = creaTorneo("Supercoppa Italiana 2023", 2023, "Final Four a Riyadh. Inter batte il Napoli 1-0.",        List.of(inter, napoli, milan, lazio));
        Torneo super2024  = creaTorneo("Supercoppa Italiana 2024", 2024, "Final Four. L'Inter vince ancora battendo il Napoli.",   List.of(inter, napoli, milan, juve));
        Torneo trofeoRoma = creaTorneo("Trofeo Città di Roma 2023",2023, "Torneo amichevole pre-stagionale allo Stadio Olimpico.", List.of(roma, lazio, fiorent, atalanta));

        // =====================================================================
        // 6. PARTITE
        // =====================================================================
        // Serie A 2021/22
        creaPartita("2022-02-06T20:45", "San Siro, Milano",                       3,2,milan,     lazio,    serieA2122, orsato);
        creaPartita("2022-02-12T15:00", "Allianz Stadium, Torino",                2,0,juve,      verona,   serieA2122, guida);
        creaPartita("2022-02-19T18:00", "Stadio Olimpico, Roma",                  1,1,roma,      inter,    serieA2122, doveri);
        creaPartita("2022-03-06T20:45", "Stadio Maradona, Napoli",                2,1,napoli,    milan,    serieA2122, irrati);
        creaPartita("2022-03-13T20:45", "Gewiss Stadium, Bergamo",                3,1,atalanta,  empoli,   serieA2122, valeri);
        creaPartita("2022-04-09T15:00", "Stadio Olimpico, Roma",                  2,2,lazio,     roma,     serieA2122, rocchi);
        creaPartita("2022-04-24T20:45", "San Siro, Milano",                       0,2,inter,     milan,    serieA2122, giacomelli);
        creaPartita("2022-05-01T15:00", "Stadio Carlo Castellani, Empoli",        0,3,empoli,    napoli,   serieA2122, banti);
        creaPartita("2022-05-08T15:00", "Stadio Bentegodi, Verona",               1,2,verona,    bologna,  serieA2122, lapenna);
        creaPartita("2022-05-15T15:00", "Arechi, Salerno",                        0,3,salernitana,udinese, serieA2122, dimartino);

        // Serie A 2022/23
        creaPartita("2022-10-08T20:45", "Stadio Maradona, Napoli",                3,0,napoli,    torino,   serieA2223, orsato);
        creaPartita("2022-10-16T18:00", "Allianz Stadium, Torino",                3,3,juve,      bologna,  serieA2223, guida);
        creaPartita("2022-11-13T20:45", "San Siro, Milano",                       1,2,milan,     fiorent,  serieA2223, irrati);
        creaPartita("2023-01-04T20:45", "Stadio Maradona, Napoli",                5,1,napoli,    juve,     serieA2223, doveri);
        creaPartita("2023-01-22T15:00", "Gewiss Stadium, Bergamo",                0,0,atalanta,  inter,    serieA2223, valeri);
        creaPartita("2023-02-18T18:00", "San Siro, Milano",                       1,0,milan,     inter,    serieA2223, rocchi);
        creaPartita("2023-03-05T20:45", "Stadio Olimpico, Roma",                  1,1,roma,      lazio,    serieA2223, giacomelli);
        creaPartita("2023-03-18T20:45", "Stadio Friuli, Udine",                   2,3,udinese,   atalanta, serieA2223, banti);
        creaPartita("2023-04-15T15:00", "Gewiss Stadium, Bergamo",                2,0,atalanta,  fiorent,  serieA2223, lapenna);
        creaPartita("2023-04-30T20:45", "Stadio Maradona, Napoli",                1,1,napoli,    roma,     serieA2223, orsato);
        creaPartita("2023-05-06T20:45", "San Siro, Milano",                       2,0,inter,     milan,    serieA2223, guida);
        creaPartita("2023-05-27T20:45", "Allianz Stadium, Torino",                1,0,juve,      roma,     serieA2223, irrati);
        creaPartita("2023-06-04T15:00", "Stadio Olimpico, Roma",                  2,1,lazio,     verona,   serieA2223, doveri);

        // Serie A 2023/24
        creaPartita("2023-09-16T20:45", "San Siro, Milano",                       5,1,inter,     milan,    serieA2324, orsato);
        creaPartita("2023-10-07T15:00", "Allianz Stadium, Torino",                2,0,juve,      lazio,    serieA2324, guida);
        creaPartita("2023-10-21T20:45", "San Siro, Milano",                       2,2,inter,     milan,    serieA2324, doveri);
        creaPartita("2023-11-04T18:00", "Stadio Maradona, Napoli",                0,0,napoli,    milan,    serieA2324, irrati);
        creaPartita("2023-11-11T20:45", "Gewiss Stadium, Bergamo",                3,2,atalanta,  juve,     serieA2324, valeri);
        creaPartita("2023-12-17T20:45", "Stadio Olimpico, Roma",                  2,0,roma,      napoli,   serieA2324, rocchi);
        creaPartita("2024-01-06T20:45", "Stadio Maradona, Napoli",                0,2,napoli,    inter,    serieA2324, giacomelli);
        creaPartita("2024-02-11T18:00", "Gewiss Stadium, Bergamo",                3,1,atalanta,  roma,     serieA2324, lapenna);
        creaPartita("2024-02-25T20:45", "San Siro, Milano",                       4,0,inter,     roma,     serieA2324, dimartino);
        creaPartita("2024-03-10T20:45", "Allianz Stadium, Torino",                0,3,juve,      inter,    serieA2324, orsato);
        creaPartita("2024-04-14T20:45", "Stadio Olimpico, Roma",                  0,1,roma,      milan,    serieA2324, irrati);
        creaPartita("2024-05-05T20:45", "San Siro, Milano",                       5,0,inter,     torino,   serieA2324, doveri);

        // Coppe
        creaPartita("2022-04-20T20:45", "Stadio Olimpico, Roma",                  2,0,juve,      fiorent,  coppa2122, valeri);
        creaPartita("2022-04-26T20:45", "San Siro, Milano",                       3,0,inter,     milan,    coppa2122, rocchi);
        creaPartita("2022-05-11T20:45", "Stadio Olimpico, Roma",                  4,2,juve,      inter,    coppa2122, orsato);
        creaPartita("2023-04-19T20:45", "Allianz Stadium, Torino",                1,1,juve,      inter,    coppa2223, guida);
        creaPartita("2023-04-27T20:45", "Stadio Olimpico, Roma",                  1,0,lazio,     fiorent,  coppa2223, doveri);
        creaPartita("2023-05-24T21:00", "Stadio Olimpico, Roma",                  2,1,inter,     fiorent,  coppa2223, orsato);
        creaPartita("2024-04-24T20:45", "Allianz Stadium, Torino",                4,0,juve,      lazio,    coppa2324, irrati);
        creaPartita("2024-04-29T21:00", "Gewiss Stadium, Bergamo",                1,1,atalanta,  inter,    coppa2324, valeri);
        creaPartita("2024-05-15T21:00", "Stadio Olimpico, Roma",                  1,1,juve,      atalanta, coppa2324, orsato);

        // Supercoppe
        creaPartita("2023-01-18T20:00", "King Fahd Stadium, Riad",                3,0,inter,     milan,    super2022, rocchi);
        creaPartita("2024-01-19T20:00", "Al Awwal Park, Riad",                    1,0,milan,     lazio,    super2023, giacomelli);
        creaPartita("2024-01-22T20:00", "Al Awwal Park, Riad",                    0,1,napoli,    inter,    super2023, banti);
        creaPartita("2024-01-26T20:00", "Al Awwal Park, Riad",                    1,0,inter,     milan,    super2023, guida);
        creaPartita("2025-01-02T20:00", "Al Awwal Park, Riad",                    2,1,juve,      milan,    super2024, lapenna);
        creaPartita("2025-01-05T20:00", "Al Awwal Park, Riad",                    2,0,inter,     atalanta, super2024, doveri);
        creaPartita("2025-01-06T20:00", "Al Awwal Park, Riad",                    2,0,inter,     juve,     super2024, orsato);

        // Trofeo Roma
        creaPartita("2023-08-04T20:45", "Stadio Olimpico, Roma",                  2,1,roma,      fiorent,  trofeoRoma, valeri);
        creaPartita("2023-08-06T20:45", "Stadio Olimpico, Roma",                  3,0,lazio,     atalanta, trofeoRoma, dimartino);
        creaPartita("2023-08-08T20:45", "Stadio Olimpico, Roma",                  1,2,roma,      lazio,    trofeoRoma, rocchi);

        // Partite SCHEDULED
        creaPartitaScheduled("2024-05-19T18:00", "Allianz Stadium, Torino",       juve,    milan,    serieA2324, orsato);
        creaPartitaScheduled("2024-05-19T18:00", "Stadio Maradona, Napoli",       napoli,  roma,     serieA2324, guida);
        creaPartitaScheduled("2024-05-19T18:00", "Gewiss Stadium, Bergamo",       atalanta,inter,    serieA2324, doveri);

        System.out.println("[DataLoader] ✅ Completato! Inserite tutte le entità.");
    }

    // =========================================================================
    // METODI HELPER
    // =========================================================================

    private void creaUtente(String nome, String cognome, String email,
                            String username, String rawPassword, String role) {
        if (credentialsRepository.findByUsername(username).isPresent()) {
            return;
        }
        User u = new User();
        u.setName(nome);
        u.setSurname(cognome);
        u.setEmail(email);
        userRepository.save(u);

        Credentials c = new Credentials();
        c.setUsername(username);
        c.setPassword(passwordEncoder.encode(rawPassword));
        c.setRole(role);
        c.setUser(u);
        credentialsRepository.save(c);
    }

    private Arbitro creaArbitro(String nome, String cognome, String codice) {
        Arbitro a = new Arbitro();
        a.setNome(nome);
        a.setCognome(cognome);
        a.setCodiceArbitrale(codice);
        return arbitroRepository.save(a);
    }

    private Squadra creaSquadra(String nome, String citta, int anno) {
        Squadra s = new Squadra();
        s.setNome(nome);
        s.setCitta(citta);
        s.setAnnoFondazione(anno);
        return squadraRepository.save(s);
    }

    private void creaGiocatore(String nome, String cognome, String dataNascita,
                                String ruolo, double altezza, Squadra squadra) {
        Giocatore g = new Giocatore();
        g.setNome(nome);
        g.setCognome(cognome);
        g.setDataNascita(LocalDate.parse(dataNascita));
        g.setRuolo(ruolo);
        g.setAltezza(altezza);
        g.setSquadra(squadra);
        giocatoreRepository.save(g);
    }

    private Torneo creaTorneo(String nome, int anno, String descrizione, List<Squadra> squadre) {
        Torneo t = new Torneo();
        t.setNome(nome);
        t.setAnno(anno);
        t.setDescrizione(descrizione);
        t.setSquadre(squadre != null ? new java.util.HashSet<>(squadre) : null);
        return torneoRepository.save(t);
    }

    private void creaPartita(String dataOra, String luogo,
                              int goalsHome, int goalsAway,
                              Squadra home, Squadra away,
                              Torneo torneo, Arbitro arbitro) {
        Partita p = new Partita();
        p.setDataOra(LocalDateTime.parse(dataOra));
        p.setLuogo(luogo);
        p.setGoalsHome(goalsHome);
        p.setGoalsAway(goalsAway);
        p.setStato(StatoPartita.PLAYED);
        p.setTeamHome(home);
        p.setTeamAway(away);
        p.setTorneo(torneo);
        p.setArbitro(arbitro);
        partitaRepository.save(p);
    }

    private void creaPartitaScheduled(String dataOra, String luogo,
                                      Squadra home, Squadra away,
                                      Torneo torneo, Arbitro arbitro) {
        Partita p = new Partita();
        p.setDataOra(LocalDateTime.parse(dataOra));
        p.setLuogo(luogo);
        p.setStato(StatoPartita.SCHEDULED);
        p.setTeamHome(home);
        p.setTeamAway(away);
        p.setTorneo(torneo);
        p.setArbitro(arbitro);
        partitaRepository.save(p);
    }
}
