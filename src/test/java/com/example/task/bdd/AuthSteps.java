package com.example.task.bdd;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.cucumber.java.en.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

public class AuthSteps {

    @Autowired private MockMvc mvc;
    @Autowired private ObjectMapper mapper;

    private MvcResult last;

    @When("I POST {string} with json:")
    public void i_post_with_json(String path, String body) throws Exception {
        last = mvc.perform(post(path)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andReturn();
    }

    @Given("a user exists via signup:")
    public void a_user_exists_via_signup(String body) throws Exception {
        mvc.perform(post("/api/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated());
    }

    @Then("the response status should be {int}")
    public void the_response_status_should_be(Integer code) {
        assertThat(last.getResponse().getStatus()).isEqualTo(code);
    }

    @Then("the json path {string} should exist")
    public void the_json_path_should_exist(String path) throws Exception {
        JsonNode node = mapper.readTree(last.getResponse().getContentAsString());
        String field = path.replace("$.","");
        assertThat(node.get(field)).isNotNull();
    }
}
