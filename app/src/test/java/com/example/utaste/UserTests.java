package com.example.utaste;

import static org.junit.Assert.*;

import com.example.utaste.data.InMemoryUserStore;
import com.example.utaste.model.Admin;
import com.example.utaste.model.User;

import org.junit.Before;
import org.junit.Test;

public class UserTests {

    private InMemoryUserStore store;

    @Before
    public void setup() {
        store = InMemoryUserStore.get();
        store.clearAll();          // On vide le store (important pour les tests)
        store.ensureCoreUsers();   // Recrée admin + chef
    }

    @Test
    public void testDefaultAdminExists() {
        // Récupérer l'admin dans le store
        User admin = store.find("admin@utaste.app");

        // Vérifier que l'admin existe
        assertNotNull("Admin should exist", admin);

        // Vérifier que c'est bien un Admin
        assertTrue("Admin should be instance of Admin", admin instanceof Admin);

        // Vérifier son mot de passe par défaut
        assertEquals("admin-pwd", admin.password);
    }

    @Test
    public void testDefaultChefExists() {
        // Récupérer le chef par email
        User chef = store.find("chef@utaste.app");

        // Vérifier que le chef existe
        assertNotNull("Chef should exist", chef);

        // Vérifier qu'il est bien de type Chef
        assertTrue("Chef should be instance of Chef",
                chef instanceof com.example.utaste.model.Chef);

        // Vérifier son mot de passe par défaut
        assertEquals("chef-pwd", chef.password);
    }

    @Test
    public void testAddWaiterSuccessfully() {
        // Créer un nouveau waiter
        com.example.utaste.model.Waiter w = new com.example.utaste.model.Waiter(
                "waiter1@utaste.app",
                "waiter-pwd",
                "John",
                "Doe"
        );

        // Ajouter le waiter (addUser ne retourne rien)
        store.addUser(w);

        // Vérifier que le waiter a bien été ajouté
        User found = store.find("waiter1@utaste.app");

        // Le waiter doit exister dans le store
        assertNotNull("Waiter should exist after being added", found);

        // Vérifier que le type est correct
        assertTrue("Found user should be a Waiter",
                found instanceof com.example.utaste.model.Waiter);

        // Vérifier le mot de passe
        assertEquals("waiter-pwd", found.password);
    }

    @Test(expected = IllegalStateException.class)
    public void testAddDuplicateEmailIsNotAllowed() {
        // Premier waiter ajouté normalement
        com.example.utaste.model.Waiter w1 = new com.example.utaste.model.Waiter(
                "duplicate@utaste.app",
                "pwd1",
                "Alice",
                "Smith"
        );
        store.addUser(w1);

        // Deuxième waiter avec le même email -> doit lancer une exception
        com.example.utaste.model.Waiter w2 = new com.example.utaste.model.Waiter(
                "duplicate@utaste.app",
                "pwd2",
                "Bob",
                "Johnson"
        );
        store.addUser(w2);  // <- doit lancer IllegalStateException
    }
    @Test
    public void testFindUserReturnsCorrectUser() {
        // Ajouter un nouvel utilisateur
        com.example.utaste.model.Waiter w = new com.example.utaste.model.Waiter(
                "search@utaste.app",
                "search-pwd",
                "Lara",
                "Croft"
        );
        store.addUser(w);

        // Rechercher l'utilisateur
        User found = store.find("search@utaste.app");

        // Vérifier qu'il a été trouvé
        assertNotNull("User should be found", found);

        // Vérifier qu'il s'agit du même type
        assertTrue("Found user should be a Waiter",
                found instanceof com.example.utaste.model.Waiter);

        // Vérifier les informations stockées
        assertEquals("search@utaste.app", found.email);
        assertEquals("search-pwd", found.password);
        assertEquals("Lara", found.firstName);
        assertEquals("Croft", found.lastName);
    }

    @Test
    public void testRemoveWaiterSuccessfully() {
        // Ajouter un waiter
        com.example.utaste.model.Waiter w = new com.example.utaste.model.Waiter(
                "remove@utaste.app",
                "remove-pwd",
                "Mark",
                "Stone"
        );
        store.addUser(w);

        // Vérifier qu'il existe
        assertNotNull(store.find("remove@utaste.app"));

        // Supprimer ce waiter
        store.remove("remove@utaste.app");

        // Vérifier qu'il n'existe plus
        User foundAfterRemoval = store.find("remove@utaste.app");
        assertNull("Waiter should be removed", foundAfterRemoval);
    }
    @Test(expected = IllegalStateException.class)
    public void testCannotRemoveAdmin() {
        // Tenter de supprimer l'administrateur par défaut
        store.remove("admin@utaste.app");

        // Si aucune exception est lancée, le test échoue automatiquement
    }

