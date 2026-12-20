package com.campuscare.service;

import com.campuscare.dto.AuthDtos.*;
import com.campuscare.entity.*;
import com.campuscare.exception.BadRequestException;
import com.campuscare.exception.ResourceNotFoundException;
import com.campuscare.repository.*;
import com.campuscare.security.JwtService;
import com.campuscare.security.UserPrincipal;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.Year;

@Service
public class AuthService {

    private final AuthenticationManager authManager;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;
    private final UserRepository userRepo;
    private final RoleRepository roleRepo;
    private final DepartmentRepository deptRepo;
    private final CourseRepository courseRepo;
    private final StudentProfileRepository studentProfileRepo;
    private final FacultyProfileRepository facultyProfileRepo;
    private final AuditService auditService;
    private final String allowedDomain;
    private final String facultyInviteCode;

    public AuthService(
            AuthenticationManager authManager,
            JwtService jwtService,
            PasswordEncoder passwordEncoder,
            UserRepository userRepo,
            RoleRepository roleRepo,
            DepartmentRepository deptRepo,
            CourseRepository courseRepo,
            StudentProfileRepository studentProfileRepo,
            FacultyProfileRepository facultyProfileRepo,
            AuditService auditService,
            @Value("${campuscare.allowed-email-domain:campuscare.edu}") String allowedDomain,
            @Value("${campuscare.faculty.invite-code:FACULTY2026}") String facultyInviteCode) {
        this.authManager = authManager;
        this.jwtService = jwtService;
        this.passwordEncoder = passwordEncoder;
        this.userRepo = userRepo;
        this.roleRepo = roleRepo;
        this.deptRepo = deptRepo;
        this.courseRepo = courseRepo;
        this.studentProfileRepo = studentProfileRepo;
        this.facultyProfileRepo = facultyProfileRepo;
        this.auditService = auditService;
        this.allowedDomain = allowedDomain.toLowerCase();
        this.facultyInviteCode = facultyInviteCode;
    }

    @Transactional
    public AuthResponse login(LoginRequest req) {
        String email = req.email().trim().toLowerCase();
        Authentication auth = authManager.authenticate(
                new UsernamePasswordAuthenticationToken(email, req.password()));
        UserPrincipal principal = (UserPrincipal) auth.getPrincipal();
        User user = userRepo.findById(principal.getId())
                .orElseThrow(() -> new ResourceNotFoundException("User account not found."));
        user.setLastLoginAt(Instant.now());
        userRepo.save(user);
        auditService.log(user, "USER_LOGIN", "USER", user.getId(), "Signed in successfully.");
        String token = jwtService.generateToken(principal);
        return new AuthResponse(token, toSummaryDto(user));
    }

    @Transactional
    public AuthResponse registerStudent(RegisterRequest req) {
        String email = req.email().trim().toLowerCase();
        if (!email.endsWith("@" + allowedDomain)) {
            throw new BadRequestException("Registration requires a valid @" + allowedDomain + " email address.");
        }
        if (userRepo.existsByEmailIgnoreCase(email)) {
            throw new BadRequestException("An account with this email already exists.");
        }
        if (studentProfileRepo.existsByRegisterNumberIgnoreCase(req.registerNumber().trim())) {
            throw new BadRequestException("This register number is already registered.");
        }

        Role studentRole = roleRepo.findByName("ROLE_STUDENT")
                .orElseThrow(() -> new ResourceNotFoundException("ROLE_STUDENT missing in database."));

        User user = new User();
        user.setFullName(req.fullName().trim());
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(req.password()));
        user.setRole(studentRole);
        user.setPhone(req.phone());
        user.setIsActive(true);
        if (req.departmentId() != null) {
            user.setDepartment(deptRepo.findById(req.departmentId()).orElse(null));
        }
        user = userRepo.save(user);

        StudentProfile sp = new StudentProfile();
        sp.setUser(user);
        sp.setRegisterNumber(req.registerNumber().trim().toUpperCase());
        sp.setSemester(req.semester() != null && !req.semester().isBlank() ? req.semester() : "1st Semester");
        sp.setAcademicYear(Year.now().getValue() + "-" + (Year.now().getValue() + 1));
        sp.setGraduationYear(Year.now().getValue() + 3);
        if (req.courseId() != null) {
            sp.setCourse(courseRepo.findById(req.courseId()).orElse(null));
        }
        studentProfileRepo.save(sp);

