package com.ubb.UI;

import com.ubb.Domain.*;
import com.ubb.Service.*;

import java.sql.SQLOutput;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class ConsoleUI {
    private final UserService userService;
    private final FriendshipService friendshipService;
    private final CardService cardService;
    private final MessageService messageService;
    private final EventService eventService;
    private final Scanner scanner;

    public ConsoleUI(UserService userService, FriendshipService friendshipService, CardService cardService, MessageService messageService, EventService eventService) {
        this.userService = userService;
        this.friendshipService = friendshipService;
        this.cardService = cardService;
        this.messageService = messageService;
        this.eventService = eventService;
        this.scanner = new Scanner(System.in);
    }

    public void run(){
        while(true){
            printMenu();
            String comand = scanner.nextLine().trim();
            try {
                switch (comand) {
                    case "1":
                        handleAddUser();
                        break;
                    case "2":
                        handleDeleteUser();
                        break;
                    case "3":
                        handleShowAllUsers();
                        break;
                    case "4":
                        handleAddFriendship();
                        break;
                    case "5":
                        handleDeleteFriendship();
                        break;
                    case "6":
                        handleShowAllFriendships();
                        break;
                    case "7":
                        handleShowNumberOfCommunities();
                        break;
                    case "8":
                        handleShowMostSociableCommunity();
                        break;
                    case "9":
                        handleSendMessage();
                        break;
                    case "10":
                        handleShowConversation();
                        break;
                    case "11":
                        handleManageCards();
                        break;
                    case "12":
                        handleManageEvents();
                        break;
                    case "0":
                        System.out.println("Iesire din aplicatie. La revedere!");
                        return;
                    default:
                        System.out.println("Optiune invalida! Te rog incearca din nou.");
                }
            }catch (Exception e){
                System.out.println("Eroare: " + e.getMessage());
            }
            System.out.println("Apasa Enter pentru a continua...");
            scanner.nextLine();
        }
    }

    private void printMenu(){
        System.out.println("\n----- Meniu DuckSocialNetwork----");
        System.out.println("1. Adauga Utilizator (Persoana/Rata)");
        System.out.println("2. Sterge Utilizator ");
        System.out.println("3. Afiseaza toti utilizatorii ");
        System.out.println("4. Adauga Prietenie ");
        System.out.println("5. Sterge Prietenie ");
        System.out.println("6. Afiseaza toate prieteniile ");
        System.out.println("7. Afiseaza numarul de comunitati ");
        System.out.println("8. Afiseaza cea mai sociabila comunitate ");
        System.out.println("9. Trimite mesaj ");
        System.out.println("10. Afiseaza conversatia dintre 2 utilizatori ");
        System.out.println("11. Gestioneaza Carduri ");
        System.out.println("12. Gestioneaza Evenimente ");
        System.out.println("0. Iesire ");
        System.out.print("Alege o optiune: ");
        System.out.println(">>>");
    }

    private void handleAddUser() {
        System.out.println("Adauga Utilizator:(P)ersoana/(D)uck ?");
        String type = scanner.nextLine().trim().toUpperCase();

        System.out.println("Username: ");
        String username = scanner.nextLine();
        System.out.println("Email: ");
        String email = scanner.nextLine();
        System.out.println("Password: ");
        String password = scanner.nextLine();

        if (type.equals("P")) {

            System.out.println("Nume: ");
            String nume = scanner.nextLine();
            System.out.println("Prenume: ");
            String prenume = scanner.nextLine();
            System.out.println("Data Nasterii (YYYY-MM-DD): ");
            LocalDate dataNasterii = LocalDate.parse(scanner.nextLine());
            System.out.println("Ocupatie: ");
            String ocupatie = scanner.nextLine();
            System.out.println("Nivel Empatie (1-10): ");
            int nivelEmpatie = Integer.parseInt(scanner.nextLine());

            userService.addPersoana(username, email, password, nume, prenume, dataNasterii, ocupatie, nivelEmpatie);
            System.out.println("Persoana adaugata cu succes!");

        } else if (type.equals("D")) {

            System.out.println("Tip Rata (FLYING, SWIMMING, FLYING_AND_SWIMMING): ");
            TipRata tipRata = TipRata.valueOf(scanner.nextLine().toUpperCase());
            System.out.println("Viteza: ");
            double viteza = Double.parseDouble(scanner.nextLine());
            System.out.println("Rezistenta: ");
            double rezistenta = Double.parseDouble(scanner.nextLine());

            userService.addDuck(username, email, password, tipRata, viteza, rezistenta);
            System.out.println("Duck adaugata cu succes");

        } else {
            System.out.println("Tip invalid! Te rog alege 'P' pentru Persoana sau 'D' pentru Duck");
        }

    }


      private void handleDeleteUser() {
          System.out.println("Introdu ID-ul utilizatorului de sters: ");
          Long id = Long.parseLong(scanner.nextLine());
          User deleted = userService.deleteUser(id);
          if(deleted == null){
              System.out.println("Utilizatorul cu ID-ul " + id + " nu exista");
          }else {
              System.out.println("Utilizator sters cu succes!");
          }
    }

    private void handleShowAllUsers() {
        System.out.println("Lista utilizatorilor: ");
        for (User user : userService.getAllUsers()) {
            System.out.println(user);
        }
    }

    private void handleAddFriendship() {
        System.out.println("Introdu ID-ul primului utilizator: ");
        Long id1 = Long.parseLong(scanner.nextLine());
        System.out.println("Introdu ID-ul celui de-al doilea utilizator: ");
        Long id2 = Long.parseLong(scanner.nextLine());
        friendshipService.addFriendship(id1, id2);
        System.out.println("Prietenie adaugata cu succes!");
    }

    private void handleDeleteFriendship() {
        System.out.println("Introdu ID-ul primului utilizator: ");
        Long id1 = Long.parseLong(scanner.nextLine());
        System.out.println("Introdu ID-ul celui de-al doilea utilizator: ");
        Long id2 = Long.parseLong(scanner.nextLine());
        friendshipService.removeFriendship(id1, id2);
        System.out.println("Prietenie stearsa cu succes!");
    }


    private void handleShowAllFriendships() {
        System.out.println("Lista prieteniilor: ");
        friendshipService.getAllFriendships().forEach(System.out::println);
    }

    private void handleShowNumberOfCommunities() {
        int numberOfCommunities = friendshipService.getNumberOfCommunities();
        System.out.println("Numarul de comunitati din retea este: " + numberOfCommunities);
    }

    private void handleShowMostSociableCommunity() {
        System.out.println("Comunitatea cea mai sociabila: ");
        List<User> community =friendshipService.getMostSociableCommunity();
        if (community == null || community.isEmpty()) {
            System.out.println("Nu exista comunitati in retea.");
        }
        else {
            community.forEach(user -> System.out.println("\t- "+ user.getUsername()));
        }
    }

    private void handleSendMessage() {
        System.out.println("Introdu ID-ul expeditorului: ");
        Long fromId = Long.parseLong(scanner.nextLine());
        System.out.println("Introdu ID-ul destinatarului: ");
        Long toId = Long.parseLong(scanner.nextLine());
        System.out.println("Introdu continutul mesajului: ");
        String content = scanner.nextLine();
        messageService.sendMessage(fromId, toId, content);
        System.out.println("Mesaj trimis cu succes!");
    }

    private void handleShowConversation(){
        System.out.println("Introdu ID-ul primului utilizator: ");
        Long fromId = Long.parseLong(scanner.nextLine());
        System.out.println("Introdu ID-ul celui de-al doilea utilizator: ");
        Long toId = Long.parseLong(scanner.nextLine());

        System.out.println("Conversatia dintre utilizatorii " + fromId + " si " + toId + ":");
        List<Message> conversation = messageService.getConversation(fromId, toId);
        if(conversation.isEmpty()){
            System.out.println("Nu exista mesaje intre acesti utilizatori.");
        }else {
            for (Message message : conversation) {
                System.out.println(message);
            }
        }
    }

    private void handleManageCards(){
        while(true){
            System.out.println("\n--- Meniu Gestionare Carduri ---");
            System.out.println("1. Adauga Card");
            System.out.println("2. Sterge Card");
            System.out.println("3. Afiseaza toate Cardurile");
            System.out.println("4. Adauga rata in card");
            System.out.println("5. Elimina rata din card");
            System.out.println("0. Revenire la meniul principal");
            System.out.print("Alege o optiune: ");
            System.out.println(">>>");

            String comand = scanner.nextLine().trim();
            try {
                switch (comand) {
                    case "1":
                        handleAddCard();
                        break;
                    case "2":
                        handleDeleteCard();
                        break;
                    case "3":
                        handleShowAllCards();
                        break;
                    case "4":
                        handleAddDuckToCard();
                        break;
                    case "5":
                        handleRemoveDuckFromCard();
                        break;
                    case "0":
                        return;
                    default:
                        System.out.println("Optiune invalida! Te rog incearca din nou.");
                    }
                } catch (Exception e) {
                System.out.println("Eroare: " + e.getMessage());
            }
            System.out.println("Apasa Enter pentru a continua...");
            scanner.nextLine();
        }
    }

    private void handleAddCard() {
        System.out.println("Introdu numele cardului: ");
        String numeCard = scanner.nextLine();
        cardService.addCard(numeCard);
        System.out.println("Card adaugat cu succes!");
    }
    private void handleDeleteCard() {
        System.out.println("Introdu ID-ul cardului de sters: ");
        Long cardId = Long.parseLong(scanner.nextLine());
        cardService.deteleCard(cardId);
        System.out.println("Card sters cu succes!");
    }

    private void handleShowAllCards() {
        System.out.println("Lista cardurilor: ");
        for(Card card : cardService.getAllCards()){
            System.out.println("\nCard: " + card.getNumeCard() + " (ID: " + card.getId() + ")");
            Tuple<Double,Double> performantaMedie = cardService.getPerformantaMedie(card.getId());
            System.out.println("Performanta medie - Viteza: " + performantaMedie.getE1()+", Rezistenta: " + performantaMedie.getE2());
            System.out.println("Ratele din card:");
            List<Duck> members = cardService.getCardMembers(card.getId());
            if(members.isEmpty()){
                System.out.println("\t(Nu exista rate in acest card)");
            }else {
                members.forEach(duck -> System.out.println("\t- " + duck.getUsername() + " (ID: " + duck.getId() + ")"));
            }
        }
    }

    private void handleAddDuckToCard() {
        System.out.println("Introdu ID-ul cardului: ");
        Long cardId = Long.parseLong(scanner.nextLine());
        System.out.println("Introdu ID-ul ratei: ");
        Long duckId = Long.parseLong(scanner.nextLine());
        cardService.addDuckToCard(cardId, duckId);
        System.out.println("Rata adaugata in card cu succes!");
    }
    private void handleRemoveDuckFromCard() {
        System.out.println("Introdu ID-ul ratei de eliminat din card: ");
        Long duckId = Long.parseLong(scanner.nextLine());
        cardService.removeDuckFromCard(duckId);
        System.out.println("Rata eliminata din card cu succes!");
    }


    private void handleManageEvents() {
        while (true) {
            System.out.println("\n--- Meniu Gestionare Evenimente ---");
            System.out.println("1. Creaza Eveniment (GENERIC/RACE)");
            System.out.println("2. Afiseaza toate Evenimentele");
            System.out.println("3. Aboneaza Utilizator la Eveniment");
            System.out.println("4. Dezaboneaza Utilizator de la Eveniment");
            System.out.println("5. Porneste Eveniment(simulare)");
            System.out.println("0. Revenire la meniul principal");
            System.out.print("Alege o optiune: ");
            System.out.println(">>>");

            String comand = scanner.nextLine().trim();
            try {
                switch (comand) {
                    case "1":
                        handleAddEvent();
                        break;
                    case "2":
                        handleListAllEvents();
                        break;
                    case "3":
                        handleRegisterUserToEvent();
                        break;
                    case "4":
                        handleUnregisterUserFromEvent();
                        break;
                    case "5":
                        handleRunRace();
                        break;
                    case "0":
                        return;
                    default:
                        System.out.println("Optiune invalida! Te rog incearca din nou.");
                }
            } catch (Exception e) {
                System.out.println("Eroare: " + e.getMessage());
            }
            System.out.println("Apasa Enter pentru a continua...");
            scanner.nextLine();
        }
    }

    private void handleAddEvent() {
        System.out.println("Tip (G- Generic / R- Race):");
        String type = scanner.nextLine().trim().toUpperCase();
        System.out.println("Nume Eveniment: ");
        String numeEvent = scanner.nextLine();
        System.out.println("Descriere Eveniment: ");
        String descriere = scanner.nextLine();
        if(type.equals("G")){
            eventService.createEvent("GENERIC",numeEvent,descriere);
            System.out.println("Eveniment generic creat cu succes!");
        }else if(type.equals("R")){
            System.out.println("Numar de balize:");
            int numarBalize = Integer.parseInt(scanner.nextLine());
            eventService.createEvent("RACE",numeEvent,descriere,numarBalize);
            System.out.println("Cursa creata cu succes!");
        }
        else{
            System.out.println("Tip invalid!");
        }
    }

    private void handleListAllEvents(){
        System.out.println("Lista evenimentelor: ");
        eventService.getAllEvents().forEach(System.out::println);
    }

    private void handleRegisterUserToEvent(){
        System.out.println("Introdu ID-ul utilizatorului: ");
        Long userId = Long.parseLong(scanner.nextLine());
        System.out.println("Introdu ID-ul evenimentului: ");
        Long eventId = Long.parseLong(scanner.nextLine());
        eventService.subscribeUserToEvent(eventId,userId);
        System.out.println("Utilizatorul a fost abonat la eveniment cu succes!");
    }

    private void handleUnregisterUserFromEvent(){
        System.out.println("Introdu ID-ul utilizatorului: ");
        Long userId = Long.parseLong(scanner.nextLine());
        System.out.println("Introdu ID-ul evenimentului: ");
        Long eventId = Long.parseLong(scanner.nextLine());
        eventService.unsubscribeUserFromEvent(eventId,userId);
        System.out.println("Utilizatorul a fost dezabonat de la eveniment cu succes!");
    }

//    private void handleRunRace(){
//        System.out.println("Introdu ID-ul cursei: ");
//        Long eventId = Long.parseLong(scanner.nextLine());
//        Event event= eventService.findEventById(eventId);
//        if(!(event instanceof RaceEvent)) {
//            System.out.println("Evenimentul cu ID-ul " + eventId + " nu este o cursa.");
//        }else {
//            RaceEvent race = (RaceEvent) event;
//
//            System.out.println("Alegeti cardul de participanti:");
//            handleShowAllCards();
//            Long cardId = Long.parseLong(scanner.nextLine());
//            List<Duck> participants = cardService.getCardMembers(cardId);
//            if (participants.isEmpty()) {
//                System.out.println("Acest card nu are membri, cursa nu poate incepe.");
//                return;
//            }
//
//            System.out.println("Introduceti distantele balizelor (separate prin spatiu):");
//            String[] distStrings = scanner.nextLine().trim().split("\\s+");
//            List<Double> buoyDistances = new ArrayList<>();
//            for (String s : distStrings) {
//                buoyDistances.add(Double.parseDouble(s));
//            }
//
//            // Rulam cursa
//            List<RaceResult> results = race.runRace(participants, buoyDistances);
//
//            // Afisam rezultatele
//            if (results.isEmpty()) {
//                System.out.println("Cursa nu a putut fi finalizata.");
//            } else {
//                System.out.println("--- Rezultate Cursa ---");
//                results.forEach(System.out::println);
//            }
//            // Trimitem notificari tuturor user care sunt abonati la cursa
//        }
//    }
    private void handleRunRace() {
        System.out.println("\n--- Start Eveniment ---");
        System.out.println("Alegeti evenimentul pe care doriti sa il porniti:");
        eventService.getAllEvents().forEach(System.out::println);

        Long eventId = readLong("ID Eveniment: ");
        Event event = eventService.findEventById(eventId);

        if (event == null) {
            System.out.println("Evenimentul nu exista!");
            return;
        }

        if (event instanceof RaceEvent) {
            handleRaceEvent((RaceEvent) event);
        } else {
            handleGenericEvent(event);
        }
    }

    private void handleGenericEvent(Event event) {
        System.out.println("Pornire eveniment generic...");
        event.start();
        System.out.println("Evenimentul a fost marcat ca inceput.");
    }

    private void handleRaceEvent(RaceEvent race) {
        System.out.println("--- Configurare Cursa 'Natatie' ---");
        System.out.println("Alegeti cârdul de participanti:");

        Iterable<Card> cards = cardService.getAllCards();
        cards.forEach(System.out::println);

        Long cardId = readLong("ID Card: ");
        List<Duck> participants = cardService.getCardMembers(cardId);
        if (participants.isEmpty()) {
            System.out.println("Acest card nu are membri, cursa nu poate incepe.");
            return;
        }

        System.out.println("Introduceti distantele balizelor (separate prin spatiu):");
        String[] distStrings = readString("Distante: ").split(" ");
        List<Double> buoyDistances = new ArrayList<>();
        for (String s : distStrings) {
            try {
                buoyDistances.add(Double.parseDouble(s));
            } catch (NumberFormatException e) {
                System.out.println("'" + s + "' nu este o distanta valida. Se ignora.");
            }
        }
        if (buoyDistances.isEmpty()) {
            System.out.println("Nu ati introdus nicio distanta valida. Anulare.");
            return;
        }

        // Rulam cursa
        List<RaceResult> results = race.runRace(participants, buoyDistances);

        if (results.isEmpty()) {
            System.out.println("Cursa nu a putut fi finalizata (posibil nu exista rate inotatoare in card).");
        } else {
            System.out.println("--- Rezultate Cursa ---");
            results.forEach(System.out::println);
        }
    }
    private int readInt(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                String line = scanner.nextLine();
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("Input invalid! Va rugam introduceti un numar intreg.");
            }
        }
    }

    private Long readLong(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                String line = scanner.nextLine();
                return Long.parseLong(line);
            } catch (NumberFormatException e) {
                System.out.println("Input invalid! Va rugam introduceti un numar.");
            }
        }
    }

    private double readDouble(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                String line = scanner.nextLine();
                return Double.parseDouble(line);
            } catch (NumberFormatException e) {
                System.out.println("Input invalid!");
            }
        }
    }

    private String readString(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine();
    }

    private LocalDate readDate(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                return LocalDate.parse(scanner.nextLine());
            } catch (DateTimeParseException e) {
                System.out.println("Format invalid! YYYY-MM-DD.");
            }
        }
    }
}