    @Test(expected = IllegalStateException.class)
    public void testCannotRemoveChef() {
        // Tenter de supprimer le chef par défaut
        store.remove("chef@utaste.app");

        // Si aucune exception n'est lancée, le test échoue automatiquement
    }
    @Test
    public void testRemovingNonExistingUserDoesNothing() {
        // Supprimer un email qui n'existe pas
        store.remove("unknown@utaste.app");

        // Le test réussit si aucune exception n'est lancée
        // Pour être sûr, on peut vérifier que les comptes de base existent toujours
        assertNotNull(store.find("admin@utaste.app"));
        assertNotNull(store.find("chef@utaste.app"));
    }
    @Test
    public void testAllUsersReturnsCorrectCollection() {
        // Ajouter un waiter
        com.example.utaste.model.Waiter w = new com.example.utaste.model.Waiter(
                "alltest@utaste.app",
                "testpwd",
                "Test",
                "User"
        );
        store.addUser(w);

        // Récupérer tous les utilisateurs
        java.util.Collection<User> allUsers = store.all();

        // Compter admin, chef et waiter manuellement (compatibilité Java 7)
        boolean hasAdmin = false;
        boolean hasChef = false;
        boolean hasWaiter = false;

        for (User u : allUsers) {
            if (u instanceof com.example.utaste.model.Admin) {
                hasAdmin = true;
            }
            if (u instanceof com.example.utaste.model.Chef) {
                hasChef = true;
            }
            if (u instanceof com.example.utaste.model.Waiter &&
                    "alltest@utaste.app".equals(u.email)) {
                hasWaiter = true;
            }
        }

        // Vérifier qu'on a bien les 3 utilisateurs attendus
        assertTrue("Admin should be present", hasAdmin);
        assertTrue("Chef should be present", hasChef);
        assertTrue("Waiter should be present", hasWaiter);

        // Vérifier la taille totale (2 par défaut + 1 ajouté = 3)
        assertEquals(3, allUsers.size());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testEmailEmptyThrowsError() {
        com.example.utaste.validation.UserValidator.validateEmail("");
    }
    @Test(expected = IllegalArgumentException.class)
    public void testEmailMissingAtThrowsError() {
        com.example.utaste.validation.UserValidator.validateEmail("invalidemail");
    }
    @Test
    public void testEmailValid() {
        com.example.utaste.validation.UserValidator.validateEmail("test@example.com");
    }
    @Test(expected = IllegalArgumentException.class)
    public void testPasswordEmptyThrowsError() {
        com.example.utaste.validation.UserValidator.validatePassword("");
    }
    @Test(expected = IllegalArgumentException.class)
    public void testPasswordNullThrowsError() {
        com.example.utaste.validation.UserValidator.validatePassword(null);
    }
    @Test
    public void testPasswordValid() {
        com.example.utaste.validation.UserValidator.validatePassword("mypassword");
    }
    @Test(expected = IllegalArgumentException.class)
    public void testFirstNameEmptyThrowsError() {
        com.example.utaste.validation.UserValidator.validateFirstName("");
    }
    @Test(expected = IllegalArgumentException.class)
    public void testFirstNameNullThrowsError() {
        com.example.utaste.validation.UserValidator.validateFirstName(null);
    }
    @Test
    public void testFirstNameValid() {
        com.example.utaste.validation.UserValidator.validateFirstName("Joed");
    }
    @Test(expected = IllegalArgumentException.class)
    public void testLastNameEmptyThrowsError() {
        com.example.utaste.validation.UserValidator.validateLastName("");
    }
    @Test(expected = IllegalArgumentException.class)
    public void testLastNameNullThrowsError() {
        com.example.utaste.validation.UserValidator.validateLastName(null);
    }
    @Test
    public void testLastNameValid() {
        com.example.utaste.validation.UserValidator.validateLastName("Gnansounou");
    }

}


