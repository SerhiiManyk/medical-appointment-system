import "./AppointmentBookingModal.css";
import { useState, useEffect } from "react";

function AppointmentBookingModal({ doctor, onClose }) {
  const [timeSlots, setTimeSlots] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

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

        if (!response.ok) {
          throw new Error(`HTTP error: ${response.status}`);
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
          uniqueDates.map((date) => {
            const dailySlots = timeSlots.filter(
              (timeSlot) => timeSlot.date === date,
            );

            return (
              <div key={date}>
                <h3>{date}</h3>

                {dailySlots.map((slot) => (
                  <div
                    key={slot.id}
                    className={
                      slot.status === "FREE"
                        ? "free-slot"
                        : slot.status === "BOOKED"
                          ? "booked-slot"
                          : "blocked-slot"
                    }
                  >
                    <span>{slot.startTime}</span>
                    <span>{slot.endTime}</span>
                    <span>{slot.status}</span>
                  </div>
                ))}
              </div>
            );
          })
        )}

        <button onClick={onClose}>Close</button>
      </div>
    </div>
  );
}
export default AppointmentBookingModal;
