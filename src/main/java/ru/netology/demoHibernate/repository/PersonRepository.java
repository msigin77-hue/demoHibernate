package ru.netology.demoHibernate.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import org.springframework.stereotype.Repository;
import ru.netology.demoHibernate.entity.Person;

import java.util.List;
import java.util.stream.Collectors;

@Repository
public class PersonRepository {

    @PersistenceContext
    private EntityManager entityManager;

    public List<Person> getPersonsByCity(String city) {
        // Получаем всех пользователей из базы данных через Hibernate (EntityManager)
        TypedQuery<Person> query = entityManager.createQuery("SELECT p FROM Person p", Person.class);
        List<Person> allPersons = query.getResultList();

        // Фильтруем пользователей по городу в коде
        return allPersons.stream()
                .filter(person -> person.getCityOfLiving() != null && person.getCityOfLiving().equals(city))
                .collect(Collectors.toList());
    }
}