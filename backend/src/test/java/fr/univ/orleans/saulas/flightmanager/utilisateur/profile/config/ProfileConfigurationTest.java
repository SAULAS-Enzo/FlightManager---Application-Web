package fr.univ.orleans.saulas.flightmanager.utilisateur.profile.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import fr.univ.orleans.saulas.flightmanager.utilisateur.dao.UtilisateurDao;
import fr.univ.orleans.saulas.flightmanager.utilisateur.profile.service.IUtilisateurService;
import fr.univ.orleans.saulas.flightmanager.utilisateur.profile.service.impl.UtilisateurService;

class ProfileConfigurationTest {

    @Test
    @DisplayName("profileUtilisateurService instancie bien le bean UtilisateurService")
    void profileUtilisateurService_retourneInstanceService() {
        ProfileConfiguration configuration = new ProfileConfiguration();
        UtilisateurDao dao = mock(UtilisateurDao.class);

        IUtilisateurService service = configuration.profileUtilisateurService(dao);

        assertThat(service).isNotNull().isInstanceOf(UtilisateurService.class);
    }
}
