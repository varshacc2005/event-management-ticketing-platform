package com.varsha.assignment8;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GradeServiceTest {

    @Mock
    private GradeService.AuditRepository auditRepository;

    @InjectMocks
    private GradeService gradeService;

    @ParameterizedTest
    @CsvSource({
            "0, FAIL",
            "49, FAIL",
            "50, PASS",
            "74, PASS",
            "75, DISTINCTION",
            "100, DISTINCTION"
    })
    void calculateGrade_shouldHandleBoundaryMarks(int marks, String expectedGrade) {
        String actual = gradeService.calculateGrade(marks);
        assertEquals(expectedGrade, actual);
        verify(auditRepository, times(1)).recordGrade(marks, expectedGrade);
    }

    @Test
    void calculateGrade_shouldThrowForOutOfRangeMarks() {
        assertThrows(IllegalArgumentException.class, () -> gradeService.calculateGrade(-1));
        assertThrows(IllegalArgumentException.class, () -> gradeService.calculateGrade(101));
        verify(auditRepository, never()).recordGrade(anyInt(), anyString());
    }
}
