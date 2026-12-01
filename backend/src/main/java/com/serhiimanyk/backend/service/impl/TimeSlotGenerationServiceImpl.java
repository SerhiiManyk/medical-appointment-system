package com.serhiimanyk.backend.service.impl;

import com.serhiimanyk.backend.entity.Doctor;
import com.serhiimanyk.backend.entity.TimeSlot;
import com.serhiimanyk.backend.enums.TimeSlotStatus;
import com.serhiimanyk.backend.repository.AppointmentRepository;
import com.serhiimanyk.backend.repository.DoctorRepository;
import com.serhiimanyk.backend.repository.TimeSlotRepository;
import com.serhiimanyk.backend.service.TimeSlotGenerationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Service
@Transactional
@RequiredArgsConstructor
public class TimeSlotGenerationServiceImpl implements TimeSlotGenerationService {

    private final TimeSlotRepository timeSlotRepository;

    private final DoctorRepository doctorRepository;

    private final AppointmentRepository appointmentRepository;

    @Override
    public void generateWeeklyTimeSlotsForAllDoctors() {

        LocalDate currentDate = LocalDate.now();

        List<LocalDate> workingDays = new ArrayList<>();

        while (workingDays.size() < 5) {
            if (currentDate.getDayOfWeek() != DayOfWeek.SATURDAY && currentDate.getDayOfWeek() != DayOfWeek.SUNDAY) {
                workingDays.add(currentDate);
            }
            currentDate = currentDate.plusDays(1);
        }

        List<Doctor> doctors = doctorRepository.findAll();

        for (Doctor doctor : doctors) {

            for (LocalDate date : workingDays) {

                List<TimeSlot> timeSlots = new ArrayList<>();
                LocalTime startWorkTime = LocalTime.of(8, 0);
                LocalTime endWorkTime = LocalTime.of(16, 0);
                while (startWorkTime.isBefore(endWorkTime)) {

                    if (startWorkTime.equals(LocalTime.of(12, 0))) {
                        startWorkTime = startWorkTime.plusHours(1);
                        continue;
                    }
                    if (!timeSlotRepository.existsByDoctorIdAndDateAndStartTimeAndEndTime(
                            doctor.getId(),
                            date,
                            startWorkTime,
                            startWorkTime.plusMinutes(30))
                    ) {
                        TimeSlot timeSlot = new TimeSlot();
                        timeSlot.setStartTime(startWorkTime);
                        timeSlot.setEndTime(startWorkTime.plusMinutes(30));
                        timeSlot.setDoctor(doctor);
                        timeSlot.setDate(date);
                        timeSlot.setStatus(TimeSlotStatus.FREE);

                        timeSlots.add(timeSlot);
                    }
                    startWorkTime = startWorkTime.plusMinutes(30);
                }
                timeSlotRepository.saveAll(timeSlots);
            }
        }
    }

    @Override
    public void deleteExpiredFreeTimeSlots() {
        LocalDate currentDate = LocalDate.now();

        timeSlotRepository.deleteExpiredFreeTimeSlotsWithoutAppointments(
                currentDate,
                TimeSlotStatus.FREE
        );
    }

    @Override
    public void deleteExpiredAppointmentsAndTimeSlots() {

        LocalDate deleteDate = LocalDate.now().minusYears(1);

        appointmentRepository.deleteByTimeSlot_DateBefore(deleteDate);

        timeSlotRepository.deleteExpiredTimeSlotsWithoutAppointments(deleteDate);
    }
}
