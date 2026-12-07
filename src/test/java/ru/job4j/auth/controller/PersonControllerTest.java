package ru.job4j.auth.controller;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import ru.job4j.auth.domain.Person;
import ru.job4j.auth.repository.PersonRepository;
import tools.jackson.databind.ObjectMapper;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class PersonControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PersonRepository personRepository;

    @Autowired
    private ObjectMapper mapper;

    private static Person person(int id, String login, String password) {
        Person result = Person.of(login, password);
        result.setId(id);
        return result;
    }

    @Test
    void whenFindAll() throws Exception {
        Person firstPerson = person(1, "login", "password");
        Person secondPerson = person(2, "login2", "password2");
        given(this.personRepository.findAll()).willReturn(Arrays.asList(firstPerson, secondPerson));
        String content = mockMvc.perform(get("/person/"))
                .andDo(print())
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        String expect = mapper.writeValueAsString(List.of(firstPerson, secondPerson));
        assertEquals(expect, content);
    }

    @Test
    void whenFindById() throws Exception {
        Person firstPerson = person(1, "login", "password");
        given(this.personRepository.findById(firstPerson.getId()))
                .willReturn(Optional.of(firstPerson));
        String content = mockMvc.perform(get("/person/" + firstPerson.getId()))
                .andDo(print())
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        String expect = mapper.writeValueAsString(firstPerson);
        assertEquals(expect, content);
    }

    @Test
    void whenCreate() throws Exception {
        Person firstPerson = person(1, "login", "password");
        String requestBody = mapper.writeValueAsString(firstPerson);
        given(this.personRepository.save(firstPerson)).willReturn(firstPerson);

        String content = mockMvc.perform(post("/person/")
                .contentType("application/json")
                .content(requestBody))
                .andDo(print())
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        ArgumentCaptor<Person> argument = ArgumentCaptor.forClass(Person.class);
        verify(personRepository).save(argument.capture());

        assertEquals(requestBody, content);
        assertEquals(1, argument.getValue().getId());
        assertEquals("login", argument.getValue().getLogin());
        assertEquals("password", argument.getValue().getPassword());
    }

    @Test
    void whenDelete() throws Exception {
        Person firstPerson = person(1, "login", "password");
        mockMvc.perform(delete("/person/" + firstPerson.getId()))
                .andDo(print())
                .andExpect(status().isOk());
    }
}
