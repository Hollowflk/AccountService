package ru.skillbox.socialnetwork.account.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import ru.skillbox.socialnetwork.account.configuration.SecurityConfig;
import ru.skillbox.socialnetwork.account.dto.AccountByFilterDto;
import ru.skillbox.socialnetwork.account.dto.AccountDto;
import ru.skillbox.socialnetwork.account.dto.AccountSearchDto;
import ru.skillbox.socialnetwork.account.entryPoints.JwtAuthenticationEntryPoint;
import ru.skillbox.socialnetwork.account.mapper.AccountMapper;
import ru.skillbox.socialnetwork.account.request.AccountUpdateRequest;
import ru.skillbox.socialnetwork.account.security.JwtService;
import ru.skillbox.socialnetwork.account.service.impl.AccountService;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AccountController.class)
@AutoConfigureMockMvc
@Import({SecurityConfig.class, JwtAuthenticationEntryPoint.class})
@WithMockUser(username = "test")
class AccountControllerTest {

    @Autowired
    private MockMvc mockMvc;

    private ObjectMapper objectMapper = new ObjectMapper().registerModule(new JavaTimeModule());

    @MockitoBean
    private AccountService accountService;

    @MockitoBean
    private AccountMapper accountMapper;

    @MockitoBean
    private JwtService jwtService;

    @Test
    @DisplayName("Возвращает текущего пользователя.")
    void getMe() throws Exception {
        UUID userId = UUID.randomUUID();
        LocalDateTime createdDate = LocalDateTime.now();
        AccountDto expectedDto = createAccount(userId, "test@mail.ru", createdDate);
        when(accountService.getAccount(any())).thenReturn(expectedDto);

        var auth = new UsernamePasswordAuthenticationToken(userId, null, Collections.emptyList());

        mockMvc.perform(get("/api/v1/account/me")
                        .with(authentication(auth))
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(userId.toString()))
                .andExpect(jsonPath("$.email").value("test@mail.ru"));
    }

    @Test
    @DisplayName("Обновляет текущего пользователя.")
    void updateMe() throws Exception {
        UUID userId = UUID.randomUUID();
        LocalDateTime createdDate = LocalDateTime.now();
        AccountDto dto = createAccount(userId, "test@mail.ru", createdDate);
        AccountDto expectedDto = createAccount(dto.getId(), dto.getEmail(), dto.getCreatedOn());
        expectedDto.setFirstName("updateName");

        when(accountService.update(any(), any(AccountUpdateRequest.class))).thenReturn(expectedDto);
        var auth = new UsernamePasswordAuthenticationToken(userId, null, Collections.emptyList());

        mockMvc.perform(put("/api/v1/account/me")
                        .with(authentication(auth))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("updateName"));
    }

    @Test
    @DisplayName("Удаляет текущего пользователя.")
    void deleteMe() throws Exception {
        UUID userId = UUID.randomUUID();
        var auth = new UsernamePasswordAuthenticationToken(userId, null, Collections.emptyList());

        mockMvc.perform(delete("/api/v1/account/me")
                        .with(authentication(auth)))
                .andExpect(status().isOk());

        verify(accountService, times(1)).delete(userId);
    }

//    @Test
//    @DisplayName("Создание аккаунта")
//    void createAccount() throws Exception {
//        UUID userId = UUID.randomUUID();
//        LocalDateTime createdDate = LocalDateTime.now();
//        UserRegisteredEvent registeredEvent = new UserRegisteredEvent(
//                userId, "test@mail.com", "testFirstName", "testLastName", createdDate
//        );
//
//        AccountDto expectedDto = createAccount(userId, "test@mail.com", createdDate);
//
//        when(accountService.createAccount(any(UserRegisteredEvent.class))).thenReturn(expectedDto);
//        mockMvc.perform(post("/api/v1/account")
//                        .contentType(MediaType.APPLICATION_JSON)
//                        .content(objectMapper.writeValueAsString(registeredEvent))
//                        .with(csrf()))
//                .andExpect(status().isOk())
//                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
//                .andExpect(jsonPath("$.id").value(userId.toString()))
//                .andExpect(jsonPath("$.email").value("test@mail.com"))
//                .andExpect(jsonPath("$.firstName").value("testFirstName"))
//                .andExpect(jsonPath("$.lastName").value("testLastName"));
//    }

