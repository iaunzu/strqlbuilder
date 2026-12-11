package io.github.iaunzu.strqlbuilder;

import static io.github.iaunzu.strqlbuilder.chunks.OrderBy.Direction.DESC;
import static io.github.iaunzu.strqlbuilder.chunks.OrderBy.by;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.nullValue;

import io.github.iaunzu.strqlbuilder.apptest.TestApplication;
import io.github.iaunzu.strqlbuilder.apptest.domain.Person;
import io.github.iaunzu.strqlbuilder.apptest.dto.Enabled;
import io.github.iaunzu.strqlbuilder.apptest.dto.PersonDTO;
import io.github.iaunzu.strqlbuilder.apptest.repositories.PersonRepository;
import io.github.iaunzu.strqlbuilder.chunks.OrderBy;
import io.github.iaunzu.strqlbuilder.pagination.PagedTypedQuery;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

// @ActiveProfiles("h2")
// @ActiveProfiles("mysql")
public class StrQLBuilderJPQLTest extends TestApplication {

    @PersistenceContext
    protected EntityManager entityManager;

    @Autowired
    private PersonRepository personRepository;

    @BeforeEach
    public void init() {
        Person fakePerson = new Person();
        // fakePerson.setId(1L);
        fakePerson.setName("Luis");
        fakePerson.setSurname("Fake Person");
        fakePerson.setAlive(false);
        personRepository.save(fakePerson);

        Person person = new Person();
        // person.setId(2L);
        person.setName("Luis");
        person.setSurname("Labiano");
        person.setAge(11);
        person.setHeight(1.20f);
        person.setBirthday(LocalDate.now());
        person.setCreationDate(LocalDateTime.now());
        person.setEnabled(true);
        person.setAlive(true);
        personRepository.save(person);
    }

    @Test
    public void personDTOResultTest() {
        JPQLQueryBuilder jpa = SQLBuilder.createJPQL()
                .select("p.id as idPerson")
                .select("p.name as name")
                .select("p.surname as \"surname\"")
                .select("p.enabled as enabled, p.alive as alive")
                .select("p.creationDate as creationDate")
                .select("p.age as age, p.height as height")
                .select("p.name as reallyLongPropertyToTestLongAliases")
                .select("p.name as \"reallyLongPropertyToTestLongAliases\"")
                .select("p.birthday")
                .select("p.name as \"parent.name\"")
                .from("Person p")
                .leftjoin("p.job j")
                .with()
                .where("p.name = :pname", "Luis")
                .andlike("p.name", ":name_pattern", "uis")
                .and("p.name IN :pnamearray", (Object) new String[] {"Luis"})
                .and("p.name IN :pnamelist", Arrays.asList("Luis"))
                .and("p.name IN (:pnamelist2)", Arrays.asList("Luis"))
                .order(OrderBy.<JPQLQueryBuilder>by("surname", DESC).and("name"));

        TypedQuery<PersonDTO> query = jpa.createQuery(entityManager, PersonDTO.class);
        query.setFirstResult(0);
        query.setMaxResults(1);
        List<PersonDTO> persons = query.getResultList();

        assertThat(persons, hasSize(1));
        PersonDTO person = persons.get(0);
        assertThat(person, is(not(nullValue())));
        assertThat(person.getIdPerson(), is(not(nullValue())));
        assertThat(person.getName(), is("Luis"));
        assertThat(person.getSurname(), is("Labiano"));
        assertThat(person.getAge(), is(11));
        assertThat(person.getHeight(), is(1.20f));
        assertThat(person.getBirthday(), is(not(nullValue())));
        assertThat(person.getCreationDate(), is(not(nullValue())));
        assertThat(person.getEnabled(), is(Enabled.ENABLED));
        assertThat(person.getAlive(), is(true));
        assertThat(person.getReallyLongPropertyToTestLongAliases(), is("Luis"));
        assertThat(person.getParent().getName(), is("Luis"));
    }

    @Test
    public void orderAliasTest() {
        JPQLQueryBuilder jpa = SQLBuilder.createJPQL()
                .select("p.name as reallyLongPropertyToTestLongAliases")
                .from("Person p")
                .order(by("reallyLongPropertyToTestLongAliases", DESC));

        TypedQuery<PersonDTO> query = jpa.createQuery(entityManager, PersonDTO.class);
        List<PersonDTO> persons = query.getResultList();

        assertThat(persons, is(not(empty())));
    }

    @Test
    public void orderAliasQuotedTest() {
        JPQLQueryBuilder jpa = SQLBuilder.createJPQL()
                .select("p.name as \"reallyLongPropertyToTestLongAliases\"")
                .from("Person p")
                .order(by("\"reallyLongPropertyToTestLongAliases\"", DESC));

        TypedQuery<PersonDTO> query = jpa.createQuery(entityManager, PersonDTO.class);
        List<PersonDTO> persons = query.getResultList();

        assertThat(persons, is(not(empty())));
    }

