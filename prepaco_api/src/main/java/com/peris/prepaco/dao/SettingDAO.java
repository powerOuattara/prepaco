package com.peris.prepaco.dao;

import com.peris.prepaco.model.Setting;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SettingDAO extends JpaRepository<Setting, Long> {
    Optional<Setting> findByName(String name);
}
