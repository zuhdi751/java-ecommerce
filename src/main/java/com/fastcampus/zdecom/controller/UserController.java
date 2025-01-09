package com.fastcampus.zdecom.controller;

import com.fastcampus.zdecom.common.errors.ForbiddenAccessException;
import com.fastcampus.zdecom.model.UserInfo;
import com.fastcampus.zdecom.model.UserResponse;
import com.fastcampus.zdecom.model.UserUpdateRequest;
import com.fastcampus.zdecom.service.UserService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.Objects;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
@SecurityRequirement(name = "Bearer")
public class UserController {

    private final UserService userService;

    @GetMapping("/me")
    public ResponseEntity<UserResponse> me() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserInfo userInfo = (UserInfo) authentication.getPrincipal();

        UserResponse userResponse = UserResponse.fromUserAndRoles(userInfo.getUser(), userInfo.getRoles());

        return ResponseEntity.ok(userResponse);
    }

    @PutMapping("/{id}")
    public ResponseEntity<UserResponse> updateUser (
            @PathVariable Long id,
            @Valid @RequestBody UserUpdateRequest updateRequest
    ) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserInfo userInfo = (UserInfo) authentication.getPrincipal();

        // validation to make sure only admin can update user
        boolean isAdmin = userInfo.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN"));
        if (userInfo.getUser().getUserId() != id && !isAdmin) {
            throw new ForbiddenAccessException("User: " + userInfo.getUsername() + " is not allowed to update.");
        }

        UserResponse updatedUser = userService.updateUser(id, updateRequest);
        return ResponseEntity.ok(updatedUser);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteUser(@PathVariable Long id) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserInfo userInfo = (UserInfo) authentication.getPrincipal();

        // if (userInfo.getUser().getUserId() != id &&
        // !userInfo.getAuthorities().contains("ROLE_ADMIN")) {
        // throw new ForbiddenAccessException("user " + userInfo.getUsername() + " not
        // allowed to delete");
        // }

        // Check if the user is trying to delete themselves or lacks the ADMIN role
        boolean isAdmin = userInfo.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN"));

        if (!Objects.equals(userInfo.getUser().getUserId(), id) && !isAdmin) {
            throw new ForbiddenAccessException("User " + userInfo.getUsername() + " is not allowed to delete.");
        }

        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }
}
