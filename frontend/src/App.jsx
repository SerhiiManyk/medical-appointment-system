import { useState, useEffect } from "react";
import "./App.css";
import SpecializationSection from "./components/SpecializationSection";
import Login from "./components/Login";
import Register from "./components/Register";
import EditProfile from "./components/EditProfile";
import Doctors from "./components/Doctors";
import { translations } from "./translations";
import Appointments from "./components/Appointments";
import API_URL from "./utils/api";

function App() {
  const [language, setLanguage] = useState("en");
  const [showLogin, setShowLogin] = useState(false);
  const [user, setUser] = useState(null);
  const [showRegister, setShowRegister] = useState(false);
  const [showEditProfile, setShowEditProfile] = useState(false);
  const [showDoctors, setShowDoctors] = useState(false);
  const [selectedSpecialization, setSelectedSpecialization] = useState(null);
  const [showBookingInfo, setShowBookingInfo] = useState(false);
  const [showAppointments, setShowAppointments] = useState(false);

  useEffect(() => {
    async function checkSession() {
      try {
        const response = await fetch(`${API_URL}/api/auth/me`, {
          method: "GET",
          credentials: "include",
        });
        if (response.status === 401 || response.status === 403) {
          setUser(null);
          return;
        } else if (!response.ok) {
          console.error("ERROR RESPONSE");
          setUser(null);
          return;
        } else {
          const authResponse = await response.json();
          console.log("Auth user:", authResponse);
          setUser(authResponse);
        }
      } catch (error) {
        console.error(error);
        setUser(null);
      }
    }
    checkSession();
  }, []);

  function handleLoginSuccess(authResponse) {
    setUser(authResponse);
    setShowLogin(false);
    console.log("Login user:", authResponse);
  }

  async function handleLogout() {
    try {
      const csrfResponse = await fetch(`${API_URL}/api/auth/csrf`, {
        credentials: "include",
      });

      if (!csrfResponse.ok) {
        console.error("Unable to initialize CSRF");
        return;
      }

      const cookies = document.cookie;
      const xsrfCookie = cookies
        .split("; ")
        .find((cookie) => cookie.startsWith("XSRF-TOKEN="));
      const xsrfToken = xsrfCookie?.split("=")[1];

      const response = await fetch(`${API_URL}/api/auth/logout`, {
        method: "POST",
        credentials: "include",
        headers: {
          "X-XSRF-TOKEN": xsrfToken,
        },
      });

      if (!response.ok) {
        console.error("Logout failed:", response.status);
        return;
      }

      setUser(null);
      setShowLogin(false);
      setShowRegister(false);
      setShowEditProfile(false);
      setShowDoctors(false);
      setShowAppointments(false);
    } catch (error) {
      console.error("Logout error:", error);
    }
  }

  function onBack() {
    setShowEditProfile(false);
  }

  function backToHomePage() {
    setShowLogin(false);
    setShowRegister(false);
    setShowEditProfile(false);
    setShowDoctors(false);
    setShowAppointments(false);
  }

  function handleSpecializationSelect(specialization) {
    setSelectedSpecialization(specialization);
    setShowDoctors(true);
  }

  return (
    <>
      <header>
        <div className="logo">
          <img
            src={`${import.meta.env.BASE_URL}images/ikon-header.jpg`}
            alt="Medical logo"
          />
          <h1>{translations[language].title}</h1>
        </div>

        {user && (
          <>
            <div className="user-name">
              {`${user.firstName} ${user.lastName}`}
            </div>
            <div className="user-role">{user.role}</div>
          </>
        )}

        <nav>
          <button onClick={backToHomePage}>
            {translations[language].home}
          </button>

          <button
            onClick={() => {
              if (!user) {
                setShowRegister(true);
                setShowLogin(false);
                setShowEditProfile(false);
              } else if (user.role === "PATIENT") {
                setShowEditProfile(true);
                setShowRegister(false);
                setShowLogin(false);
                setShowAppointments(false);
              }
            }}
          >
            {!user && translations[language].register}

            {user &&
              user.role === "PATIENT" &&
              translations[language].editProfile}
          </button>
          <button
            onClick={() => {
              setShowRegister(false);
              setShowLogin(false);
              setShowEditProfile(false);
              setSelectedSpecialization(null);
              setShowDoctors(true);
              setShowAppointments(false);
            }}
          >
            {translations[language].doctors}
          </button>
          <button
            onClick={() => {
              if (!user || user.role !== "PATIENT") {
                return;
              }
              setShowAppointments(true);
              setShowRegister(false);
              setShowLogin(false);
              setShowEditProfile(false);
              setSelectedSpecialization(null);
              setShowDoctors(false);
            }}
          >
            {translations[language].appointments}
          </button>
          <button
            onClick={() => {
              if (user) {
                handleLogout();
              } else {
                setShowLogin(true);
                setShowRegister(false);
              }
            }}
          >
            {user
              ? translations[language].logout
              : translations[language].login}
          </button>
        </nav>

        <div className="language-switcher">
          <button onClick={() => setLanguage("en")}>🇬🇧</button>
          <button onClick={() => setLanguage("pl")}>🇵🇱</button>
          <button onClick={() => setLanguage("uk")}>🇺🇦</button>
        </div>
      </header>

      <main>
        {showLogin ? (
          <Login onLogin={handleLoginSuccess} />
        ) : showRegister ? (
          <Register language={language} translations={translations} />
        ) : showEditProfile ? (
          <EditProfile
            language={language}
            translations={translations}
            onBack={onBack}
            user={user}
            setUser={setUser}
          />
        ) : showDoctors ? (
          <Doctors
            selectedSpecialization={selectedSpecialization}
            user={user}
          />
        ) : showAppointments ? (
          <Appointments user={user} />
        ) : (
          <>
            <section className="hero">
              <h2>{translations[language].welcome}</h2>
              <p>{translations[language].description}</p>
              <button onClick={() => setShowBookingInfo(true)}>
                {translations[language].howToBookAppointment}
              </button>
            </section>

            {showBookingInfo && (
              <div className="booking-modal">
                <div className="booking-modal-content">
                  <h2>{translations[language].howToBookAppointment}</h2>
                  <ol>
                    <li>{translations[language].bookingStep1}</li>
                    <li>{translations[language].bookingStep2}</li>
                    <li>{translations[language].bookingStep3}</li>
                    <li>{translations[language].bookingStep4}</li>
                  </ol>
                  <button onClick={() => setShowBookingInfo(false)}>
                    {translations[language].close}
                  </button>
                </div>
              </div>
            )}

            <SpecializationSection
              language={language}
              translations={translations}
              onSpecializationSelect={handleSpecializationSelect}
            />
          </>
        )}
      </main>
    </>
  );
}

export default App;
