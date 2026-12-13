import { useState } from "react";
import "./BookingConfirmationModal.css";

function BookingConfirmationModal({ doctor, selectedSlot, onCancel, user }) {
  console.log("Patient ID:", user.id);
  console.log("Doctor ID:", doctor.id);
  console.log("TimeSlot ID:", selectedSlot.id);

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
    const csrfResponse = await fetch("http://localhost:8080/api/auth/csrf", {
      credentials: "include",
    });

    if (!csrfResponse.ok) {
      console.error("Unable to initialize CSRF");
      return;
    }

    const cookies = document.cookie;
    const xsrfCookie = cookies
      .split("; ")
      .find((cookie) => cookie.startsWith("XSRF-TOKEN="));
    const xsrfToken = xsrfCookie?.split("=")[1];

    if (!xsrfToken) {
      console.error("CSRF token is missing");
      return;
    }

    const response = await fetch("http://localhost:8080/api/appointments", {
      method: "POST",
      credentials: "include",
      headers: {
        "Content-Type": "application/json",
        "X-XSRF-TOKEN": xsrfToken,
      },
      body: JSON.stringify(appointmentData),
    });
  }

  return (
    <div className="booking-confirmation-overlay">
      <div className="booking-confirmation-content">
        <h2>Confirm appointment</h2>
        <div>
          DATE: {formattedDate} {selectedSlot.startTime}-{selectedSlot.endTime}
        </div>
        <div>
          DOCTOR: {doctor.firstName} {doctor.lastName}
        </div>
        <div>SPECIALIZATION: {doctor.specialization}</div>
        <button onClick={bookAppointment}>Confirm appointment</button>
        <button onClick={onCancel}>Cancel</button>
      </div>
    </div>
  );
}
export default BookingConfirmationModal;
