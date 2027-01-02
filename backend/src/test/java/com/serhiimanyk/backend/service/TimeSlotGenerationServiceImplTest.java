package com.serhiimanyk.backend.service;

import com.serhiimanyk.backend.entity.Doctor;
import com.serhiimanyk.backend.entity.TimeSlot;
import com.serhiimanyk.backend.enums.TimeSlotStatus;
import com.serhiimanyk.backend.repository.AppointmentRepository;
import com.serhiimanyk.backend.repository.DoctorRepository;
import com.serhiimanyk.backend.repository.TimeSlotRepository;
import com.serhiimanyk.backend.service.impl.TimeSlotGenerationServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class TimeSlotGenerationServiceImplTest {

    List<Doctor> doctorList;

    @InjectMocks
    private TimeSlotGenerationServiceImpl timeSlotGenerationService;

    @Mock
    private TimeSlotRepository timeSlotRepository;

    @Mock
    private DoctorRepository doctorRepository;

    @Mock
    private AppointmentRepository appointmentRepository;

    @BeforeEach
    public void createTestDoctors() {

        Doctor doctor1 = new Doctor();
        doctor1.setId(1L);
        doctor1.setEmail("doctor1@test.mail");

        Doctor doctor2 = new Doctor();
        doctor2.setId(2L);
        doctor2.setEmail("doctor2@test.mail");

        doctorList = List.of(doctor1, doctor2);

        when(doctorRepository.findAll()).thenReturn(doctorList);
    }

    private record TimeSlotKey(
            Long doctorId,
            LocalDate date,
            LocalTime startTime,
            LocalTime endTime
    ) {
    }

    private List<TimeSlot> captureGeneratedTimeSlots() {

        timeSlotGenerationService.generateWeeklyTimeSlotsForAllDoctors();

        ArgumentCaptor<List> captor = ArgumentCaptor.forClass(List.class);

        verify(timeSlotRepository, times(10)).saveAll(captor.capture());

        List<List> capturedLists = captor.getAllValues();

        List<TimeSlot> timeSlotList = new ArrayList<>();

        for (List<TimeSlot> capturedList : capturedLists) {
            timeSlotList.addAll(capturedList);
        }
        return timeSlotList;
    }

    @Test
    public void generateWeeklyTimeSlotsForAllDoctors_shouldGenerate70TimeSlotsForEachDoctor() {

        List<TimeSlot> timeSlotList = captureGeneratedTimeSlots();

        List<TimeSlot> doctor1TimeSlots = timeSlotList.stream()
                .filter(timeSlot -> timeSlot.getDoctor().getId().equals(1L))
                .toList();

        List<TimeSlot> doctor2TimeSlots = timeSlotList.stream()
                .filter(timeSlot -> timeSlot.getDoctor().getId().equals(2L))
                .toList();

        assertEquals(70, doctor1TimeSlots.size());
        assertEquals(70, doctor2TimeSlots.size());
    }

    @Test
    public void generateWeeklyTimeSlotsForAllDoctors_shouldGenerateSlotsOnlyForWorkingDays() {

        List<TimeSlot> timeSlotList = captureGeneratedTimeSlots();

        boolean isWeekendDayPresent = timeSlotList.stream()
                .anyMatch(timeSlot ->
                        timeSlot.getDate().getDayOfWeek().equals(DayOfWeek.SATURDAY)
                                || timeSlot.getDate().getDayOfWeek().equals(DayOfWeek.SUNDAY));

        assertFalse(isWeekendDayPresent);
    }

    @Test
    public void generateWeeklyTimeSlotsForAllDoctors_shouldSkipLunchBreak() {

        List<TimeSlot> timeSlotList = captureGeneratedTimeSlots();

        boolean isInLunchBreak = timeSlotList.stream()
                .anyMatch(timeSlot -> timeSlot.getStartTime().isBefore(LocalTime.of(13, 0))
                        && timeSlot.getEndTime().isAfter(LocalTime.of(12, 0)));

        assertFalse(isInLunchBreak);
    }

    @Test
    public void generateWeeklyTimeSlotsForAllDoctors_shouldGenerateSlotsStartingFromCurrentDayWhenWeekday() {

        List<TimeSlot> timeSlotList = captureGeneratedTimeSlots();

        LocalDate toDay = LocalDate.now();

        LocalDate expectedDate;

        if (toDay.getDayOfWeek().equals(DayOfWeek.SATURDAY)) {
            expectedDate = toDay.plusDays(2);
        } else if (toDay.getDayOfWeek().equals(DayOfWeek.SUNDAY)) {
            expectedDate = toDay.plusDays(1);
        } else {
            expectedDate = toDay;
        }

        boolean checkDayOfWeekGeneration =
                expectedDate.equals(timeSlotList.get(0).getDate());

        assertTrue(checkDayOfWeekGeneration);
    }

    @Test
    public void generateWeeklyTimeSlotsForAllDoctors_shouldNotCreateDuplicateTimeSlots() {

        List<TimeSlot> timeSlotList = captureGeneratedTimeSlots();

        Set<TimeSlotKey> uniqueTimeSlots = timeSlotList.stream()
                .map(timeSlot -> new TimeSlotKey(
                        timeSlot.getDoctor().getId(),
                        timeSlot.getDate(),
                        timeSlot.getStartTime(),
                        timeSlot.getEndTime()))
                .collect(Collectors.toSet());

        assertEquals(uniqueTimeSlots.size(), timeSlotList.size());
    }

    @Test
    public void generateWeeklyTimeSlotsForAllDoctors_shouldGenerateMissingTimeSlotsOnly() {

        List<TimeSlot> timeSlotList = captureGeneratedTimeSlots();

        for(TimeSlot timeSlot : timeSlotList) {
            when(timeSlotRepository.existsByDoctorIdAndDateAndStartTimeAndEndTime(
                    timeSlot.getDoctor().getId(),
                    timeSlot.getDate(),
                    timeSlot.getStartTime(),
                    timeSlot.getEndTime()))
                    .thenReturn(true);
        }

        timeSlotGenerationService.generateWeeklyTimeSlotsForAllDoctors();

        ArgumentCaptor<List> captor = ArgumentCaptor.forClass(List.class);

        verify(timeSlotRepository, times(20)).saveAll(captor.capture());

        List<List> capturedLists = captor.getAllValues().subList(10, 20);


        boolean areAllListsEmpty = capturedLists.stream()
                .allMatch(List::isEmpty);

        assertTrue(areAllListsEmpty);
    }

    @Test
    public void generateWeeklyTimeSlotsForAllDoctors_shouldSaveSlotsWithFreeStatus() {

        List<TimeSlot> timeSlotList = captureGeneratedTimeSlots();

        boolean isAnyNotFreeTimeSlot = timeSlotList.stream()
                .anyMatch(timeSlot -> !timeSlot.getStatus().equals(TimeSlotStatus.FREE));

        assertFalse(isAnyNotFreeTimeSlot);
    }

    @Test
    public void generateWeeklyTimeSlotsForAllDoctors_shouldNotGenerateSlotsWhenNoDoctorsExist() {

        when(doctorRepository.findAll()).thenReturn(List.of());

        timeSlotGenerationService.generateWeeklyTimeSlotsForAllDoctors();

        verify(timeSlotRepository, never()).saveAll(anyList());
    }

    @Test
    public void deleteExpiredFreeTimeSlots_shouldDeletePastFreeTimeSlotsWithoutAppointments() {
    }

    @Test
    public void deleteExpiredFreeTimeSlots_shouldNotDeleteFutureFreeTimeSlots() {
    }

    @Test
    public void deleteExpiredFreeTimeSlots_shouldNotDeleteBookedTimeSlots() {
    }

    @Test
    public void deleteExpiredFreeTimeSlots_shouldNotDeleteFreeTimeSlotsWithAppointments() {
    }

    @Test
    public void deleteExpiredAppointmentsAndTimeSlots_shouldDeleteAppointmentsOlderThanOneYear() {
    }

    @Test
    public void deleteExpiredAppointmentsAndTimeSlots_shouldNotDeleteRecentAppointments() {
    }

    @Test
    public void deleteExpiredAppointmentsAndTimeSlots_shouldDeleteExpiredTimeSlotsWithoutAppointments() {
    }

    @Test
    public void deleteExpiredAppointmentsAndTimeSlots_shouldNotDeleteTimeSlotsWithRemainingAppointments() {
    }
}
