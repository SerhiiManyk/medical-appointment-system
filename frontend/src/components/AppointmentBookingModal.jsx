import "./AppointmentBookingModal.css";
import { useState, useEffect } from "react";

function AppointmentBookingModal({ doctor, onClose }) {
  const [timeSlots, setTimeSlots] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [selectedSlot, setSelectedSlot] = useState(null);

  useEffect(() => {
    async function loadTimeSlots() {
      setLoading(true);
      setError("");

      try {
        const response = await fetch(
          `http://localhost:8080/api/doctors/${doctor.id}/timeslots/schedule`,
          {
            method: "GET",
            credentials: "include",
          },
        );

        if (response.status === 401 || response.status === 403) {
          throw new Error(
            "Please log in or register to view the doctor's schedule and book an appointment.",
          );
        }

        if (!response.ok) {
          throw new Error(
            "Failed to load doctor's schedule. Please try again.",
          );
        }

        const data = await response.json();
        setTimeSlots(data);
      } catch (error) {
        console.error("Failed to load time slots:", error);
        setError(error.message);
      } finally {
        setLoading(false);
      }
    }

    loadTimeSlots();
  }, [doctor.id]);

  const uniqueDates = [...new Set(timeSlots.map((timeSlot) => timeSlot.date))];

  const uniqueTimes = [
    ...new Set(timeSlots.map((timeSlot) => timeSlot.startTime)),
  ].sort();

  let modalContent = null;

  if (selectedSlot?.status === "FREE") {
    modalContent = "Вікно бронювання";
  } else if (selectedSlot?.status === "BOOKED") {
    modalContent = "Повідомлення про зайнятий час";
  }

  return (
    <div className="appointment-modal" onClick={onClose}>
      <div
        className="appointment-modal-content"
        onClick={(event) => event.stopPropagation()}
      >
        <h1>
          {doctor.firstName} {doctor.lastName}
        </h1>

        {loading ? (
          <p>Loading schedule...</p>
        ) : error ? (
          <p>{error}</p>
        ) : (
          <table className="schedule-table">
            <thead>
              <tr>
                <th>Date / Time</th>

                {uniqueTimes.map((time) => (
                  <th key={time}>{time}</th>
                ))}
              </tr>
            </thead>

            <tbody>
              {uniqueDates.map((date) => {
                const dailySlots = timeSlots.filter(
                  (timeSlot) => timeSlot.date === date,
                );

                return (
                  <tr key={date}>
                    <td className="date-cell">
                      <div>
                        {new Date(date + "T00:00:00").toLocaleDateString(
                          "en-GB",
                        )}
                      </div>
                      <div>
                        {new Date(date + "T00:00:00").toLocaleDateString(
                          "en-GB",
                          {
                            weekday: "long",
                          },
                        )}
                      </div>
                    </td>

                    {uniqueTimes.map((time) => {
                      const slot = dailySlots.find(
                        (timeSlot) => timeSlot.startTime === time,
                      );

                      return (
                        <td
                          key={time}
                          className={
                            !slot
                              ? ""
                              : slot.status === "FREE"
                                ? "free-slot"
                                : slot.status === "BOOKED"
                                  ? "booked-slot"
                                  : "blocked-slot"
                          }
                          onClick={() => {
                            if (
                              slot &&
                              (slot.status === "FREE" ||
                                slot.status === "BOOKED")
                            ) {
                              setSelectedSlot(slot);
                            }
                          }}
                        ></td>
                      );
                    })}
                  </tr>
                );
              })}
            </tbody>
          </table>
        )}

        <p className="weekend-notice">
          The clinic is closed on Saturdays and Sundays.
        </p>

        <button onClick={onClose}>Close</button>
        {selectedSlot && <div>{modalContent}</div>}
      </div>
    </div>
  );
}
export default AppointmentBookingModal;
