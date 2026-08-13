package com.peris.prepaco.service;

import com.peris.prepaco.dao.RoleDAO;
import com.peris.prepaco.model.AppRole;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RoleService {

    private final RoleDAO roleDAO;

    public List<AppRole> findAll() { return roleDAO.findAll(); }
    public AppRole save(AppRole role) { return roleDAO.save(role); }
    public void delete(Long id) { roleDAO.deleteById(id); }
}
