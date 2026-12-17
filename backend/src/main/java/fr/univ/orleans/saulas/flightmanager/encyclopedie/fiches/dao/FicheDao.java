package fr.univ.orleans.saulas.flightmanager.encyclopedie.fiches.dao;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import fr.univ.orleans.saulas.flightmanager.encyclopedie.fiches.model.Fiche;

public interface FicheDao extends JpaRepository<Fiche, Long> 
{
    List<Fiche> findByPubliqueTrue();
    
    List<Fiche> findByAuteurId(Long id);
}
