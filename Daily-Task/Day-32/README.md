# Day 32 — JUnit 5 & Mockito

**Date:** 23.12.2026

## Topics Covered
1. **JUnit 5:**
   - Test structure (Arrange–Act–Assert / AAA)
   - Assertions (`assertEquals`, `assertThrows`, `assertAll`)
   - Lifecycle annotations (`@BeforeAll`, `@BeforeEach`, `@AfterEach`, `@AfterAll`)
   - Parameterized tests (`@ParameterizedTest`, `@ValueSource`, `@CsvSource`)
2. **Mockito:**
   - Mocks & Injection (`@ExtendWith(MockitoExtension.class)`, `@Mock`, `@InjectMocks`)
   - Stubbing (`when(...).thenReturn(...)`)
   - Behavior verification (`verify(repo, times(1)).save(...)`, `never()`)
   - Argument Captors (`@Captor`, `ArgumentCaptor<T>`)

## Files
- [EventBookingServiceTest.java](Task-1/src/test/java/com/training/day32/EventBookingServiceTest.java)
- [USAGE.md](USAGE.md)
