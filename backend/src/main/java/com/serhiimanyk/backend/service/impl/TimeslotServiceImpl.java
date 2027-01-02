package com.serhiimanyk.backend.service.impl;

import com.serhiimanyk.backend.entity.Doctor;
import com.serhiimanyk.backend.entity.TimeSlot;
import com.serhiimanyk.backend.enums.TimeSlotStatus;
import com.serhiimanyk.backend.exception.DoctorNotFoundException;
import com.serhiimanyk.backend.exception.InvalidTimeSlotException;
import com.serhiimanyk.backend.exception.TimeSlotDoesNotBelongToDoctorException;
import com.serhiimanyk.backend.exception.TimeSlotNotFoundException;
import com.serhiimanyk.backend.repository.DoctorRepository;
import com.serhiimanyk.backend.repository.PatientRepository;
import com.serhiimanyk.backend.repository.TimeSlotRepository;
import com.serhiimanyk.backend.service.DoctorService;
import com.serhiimanyk.backend.service.TimeSlotService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
@RequiredArgsConstructor
public class TimeslotServiceImpl implements TimeSlotService {

    private final TimeSlotRepository timeSlotRepository;

    private final DoctorRepository doctorRepository;

    @Override
    public TimeSlot createTimeSlot(Long doctorId, TimeSlot timeSlot) {

        LocalDate nowDate = LocalDate.now();

        if (!getAuthenticatedDoctor().getId().equals(doctorId)) {
            throw new AccessDeniedException("You are not allowed to access this doctor information.");
        }

        if (!timeSlot.getEndTime().isAfter(timeSlot.getStartTime())) {
            throw new InvalidTimeSlotException("Time slot end time is before time slot start time.");
        }
        if (timeSlot.getDate().isBefore(nowDate)) {
            throw new InvalidTimeSlotException("Time slot date is before time slot start date.");
        }
        if (timeSlotRepository.existsOverlappingTimeSlot(
                doctorId,
                timeSlot.getDate(),
                timeSlot.getStartTime(),
                timeSlot.getEndTime())) {
            throw new InvalidTimeSlotException("Time slot is already overlapping time.");
        }

        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new DoctorNotFoundException("Doctor not found."));

        timeSlot.setDoctor(doctor);
        timeSlot.setStatus(TimeSlotStatus.FREE);

