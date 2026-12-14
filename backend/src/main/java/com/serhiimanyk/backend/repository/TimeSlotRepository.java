package com.serhiimanyk.backend.repository;

import com.serhiimanyk.backend.entity.TimeSlot;
import com.serhiimanyk.backend.enums.TimeSlotStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

public interface TimeSlotRepository extends JpaRepository<TimeSlot, Long> {

    boolean existsByDoctorIdAndDateAndStartTimeAndEndTime(
            Long id,
            LocalDate date,
            LocalTime startTime,
            LocalTime endTime);

    List<TimeSlot> findAllByDoctorIdAndDateGreaterThanEqualOrderByDateAscStartTimeAsc(
            Long doctorId,
            LocalDate date
    );

    List<TimeSlot> findByDoctorIdAndStatus(Long doctorId, TimeSlotStatus status);

    List<TimeSlot> findAllByDoctorIdAndDateAndStatus(Long doctorId, LocalDate date, TimeSlotStatus status);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT ts FROM TimeSlot ts WHERE ts.id = :timeSlotId")
    Optional<TimeSlot> findTimeSlotByIdWithLock(@Param("timeSlotId") Long timeSlotId);

    @Query("""
            SELECT CASE WHEN COUNT(ts) > 0 THEN true ELSE false END
            FROM TimeSlot ts
            WHERE ts.doctor.id = :doctorId
              AND ts.date = :date
              AND ts.startTime < :endTime
              AND ts.endTime > :startTime
            """)
    boolean existsOverlappingTimeSlot(
            Long doctorId,
            LocalDate date,
            LocalTime startTime,
            LocalTime endTime
    );

    @Modifying
    @Query("""
        DELETE FROM TimeSlot ts
        WHERE ts.date < :date
          AND NOT EXISTS (
              SELECT a.id
              FROM Appointment a
              WHERE a.timeSlot = ts
          )
        """)
    void deleteExpiredTimeSlotsWithoutAppointments(@Param("date") LocalDate date);

    @Modifying
    @Query("""
        DELETE FROM TimeSlot ts
        WHERE ts.date < :date
          AND ts.status = :status
          AND NOT EXISTS (
              SELECT a.id
              FROM Appointment a
              WHERE a.timeSlot = ts
          )
        """)
    void deleteExpiredFreeTimeSlotsWithoutAppointments(
            @Param("date") LocalDate date,
            @Param("status") TimeSlotStatus status
    );

    List<TimeSlot> findAllByStatus(TimeSlotStatus status);
}
