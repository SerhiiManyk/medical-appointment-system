package com.serhiimanyk.backend.scheduler;

import com.serhiimanyk.backend.service.TimeSlotGenerationService;
import com.serhiimanyk.backend.service.TimeSlotService;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;

@Component
@RequiredArgsConstructor
public class TimeSlotScheduler {

    private final TimeSlotGenerationService timeSlotGenerationService;

    private final TimeSlotService timeSlotService;

    @EventListener
    public void startAutomaticTimeSlotGeneration(ApplicationReadyEvent event) {
        timeSlotGenerationService.deleteExpiredAppointmentsAndTimeSlots();

        timeSlotGenerationService.deleteExpiredFreeTimeSlots();

        timeSlotGenerationService.generateWeeklyTimeSlotsForAllDoctors();

        timeSlotService.blockTimeSlotsStartingWithin30Minutes();
    }

    @Scheduled(cron = "0 5 0 * * *", zone = "Europe/Warsaw")
    public void generateDailyTimeSlots() {
        timeSlotGenerationService.deleteExpiredAppointmentsAndTimeSlots();

        timeSlotGenerationService.deleteExpiredFreeTimeSlots();

        timeSlotGenerationService.generateWeeklyTimeSlotsForAllDoctors();
    }

    @Scheduled(cron = "0 */30 * * * *", zone = "Europe/Warsaw")
    public void blockTimeSlotsStartingSoon() {
        timeSlotService.blockTimeSlotsStartingWithin30Minutes();
    }
}
