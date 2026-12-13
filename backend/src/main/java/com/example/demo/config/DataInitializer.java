package com.example.demo.config;

import java.util.Set;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.example.demo.model.AppUser;
import com.example.demo.model.Organization;
import com.example.demo.model.Project;
import com.example.demo.model.Role;
import com.example.demo.model.Task;
import com.example.demo.model.TaskStatus;
import com.example.demo.repository.OrganizationRepository;
import com.example.demo.repository.ProjectRepository;
import com.example.demo.repository.TaskRepository;
import com.example.demo.repository.UserRepository;

@Component
public class DataInitializer implements CommandLineRunner {

    private final OrganizationRepository orgs;
    private final UserRepository users;
    private final ProjectRepository projects;
    private final TaskRepository tasks;
    private final PasswordEncoder encoder;

    public DataInitializer(OrganizationRepository orgs, UserRepository users,
                           ProjectRepository projects, TaskRepository tasks,
                           PasswordEncoder encoder) {
        this.orgs = orgs;
        this.users = users;
        this.projects = projects;
        this.tasks = tasks;
        this.encoder = encoder;
    }

    @Override
    public void run(String... args) {
        if (users.count() > 0) {
            return; // Demo-Daten nur beim ersten Start anlegen
        }

        Organization org = orgs.save(new Organization("Muster IT GmbH"));

        users.save(new AppUser("admin", "Admin Muster",
                encoder.encode("admin123"), Role.ADMIN, org));
        AppUser anna = users.save(new AppUser("anna.berg", "Anna Berg",
                encoder.encode("anna123"), Role.PROJECT_MANAGER, org));
        AppUser karl = users.save(new AppUser("karl.roth", "Karl Roth",
                encoder.encode("karl123"), Role.EMPLOYEE, org));
        AppUser mia = users.save(new AppUser("mia.li", "Mia Li",
                encoder.encode("mia123"), Role.EMPLOYEE, org));

        Project web = new Project("Website-Relaunch", "Neuer Auftritt", org, anna);
        web.getMembers().addAll(Set.of(karl, mia));
        web = projects.save(web);

        tasks.save(new Task("Design-Entwurf", web, karl, TaskStatus.DONE));
        tasks.save(new Task("Datenmodell", web, mia, TaskStatus.IN_PROGRESS));
        tasks.save(new Task("Testplan", web, null, TaskStatus.OPEN));

        // Zweite Organisation, um die Mandantentrennung später zu testen
        Organization other = orgs.save(new Organization("Fremd AG"));
        AppUser fremd = users.save(new AppUser("fred.fremd", "Fred Fremd",
                encoder.encode("fred123"), Role.PROJECT_MANAGER, other));
        projects.save(new Project("Fremdprojekt", "nicht sichtbar", other, fremd));
    }
}