package com.solvative.bookvault.loan;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.solvative.bookvault.book.BookRepository;
import com.solvative.bookvault.loan.dto.BorrowLoanRequest;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class LoanIntegrationTest {

    private static final UUID AVAILABLE_BOOK_ID = UUID.fromString("11111111-1111-1111-1111-111111111111");
    private static final UUID UNAVAILABLE_BOOK_ID = UUID.fromString("22222222-2222-2222-2222-222222222222");
    private static final UUID MEMBER_ID = UUID.fromString("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa");

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private LoanRepository loanRepository;

    @Autowired
    private LoanService loanService;

    @Test
    void shouldBorrowAndReturnBookThroughApi() throws Exception {
        String librarianToken = login("librarian", "librarian123");

        MvcResult borrowResult = mockMvc.perform(post("/api/loans")
                        .header(HttpHeaders.AUTHORIZATION, bearer(librarianToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new BorrowLoanRequest(AVAILABLE_BOOK_ID, MEMBER_ID))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.status").value("ACTIVE"))
                .andReturn();

        UUID loanId = UUID.fromString(readJson(borrowResult).at("/data/id").asText());
        assertThat(bookRepository.findById(AVAILABLE_BOOK_ID).orElseThrow().getAvailableCopies()).isEqualTo(4);

        String memberToken = login("member", "member123");
        mockMvc.perform(put("/api/loans/{id}/return", loanId)
                        .header(HttpHeaders.AUTHORIZATION, bearer(memberToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("RETURNED"));

        assertThat(bookRepository.findById(AVAILABLE_BOOK_ID).orElseThrow().getAvailableCopies()).isEqualTo(5);
    }

    @Test
    void shouldRejectBorrowWhenNoCopiesAvailable() throws Exception {
        String librarianToken = login("librarian", "librarian123");

        mockMvc.perform(post("/api/loans")
                        .header(HttpHeaders.AUTHORIZATION, bearer(librarianToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new BorrowLoanRequest(UNAVAILABLE_BOOK_ID, MEMBER_ID))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error.code").value("BUSINESS_RULE_VIOLATION"))
                .andExpect(jsonPath("$.error.message").value("No copies are currently available for this book"));
    }

    @Test
    void shouldRollbackBorrowIfFailureOccursAfterCopyDecrement() {
        assertThatThrownBy(() -> loanService.borrowBook(new BorrowLoanRequest(AVAILABLE_BOOK_ID, MEMBER_ID), true))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("Simulated transactional failure");

        assertThat(bookRepository.findById(AVAILABLE_BOOK_ID).orElseThrow().getAvailableCopies()).isEqualTo(5);
        assertThat(loanRepository.findAll()).isEmpty();
    }

    private String login(String username, String password) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "username", username,
                                "password", password))))
                .andExpect(status().isOk())
                .andReturn();
        return readJson(result).at("/data/token").asText();
    }

    private JsonNode readJson(MvcResult result) throws Exception {
        return objectMapper.readTree(result.getResponse().getContentAsString());
    }

    private String bearer(String token) {
        return "Bearer " + token;
    }
}
