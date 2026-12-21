import { useState, useEffect } from "react";

function Appointments() {
  const [appointments, setAppointments] = useState([]);
  const [error, setError] = useState("");
  const [isLoading, setIsLoading] = useState(true);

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

  return (
    <div>
      <h1>APPOINTMENTS</h1>
      {isLoading ? (
        <h2>Loading appointments</h2>
      ) : error ? (
        <h2>{error}</h2>
      ) : appointments.length === 0 ? (
        <h2>You have no appointments.</h2>
      ) : (
        <div>
          <table>
            <thead>
              <tr>
                <th>Doctor</th>
                <th>Specialization</th>
                <th>Date</th>
                <th>Time</th>
                <th>Status</th>
                <th>Comment</th>
              </tr>
            </thead>
            <tbody>
              {appointments.map((appointment) => (
                <tr key={appointment.id}>
                  <td>
                    {appointment.doctorFirstName} {appointment.doctorLastName}
                  </td>
                  <td>{appointment.specialization}</td>
                  <td>{appointment.date}</td>
                  <td>
                    {appointment.startTime} - {appointment.endTime}
                  </td>
                  <td>{appointment.status}</td>
                  <td>
                    {appointment.comment ? appointment.comment : "No coments"}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </div>
  );
}
export default Appointments;
