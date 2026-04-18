package com.solvative.bookvault.book;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.solvative.bookvault.book.dto.BookResponse;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import com.solvative.bookvault.security.BookVaultUserDetailsService;
import com.solvative.bookvault.security.JwtAuthenticationFilter;
import com.solvative.bookvault.security.SecurityErrorHandler;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(BookController.class)
@AutoConfigureMockMvc(addFilters = false)
class BookControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private BookService bookService;

    @MockBean
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @MockBean
    private BookVaultUserDetailsService userDetailsService;

    @MockBean
    private SecurityErrorHandler securityErrorHandler;

    @Test
    void shouldReturnBookEnvelope() throws Exception {
        when(bookService.getBooks(null, null, null)).thenReturn(List.of(new BookResponse(
                UUID.fromString("11111111-1111-1111-1111-111111111111"),
                "978-1234567890",
                "Clean Code",
                "Robert C. Martin",
                "Software",
                5,
                5)));

        mockMvc.perform(get("/api/books"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].title").value("Clean Code"))
                .andExpect(jsonPath("$.error").doesNotExist())
                .andExpect(jsonPath("$.timestamp").exists());
    }
}
