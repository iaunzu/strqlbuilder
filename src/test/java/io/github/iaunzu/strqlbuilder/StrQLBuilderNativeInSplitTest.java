package io.github.iaunzu.strqlbuilder;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.nullValue;

import io.github.iaunzu.strqlbuilder.apptest.TestApplication;
import io.github.iaunzu.strqlbuilder.apptest.domain.Person;
import io.github.iaunzu.strqlbuilder.apptest.dto.PersonDTO;
import io.github.iaunzu.strqlbuilder.apptest.repositories.PersonRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

public class StrQLBuilderNativeInSplitTest extends TestApplication {

    @PersistenceContext
    protected EntityManager entityManager;

    @Autowired
    private PersonRepository personRepository;

    @BeforeEach
    public void init() {
        Person person = new Person();
        // person.setId(1L);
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
        int l = 1005;
        List<Long> ids = new ArrayList<Long>(l);
        while (l-- > 0) {
            ids.add((long) l);
        }
        NativeQueryBuilder sql = SQLBuilder.createNative()
                .select("p.id_person as idPerson")
                .from("Person p")
                .where("p.id_person in (:list) or p.id_person > 1", ids);
        TypedQuery<PersonDTO> query = sql.createQuery(entityManager, PersonDTO.class);
        List<PersonDTO> persons = query.getResultList();

        assertThat(persons, hasSize(1));
        PersonDTO person = persons.get(0);
        assertThat(person, is(not(nullValue())));
        assertThat(person.getIdPerson(), is(not(nullValue())));
    }
}
