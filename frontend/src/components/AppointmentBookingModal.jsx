import "./AppointmentBookingModal.css";
import BookingConfirmationModal from "./BookingConfirmationModal";
import RescheduleConfirmationModal from "./RescheduleConfirmationModal";
import { useState, useEffect } from "react";
import { Lock, Ban } from "lucide-react";
import API_URL from "../utils/api";

function AppointmentBookingModal({
  doctor,
  onClose,
  user,
  mode,
  appointment,
  onRescheduleSuccess,
}) {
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
          `${API_URL}/api/doctors/${doctor.id}/timeslots/schedule`,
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

  const freeSlots = timeSlots.filter((slot) => slot.status === "FREE").length;
  const bookedSlots = timeSlots.filter(
    (slot) => slot.status === "BOOKED",
  ).length;
  const now = new Date();
  const blockedSlots = timeSlots.filter(
    (slot) =>
      slot.status === "BLOCKED" ||
      new Date(`${slot.date}T${slot.startTime}:00`) < now,
  ).length;

  const uniqueDates = [...new Set(timeSlots.map((timeSlot) => timeSlot.date))];

  const uniqueTimes = [
    ...new Set(timeSlots.map((timeSlot) => timeSlot.startTime)),
  ].sort();

  let modalContent = null;

  if (selectedSlot?.status === "FREE") {
    modalContent =
      mode === "reschedule" ? (
        <RescheduleConfirmationModal
          appointment={appointment}
          doctor={doctor}
          selectedSlot={selectedSlot}
          onCancel={onCancel}
          onRescheduleSuccess={onRescheduleSuccess}
        />
      ) : (
        <BookingConfirmationModal
          doctor={doctor}
          selectedSlot={selectedSlot}
          onCancel={onCancel}
          user={user}
          onBookingSuccess={handleBookingSuccess}
        />
      );
  } else if (selectedSlot?.status === "BOOKED") {
    modalContent = (
      <div className="occupied-slot-modal">
        <h2>This time slot is already occupied.</h2>
        <button onClick={() => setSelectedSlot(null)}>Return</button>
      </div>
    );
  }
  console.log("Modal content:", modalContent);

  function onCancel() {
    setSelectedSlot(null);
  }

  function handleBookingSuccess() {
    setTimeSlots((prevSlots) =>
      prevSlots.map((slot) =>
        slot.id === selectedSlot.id ? { ...slot, status: "BOOKED" } : slot,
      ),
    );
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

        {!selectedSlot && (
          <div className="schedule-summary">
            <span className="free-summary">FREE: {freeSlots}</span>
            <span className="booked-summary">BOOKED: {bookedSlots}</span>
            <span className="blocked-summary">BLOCKED: {blockedSlots}</span>
          </div>
        )}

        {selectedSlot?.status === "FREE" ? (
          modalContent
        ) : selectedSlot?.status === "BOOKED" ? (
          modalContent
        ) : loading ? (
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

                      const isPast =
                        slot &&
                        new Date(`${slot.date}T${slot.startTime}:00`) <
                          new Date();

                      return (
                        <td
                          key={time}
                          className={
                            !slot
                              ? ""
                              : isPast
                                ? "blocked-slot"
                                : slot.status === "FREE"
                                  ? "free-slot"
                                  : slot.status === "BOOKED"
                                    ? "booked-slot"
                                    : "blocked-slot"
                          }
                          onClick={() => {
                            console.log("Clicked slot:", slot);
                            if (
                              slot &&
                              (slot.status === "FREE" ||
                                slot.status === "BOOKED")
                            ) {
                              setSelectedSlot(slot);
                              console.log("Selected slot:", selectedSlot);
                            }
                          }}
                        >
                          {!slot ? (
                            ""
                          ) : isPast || slot.status === "BLOCKED" ? (
                            <Ban size={18} strokeWidth={2} />
                          ) : slot.status === "FREE" ? (
                            "FREE"
                          ) : slot.status === "BOOKED" ? (
                            <Lock size={18} strokeWidth={2} />
                          ) : (
                            <Ban size={18} strokeWidth={2} />
                          )}
                        </td>
                      );
                    })}
                  </tr>
                );
              })}
            </tbody>
          </table>
        )}

        {!selectedSlot && (
          <>
            <p className="weekend-notice">
              The clinic is closed on Saturdays and Sundays.
            </p>

            <button onClick={onClose}>Close</button>
          </>
        )}
      </div>
    </div>
  );
}
export default AppointmentBookingModal;