        return timeSlotRepository.save(timeSlot);
    }

    @Override
    public TimeSlot getTimeSlotById(Long doctorId, Long id) {

        if (!getAuthenticatedDoctor().getId().equals(doctorId)) {
            throw new AccessDeniedException("You are not allowed to access this doctor information.");
        }
        TimeSlot resultTimeSlot = timeSlotRepository.findById(id)
                .orElseThrow(() -> new TimeSlotNotFoundException("Timeslot not found."));

        if (resultTimeSlot.getDoctor().getId().equals(doctorId)) {
            return resultTimeSlot;
        }
        throw new TimeSlotDoesNotBelongToDoctorException("Timeslot doesn't belong to Doctor.");
    }

    @Override
    public List<TimeSlot> getAllTimeSlotsByDoctorId(Long doctorId) {

        Doctor curentDoctor = getAuthenticatedDoctor();

        if (!curentDoctor.getId().equals(doctorId)) {
            throw new TimeSlotDoesNotBelongToDoctorException("Time slots doesn't belong to Doctor.");
        }

        return timeSlotRepository.findAllByDoctorIdAndDateGreaterThanEqualOrderByDateAscStartTimeAsc(doctorId, LocalDate.now());
    }

    @Override
    public List<TimeSlot> getAvailableTimeSlotsByDoctorId(Long doctorId) {

        doctorRepository.findById(doctorId)
                .orElseThrow(() -> new DoctorNotFoundException(
                        "Doctor with id " + doctorId + " is not found."));

        return timeSlotRepository.findByDoctorIdAndStatus(
                doctorId,
                TimeSlotStatus.FREE
        );
    }

    @Override
    public List<TimeSlot> getAvailableTimeSlotsByDateAndDoctorId(Long doctorId, LocalDate date) {

        doctorRepository.findById(doctorId)
                .orElseThrow(() -> new DoctorNotFoundException(
                        "Doctor with id " + doctorId + " is not found."));

        if (date.isBefore(LocalDate.now())) {
            throw new InvalidTimeSlotException("Date cannot be in the past.");
        }
        return timeSlotRepository.findAllByDoctorIdAndDateAndStatus(doctorId, date, TimeSlotStatus.FREE);
    }

    @Override
    public TimeSlot blockTimeSlot(Long doctorId, Long timeSlotId) {

        Doctor autenticatedDoctor = getAuthenticatedDoctor();

        TimeSlot timeSlot = timeSlotRepository.findById(timeSlotId).orElseThrow(
                () -> new TimeSlotNotFoundException("Timeslot not found."));

        if (!doctorId.equals(timeSlot.getDoctor().getId())) {
            throw new TimeSlotDoesNotBelongToDoctorException("Timeslot doesn't belong to Doctor.");
        }
        if (!timeSlot.getDoctor().getId().equals(autenticatedDoctor.getId())) {
            throw new TimeSlotDoesNotBelongToDoctorException("Timeslot with id " + timeSlotId + " does not belong to doctor with id " + doctorId);
        }
        if (timeSlot.getStatus() == TimeSlotStatus.BLOCKED) {
            throw new InvalidTimeSlotException("Timeslot is already blocked.");
        } else if (timeSlot.getStatus() == TimeSlotStatus.BOOKED) {
            throw new InvalidTimeSlotException("Cannot block booked time slot.");
        } else if (timeSlot.getStatus() == TimeSlotStatus.FREE) {
            timeSlot.setStatus(TimeSlotStatus.BLOCKED);
        }

        return timeSlotRepository.save(timeSlot);
    }

    @Override
    public void deleteTimeSlot(Long doctorId, Long id) {

        Doctor autenticatedDoctor = getAuthenticatedDoctor();

        TimeSlot timeSlot = timeSlotRepository.findById(id).orElseThrow(() -> new TimeSlotNotFoundException("TimeSlot with id " + id + " is not found."));

        if (!doctorId.equals(timeSlot.getDoctor().getId())) {
            throw new TimeSlotDoesNotBelongToDoctorException("Timeslot doesn't belong to Doctor.");
        }
        if (!timeSlot.getDoctor().getId().equals(autenticatedDoctor.getId())) {
            throw new TimeSlotDoesNotBelongToDoctorException("Timeslot with id " + id + " does not belong to doctor with id " + doctorId);
        }

        if (timeSlot.getStatus() == TimeSlotStatus.BOOKED) {
            throw new InvalidTimeSlotException("Cannot delete booked time slot.");
        }
        timeSlotRepository.delete(timeSlot);
    }

    @Override
    public List<TimeSlot> getScheduleByDoctorId(Long doctorId) {
        Optional<Doctor> idDoctor = doctorRepository.findById(doctorId);

        if (idDoctor.isPresent()) {
            return timeSlotRepository.findAllByDoctorIdAndDateGreaterThanEqualOrderByDateAscStartTimeAsc(doctorId, LocalDate.now());
        }
        throw new DoctorNotFoundException("Doctor not found.");
    }

    @Override
    public void blockTimeSlotsStartingWithin30Minutes() {

        List<TimeSlot> slotList = timeSlotRepository.findAllByStatus(TimeSlotStatus.FREE);

        LocalDateTime nowTime = LocalDateTime.now(ZoneId.of("Europe/Warsaw"));
        LocalDateTime deadline = nowTime.plusMinutes(30);

        slotList.forEach(slot -> {
            LocalDateTime timeSlotTime = slot.getDate().atTime(slot.getStartTime());
            if(timeSlotTime.isBefore(deadline)||timeSlotTime.isEqual(deadline)) {
                slot.setStatus(TimeSlotStatus.BLOCKED);
            }
        });
    }

    private Doctor getAuthenticatedDoctor() {

        String emailName = SecurityContextHolder.getContext().getAuthentication().getName();

        return doctorRepository.findByEmail(emailName).orElseThrow(() ->
                new DoctorNotFoundException("Doctor with email " + emailName + " is not found."));
    }
}
