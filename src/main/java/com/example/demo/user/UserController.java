package com.example.demo.user;

import com.example.demo.common.PageResponse;
import com.example.demo.user.dto.UserRequest;
import com.example.demo.user.dto.UserResponse;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

// User CRUD:
//   Create  POST   /users        -> 201
//   Read    GET    /users        -> page kore list
//   Read    GET    /users/{id}   -> ek jon (na pele 404)
//   Update  PUT    /users/{id}   -> 200
//   Delete  DELETE /users/{id}   -> 204 (loan thakle 409)
@RestController
@RequestMapping("/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    // POST /users  { "name": "Rahim", "email": "rahim@example.com" }
    // 201 Created: notun kichu banano holo
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse createUser(@Valid @RequestBody UserRequest request) {
        return userService.createUser(request);
    }

    // GET /users?page=0&size=20   (page 0 theke shuru)
    // @Min/@Max: ?size=500 ba ?page=-1 dile 400
    @GetMapping
    public PageResponse<UserResponse> getUsers(
            @RequestParam(defaultValue = "0")
            @Min(value = 0, message = "page must be 0 or more") int page,

            @RequestParam(defaultValue = "20")
            @Min(value = 1, message = "size must be at least 1")
            @Max(value = PageResponse.MAX_SIZE, message = "size can be at most 100") int size) {
        return userService.getUsers(page, size);
    }

    // GET /users/5
    @GetMapping("/{id}")
    public UserResponse getUser(@PathVariable Long id) {
        return userService.getUser(id);
    }

    // PUT /users/5  { "name": "Rahim Uddin", "email": "rahim@example.com" }
    // PUT: puro user notun kore pathao (name, email duitai lagbe), POST er moto ek-i validation
    @PutMapping("/{id}")
    public UserResponse updateUser(@PathVariable Long id, @Valid @RequestBody UserRequest request) {
        return userService.updateUser(id, request);
    }

    // DELETE /users/5
    // 204 No Content: muche gese, ferot dewar moto kichu nai
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
    }
}
