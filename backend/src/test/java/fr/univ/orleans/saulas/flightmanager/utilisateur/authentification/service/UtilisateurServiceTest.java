package fr.univ.orleans.saulas.flightmanager.utilisateur.authentification.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.test.util.ReflectionTestUtils;

import fr.univ.orleans.saulas.flightmanager.utilisateur.authentification.dao.UtilisateurDao;
import fr.univ.orleans.saulas.flightmanager.utilisateur.authentification.model.Utilisateur;

@ExtendWith(MockitoExtension.class)
class UtilisateurServiceTest {

    @Mock
    private UtilisateurDao utilisateurDao;

    @InjectMocks
    private UtilisateurService utilisateurService;

    private Utilisateur utilisateur;

    @BeforeEach
    void setUp() {
        utilisateur = new Utilisateur();
        ReflectionTestUtils.setField(utilisateur, "id", 7L);
        utilisateur.setNomUtilisateur("enzo");
        utilisateur.setAdresseMail("enzo@ivao.fr");
        utilisateur.setMotDePasse("$2a$10$encodedPasswordHash");
    }

    @Test
    @DisplayName("loadUserByUsername retourne un UserDetails avec le rôle ROLE_USER lorsque l'utilisateur existe")
    void loadUserByUsername_utilisateurExistant_retourneUserDetails() {
        when(utilisateurDao.findByNomUtilisateur("enzo")).thenReturn(Optional.of(utilisateur));

        UserDetails details = utilisateurService.loadUserByUsername("enzo");

        assertEquals("enzo", details.getUsername());
        assertEquals("$2a$10$encodedPasswordHash", details.getPassword());
        assertTrue(details.getAuthorities().stream()
                .anyMatch(authority -> "ROLE_USER".equals(authority.getAuthority())));
        verify(utilisateurDao).findByNomUtilisateur("enzo");
    }

    @Test
    @DisplayName("loadUserByUsername lève UsernameNotFoundException si l'utilisateur est introuvable")
    void loadUserByUsername_utilisateurInexistant_leveException() {
        when(utilisateurDao.findByNomUtilisateur("inconnu")).thenReturn(Optional.empty());

        UsernameNotFoundException exception = assertThrows(
                UsernameNotFoundException.class,
                () -> utilisateurService.loadUserByUsername("inconnu"));

        assertEquals("Utilisateur introuvable.", exception.getMessage());
    }

    @Test
    @DisplayName("findByNomUtilisateur délègue la recherche au DAO")
    void findByNomUtilisateur_retourneOptionalAttendu() {
        when(utilisateurDao.findByNomUtilisateur("enzo")).thenReturn(Optional.of(utilisateur));
        when(utilisateurDao.findByNomUtilisateur("absent")).thenReturn(Optional.empty());

        assertTrue(utilisateurService.findByNomUtilisateur("enzo").isPresent());
        assertTrue(utilisateurService.findByNomUtilisateur("absent").isEmpty());
    }

    @Test
    @DisplayName("findByAdresseMail délègue la recherche au DAO")
    void findByAdresseMail_retourneOptionalAttendu() {
        when(utilisateurDao.findByAdresseMail("enzo@ivao.fr")).thenReturn(Optional.of(utilisateur));
        when(utilisateurDao.findByAdresseMail("absent@ivao.fr")).thenReturn(Optional.empty());

        assertTrue(utilisateurService.findByAdresseMail("enzo@ivao.fr").isPresent());
        assertTrue(utilisateurService.findByAdresseMail("absent@ivao.fr").isEmpty());
    }

    @Test
    @DisplayName("findById délègue la recherche au DAO")
    void findById_retourneOptionalAttendu() {
        when(utilisateurDao.findById(7L)).thenReturn(Optional.of(utilisateur));
        when(utilisateurDao.findById(99L)).thenReturn(Optional.empty());

        assertTrue(utilisateurService.findById(7L).isPresent());
        assertTrue(utilisateurService.findById(99L).isEmpty());
    }

    @Test
    @DisplayName("creerUtilisateur hydrate tous les attributs et persiste l'entité via le DAO")
    void creerUtilisateur_instancieEtSauvegardeUtilisateur() {
        when(utilisateurDao.save(any(Utilisateur.class))).thenAnswer(invocation -> {
            Utilisateur argument = invocation.getArgument(0);
            ReflectionTestUtils.setField(argument, "id", 42L);
            return argument;
        });

        Utilisateur cree = utilisateurService.creerUtilisateur(
                "nouveauPilote",
                "pilote@ivao.fr",
                "$2a$10$hashSecurise");

        ArgumentCaptor<Utilisateur> captor = ArgumentCaptor.forClass(Utilisateur.class);
        verify(utilisateurDao).save(captor.capture());

        Utilisateur sauvegarde = captor.getValue();
        assertEquals("nouveauPilote", sauvegarde.getNomUtilisateur());
        assertEquals("pilote@ivao.fr", sauvegarde.getAdresseMail());
        assertEquals("$2a$10$hashSecurise", sauvegarde.getMotDePasse());
        assertEquals(42L, cree.getId());
    }
}
