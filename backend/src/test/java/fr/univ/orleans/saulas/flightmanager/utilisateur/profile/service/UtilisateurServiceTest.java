package fr.univ.orleans.saulas.flightmanager.utilisateur.profile.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import fr.univ.orleans.saulas.flightmanager.utilisateur.dao.UtilisateurDao;
import fr.univ.orleans.saulas.flightmanager.utilisateur.model.Utilisateur;
import fr.univ.orleans.saulas.flightmanager.utilisateur.profile.service.impl.UtilisateurService;
import jakarta.persistence.EntityNotFoundException;

@ExtendWith(MockitoExtension.class)
class UtilisateurServiceTest {

    @Mock
    private UtilisateurDao dao;

    private IUtilisateurService service;

    @BeforeEach
    void setUp() {
        service = new UtilisateurService(dao);
    }

    @Test
    @DisplayName("getUserDetails retourne l'utilisateur lorsqu'il existe en base")
    void getUserDetails_existant_retourneUtilisateur() {
        Utilisateur utilisateur = new Utilisateur();
        ReflectionTestUtils.setField(utilisateur, "id", 7L);
        utilisateur.setNomUtilisateur("enzo");

        when(dao.findById(7L)).thenReturn(Optional.of(utilisateur));

        Utilisateur resultat = service.getUserDetails(7L);
        assertThat(resultat.getId()).isEqualTo(7L);
        assertThat(resultat.getNomUtilisateur()).isEqualTo("enzo");
    }

    @Test
    @DisplayName("getUserDetails lève IllegalArgumentException si l'id est null et EntityNotFoundException s'il est absent")
    void getUserDetails_nullOuIntrouvable_leveException() {
        assertThatThrownBy(() -> service.getUserDetails(null))
                .isInstanceOf(IllegalArgumentException.class);

        when(dao.findById(99L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.getUserDetails(99L))
                .isInstanceOf(EntityNotFoundException.class);
    }
}
