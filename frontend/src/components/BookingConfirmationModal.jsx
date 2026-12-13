import { useState } from "react";
import "./BookingConfirmationModal.css";

function BookingConfirmationModal({ doctor, selectedSlot, onCancel }) {
  const formattedDate = new Date(
    selectedSlot.date + "T00:00:00",
  ).toLocaleDateString("en-GB", {
    day: "numeric",
    month: "long",
    year: "numeric",
  });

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
        <button onClick={onCancel}>Confirm appointment</button>
        <button onClick={onCancel}>Cancel</button>
      </div>
    </div>
  );
}
export default BookingConfirmationModal;
