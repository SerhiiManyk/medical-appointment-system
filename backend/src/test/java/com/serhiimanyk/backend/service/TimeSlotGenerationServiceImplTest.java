package com.serhiimanyk.backend.service;

import com.serhiimanyk.backend.entity.Doctor;
import com.serhiimanyk.backend.repository.AppointmentRepository;
import com.serhiimanyk.backend.repository.DoctorRepository;
import com.serhiimanyk.backend.repository.TimeSlotRepository;
import com.serhiimanyk.backend.service.impl.TimeSlotGenerationServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.mockito.Mockito.when;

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

    @Test
    public void generateWeeklyTimeSlotsForAllDoctors_shouldGenerate70TimeSlotsForEachDoctor() {
    }

    @Test
    public void generateWeeklyTimeSlotsForAllDoctors_shouldGenerateSlotsOnlyForWorkingDays() {
    }

    @Test
    public void generateWeeklyTimeSlotsForAllDoctors_shouldSkipLunchBreak() {
    }

    @Test
    public void generateWeeklyTimeSlotsForAllDoctors_shouldGenerateSlotsStartingFromCurrentDayWhenWeekday() {
    }

    @Test
    public void generateWeeklyTimeSlotsForAllDoctors_shouldStartFromNextMondayWhenWeekend() {
    }

    @Test
    public void generateWeeklyTimeSlotsForAllDoctors_shouldNotCreateDuplicateTimeSlots() {
    }

    @Test
    public void generateWeeklyTimeSlotsForAllDoctors_shouldGenerateMissingTimeSlotsOnly() {
    }

    @Test
    public void generateWeeklyTimeSlotsForAllDoctors_shouldSaveSlotsWithFreeStatus() {
    }

    @Test
    public void generateWeeklyTimeSlotsForAllDoctors_shouldNotGenerateSlotsWhenNoDoctorsExist() {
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
