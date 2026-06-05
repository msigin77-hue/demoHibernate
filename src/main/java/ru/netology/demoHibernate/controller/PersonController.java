package ru.netology.demoHibernate.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.netology.demoHibernate.entity.Person;
import ru.netology.demoHibernate.entity.PersonId;
import ru.netology.demoHibernate.repository.PersonRepository;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/persons")
public class PersonController {

    private final PersonRepository personRepository;

    @Autowired
    public PersonController(PersonRepository personRepository) {
        this.personRepository = personRepository;
    }

    // ============ CRUD операции ============

    // CREATE - создание нового пользователя
    @PostMapping
    public ResponseEntity<Person> createPerson(@RequestBody Person person) {
        if (personRepository.existsById(person.getId())) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
        Person savedPerson = personRepository.save(person);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedPerson);
    }

    // READ - получение всех пользователей
    @GetMapping
    public List<Person> getAllPersons() {
        return personRepository.findAll();
    }

    // READ - получение пользователя по ID (составному ключу)
    @GetMapping("/{name}/{surname}/{age}")
    public ResponseEntity<Person> getPersonById(
            @PathVariable String name,
            @PathVariable String surname,
            @PathVariable int age) {

        PersonId id = new PersonId(name, surname, age);
        Optional<Person> person = personRepository.findById(id);

        return person.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // UPDATE - обновление пользователя
    @PutMapping("/{name}/{surname}/{age}")
    public ResponseEntity<Person> updatePerson(
            @PathVariable String name,
            @PathVariable String surname,
            @PathVariable int age,
            @RequestBody Person person) {

        PersonId id = new PersonId(name, surname, age);

        if (!personRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        person.setId(id);
        Person updatedPerson = personRepository.save(person);
        return ResponseEntity.ok(updatedPerson);
    }

    // DELETE - удаление пользователя
    @DeleteMapping("/{name}/{surname}/{age}")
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

    // ============ Методы из задания ============

    // 1. GET /api/persons/by-city?city=MOSCOW
    // Поиск по городу (city_of_living)
    @GetMapping("/by-city")
    public ResponseEntity<List<Person>> getPersonsByCity(@RequestParam String city) {
        List<Person> persons = personRepository.findByCityOfLiving(city);

        if (persons.isEmpty()) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.ok(persons);
    }

    // 2. GET /api/persons/younger-than?age=30
    // Поиск пользователей младше переданного возраста, отсортированных по возрастанию
    @GetMapping("/younger-than")
    public ResponseEntity<List<Person>> getPersonsYoungerThan(@RequestParam int age) {
        List<Person> persons = personRepository.findById_AgeLessThanOrderById_AgeAsc(age);

        if (persons.isEmpty()) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.ok(persons);
    }

    // 3. GET /api/persons/by-name-surname?name=Alexey&surname=Ivanov
    // Поиск пользователя по имени и фамилии (возвращает Optional)
    @GetMapping("/by-name-surname")
    public ResponseEntity<Person> getPersonByNameAndSurname(
            @RequestParam String name,
            @RequestParam String surname) {

        Optional<Person> person = personRepository.findById_NameAndId_Surname(name, surname);

        return person.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // ============ Дополнительные эндпоинты для демонстрации ============

    // 4. GET /api/persons/age-between?min=20&max=35
    // Поиск пользователей в диапазоне возраста
    @GetMapping("/age-between")
    public ResponseEntity<List<Person>> getPersonsByAgeBetween(
            @RequestParam int min,
            @RequestParam int max) {

        List<Person> persons = personRepository.findById_AgeBetween(min, max);

        if (persons.isEmpty()) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.ok(persons);
    }

    // 5. GET /api/persons/from-moscow-younger-than?age=35
    // Комбинированный поиск: из Москвы и младше определённого возраста
    @GetMapping("/from-moscow-younger-than")
    public ResponseEntity<List<Person>> getPersonsFromMoscowAndYoungerThan(@RequestParam int age) {
        List<Person> allFromMoscow = personRepository.findByCityOfLiving("MOSCOW");

        List<Person> filtered = allFromMoscow.stream()
                .filter(person -> person.getAge() < age)
                .toList();

        if (filtered.isEmpty()) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.ok(filtered);
    }
}