import { imagePath } from "../utils/imagePath";

const specializationList = [
  {
    name: "Family Doctor",
    value: "FAMILY_DOCTOR",
    image: imagePath("/images/familydoctor-iconjpg.jpg"),
  },
  {
    name: "Cardiologist",
    value: "CARDIOLOGIST",
    image: imagePath("/images/cardiologist-ikon.jpg"),
  },
  {
    name: "Dentist",
    value: "DENTIST",
    image: imagePath("/images/dentist-icon.jpg"),
  },
  {
    name: "Surgeon",
    value: "SURGEON",
    image: imagePath("/images/surgery_ikon.jpg"),
  },
  {
    name: "Dermatologist",
    value: "DERMATOLOGIST",
    image: imagePath("/images/dermatolog-icon.jpg"),
  },
  {
    name: "Pediatrician",
    value: "PEDIATRICIAN",
    image: imagePath("/images/pediatrican_ikon.jpg"),
  },
  {
    name: "Neurologist",
    value: "NEUROLOGIST",
    image: imagePath("/images/neurologist_ikon.jpg"),
  },
];

function SpecializationSection({
  language,
  translations,
  onSpecializationSelect,
}) {
  return (
    <section>
      <h1 className="specializations-title">
        {translations[language].specializationsTitle}
      </h1>

      <div className="specializations-grid">
        {specializationList.map((specialization) => (
          <article
            key={specialization.name}
            onClick={() => {
              console.log("Selected:", specialization.value);
              onSpecializationSelect(specialization.value);
            }}
          >
            <img src={specialization.image} alt={specialization.name} />
            <h4>{specialization.name}</h4>
          </article>
        ))}
      </div>
    </section>
  );
}

export default SpecializationSection;
