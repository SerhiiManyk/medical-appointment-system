import { useState, useEffect } from "react";
import "./Doctors.css";
import AppointmentBookingModal from "./AppointmentBookingModal";

const specializationImages = {
  FAMILY_DOCTOR: "/images/familydoctor-iconjpg.jpg",
  CARDIOLOGIST: "/images/cardiologist-ikon.jpg",
  DENTIST: "/images/dentist-icon.jpg",
  SURGEON: "/images/surgery_ikon.jpg",
  DERMATOLOGIST: "/images/dermatolog-icon.jpg",
  PEDIATRICIAN: "/images/pediatrican_ikon.jpg",
  NEUROLOGIST: "/images/neurologist_ikon.jpg",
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
    fetch("http://localhost:8080/api/doctors")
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
