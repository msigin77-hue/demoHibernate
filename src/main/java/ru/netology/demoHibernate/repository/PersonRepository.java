package ru.netology.demoHibernate.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import ru.netology.demoHibernate.entity.Person;
import ru.netology.demoHibernate.entity.PersonId;

import java.util.List;
import java.util.Optional;

@Repository
public interface PersonRepository extends JpaRepository<Person, PersonId> {

    // 1. Поиск по городу
    List<Person> findByCityOfLiving(String city);

    // 2. Поиск по возрасту через составной ключ
    List<Person> findById_AgeLessThanOrderById_AgeAsc(int age);

    // 3. Поиск по имени и фамилии через составной ключ
    Optional<Person> findById_NameAndId_Surname(String name, String surname);

    // 4. Поиск по диапазону возраста
    List<Person> findById_AgeBetween(int minAge, int maxAge);

    // 4. Альтернативный вариант - через @Query
    @Query("SELECT p FROM Person p WHERE p.id.age BETWEEN :minAge AND :maxAge ORDER BY p.id.age ASC")
    List<Person> findPersonsByAgeBetween(@Param("minAge") int minAge, @Param("maxAge") int maxAge);
}