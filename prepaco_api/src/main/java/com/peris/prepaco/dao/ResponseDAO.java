package com.peris.prepaco.dao;

import com.peris.prepaco.model.Response;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ResponseDAO extends JpaRepository<Response, Long> {
}
