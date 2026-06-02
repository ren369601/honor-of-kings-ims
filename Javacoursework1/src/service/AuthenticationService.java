package service;

import model.Person;

public class AuthenticationService {
    private final GameDataManager dataManager;

    public AuthenticationService(GameDataManager dataManager) {
        this.dataManager = dataManager;
    }

    public Person login(String userId, String password) {
        Person user = dataManager.findUserById(userId);
        if (user != null && user.authenticate(password)) {
            return user;
        }
        return null;
    }
}
