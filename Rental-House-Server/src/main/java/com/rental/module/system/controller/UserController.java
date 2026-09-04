package com.rental.module.system.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.rental.common.api.PageResult;
import com.rental.common.api.Result;
import com.rental.module.system.dto.UserDTO;
import com.rental.module.system.entity.User;
import com.rental.module.system.service.UserService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/system/user")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/page")
    public Result<PageResult<User>> page(@RequestParam(defaultValue = "1") long pageNum,
                                          @RequestParam(defaultValue = "10") long pageSize,
                                          @RequestParam(required = false) String username,
                                          @RequestParam(required = false) String phone,
                                          @RequestParam(required = false) Integer status) {
        IPage<User> page = userService.page(pageNum, pageSize, username, phone, status);
        page.getRecords().forEach(u -> u.setPassword(null));
        return Result.success(PageResult.of(page));
    }

    @GetMapping("/{id}")
    public Result<User> get(@PathVariable Long id) {
        User u = userService.getById(id);
        if (u != null) u.setPassword(null);
        return Result.success(u);
    }

    @PostMapping
    public Result<Void> save(@Valid @RequestBody UserDTO dto) { userService.save(dto); return Result.success(); }

    @PutMapping
    public Result<Void> update(@Valid @RequestBody UserDTO dto) { userService.update(dto); return Result.success(); }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) { userService.delete(id); return Result.success(); }

    @PutMapping("/reset/{id}")
    public Result<Void> resetPassword(@PathVariable Long id) { userService.resetPassword(id); return Result.success(); }
}
