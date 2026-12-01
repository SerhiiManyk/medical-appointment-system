package com.serhiimanyk.backend.scheduler;

import com.serhiimanyk.backend.service.TimeSlotGenerationService;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;

@Component
@RequiredArgsConstructor
public class TimeSlotScheduler {

    private final TimeSlotGenerationService timeSlotGenerationService;

    @EventListener
    public void startAutomaticTimeSlotGeneration(ApplicationReadyEvent event){
        timeSlotGenerationService.deleteExpiredAppointmentsAndTimeSlots();

        timeSlotGenerationService.deleteExpiredFreeTimeSlots();

        timeSlotGenerationService.generateWeeklyTimeSlotsForAllDoctors();
    }

    @Scheduled(cron = "0 5 0 * * *", zone = "Europe/Warsaw")
    public void generateDailyTimeSlots(){
        timeSlotGenerationService.deleteExpiredAppointmentsAndTimeSlots();

        timeSlotGenerationService.deleteExpiredFreeTimeSlots();

        timeSlotGenerationService.generateWeeklyTimeSlotsForAllDoctors();
    }
}
