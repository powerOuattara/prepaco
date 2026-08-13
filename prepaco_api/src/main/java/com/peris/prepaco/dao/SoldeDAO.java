package com.peris.prepaco.dao;

import com.peris.prepaco.model.Solde;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SoldeDAO extends JpaRepository<Solde, Long> {

    Solde findByUserId(Long userId);

    Solde findByUserUsername(String username);
}
