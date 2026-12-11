package io.github.iaunzu.strqlbuilder.apptest.dto;

import java.util.Date;

public class PersonJava7DTO extends PersonDTO {

    public PersonJava7DTO() {
        super();
    }

    private Date birthDate;

    public Date getBirthDate() {
        return birthDate;
    }

    public void setBirthDate(Date birthDate) {
        this.birthDate = birthDate;
    }
}
