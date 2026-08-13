package com.peris.prepaco.service;

import com.peris.prepaco.dao.LevelDAO;
import com.peris.prepaco.model.Level;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class LevelService {

    private final LevelDAO levelDAO;
    private final EntityManager entityManager;

    public List<Level> findAll() { return levelDAO.findAll(); }
    public Level findById(Long id) { return levelDAO.findById(id).orElse(null); }
    public Level save(Level level) { return levelDAO.save(level); }

    @Transactional
    public void delete(Long id) {
        entityManager.createNativeQuery("DELETE FROM QUESTION_LEVEL WHERE LEVEL_ID = :id")
                     .setParameter("id", id)
                     .executeUpdate();
        levelDAO.deleteById(id);
    }
}
