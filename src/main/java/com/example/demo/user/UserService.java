package com.example.demo.user;

import com.example.demo.common.PageResponse;
import com.example.demo.loan.LoanRepository;
import com.example.demo.model.User;
import com.example.demo.user.dto.UserRequest;
import com.example.demo.user.dto.UserResponse;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final LoanRepository loanRepository;

    public UserService(UserRepository userRepository, LoanRepository loanRepository) {
        this.userRepository = userRepository;
        this.loanRepository = loanRepository;
    }

    // @Transactional: email check ar save ek transaction e. Majhe error hole kichui save hoy na (rollback).
    @Transactional
    public UserResponse createUser(UserRequest request) {
        // Ekoi email e 2 jon user hobe na
        if (userRepository.existsByEmailIgnoreCase(request.email())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email " + request.email() + " is already used");
        }

        User user = new User();
        user.setName(request.name());
        user.setEmail(request.email());

        User saved = userRepository.save(user);
        return UserResponse.from(saved);
    }

    // readOnly = true: shudhu pori, kichu likhi na. Hibernate change khoje na, tai ektu fast.
    // Pagination: sob user na, ek page (jemon 20 jon). id diye sajano, tai page bodlale kew bad pore na.
    @Transactional(readOnly = true)
    public PageResponse<UserResponse> getUsers(int page, int size) {
        PageRequest pageRequest = PageRequest.of(page, size, Sort.by("id"));
        return PageResponse.from(userRepository.findAll(pageRequest).map(UserResponse::from));
    }

    @Transactional(readOnly = true)
    public UserResponse getUser(Long id) {
        return UserResponse.from(findUser(id));
    }

    // Update: name ar email bodlano
    @Transactional
    public UserResponse updateUser(Long id, UserRequest request) {
        User user = findUser(id);

        // Email ta onno kono user er hole 409. Nijer email abar dile somossa nai, tai "IdNot".
        if (userRepository.existsByEmailIgnoreCaseAndIdNot(request.email(), id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email " + request.email() + " is already used");
        }

        user.setName(request.name());
        user.setEmail(request.email());
        // save() lage na: transaction sesh e Hibernate nije UPDATE kore ("dirty checking")
        return UserResponse.from(user);
    }

    // Delete: user er kono loan thakle muche fela jabe na (loan er hishab harabe)
    @Transactional
    public void deleteUser(Long id) {
        // Row lock (FOR UPDATE): ek-i somoy keu ei user ke loan dite chaile wait korbe.
        // LoanService.createLoan o ei lock ney, tai "loan nai" dekhe muchte muchte notun loan dhukte pare na.
        User user = userRepository.findByIdForUpdate(id)
                .orElseThrow(() -> notFound(id));

        if (loanRepository.existsByUserId(id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "User " + id + " has loans, cannot delete");
        }
        userRepository.delete(user);
    }

    private User findUser(Long id) {
        return userRepository.findById(id).orElseThrow(() -> notFound(id));
    }

    private static ResponseStatusException notFound(Long id) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "User " + id + " not found");
    }
}