    @Test
    public void groupHavingTest() {
        JPQLQueryBuilder jpa = SQLBuilder.createJPQL()
                .select("p.name")
                .from("Person p")
                .leftjoin("p.job j")
                .on()
                .where("p.id > :min", 0L)
                .groupBy("p.name")
                .having("count(j.id) >= :counting", 0L);
        TypedQuery<String> query = jpa.createQuery(entityManager, String.class);
        List<String> persons = query.getResultList();
        assertThat(persons, is(not(empty())));
    }

    @Test
    public void stringResultTest() {
        JPQLQueryBuilder jpa = SQLBuilder.createJPQL()
                .select("p.name")
                .from("Person p")
                .leftjoin("p.job")
                .on()
                .where("p.id > :min", 0L);
        TypedQuery<String> query = jpa.createQuery(entityManager, String.class);
        List<String> persons = query.getResultList();
        assertThat(persons, is(not(empty())));
    }

    @Test
    public void longResultTest() {
        JPQLQueryBuilder jpa = SQLBuilder.createJPQL().select("p.id").from("Person p");
        TypedQuery<Long> query = jpa.createQuery(entityManager, Long.class);
        List<Long> persons = query.getResultList();
        assertThat(persons, is(not(empty())));
    }

    @Test
    public void subSelectTest() {
        JPQLQueryBuilder jpa = SQLBuilder.createJPQL()
                .select("p.id")
                .from("Person p")
                .where(
                        "not exists (:jpa)",
                        SQLBuilder.createJPQL()
                                .select("1")
                                .from("Job j")
                                .where("j.id = p.id")
                                .and("1 = :val", 1)
                                .and(
                                        "exists (:jpa2)",
                                        SQLBuilder.createJPQL()
                                                .select("1")
                                                .from("Person p")
                                                .where("1 = :val2", 1)));
        TypedQuery<Long> query = jpa.createQuery(entityManager, Long.class);
        List<Long> persons = query.getResultList();
        assertThat(persons, is(not(empty())));
    }

    @Test
    public void countTest() {
        JPQLQueryBuilder jpa = SQLBuilder.createJPQL().count("*").from("Person p");
        TypedQuery<Long> query = jpa.createQuery(entityManager, Long.class);
        Long persons = query.getSingleResult();
        assertThat(persons, is(2L));
    }

    @Test
    public void pagedTest() {
        JPQLQueryBuilder jpa = SQLBuilder.createJPQL().select("p.name").from("Person p");
        Pageable pageable = PageRequest.of(0, 10);
        PagedTypedQuery<String> query = jpa.createPagedQuery(entityManager, String.class, pageable);
        Page<String> persons = query.getResultList();
        assertThat(persons, is(not(nullValue())));
        assertThat(persons.getContent(), hasSize(2));
        assertThat(persons.getNumberOfElements(), is(2));
        assertThat(persons.getTotalElements(), is(2L));
    }

    @Test
    public void page0Test() {
        JPQLQueryBuilder jpa = SQLBuilder.createJPQL().select("p.surname").from("Person p");
        Pageable pageable = PageRequest.of(0, 1);
        PagedTypedQuery<String> query = jpa.createPagedQuery(entityManager, String.class, pageable);
        Page<String> persons = query.getResultList();
        assertThat(persons, is(not(nullValue())));
        assertThat(persons.getContent(), hasSize(1));
        assertThat(persons.getNumberOfElements(), is(1));
        assertThat(persons.getTotalElements(), is(2L));
        assertThat(persons.getContent().get(0), is("Fake Person"));
    }

    @Test
    public void page1Test() {
        JPQLQueryBuilder jpa = SQLBuilder.createJPQL().select("p.age").from("Person p");
        Pageable pageable = PageRequest.of(1, 1);
        PagedTypedQuery<Long> query = jpa.createPagedQuery(entityManager, Long.class, pageable);
        Page<Long> ages = query.getResultList();
        assertThat(ages, is(not(nullValue())));
        assertThat(ages.getContent(), hasSize(1));
        assertThat(ages.getNumberOfElements(), is(1));
        assertThat(ages.getTotalElements(), is(2L));
        assertThat(ages.getContent().get(0), is(11L));
    }

    @Test
    @Disabled
    public void page1DTOTest() {
        JPQLQueryBuilder jpa = SQLBuilder.createJPQL()
                .select("p.surname")
                .from("Person p")
                .order(by("id_person")); // Hibernate No se checkea si existe la propiedad
        Pageable pageable = PageRequest.of(1, 1);
        PagedTypedQuery<PersonDTO> query = jpa.createPagedQuery(entityManager, PersonDTO.class, pageable);
        Page<PersonDTO> persons = query.getResultList();
        assertThat(persons, is(not(nullValue())));
        assertThat(persons.getContent(), hasSize(1));
        assertThat(persons.getNumberOfElements(), is(1));
        assertThat(persons.getTotalElements(), is(2L));
        assertThat(persons.getContent().get(0).getSurname(), is("Labiano"));
    }
}
