import { useState, useEffect } from "react";

function RescheduleAppointmentModal({
  appointment,
  onClose,
  onRescheduleSuccess,
}) {
  const [timeSlots, setTimeSlots] = useState([]);
  const [error, setError] = useState("");
  const [isLoading, setIsLoading] = useState(true);

  useEffect(() => {
    async function loadTimeSlots() {
      setIsLoading(true);
      setError("");

      try {
        const response = await fetch(
          `http://localhost:8080/api/doctors/${appointment.doctorId}/timeslots/schedule`,
          {
            method: "GET",
            credentials: "include",
          },
        );

        if (response.status === 401 || response.status === 403) {
          throw new Error("Something wrong. Please try again later");
        }

        if (!response.ok) {
          throw new Error(
            "Failed to load doctor appointments. Please try again.",
          );
        }

        const data = await response.json();
        setTimeSlots(data);
        console.log("TimeSlots:", data);
      } catch (error) {
        console.error("Failed to load timeSlots:", error);
        setError(error.message);
      } finally {
        setIsLoading(false);
      }
    }
    loadTimeSlots();
  }, [appointment.doctorId]);

  return (
    <div>
      <h1>RescheduleAppointmentModal.jsx</h1>
      <div>
        Doctor: {appointment.doctorFirstName} {appointment.doctorLastName}
      </div>
      <div>Date: {appointment.date}</div>
      <div>
        Time: {appointment.startTime} - {appointment.endTime}
      </div>
      <button onClick={onClose}>Close</button>
    </div>
  );
}
export default RescheduleAppointmentModal;
