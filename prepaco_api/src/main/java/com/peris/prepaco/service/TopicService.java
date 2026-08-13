package com.peris.prepaco.service;

import com.peris.prepaco.dao.TopicDAO;
import com.peris.prepaco.model.Topic;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TopicService {

    private final TopicDAO topicDAO;
    private final EntityManager entityManager;

    public List<Topic> findAll() { return topicDAO.findAll(); }
    public Topic findById(Long id) { return topicDAO.findById(id).orElse(null); }
    public Topic save(Topic topic) { return topicDAO.save(topic); }

    @Transactional
    public void delete(Long id) {
        entityManager.createQuery("UPDATE Question q SET q.topic = null WHERE q.topic.id = :id")
                     .setParameter("id", id)
                     .executeUpdate();
        topicDAO.deleteById(id);
    }
}
