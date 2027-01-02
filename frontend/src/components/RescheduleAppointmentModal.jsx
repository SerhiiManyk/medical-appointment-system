import { useState, useEffect } from "react";
import Doctors from "./Doctors";
import "./RescheduleAppointmentModal.css";
import API_URL from "../utils/api";

function RescheduleAppointmentModal({
  appointment,
  onClose,
  onRescheduleSuccess,
  user,
}) {
  const [timeSlots, setTimeSlots] = useState([]);
  const [error, setError] = useState("");
  const [isLoading, setIsLoading] = useState(true);
  const [step, setStep] = useState("confirmation");

  useEffect(() => {
    async function loadTimeSlots() {
      setIsLoading(true);
      setError("");

      try {
        const response = await fetch(
          `${API_URL}/api/doctors/${appointment.doctorId}/timeslots/schedule`,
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
    <div className="appointment-modal" onClick={onClose}>
      <div
        className={`appointment-modal-content ${
          step === "confirmation" ? "reschedule-confirmation-content" : ""
        }`}
        onClick={(event) => event.stopPropagation()}
      >
        {step === "confirmation" ? (
          <>
            <h1>RescheduleAppointmen?</h1>
            <p className="reschedule-warning">
              Please note: If you confirm the rescheduling, your current
              appointment will be cancelled and replaced with the new one.
            </p>
          </>
        ) : step === "doctorChange" ? (
          <Doctors
            selectedSpecialization={appointment.specialization}
            user={user}
            mode="reschedule"
            appointment={appointment}
            onRescheduleSuccess={onRescheduleSuccess}
          />
        ) : (
          <div>{step}</div>
        )}
        {step === "confirmation" && (
          <button onClick={() => setStep("doctorChange")}>Confirm</button>
        )}
        <button onClick={onClose}>Cancel</button>
      </div>
    </div>
  );
}
export default RescheduleAppointmentModal;
