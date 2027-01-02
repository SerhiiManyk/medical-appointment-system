import { useState } from "react";
import "./RescheduleConfirmationModal.css";
import API_URL from "../utils/api";

function RescheduleConfirmationModal({
  appointment,
  doctor,
  selectedSlot,
  onCancel,
  onRescheduleSuccess,
}) {
  const [error, setError] = useState("");
  const [isSubmitting, setIsSubmitting] = useState(false);

  async function handleReschedule() {
    setIsSubmitting(true);
    setError("");
    try {
      const url = `${API_URL}/api/appointments/${appointment.id}/reschedule?timeSlotId=${selectedSlot.id}`;

      const csrfResponse = await fetch(`${API_URL}/api/auth/csrf`, {
        credentials: "include",
      });

      if (!csrfResponse.ok) {
        console.error("Unable to initialize CSRF");
        setError("Unable to initialize CSRF");
        return;
      }

      const cookies = document.cookie;
      const xsrfCookie = cookies
        .split("; ")
        .find((cookie) => cookie.startsWith("XSRF-TOKEN="));
      const xsrfToken = xsrfCookie?.split("=")[1];

      if (!xsrfToken) {
        console.error("CSRF token is missing");
        setError("CSRF token is missing");
        return;
      }

      const response = await fetch(url, {
        method: "PATCH",
        credentials: "include",
        headers: {
          "X-XSRF-TOKEN": xsrfToken,
        },
      });

      if (!response.ok) {
        console.error("Appointment reschedule fale:", response.status);
        setError("Appointment reschedule fale. Please try again");
        return;
      }
      const data = await response.json();
      onRescheduleSuccess(data);
    } catch (error) {
      console.error("Failed to reschedule an appointment:", error);
      setError("Something went wrong. Please try again later.");
    } finally {
      setIsSubmitting(false);
    }
  }

  return (
    <div className="reschedule-final-content">
      <h1>You are changing your appointment </h1>
      <h3>Your previous appointment was :</h3>
      <div className="appointment-details previous-appointment">
        <div>
          Doctor: {appointment.doctorFirstName} {appointment.doctorLastName}
        </div>
        <div>Doctor specialization: {appointment.specialization}</div>
        <div>Date: {appointment.date}</div>
        <div>
          Time of appointment: {appointment.startTime} - {appointment.endTime}
        </div>
      </div>
      <h3>Your new appointment is : </h3>
      <div className="appointment-details new-appointment">
        <div>
          Doctor: {doctor.firstName} {doctor.lastName}
        </div>
        <div>Doctor specialization: {doctor.specialization}</div>
        <div>Date: {selectedSlot.date}</div>
        <div>
          Time of appointment: {selectedSlot.startTime} - {selectedSlot.endTime}
        </div>
      </div>
      {error && <p className="error-message">{error}</p>}
      <button onClick={handleReschedule} disabled={isSubmitting}>
        {isSubmitting ? "Rescheduling..." : "Confirm rescheduling"}
      </button>
      <button onClick={onCancel} disabled={isSubmitting}>
        Cancel
      </button>
    </div>
  );
}
export default RescheduleConfirmationModal;
