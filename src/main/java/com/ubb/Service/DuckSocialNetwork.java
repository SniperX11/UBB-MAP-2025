package com.ubb.Service;

import com.ubb.Repository.FriendshipRepository;
import com.ubb.Domain.User;
import com.ubb.Repository.UserRepository;

import java.util.*;

/**
 * Implementarea concretă a Serviciului de Rețea.
 * Orchestrează repository-urile și implementează logica complexă
 * (parcurgerea grafurilor pentru comunități).
 */
public class DuckSocialNetwork implements NetworkService {

    private final UserRepository userRepository;
    private final FriendshipRepository friendshipRepository;

    public DuckSocialNetwork(UserRepository userRepository, FriendshipRepository friendshipRepository) {
        this.userRepository = userRepository;
        this.friendshipRepository = friendshipRepository;
    }

    @Override
    public void addUser(User user) {
        userRepository.save(user);
        System.out.println("Utilizator adaugat: " + user);
    }

    @Override
    public void removeUser(long userId) {
        if (userRepository.findById(userId).isEmpty()) {
            System.out.println("Eroare: Utilizatorul cu ID " + userId + " nu a fost gasit.");
            return;
        }
        friendshipRepository.removeAllForUser(userId);
        userRepository.deleteById(userId);
        System.out.println("Utilizator " + userId + " sters.");
    }

    @Override
    public void addFriendship(long userId1, long userId2) {
        if (userRepository.findById(userId1).isPresent() && userRepository.findById(userId2).isPresent()) {
            if(userId1 == userId2) {
                System.out.println("Eroare: Un utilizator nu poate fi prieten cu el insusi.");
                return;
            }
            friendshipRepository.add(userId1, userId2);
            System.out.println("Prietenie adaugata intre ID " + userId1 + " si ID " + userId2);
        } else {
            System.out.println("Eroare: Unul sau ambii utilizatori nu au fost gasiti.");
        }
    }

    @Override
    public void removeFriendship(long userId1, long userId2) {
        friendshipRepository.remove(userId1, userId2);
        System.out.println("Prietenie eliminata intre ID " + userId1 + " si ID " + userId2);
    }

    @Override
    public Collection<User> getAllUsers() {
        return userRepository.findAll();
    }

    @Override
    public int getNumarComunitati() {
        Set<Long> visited = new HashSet<>();
        int numarComunitati = 0;
        for (User user : userRepository.findAll()) {
            if (!visited.contains(user.getId())) {
                numarComunitati++;
                dfs(user.getId(), visited);
            }
        }
        return numarComunitati;
    }

    // DFS simplu pentru a numara
    private void dfs(long userId, Set<Long> visited) {
        visited.add(userId);
        for (long friendId : friendshipRepository.findFriendsByUserId(userId)) {
            if (!visited.contains(friendId)) {
                dfs(friendId, visited);
            }
        }
    }

    // Gaseste toate comunitatile (ca seturi de ID-uri)
    private List<Set<Long>> getComunitatiIds() {
        List<Set<Long>> comunitati = new ArrayList<>();
        Set<Long> visitedGlobal = new HashSet<>();
        for (User user : userRepository.findAll()) {
            if (!visitedGlobal.contains(user.getId())) {
                Set<Long> componentaCurenta = new HashSet<>();
                dfsPopulate(user.getId(), componentaCurenta);
                comunitati.add(componentaCurenta);
                visitedGlobal.addAll(componentaCurenta);
            }
        }
        return comunitati;
    }


    // DFS pentru a popula un set cu toti membrii unei componente
    private void dfsPopulate(long userId, Set<Long> componentaIds) {
        componentaIds.add(userId);
        for (long friendId : friendshipRepository.findFriendsByUserId(userId)) {
            if (!componentaIds.contains(friendId)) {
                dfsPopulate(friendId, componentaIds);
            }
        }
    }



    @Override
    public void afiseazaCeaMaiSociabilaComunitate() {
        List<Set<Long>> comunitatiIds = getComunitatiIds();
        Set<User> ceaMaiSociabila = null;
        int diametruMaxim = -1;

        if (comunitatiIds.isEmpty()) {
            System.out.println("Reteaua este goala.");
            return;
        }

        for (Set<Long> componentaIds : comunitatiIds) {
            int diametruComponenta = getComponentDiameter(componentaIds);
            System.out.println("Comunitate gasita (Marime: " + componentaIds.size() + ", Diametru: " + diametruComponenta + ")");

            if (diametruComponenta > diametruMaxim) {
                diametruMaxim = diametruComponenta;
                ceaMaiSociabila = new HashSet<>();
                for(long id : componentaIds) {
                    userRepository.findById(id).ifPresent(ceaMaiSociabila::add);
                }
            }
        }

        System.out.println("\n--- Rezultat Final ---");
        System.out.println("Cea mai sociabila comunitate (Diametru: " + diametruMaxim + "):");
        if(ceaMaiSociabila != null) {
            for(User u : ceaMaiSociabila) {
                System.out.println("  - " + u);
            }
        }
    }

    private int getComponentDiameter(Set<Long> componenta) {
        if (componenta.size() <= 1) return 0;
        int diametruMaxim = 0;
        for (Long startNodeId : componenta) {
            int excentricitate = getEccentricity(startNodeId, componenta);
            diametruMaxim = Math.max(diametruMaxim, excentricitate);
        }
        return diametruMaxim;
    }

    private int getEccentricity(Long startNodeId, Set<Long> componenta) {
        Queue<Long> queue = new LinkedList<>();
        Map<Long, Integer> distanta = new HashMap<>();

        queue.add(startNodeId);
        distanta.put(startNodeId, 0);
        int distantaMaxima = 0;

        while (!queue.isEmpty()) {
            Long currentId = queue.poll();
            int dist = distanta.get(currentId);
            distantaMaxima = Math.max(distantaMaxima, dist);

            for (Long vecinId : friendshipRepository.findFriendsByUserId(currentId)) {
                if (componenta.contains(vecinId) && !distanta.containsKey(vecinId)) {
                    distanta.put(vecinId, dist + 1);
                    queue.add(vecinId);
                }
            }
        }
        return distantaMaxima;
    }
}