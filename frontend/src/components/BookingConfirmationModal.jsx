import { useState } from "react";
import "./BookingConfirmationModal.css";
import API_URL from "../utils/api";

function BookingConfirmationModal({
  doctor,
  selectedSlot,
  onCancel,
  user,
  onBookingSuccess,
}) {
  const [isBooked, setIsBooked] = useState(false);
  const [isSubmitting, setIsSubmitting] = useState(false);
  const [error, setError] = useState("");

  const formattedDate = new Date(
    selectedSlot.date + "T00:00:00",
  ).toLocaleDateString("en-GB", {
    day: "numeric",
    month: "long",
    year: "numeric",
  });

  const appointmentData = {
    patientId: user.id,
    doctorId: doctor.id,
    timeSlotId: selectedSlot.id,
  };

  async function bookAppointment() {
    try {
      setIsSubmitting(true);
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

      const response = await fetch(`${API_URL}/api/appointments`, {
        method: "POST",
        credentials: "include",
        headers: {
          "Content-Type": "application/json",
          "X-XSRF-TOKEN": xsrfToken,
        },
        body: JSON.stringify(appointmentData),
      });

      if (response.status !== 201) {
        console.error("Appointment create fale:", response.status);
        setError("Appointment create fale. Please try again");
        return;
      }
      onBookingSuccess();
      setIsBooked(true);
    } catch (error) {
      console.error("Failed to book an appointment:", error);
      setError("Something went wrong. Please try again later.");
    } finally {
      setIsSubmitting(false);
    }
  }

  return (
    <div className="booking-confirmation-overlay">
      <div className="booking-confirmation-content">
        {isBooked ? (
          <div>
            <h2>Appointment successfully booked!</h2>
            <button onClick={onCancel}>Close</button>
          </div>
        ) : (
          <div>
            <h2>Confirm appointment</h2>
            {error && <div className="booking-error">{error}</div>}
            <div>
              DATE: {formattedDate} {selectedSlot.startTime}-
              {selectedSlot.endTime}
            </div>
            <div>
              DOCTOR: {doctor.firstName} {doctor.lastName}
            </div>
            <div>SPECIALIZATION: {doctor.specialization}</div>
            <div className="booking-confirmation-buttons">
              <button onClick={bookAppointment} disabled={isSubmitting}>
                {isSubmitting ? "Booking..." : "Confirm appointment"}
              </button>
              <button onClick={onCancel}>Cancel</button>
            </div>
          </div>
        )}
      </div>
    </div>
  );
}
export default BookingConfirmationModal;