    @Test
    @DisplayName("Возвращает все аккаунты")
    void getAccount() throws Exception {
        Pageable pageable = PageRequest.of(0, 10);

        AccountDto accountDto = createAccount(UUID.randomUUID(), "some1@mail.ru", LocalDateTime.now());
        AccountDto accountDto2 = createAccount(UUID.randomUUID(), "some2@mail.ru", LocalDateTime.now());
        AccountDto accountDto3 = createAccount(UUID.randomUUID(), "some3@mail.ru", LocalDateTime.now());

        List<AccountDto> accountDtos = List.of(accountDto, accountDto2, accountDto3);
        Page<AccountDto> page = new PageImpl<>(accountDtos, pageable, accountDtos.size());

        when(accountService.findAll(any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/api/v1/account")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(3))
                .andExpect(jsonPath("$.content[0].email").value("some1@mail.ru"))
                .andExpect(jsonPath("$.content[1].email").value("some2@mail.ru"));
    }

    @Test
    @DisplayName("Поиск по фильтру")
    void searchByFilter() throws Exception {
        UUID userId = UUID.randomUUID();
        AccountSearchDto searchDto = createAccountSearch(userId);

        AccountByFilterDto byFilterDto = new AccountByFilterDto(searchDto, 10, 0);
        Pageable pageable = PageRequest.of(0, 10);
        AccountDto dto = createAccount(userId, "test@mail.ru", LocalDateTime.now());
        List<AccountDto> accountDtos = List.of(dto);
        Page<AccountDto> page = new PageImpl<>(accountDtos, pageable, accountDtos.size());

        when(accountService.findByFilter(any(AccountByFilterDto.class))).thenReturn(page);

        mockMvc.perform(post("/api/v1/account/searchByFilter")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(byFilterDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].id").value(userId.toString()))
                .andExpect(jsonPath("$.content[0].email").value("test@mail.ru"));

        verify(accountService, times(1)).findByFilter(any(AccountByFilterDto.class));
    }

    @Test
    @DisplayName("Возвращает пользователя по id")
    void getAccountById() throws Exception {
        UUID userId = UUID.randomUUID();
        LocalDateTime created = LocalDateTime.now();
        AccountDto dto = createAccount(userId, "test@mail.ru", created);

        when(accountService.getAccount(userId)).thenReturn(dto);

        mockMvc.perform(get("/api/v1/account/{id}", userId)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(userId.toString()))
                .andExpect(jsonPath("$.email").value("test@mail.ru"));

        verify(accountService, times(1)).getAccount(userId);
    }

    @Test
    @DisplayName("Поиск по accountSearchDto")
    void search() throws Exception {
        UUID userId = UUID.randomUUID();
        Pageable pageable = PageRequest.of(0, 10);
        AccountDto dto = createAccount(userId, "test@mail.ru", LocalDateTime.now());
        List<AccountDto> accountDtos = List.of(dto);
        Page<AccountDto> page = new PageImpl<>(accountDtos, pageable, accountDtos.size());

        when(accountService.search(any(AccountSearchDto.class), any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/api/v1/account/search")
                        .param("ids", userId.toString())
                        .param("author", "testAuthor")
                        .param("firstName", "testName")
                        .param("lastName", "testLastName")
                        .param("city", "tesCity")
                        .param("country", "testCountry")
                        .param("isBlocked", "false")
                        .param("isDeleted", "false")
                        .param("ageTo", "20")
                        .param("ageFrom", "40")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].id").value(userId.toString()));

        ArgumentCaptor<AccountSearchDto> dtoCaptor = ArgumentCaptor.forClass(AccountSearchDto.class);
        verify(accountService).search(dtoCaptor.capture(), any(Pageable.class));

        AccountSearchDto capturedDto = dtoCaptor.getValue();
        assertEquals(List.of(userId), capturedDto.getIds());
        assertEquals("testAuthor", capturedDto.getAuthor());
        assertEquals("testName", capturedDto.getFirstName());
        assertEquals("testLastName", capturedDto.getLastName());
        assertEquals("tesCity", capturedDto.getCity());
        assertEquals("testCountry", capturedDto.getCountry());
        assertFalse(capturedDto.isBlocked());
        assertFalse(capturedDto.isDeleted());
        assertEquals(20, capturedDto.getAgeTo());
        assertEquals(40, capturedDto.getAgeFrom());
    }

    @Test
    @DisplayName("Поиск по ids")
    void find() throws Exception {
        UUID userId1 = UUID.randomUUID();
        UUID userId2 = UUID.randomUUID();
        List<String> ids = List.of(userId1.toString(), userId2.toString());

        AccountDto user1 = createAccount(userId1, "test1@mail.ru", LocalDateTime.now());
        AccountDto user2 = createAccount(userId2, "test2@mail.ru", LocalDateTime.now());
        List<AccountDto> expectedDto = List.of(user1, user2);

        when(accountService.find(anyList())).thenReturn(expectedDto);

        mockMvc.perform(post("/api/v1/account/find")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(ids)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$.[0].id").value(userId1.toString()))
                .andExpect(jsonPath("$.[1].id").value(userId2.toString()))
                .andExpect(jsonPath("$.[0].email").value("test1@mail.ru"))
                .andExpect(jsonPath("$.[1].email").value("test2@mail.ru"));

        verify(accountService, times(1)).find(anyList());
    }

    @Test
    @DisplayName("Получение аккаунтов по ids")
    void getAccountsIds() throws Exception {
        UUID userId1 = UUID.randomUUID();
        UUID userId2 = UUID.randomUUID();
        List<String> expectedIds = List.of(userId1.toString(), userId2.toString());

        Pageable pageable = PageRequest.of(0, 10);
        AccountDto user1 = createAccount(userId1, "test@mail.ru", LocalDateTime.now());
        AccountDto user2 = createAccount(userId2, "test@mail.ru", LocalDateTime.now());
        List<AccountDto> accountDtos = List.of(user1, user2);
        Page<AccountDto> page = new PageImpl<>(accountDtos, pageable, accountDtos.size());

        when(accountService.findAccountsByIds(anyList(), any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/api/v1/account/accountIds")
                        .param("ids", userId1.toString(), userId2.toString())
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.content[0].id").value(userId1.toString()))
                .andExpect(jsonPath("$.content[1].id").value(userId2.toString()));

        ArgumentCaptor<List<String>> listArgumentCaptor = ArgumentCaptor.forClass(List.class);
        verify(accountService).findAccountsByIds(listArgumentCaptor.capture(), any(Pageable.class));

        List<String> capturedIds = listArgumentCaptor.getValue();
        assertEquals(expectedIds, capturedIds);
        assertEquals(user1.getId().toString(), capturedIds.getFirst());
        assertEquals(user2.getId().toString(), capturedIds.getLast());
    }

    @Test
    @DisplayName("Блокировка аккаунта")
    void blockAccount() throws Exception {
        UUID userId = UUID.randomUUID();
        mockMvc.perform(put("/api/v1/account/block/{id}", userId))
                .andExpect(status().isOk());
        verify(accountService, times(1)).block(userId);
    }

    @Test
    @DisplayName("Удаление аккаунта")
    void deleteAccount() throws Exception {
        UUID userId = UUID.randomUUID();
        mockMvc.perform(delete("/api/v1/account/block/{id}", userId))
                .andExpect(status().isOk());
        verify(accountService, times(1)).delete(userId);
    }

    private AccountDto createAccount(UUID userId, String email, LocalDateTime createDate) {
        return AccountDto.builder()
                .id(userId)
                .email(email)
                .phone("9999999999")
                .photo("somePhoto")
                .about("about")
                .city("TestCity")
                .country("TestCountry")
                .firstName("testFirstName")
                .lastName("testLastName")
                .regDate(createDate)
                .birthDate(LocalDate.of(1777, 7, 7))
                .lastOnlineTime(LocalDateTime.now().minus(15, TimeUnit.MINUTES.toChronoUnit()))
                .isOnline(true)
                .isBlocked(false)
                .isDeleted(false)
                .photoName("somePhotoName")
                .createdOn(createDate)
                .updatedOn(createDate)
                .emojiStatus("someEmoji")
                .build();
    }

    private AccountSearchDto createAccountSearch(UUID userId) {
        return AccountSearchDto.builder()
                .ids(List.of(userId))
                .author("TestAuthor")
                .firstName("testName")
                .lastName("testLastName")
                .birthDateFrom(LocalDate.of(1990, 11, 11))
                .birthDateTo(LocalDate.of(1998, 12, 31))
                .city("TestCity")
                .country("TestCountry")
                .isBlocked(false)
                .isDeleted(false)
                .ageTo(20)
                .ageFrom(40)
                .build();
    }
}