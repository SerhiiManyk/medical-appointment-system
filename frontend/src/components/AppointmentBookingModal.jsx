import "./AppointmentBookingModal.css";

function AppointmentBookingModal({ doctor, onClose }) {
  return (
    <div className="appointment-modal" onClick={onClose}>
      <div
        className="appointment-modal-content"
        onClick={(event) => event.stopPropagation()}
      >
        <h1>
          {doctor.firstName} {doctor.lastName}
        </h1>
        <button onClick={onClose}>Close</button>
      </div>
    </div>
  );
}
export default AppointmentBookingModal;
