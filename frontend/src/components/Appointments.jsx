import { useState, useEffect } from "react";
import RescheduleAppointmentModal from "./RescheduleAppointmentModal";
import "./Appointments.css";

function Appointments({ user }) {
  const [appointments, setAppointments] = useState([]);
  const [error, setError] = useState("");
  const [isLoading, setIsLoading] = useState(true);
  const [selectedAppointment, setSelectedAppointment] = useState(null);

  useEffect(() => {
    async function loadAppointments() {
      setError("");

      try {
        const response = await fetch(
          `http://localhost:8080/api/appointments/my`,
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
            "Failed to load your appointments. Please try again.",
          );
        }

        const data = await response.json();
        setAppointments(data);
        console.log("Appointments:", data);
      } catch (error) {
        console.error("Failed to load appointments:", error);
        setError(error.message);
      } finally {
        setIsLoading(false);
      }
    }
    loadAppointments();
  }, []);

  async function cancelAppointment(appointmentId) {
    setError("");

    try {
      const csrfResponse = await fetch("http://localhost:8080/api/auth/csrf", {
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

      const response = await fetch(
        `http://localhost:8080/api/appointments/${appointmentId}/cancel`,
        {
          method: "PATCH",
          credentials: "include",
          headers: {
            "X-XSRF-TOKEN": xsrfToken,
          },
        },
      );
      if (response.status === 401 || response.status === 403) {
        throw new Error("Something wrong. Please try again later");
      }

      if (!response.ok) {
        throw new Error("Failed cancel. Please try again.");
      }
      const updatedAppointment = await response.json();

      setAppointments((prevAppointments) =>
        prevAppointments.map((appointment) =>
          appointment.id === updatedAppointment.id
            ? updatedAppointment
            : appointment,
        ),
      );
    } catch (error) {
      setError(error.message);
    }
  }

  function handleRescheduleSuccess(updatedAppointment) {
    setAppointments((prevAppointments) =>
      prevAppointments.map((appointment) =>
        appointment.id === updatedAppointment.id
          ? updatedAppointment
          : appointment,
      ),
    );
    setSelectedAppointment(null);
  }

  return (
    <div className="appointments-container">
      <h1>APPOINTMENTS</h1>
      {isLoading ? (
        <h2>Loading appointments</h2>
      ) : error ? (
        <h2>{error}</h2>
      ) : appointments.length === 0 ? (
        <h2>You have no appointments.</h2>
      ) : (
        <div className="appointments-table-wrapper">
          <table className="appointments-table">
            <thead>
              <tr>
                <th>Doctor</th>
                <th>Specialization</th>
                <th>Date</th>
                <th>Time</th>
                <th>Status</th>
                <th>Comment</th>
                <th>Options</th>
              </tr>
            </thead>
            <tbody>
              {appointments.map((appointment) => (
                <tr
                  key={appointment.id}
                  className={`appointment-row ${appointment.status.toLowerCase()}`}
                >
                  <td>
                    {appointment.doctorFirstName} {appointment.doctorLastName}
                  </td>
                  <td>{appointment.specialization}</td>
                  <td>{appointment.date}</td>
                  <td>
                    {appointment.startTime} - {appointment.endTime}
                  </td>
                  <td>
                    <span
                      className={`appointment-status ${appointment.status.toLowerCase()}`}
                    >
                      {appointment.status}
                    </span>
                  </td>
                  <td>
                    {appointment.comment ? appointment.comment : "No comments"}
                  </td>
                  <td>
                    {appointment.status === "CREATED" && (
                      <>
                        <button
                          className="cancel-appointment-button"
                          onClick={() => cancelAppointment(appointment.id)}
                        >
                          Cancel
                        </button>
                        <button
                          className="reschedule-appointment-button"
                          onClick={() => setSelectedAppointment(appointment)}
                        >
                          Reschedule
                        </button>
                      </>
                    )}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
          {selectedAppointment && (
            <RescheduleAppointmentModal
              appointment={selectedAppointment}
              onClose={() => setSelectedAppointment(null)}
              onRescheduleSuccess={handleRescheduleSuccess}
              user={user}
            />
          )}
        </div>
      )}
    </div>
  );
}
export default Appointments;
