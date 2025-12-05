package com.ubb.Service;

import com.ubb.Domain.Friendship;
import com.ubb.Domain.Tuple;
import com.ubb.Domain.User;
import com.ubb.Repository.Repository;

import java.util.*;

public class FriendshipService {
    private final Repository<Long, User> userRepo;
    private final Repository<Tuple<Long, Long>, Friendship> friendshipRepo;

    public FriendshipService(Repository<Long, User> userRepo, Repository<Tuple<Long, Long>, Friendship> friendshipRepo) {
        this.userRepo = userRepo;
        this.friendshipRepo = friendshipRepo;
    }

    public Friendship addFriendship(Long userId1, Long userId2) {
        if (userRepo.findOne(userId1) == null || userRepo.findOne(userId2) == null) {
            throw new IllegalArgumentException("One or both users do not exist.");
        }
        Friendship friendship = new Friendship(userId1, userId2);
        Friendship result  = friendshipRepo.save(friendship);
        if (result != null) {
            throw new IllegalArgumentException("Friendship already exists.");
        }
        return friendship;
    }

    public Friendship removeFriendship(Long userId1, Long userId2) {
        if(userRepo.findOne(userId1) == null || userRepo.findOne(userId2) == null) {
            throw new IllegalArgumentException("One or both users do not exist.");
        }
        if( userRepo.findOne(userId1) == null || userRepo.findOne(userId2) == null) {
            throw new IllegalArgumentException("One or both users do not exist.");
        }
        Long minId = Math.min(userId1, userId2);
        Long maxId = Math.max(userId1, userId2);
        Tuple<Long, Long> friendshipId = new Tuple<>(minId, maxId);
        Friendship result = friendshipRepo.delete(friendshipId);
        if (result == null) {
            throw new IllegalArgumentException("Friendship does not exist.");
        }
        return result;
    }

    public Iterable<Friendship> getAllFriendships() {
        return friendshipRepo.findAll();
    }

    private Map<Long, List<Long>> buildAdjacencyList() {
        Map<Long, List<Long>> adjacencyList = new HashMap<>();
        for(User user : userRepo.findAll()) {
            adjacencyList.put(user.getId(), new ArrayList<>());
        }
        for(Friendship friendship : friendshipRepo.findAll()) {
            adjacencyList.get(friendship.getUserId1()).add(friendship.getUserId2());
            adjacencyList.get(friendship.getUserId2()).add(friendship.getUserId1());
        }
        return adjacencyList;
    }

    private void dfs(Long userId, Set<Long> visited, Map<Long, List<Long>> adjacencyList,List<User> component) {
        visited.add(userId);
        component.add(userRepo.findOne(userId));
        for(Long neighborId : adjacencyList.get(userId)) {
            if(!visited.contains(neighborId)) {
                dfs(neighborId, visited, adjacencyList,component);
            }
        }
    }
    public List<List<User>> findAllComunities() {
        Map<Long, List<Long>> adjacencyList = buildAdjacencyList();
        Set<Long> visited = new HashSet<>();
        List<List<User>> connectedComponents = new ArrayList<>();

        for(Long userId : adjacencyList.keySet()) {
            if(!visited.contains(userId)) {
                List<User> component = new ArrayList<>();
                dfs(userId, visited, adjacencyList,component);
                connectedComponents.add(component);
            }
        }
        return connectedComponents;
    }

    public int getNumberOfCommunities() {
        return findAllComunities().size();
    }

    //Calculam distantele cele mai scurte de la un nod de start la toate celelalte noduri folosind BFS
    private Map<Long, Integer> getShortestPathLengths(Long startUserId,Map<Long,List<Long>> adjacencyList) {
        Set<Long> visited = new HashSet<>();
        Map<Long, Integer> distances = new HashMap<>();
        Queue<Long> queue = new LinkedList<>();

        queue.add(startUserId);
        visited.add(startUserId);
        distances.put(startUserId, 0);

        while(!queue.isEmpty()) {
            Long currentUserId = queue.poll();
            int currentDistance = distances.get(currentUserId);

            for(Long neighborId : adjacencyList.get(currentUserId)) {
                if(!distances.containsKey(neighborId)) {
                    visited.add(neighborId);
                    distances.put(neighborId, currentDistance + 1);
                    queue.add(neighborId);
                }
            }
        }
        return distances;
    }


    // Cea mai lunga scurtă cale dintre oricare două noduri din comunitate
    private int getDiameterOfCommunity(List<User> community, Map<Long, List<Long>> adjacencyList) {
        if(community.size() <= 1) {
            return 0;
        }
        int diameter = 0;
        for(User user : community) {
            Map<Long, Integer> distances = getShortestPathLengths(user.getId(), adjacencyList);

            //Gasim cea mai mare distanta de la user la oricare alt user din comunitate
            for(User endUser : community) {
                Integer distance = distances.get(endUser.getId());
                if(distance != null && distance > diameter) {
                    diameter = distance;
                }

            }
        }
        return diameter;
    }

    //cea mai sociabila comunitate
    public List<User> getMostSociableCommunity() {
        Map<Long, List<Long>> adjacencyList = buildAdjacencyList();
        List<List<User>> communities = findAllComunities();

        int maxDiameter = -1;
        List<User> mostSociableCommunity = null;

        for(List<User> community : communities) {
            int diameter = getDiameterOfCommunity(community, adjacencyList);
            if(diameter > maxDiameter) {
                maxDiameter = diameter;
                mostSociableCommunity = community;
            }
        }
        return mostSociableCommunity;
    }


}
