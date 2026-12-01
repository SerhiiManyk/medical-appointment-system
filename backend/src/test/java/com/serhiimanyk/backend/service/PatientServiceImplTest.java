package com.serhiimanyk.backend.service;

import com.serhiimanyk.backend.dto.request.PatientUpdateRequest;
import com.serhiimanyk.backend.entity.Doctor;
import com.serhiimanyk.backend.entity.Patient;
import com.serhiimanyk.backend.exception.EmailAlreadyExistsException;
import com.serhiimanyk.backend.exception.PatientNotFoundException;
import com.serhiimanyk.backend.mapper.PatientMapper;
import com.serhiimanyk.backend.repository.PatientRepository;
import com.serhiimanyk.backend.service.impl.PatientServiceImpl;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class PatientServiceImplTest {

    private Patient patient;

    @InjectMocks
    PatientServiceImpl patientService;

    @Mock
    PatientRepository patientRepository;

    @Mock
    PasswordEncoder passwordEncoder;

    @Mock
    PatientMapper patientMapper;

    @BeforeEach
    public void setup() {

        patient = new Patient();
        patient.setId(1L);
        patient.setEmail("patient@test.com");
        patient.setPassword("password");

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(
                        patient.getEmail(),
                        "password",
                        List.of(new SimpleGrantedAuthority("ROLE_PATIENT"))
                )
        );
    }

    @AfterEach
    public void cleanContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    public void getPatientByEmail_shouldReturnPatientSuccessfully() {

        when(patientRepository.findByEmail(patient.getEmail())).thenReturn(Optional.of(patient));

        Patient result = patientService.getPatientByEmail(patient.getEmail());

        assertEquals(patient, result);

        verify(patientRepository, times(1)).findByEmail(patient.getEmail());
    }

    @Test
    public void getPatientByEmail_shouldThrowExceptionWhenPatientNotFound() {

        when(patientRepository.findByEmail(patient.getEmail())).thenReturn(Optional.empty());

        PatientNotFoundException exception = assertThrows(PatientNotFoundException.class,
                () -> patientService.getPatientByEmail(patient.getEmail()));

        assertEquals("Patient with email " + patient.getEmail() + " is not found", exception.getMessage());

        verify(patientRepository, times(1)).findByEmail(patient.getEmail());
    }

    @Test
    public void getPatientById_shouldReturnPatientSuccessfully() {

        when(patientRepository.findByEmail(patient.getEmail())).thenReturn(Optional.of(patient));
        when(patientRepository.findById(patient.getId())).thenReturn(Optional.of(patient));

        Patient result = patientService.getPatientById(patient.getId());

        assertEquals(patient, result);

        verify(patientRepository, times(1)).findById(patient.getId());
        verify(patientRepository, times(1)).findByEmail(patient.getEmail());
    }

    @Test
    public void getPatientById_shouldThrowExceptionWhenPatientNotFound() {

        when(patientRepository.findByEmail(patient.getEmail())).thenReturn(Optional.of(patient));
        when(patientRepository.findById(patient.getId())).thenReturn(Optional.empty());

        PatientNotFoundException exception = assertThrows(PatientNotFoundException.class,
                () -> patientService.getPatientById(patient.getId()));

        assertEquals("Patient with id " + patient.getId() + " is not found", exception.getMessage());

        verify(patientRepository, times(1)).findById(patient.getId());
        verify(patientRepository, times(1)).findByEmail(patient.getEmail());
    }

    @Test
    public void getAllPatients_shouldReturnPatientsSuccessfully() {

        Patient patient1 = new Patient();
        patient1.setId(2L);

        List<Patient> patientList = List.of(patient1, patient);

        when(patientRepository.findAll()).thenReturn(patientList);

        List<Patient> result = patientService.getAllPatients();

        assertEquals(patientList, result);
        verify(patientRepository, times(1)).findAll();
    }

    @Test
    public void getAllPatients_shouldReturnEmptyListWhenNoPatientsFound() {

        when(patientRepository.findAll()).thenReturn(List.of());

        List<Patient> result = patientService.getAllPatients();

        assertEquals(0, result.size());
        verify(patientRepository, times(1)).findAll();
    }

    @Test
    public void createPatient_shouldCreatePatientSuccessfully() {

        when(passwordEncoder.encode(patient.getPassword())).thenReturn("password_encoded");
        when(patientRepository.save(patient)).thenReturn(patient);
        when(patientRepository.existsByEmail(patient.getEmail())).thenReturn(false);

        Patient result = patientService.createPatient(patient);

        assertEquals("password_encoded", result.getPassword());
        assertEquals(patient, result);

        verify(passwordEncoder, times(1)).encode("password");
        verify(patientRepository, times(1)).existsByEmail(patient.getEmail());
        verify(patientRepository, times(1)).save(patient);
    }

    @Test
    public void createPatient_shouldThrowExceptionWhenEmailAlreadyExists() {

        when(patientRepository.existsByEmail(patient.getEmail())).thenReturn(true);

        EmailAlreadyExistsException exception = assertThrows(EmailAlreadyExistsException.class,
                () -> patientService.createPatient(patient));

        assertEquals("Patient with email " + patient.getEmail() + " already exists", exception.getMessage());
        verify(patientRepository, times(1)).existsByEmail(patient.getEmail());
        verify(patientRepository, never()).save(any());
    }

    @Test
    public void updatePatient_shouldUpdatePatientSuccessfullyWhenEmailIsUnchanged() {

        PatientUpdateRequest updatePatient = new PatientUpdateRequest();
        updatePatient.setEmail(patient.getEmail());

        when(patientRepository.findByEmail(patient.getEmail())).thenReturn(Optional.of(patient));
        when(patientRepository.findById(patient.getId())).thenReturn(Optional.of(patient));
        when(patientRepository.save(patient)).thenReturn(patient);

        Patient result = patientService.updatePatient(updatePatient, patient.getId());


        assertEquals(patient, result);

        verify(patientRepository, times(1)).findById(patient.getId());
        verify(patientRepository, never()).existsByEmailAndIdNot(patient.getEmail(), patient.getId());
        verify(patientMapper, times(1)).updatePatientFromRequest(updatePatient, patient);
        verify(patientRepository, times(1)).save(patient);
        verify(passwordEncoder, never()).encode(patient.getPassword());
        verify(patientRepository, times(1)).findByEmail(patient.getEmail());
    }

    @Test
    public void updatePatient_shouldUpdatePatientSuccessfullyWhenEmailIsChanged() {

        PatientUpdateRequest updatePatient = new PatientUpdateRequest();
        updatePatient.setEmail("change@test.com");

        when(patientRepository.findByEmail(patient.getEmail())).thenReturn(Optional.of(patient));
        when(patientRepository.findById(patient.getId())).thenReturn(Optional.of(patient));
        when(patientRepository.save(patient)).thenReturn(patient);
        when(patientRepository.existsByEmailAndIdNot(updatePatient.getEmail(), patient.getId())).thenReturn(false);

        Patient result = patientService.updatePatient(updatePatient, patient.getId());

        assertEquals(patient, result);
        verify(patientRepository, times(1)).findById(patient.getId());
        verify(patientRepository, times(1)).existsByEmailAndIdNot(updatePatient.getEmail(), patient.getId());
        verify(patientMapper, times(1)).updatePatientFromRequest(updatePatient, patient);
        verify(patientRepository, times(1)).save(patient);
        verify(passwordEncoder, never()).encode(patient.getPassword());
        verify(patientRepository, times(1)).findByEmail(patient.getEmail());
    }

    @Test
    public void updatePatient_shouldThrowExceptionWhenNewEmailAlreadyExists() {

        PatientUpdateRequest updatePatient = new PatientUpdateRequest();
        updatePatient.setEmail("change@test.com");

        when(patientRepository.findByEmail(patient.getEmail())).thenReturn(Optional.of(patient));
        when(patientRepository.findById(patient.getId())).thenReturn(Optional.of(patient));
        when(patientRepository.existsByEmailAndIdNot(updatePatient.getEmail(), patient.getId())).thenReturn(true);

        EmailAlreadyExistsException exception = assertThrows(EmailAlreadyExistsException.class,
                () -> patientService.updatePatient(updatePatient, patient.getId()));

        assertEquals("Patient with email " + updatePatient.getEmail() + " already exists", exception.getMessage());
        verify(patientRepository, times(1)).findById(patient.getId());
        verify(patientRepository, never()).save(any());
        verify(patientRepository, times(1)).existsByEmailAndIdNot(updatePatient.getEmail(), patient.getId());
        verify(patientRepository, times(1)).findByEmail(patient.getEmail());
    }

    @Test
    public void updatePatient_shouldThrowExceptionWhenPatientNotFound() {

        PatientUpdateRequest updatePatient = new PatientUpdateRequest();
        updatePatient.setEmail("change@test.com");

        when(patientRepository.findByEmail(patient.getEmail())).thenReturn(Optional.of(patient));
        when(patientRepository.findById(patient.getId())).thenReturn(Optional.empty());

        PatientNotFoundException exception = assertThrows(PatientNotFoundException.class,
                () -> patientService.updatePatient(updatePatient, patient.getId()));

        assertEquals("Patient with id " + patient.getId() + " is not found", exception.getMessage());

        verify(patientRepository, times(1)).findById(patient.getId());
        verify(patientRepository, never()).save(any());
        verify(patientRepository, times(1)).findByEmail(patient.getEmail());
    }

    @Test
    public void updatePatient_shouldEncodeNewPasswordWhenCurrentPasswordIsCorrect(){

        PatientUpdateRequest updatePatient = new PatientUpdateRequest();
        updatePatient.setCurrentPassword("newPassword");
        updatePatient.setNewPassword("newPassword1");

        when(patientRepository.findByEmail(patient.getEmail())).thenReturn(Optional.of(patient));
        when(patientRepository.findById(patient.getId())).thenReturn(Optional.of(patient));
        when(passwordEncoder.encode(updatePatient.getNewPassword())).thenReturn("newPassword_encoded");
        when(patientRepository.save(patient)).thenReturn(patient);
        when(passwordEncoder.matches(updatePatient.getCurrentPassword(), patient.getPassword())).thenReturn(true);

        Patient result = patientService.updatePatient(updatePatient, patient.getId());

        assertEquals(patient, result);
        assertEquals("newPassword_encoded", result.getPassword());

        verify(patientRepository, times(1)).findById(patient.getId());
        verify(patientRepository, never()).existsByEmailAndIdNot(patient.getEmail(), patient.getId());
        verify(patientMapper, times(1)).updatePatientFromRequest(updatePatient, patient);
        verify(patientRepository, times(1)).save(patient);
        verify(passwordEncoder, times(1)).encode(updatePatient.getNewPassword());
    }

    @Test
    public void updatePatient_shouldThrowAccessDeniedExceptionWhenDoctorUpdatesPatient(){

        Doctor doctor = new Doctor();
        doctor.setId(1L);
        doctor.setEmail("doctorTest@mail.com");
        doctor.setPassword("password");

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(
                        doctor.getEmail(),
                        "password",
                        List.of(new SimpleGrantedAuthority("ROLE_DOCTOR"))
                )
        );

        PatientUpdateRequest updatePatient = new PatientUpdateRequest();

        AccessDeniedException exception = assertThrows(AccessDeniedException.class,
                () -> patientService.updatePatient(updatePatient, patient.getId()));

        verify(patientRepository, never()).save(any());
    }

    @Test
    public void deletePatientById_shouldDeletePatientSuccessfully() {

        when(patientRepository.findByEmail(patient.getEmail())).thenReturn(Optional.of(patient));
        when(patientRepository.findById(patient.getId())).thenReturn(Optional.of(patient));

        patientService.deletePatientById(patient.getId());

        verify(patientRepository, times(1)).delete(patient);
        verify(patientRepository, times(1)).findById(patient.getId());
    }

    @Test
    public void deletePatientById_shouldThrowExceptionWhenPatientNotFound() {

        when(patientRepository.findByEmail(patient.getEmail())).thenReturn(Optional.of(patient));
        when(patientRepository.findById(patient.getId())).thenReturn(Optional.empty());

        PatientNotFoundException exception = assertThrows(PatientNotFoundException.class,
                () -> patientService.deletePatientById(patient.getId()));

        assertEquals("Patient with id " + patient.getId() + " is not found", exception.getMessage());

        verify(patientRepository, times(1)).findById(patient.getId());
        verify(patientRepository, never()).delete(any());
    }

    @Test
    public void deletePatientById_shouldThrowAccessDeniedExceptionWhenDoctorDeletesPatient(){

        Doctor doctor = new Doctor();
        doctor.setId(1L);
        doctor.setEmail("doctorTest@mail.com");
        doctor.setPassword("password");

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(
                        doctor.getEmail(),
                        "password",
                        List.of(new SimpleGrantedAuthority("ROLE_DOCTOR"))
                )
        );

        AccessDeniedException exception = assertThrows(AccessDeniedException.class,
                () -> patientService.deletePatientById(patient.getId()));

        verify(patientRepository, never()).delete(any());
    }

    @Test
    public void deletePatientById_shouldThrowAccessDeniedExceptionWhenPatientDeletesAnotherPatient(){

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(
                        patient.getEmail(),
                        patient.getPassword(),
                        List.of(new SimpleGrantedAuthority("ROLE_PATIENT"))
                )
        );

        when(patientRepository.findByEmail(patient.getEmail())).thenReturn(Optional.of(patient));

        AccessDeniedException exception = assertThrows(AccessDeniedException.class,
                () -> patientService.deletePatientById(2L));

        verify(patientRepository, never()).delete(any());
    }
}
