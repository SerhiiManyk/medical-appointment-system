package com.serhiimanyk.backend.service;

public interface TimeSlotGenerationService {

    void generateWeeklyTimeSlotsForAllDoctors();

    void deleteExpiredFreeTimeSlots();

    void deleteExpiredAppointmentsAndTimeSlots();
}
