import "./AppointmentBookingModal.css";

function AppointmentBookingModal({ doctor, onClose }) {
  const testData = [
    {
      id: "1",
      date: "2026-12-09",
      startTime: "08:00",
      endTime: "08:30",
      timeSlotStatus: "FREE",
    },
    {
      id: "2",
      date: "2026-12-09",
      startTime: "08:30",
      endTime: "09:00",
      timeSlotStatus: "BOOKED",
    },
    {
      id: "3",
      date: "2026-12-09",
      startTime: "09:00",
      endTime: "09:30",
      timeSlotStatus: "FREE",
    },
    {
      id: "4",
      date: "2026-12-10",
      startTime: "08:00",
      endTime: "08:30",
      timeSlotStatus: "FREE",
    },
    {
      id: "5",
      date: "2026-12-10",
      startTime: "08:30",
      endTime: "09:00",
      timeSlotStatus: "BOOKED",
    },
  ];

  const uniqueDates = [
    ...new Set(testData.map((testTimeSlot) => testTimeSlot.date)),
  ];

  return (
    <div className="appointment-modal" onClick={onClose}>
      <div
        className="appointment-modal-content"
        onClick={(event) => event.stopPropagation()}
      >
        <h1>
          {doctor.firstName} {doctor.lastName}
        </h1>

        {uniqueDates.map((date) => {
          const dailySlots = testData.filter(
            (testTimeSlot) => testTimeSlot.date === date,
          );

          return (
            <div key={date}>
              <h3>{date}</h3>

              {dailySlots.map((span) => (
                <div
                  key={span.id}
                  className={
                    span.timeSlotStatus === "FREE" ? "free-slot" : "booked-slot"
                  }
                >
                  <span>{span.startTime}</span>
                  <span>{span.endTime}</span>
                  <span>{span.timeSlotStatus}</span>
                </div>
              ))}
            </div>
          );
        })}

        <button onClick={onClose}>Close</button>
      </div>
    </div>
  );
}
export default AppointmentBookingModal;
