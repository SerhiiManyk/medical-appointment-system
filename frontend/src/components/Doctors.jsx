import { useState, useEffect } from "react";
import "./Doctors.css";

const specializationImages = {
  FAMILY_DOCTOR: "/images/familydoctor-iconjpg.jpg",
  CARDIOLOGIST: "/images/cardiologist-ikon.jpg",
  DENTIST: "/images/dentist-icon.jpg",
  SURGEON: "/images/surgery_ikon.jpg",
  DERMATOLOGIST: "/images/dermatolog-icon.jpg",
  PEDIATRICIAN: "/images/pediatrican_ikon.jpg",
  NEUROLOGIST: "/images/neurologist_ikon.jpg",
};

function Doctors() {
  const [doctorList, setDoctorList] = useState([]);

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

  const sortedDoctors = [...doctorList].sort((a, b) => {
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
            </div>
          </article>
        ))}
      </div>
    </section>
  );
}
export default Doctors;
