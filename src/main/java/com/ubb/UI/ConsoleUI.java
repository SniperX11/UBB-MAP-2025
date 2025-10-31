package com.ubb.UI;

import com.ubb.Domain.Duck;
import com.ubb.Domain.Persoana;
import com.ubb.Domain.TipRata;
import com.ubb.Domain.User;
import com.ubb.Service.DuckSocialNetwork;
import com.ubb.Service.NetworkService;
import com.ubb.Validator.*;

import java.util.Collection;
import java.util.Date;
import java.util.Scanner;

public class ConsoleUI {

    private final NetworkService network;
    private final Scanner scanner;

    private final Validator<String> emailValidator;
    private final Validator<String> passwordValidator;
    private final Validator<Double> positiveDoubleValidator;

    public ConsoleUI(NetworkService network) {
        this.network = network;
        this.scanner = new Scanner(System.in);

        this.emailValidator = new EmailValidator();
        this.passwordValidator = new PasswordValidator();
        this.positiveDoubleValidator = new PositiveDoubleValidator();
    }

    public void run() {
        System.out.println("Bun venit la DuckSocialNetwork");
        boolean running = true;
        while (running) {
            printMenu();
            String choice = scanner.nextLine();
            switch (choice) {
                case "1":
                    handleAddUser(); break;
                case "2":
                    handleRemoveUser(); break;
                case "3":
                    handleAddFriendship(); break;
                case "4":
                    handleRemoveFriendship(); break;
                case "5":
                    handleShowCommunityCount(); break;
                case "6":
                    handleShowMostSociable(); break;
                case "7":
                    handleListUsers(); break;
                case "0":
                    running = false;
                    break;
                default: System.out.println("Optiune invalida");
            }
        }
        System.out.println("La revedere!");
        scanner.close();
    }

    private void printMenu() {
        System.out.println("\n--- Meniu Principal ---");
        System.out.println("1. Adaugare Utilizator (Persoana / Rata)");
        System.out.println("2. Stergere Utilizator");
        System.out.println("3. Adaugare Prietenie");
        System.out.println("4. Stergere Prietenie");
        System.out.println("5. Afisare Numar Comunitati");
        System.out.println("6. Afisare Cea Mai Sociabila Comunitate (Diametru Max)");
        System.out.println("7. Listare Toti Utilizatorii (cu ID-uri)");
        System.out.println("0. Iesire");
        System.out.print("Alegeti o optiune: ");
    }

    private void handleListUsers() {
        System.out.println("--- Lista Utilizatorilor ---");
        Collection<User> users = network.getAllUsers();
        if (users.isEmpty()) {
            System.out.println("Reteaua este goala");
            return;
        }
        for (User user : users) {
            System.out.println(user);
        }
    }

    private void handleAddUser() {
        try {
            System.out.println("Ce tip de utilizator? (1 = Persoana, 2 = Rata):");
            int type = Integer.parseInt(scanner.nextLine());

            System.out.print("Username: ");
            String username = scanner.nextLine();

            System.out.print("Email: ");
            String email = scanner.nextLine();
            emailValidator.validate(email);

            System.out.print("Parola: ");
            String password = scanner.nextLine();
            passwordValidator.validate(password);

            if (type == 1) {
                System.out.print("Nume: ");
                String nume = scanner.nextLine();
                System.out.print("Prenume: ");
                String prenume = scanner.nextLine();
                System.out.print("Ocupatie: ");
                String ocupatie = scanner.nextLine();

                Persoana p = new Persoana(username, email, password, nume, prenume, new Date(), ocupatie);
                network.addUser(p);
                System.out.println("Persoana adaugata cu ID: " + p.getId());

            } else if (type == 2) {
                System.out.println("Tip Rata (1=FLYING, 2=SWIMMING, 3=FLYING_AND_SWIMMING):");
                int tipNr = Integer.parseInt(scanner.nextLine());
                TipRata tip = TipRata.SWIMMING;
                if (tipNr == 1) tip = TipRata.FLYING;
                else if (tipNr == 3) tip = TipRata.FLYING_AND_SWIMMING;

                if(tipNr < 1 || tipNr > 3) {
                    System.out.println("Tip Rata invalid");
                    return;
                }
                System.out.print("Viteza: ");
                double viteza = Double.parseDouble(scanner.nextLine());
                positiveDoubleValidator.validate(viteza);

                System.out.print("Rezistenta: ");
                double rezistenta = Double.parseDouble(scanner.nextLine());
                positiveDoubleValidator.validate(rezistenta);

                Duck d = new Duck(username, email, password, tip, viteza, rezistenta);
                network.addUser(d);
                System.out.println("Rata adaugata cu ID: " + d.getId());

            } else {
                System.out.println("Tip invalid");
            }
        } catch (NumberFormatException e) {
            System.out.println("Eroare de format: Ati introdus un numar invalid");
        } catch (ValidationException e) {
            System.out.println("Eroare de validare: " + e.getMessage());
        }
    }

    private void handleRemoveUser() {
        try {
            System.out.print("Introduceti ID-ul utilizatorului de sters: ");
            long id = Long.parseLong(scanner.nextLine());
            network.removeUser(id);
        } catch (NumberFormatException e) {
            System.out.println("Eroare: ID invalid.");
        }
    }

    private void handleAddFriendship() {
        try {
            System.out.print("Introduceti ID-ul primului utilizator: ");
            long id1 = Long.parseLong(scanner.nextLine());
            System.out.print("Introduceti ID-ul celui de-al doilea utilizator: ");
            long id2 = Long.parseLong(scanner.nextLine());
            network.addFriendship(id1, id2);
        } catch (NumberFormatException e) {
            System.out.println("Eroare: ID invalid.");
        }
    }

    private void handleRemoveFriendship() {
        try {
            System.out.print("Introduceti ID-ul primului utilizator: ");
            long id1 = Long.parseLong(scanner.nextLine());
            System.out.print("Introduceti ID-ul celui de-al doilea utilizator: ");
            long id2 = Long.parseLong(scanner.nextLine());
            network.removeFriendship(id1, id2);
        } catch (NumberFormatException e) {
            System.out.println("Eroare: ID invalid.");
        }
    }

    private void handleShowCommunityCount() {
        int count = network.getNumarComunitati();
        System.out.println("Numarul total de comunitati in retea este: " + count);
    }

    private void handleShowMostSociable() {
        network.afiseazaCeaMaiSociabilaComunitate();
    }
}