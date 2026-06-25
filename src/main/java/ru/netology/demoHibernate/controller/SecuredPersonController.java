package ru.netology.demoHibernate.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.annotation.Secured;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import ru.netology.demoHibernate.entity.Person;
import ru.netology.demoHibernate.entity.PersonId;
import ru.netology.demoHibernate.repository.PersonRepository;

import jakarta.annotation.security.RolesAllowed;
import java.util.List;

@RestController
@RequestMapping("/api/secured/persons")
public class SecuredPersonController {

    private final PersonRepository personRepository;

    @Autowired
    public SecuredPersonController(PersonRepository personRepository) {
        this.personRepository = personRepository;
    }

    // 1. @Secured - доступ только для пользователей с ролью "READ"
    @GetMapping("/read")
    @Secured("ROLE_READ")
    public ResponseEntity<List<Person>> getPersonsForRead() {
        List<Person> persons = personRepository.findAll();
        return ResponseEntity.ok(persons);
    }

    // 2. @RolesAllowed - доступ только для пользователей с ролью "WRITE"
    @PostMapping("/write")
    @RolesAllowed("WRITE")
    public ResponseEntity<Person> createPersonForWrite(@RequestBody Person person) {
        if (personRepository.existsById(person.getId())) {
            return ResponseEntity.status(409).build();
        }
        Person savedPerson = personRepository.save(person);
        return ResponseEntity.status(201).body(savedPerson);
    }

    // 3. Pre/Post аннотации - доступ если есть хотя бы одна из ролей: WRITE или DELETE
    @DeleteMapping("/delete/{name}/{surname}/{age}")
    @PreAuthorize("hasAnyRole('WRITE', 'DELETE')")
    public ResponseEntity<Void> deletePerson(
            @PathVariable String name,
            @PathVariable String surname,
            @PathVariable int age) {

        PersonId id = new PersonId(name, surname, age);

        if (!personRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        personRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    // 4. Pre/Post аннотации - доступ только если username совпадает с текущим пользователем
    @GetMapping("/user-data")
    @PreAuthorize("#username == authentication.name")
    public ResponseEntity<String> getUserData(@RequestParam String username) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String currentUser = authentication.getName();

        return ResponseEntity.ok("Current user: " + currentUser + ", requested: " + username);
    }

    // Дополнительный метод: доступ только если пользователь имеет роль READ
    // и запрашивает свои данные (username совпадает)
    @GetMapping("/personal")
    @PreAuthorize("hasRole('READ') and #username == authentication.name")
    public ResponseEntity<String> getPersonalData(@RequestParam String username) {
        return ResponseEntity.ok("Personal data for user: " + username);
    }
}