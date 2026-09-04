package com.rental.module.system.controller;

import com.rental.common.api.Result;
import com.rental.module.system.dto.LoginDTO;
import com.rental.module.system.dto.LoginVO;
import com.rental.module.system.dto.PasswordDTO;
import com.rental.module.system.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public Result<LoginVO> login(@Valid @RequestBody LoginDTO dto, HttpServletRequest request) {
        return Result.success(authService.login(dto, request));
    }

    @GetMapping("/info")
    public Result<LoginVO> info() {
        return Result.success(authService.getUserInfo());
    }

    @PostMapping("/logout")
    public Result<Void> logout() {
        return Result.success();
    }

    @PutMapping("/password")
    public Result<Void> changePassword(@Valid @RequestBody PasswordDTO dto) {
        authService.changePassword(dto.getOldPassword(), dto.getNewPassword());
        return Result.success();
    }
}
