import { useState, useEffect } from "react";
import Doctors from "./Doctors";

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
      <div>
        {step === "confirmation" ? (
          <h1>RescheduleAppointmen?</h1>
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
      </div>
      <button onClick={() => setStep("doctorChange")}>Confirm</button>
      <button onClick={onClose}>Cancel</button>
    </div>
  );
}
export default RescheduleAppointmentModal;
