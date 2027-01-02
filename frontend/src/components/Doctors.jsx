import { useState, useEffect } from "react";
import "./Doctors.css";
import AppointmentBookingModal from "./AppointmentBookingModal";
import { imagePath } from "../utils/imagePath";
import API_URL from "../utils/api";

const specializationImages = {
  FAMILY_DOCTOR: imagePath("images/familydoctor-iconjpg.jpg"),
  CARDIOLOGIST: imagePath("images/cardiologist-ikon.jpg"),
  DENTIST: imagePath("images/dentist-icon.jpg"),
  SURGEON: imagePath("images/surgery_ikon.jpg"),
  DERMATOLOGIST: imagePath("images/dermatolog-icon.jpg"),
  PEDIATRICIAN: imagePath("images/pediatrican_ikon.jpg"),
  NEUROLOGIST: imagePath("images/neurologist_ikon.jpg"),
};

function Doctors({
  selectedSpecialization,
  user,
  mode = "create",
  appointment,
  onRescheduleSuccess,
}) {
  const [doctorList, setDoctorList] = useState([]);
  const [selectedDoctor, setSelectedDoctor] = useState(null);
  const [bookingDoctor, setBookingDoctor] = useState(null);

  useEffect(() => {
    fetch(`${API_URL}/api/doctors`)
      .then((response) => response.json())
      .then((doctors) => {
        setDoctorList(doctors);
      })
      .catch((error) => {
        console.error("Error fetching doctors:", error);
      });
  }, []);

  const filteredDoctors = selectedSpecialization
    ? doctorList.filter(
        (doctor) => doctor.specialization === selectedSpecialization,
      )
    : doctorList;

  const sortedDoctors = [...filteredDoctors].sort((a, b) => {
    const specializationCompare = a.specialization.localeCompare(
      b.specialization,
    );

    if (specializationCompare !== 0) {
      return specializationCompare;
    }

    return a.lastName.localeCompare(b.lastName);
  });

  return (
    <section className="doctors-page">
      <h1 className="doctors-title">Our Doctors</h1>
      <p>
        Booking doctor:{" "}
        {bookingDoctor ? bookingDoctor.firstName : "Not selected"}
      </p>
      <div className="doctors-grid">
        {sortedDoctors.map((doctor) => (
          <article key={doctor.id}>
            <div className="doctor-card">
              <img
                src={specializationImages[doctor.specialization]}
                alt={doctor.specialization}
              />
              <p>{doctor.specialization}</p>
              <h3>{doctor.firstName + " " + doctor.lastName}</h3>
              <div className="doctor-actions">
                <button onClick={() => setSelectedDoctor(doctor)}>
                  Information
                </button>
                <button onClick={() => setBookingDoctor(doctor)}>
                  Book an appointment
                </button>
              </div>
            </div>
          </article>
        ))}
      </div>
      {selectedDoctor && (
        <div className="doctor-modal">
          <div className="doctor-modal-content">
            <h2>
              {selectedDoctor.firstName} {selectedDoctor.lastName}
            </h2>

            <p>Specialization: {selectedDoctor.specialization}</p>

            <button onClick={() => setSelectedDoctor(null)}>Close</button>
          </div>
        </div>
      )}
      {bookingDoctor && (
        <AppointmentBookingModal
          doctor={bookingDoctor}
          user={user}
          onClose={() => setBookingDoctor(null)}
          mode={mode}
          appointment={appointment}
          onRescheduleSuccess={onRescheduleSuccess}
        />
      )}
    </section>
  );
}
export default Doctors;
