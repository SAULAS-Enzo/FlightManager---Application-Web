package fr.univ.orleans.saulas.flightmanager.utilisateur.authentification.service;

import java.util.Optional;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import fr.univ.orleans.saulas.flightmanager.utilisateur.authentification.dao.UtilisateurDao;
import fr.univ.orleans.saulas.flightmanager.utilisateur.authentification.model.Utilisateur;

@Service
@Transactional(readOnly = true)
public class UtilisateurService implements UserDetailsService {

    private final UtilisateurDao dao;

    public UtilisateurService(UtilisateurDao dao) {
        this.dao = dao;
    }

    @Override
    public UserDetails loadUserByUsername(String nom) throws UsernameNotFoundException {
        Utilisateur utilisateur = dao.findByNomUtilisateur(nom)
                .orElseThrow(() -> new UsernameNotFoundException("Utilisateur introuvable."));

        return User.builder()
                .username(utilisateur.getNomUtilisateur())
                .password(utilisateur.getMotDePasse())
                .roles("USER")
                .build();
    }

    public Optional<Utilisateur> findByNomUtilisateur(String nomUtilisateur) {
        return dao.findByNomUtilisateur(nomUtilisateur);
    }

    public Optional<Utilisateur> findByAdresseMail(String adresseMail) {
        return dao.findByAdresseMail(adresseMail);
    }

    public Optional<Utilisateur> findById(Long id) {
        return dao.findById(id);
    }

    @Transactional
    public Utilisateur creerUtilisateur(String nomUtilisateur, String adresseMail, String motDePasseEncode) {
        Utilisateur utilisateur = new Utilisateur();
        utilisateur.setNomUtilisateur(nomUtilisateur);
        utilisateur.setAdresseMail(adresseMail);
        utilisateur.setMotDePasse(motDePasseEncode);
        return dao.save(utilisateur);
    }
}
