package com.peris.prepaco.dao;

import com.peris.prepaco.model.AppUser;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UserDAO extends JpaRepository<AppUser, Long>, JpaSpecificationExecutor<AppUser> {

    AppUser findByUsername(String username);

    AppUser findByUsernameOrPhoneOrEmail(String username, String phone, String email);

    List<AppUser> findByRolesNameNot(String roleName, Sort sort);

    Page<AppUser> findByRolesName(String roleName, Pageable pageable);

    boolean existsByPhone(String phone);
}
