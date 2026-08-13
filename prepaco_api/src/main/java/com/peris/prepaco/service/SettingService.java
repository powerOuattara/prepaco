package com.peris.prepaco.service;

import com.peris.prepaco.dao.SettingDAO;
import com.peris.prepaco.model.Setting;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class SettingService {

    private final SettingDAO settingDAO;

    public List<Setting> findAll() { return settingDAO.findAll(); }
    public Optional<Setting> findByName(String name) { return settingDAO.findByName(name); }
    public Setting save(Setting setting) { return settingDAO.save(setting); }
    public void delete(Long id) { settingDAO.deleteById(id); }
}
