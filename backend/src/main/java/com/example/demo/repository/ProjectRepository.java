package com.example.demo.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.demo.model.AppUser;
import com.example.demo.model.Organization;
import com.example.demo.model.Project;

public interface ProjectRepository extends JpaRepository<Project, Long> {

    // für Administratoren: alle Projekte der Organisation
    List<Project> findByOrganization(Organization organization);

    // für alle anderen: nur Projekte, in denen der Benutzer Leitung oder Mitglied ist
    @Query("""
            select distinct p from Project p left join p.members m
            where p.organization = :org
              and (p.projectManager = :user or m = :user)
            """)
    List<Project> findVisibleFor(@Param("org") Organization org,
                                 @Param("user") AppUser user);
}