        auditService.log(user, "STUDENT_REGISTER", "USER", user.getId(), "New student account registered.");
        String token = jwtService.generateToken(new UserPrincipal(user));
        return new AuthResponse(token, toSummaryDto(user));
    }

    @Transactional
    public AuthResponse registerTeacher(RegisterTeacherRequest req) {
        if (!facultyInviteCode.equals(req.inviteCode().trim())) {
            throw new BadRequestException("Invalid faculty access code. Contact the administrator.");
        }
        String email = req.email().trim().toLowerCase();
        if (!email.endsWith("@" + allowedDomain)) {
            throw new BadRequestException("Teacher registration requires a valid @" + allowedDomain + " email address.");
        }
        if (userRepo.existsByEmailIgnoreCase(email)) {
            throw new BadRequestException("An account with this email already exists.");
        }
        if (facultyProfileRepo.existsByEmployeeIdIgnoreCase(req.employeeId().trim())) {
            throw new BadRequestException("This employee ID is already registered.");
        }

        Role teacherRole = roleRepo.findByName("ROLE_TEACHER")
                .orElseThrow(() -> new ResourceNotFoundException("ROLE_TEACHER missing in database."));

        User user = new User();
        user.setFullName(req.fullName().trim());
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(req.password()));
        user.setRole(teacherRole);
        user.setPhone(req.phone());
        user.setIsActive(true);
        if (req.departmentId() != null) {
            user.setDepartment(deptRepo.findById(req.departmentId()).orElse(null));
        }
        user = userRepo.save(user);

        FacultyProfile fp = new FacultyProfile();
        fp.setUser(user);
        fp.setEmployeeId(req.employeeId().trim().toUpperCase());
        fp.setDesignation(req.designation() != null && !req.designation().isBlank() ? req.designation().trim() : "Assistant Professor");
        facultyProfileRepo.save(fp);

        auditService.log(user, "TEACHER_REGISTER", "USER", user.getId(), "New faculty account registered with invite code.");
        String token = jwtService.generateToken(new UserPrincipal(user));
        return new AuthResponse(token, toSummaryDto(user));
    }

    public UserSummaryDto getMe(Long userId) {
        User user = userRepo.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));
        return toSummaryDto(user);
    }

    @Transactional
    public UserSummaryDto updateProfile(Long userId, ProfileUpdateRequest req) {
        User user = userRepo.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));
        user.setFullName(req.fullName().trim());
        user.setPhone(req.phone());
        userRepo.save(user);
        if (req.semester() != null && !req.semester().isBlank()) {
            studentProfileRepo.findByUserId(userId).ifPresent(sp -> {
                sp.setSemester(req.semester());
                studentProfileRepo.save(sp);
            });
        }
        auditService.log(user, "PROFILE_UPDATE", "USER", userId, "Updated personal profile.");
        return toSummaryDto(user);
    }

    @Transactional
    public void changePassword(Long userId, ChangePasswordRequest req) {
        User user = userRepo.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));
        if (!passwordEncoder.matches(req.currentPassword(), user.getPasswordHash())) {
            throw new BadRequestException("Current password is incorrect.");
        }
        user.setPasswordHash(passwordEncoder.encode(req.newPassword()));
        userRepo.save(user);
        auditService.log(user, "PASSWORD_CHANGE", "USER", userId, "Password updated securely.");
    }

    public UserSummaryDto toSummaryDto(User u) {
        StudentProfile sp = studentProfileRepo.findByUserId(u.getId()).orElse(null);
        FacultyProfile fp = facultyProfileRepo.findByUserId(u.getId()).orElse(null);
        return new UserSummaryDto(
                u.getId(),
                u.getFullName(),
                u.getEmail(),
                u.getRole().getName(),
                u.getDepartment() != null ? u.getDepartment().getId() : null,
                u.getDepartment() != null ? u.getDepartment().getName() : null,
                u.getPhone(),
                u.getIsActive(),
                sp != null ? sp.getRegisterNumber() : null,
                sp != null && sp.getCourse() != null ? sp.getCourse().getName() : null,
                sp != null ? sp.getSemester() : null,
                sp != null ? sp.getAcademicYear() : null,
                sp != null && sp.getAttendancePercentage() != null ? sp.getAttendancePercentage().toPlainString() : null,
                sp != null ? sp.getGraduationYear() : null,
                fp != null ? fp.getEmployeeId() : null,
                fp != null ? fp.getDesignation() : null
        );
    }
}
