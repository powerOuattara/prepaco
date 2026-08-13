package com.peris.prepaco.dao;

import com.peris.prepaco.model.Question;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface QuestionDAO extends JpaRepository<Question, Long>, JpaSpecificationExecutor<Question> {

    List<Question> findByLevelsIdAndTopicIdAndValidated(Long levelId, Long topicId, boolean validated, Sort sort);

    int countByLevelsIdAndTopicIdAndValidated(Long levelId, Long topicId, boolean validated);
}
