package com.bibliotech.book.controller;

import com.bibliotech.book.entity.Branch;
import com.bibliotech.book.repository.BranchRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(BranchController.class)
class BranchControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private BranchRepository branchRepository;

    @Test
    void getBranches_returnsBranchDtos() throws Exception {
        Branch branch = new Branch();
        branch.setId(7L);
        branch.setName("Central Library");
        branch.setLocation("Downtown");
        when(branchRepository.findAll()).thenReturn(List.of(branch));

        mockMvc.perform(get("/api/books/branches"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(7))
                .andExpect(jsonPath("$[0].name").value("Central Library"))
                .andExpect(jsonPath("$[0].location").value("Downtown"));
    }

    @Test
    void getBranches_returnsEmptyArrayWhenNoBranchesExist() throws Exception {
        when(branchRepository.findAll()).thenReturn(List.of());

        mockMvc.perform(get("/api/books/branches"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$").isEmpty());
    }
}