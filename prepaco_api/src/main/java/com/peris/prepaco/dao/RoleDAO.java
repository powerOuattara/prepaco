package com.peris.prepaco.dao;

import com.peris.prepaco.model.AppRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RoleDAO extends JpaRepository<AppRole, Long> {
    AppRole findByName(String name);
}
