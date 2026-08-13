package com.peris.prepaco.service;

import com.peris.prepaco.dao.SoldeDAO;
import com.peris.prepaco.model.Solde;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SoldeService {

    private final SoldeDAO soldeDAO;

    public Solde findByUserId(Long userId) { return soldeDAO.findByUserId(userId); }
    public Solde findByUsername(String username) { return soldeDAO.findByUserUsername(username); }
    public Solde save(Solde solde) { return soldeDAO.save(solde); }
}
