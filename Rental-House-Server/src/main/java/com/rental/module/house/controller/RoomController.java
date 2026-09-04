package com.rental.module.house.controller;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.rental.common.api.PageResult;
import com.rental.common.api.Result;
import com.rental.module.house.entity.Room;
import com.rental.module.house.service.RoomService;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController
@RequestMapping("/house/room")
public class RoomController {
    private final RoomService roomService;
    public RoomController(RoomService s) { this.roomService = s; }
    @GetMapping("/page")
    public Result<PageResult<Room>> page(@RequestParam(defaultValue = "1") long pageNum, @RequestParam(defaultValue = "10") long pageSize,
                                          @RequestParam(required = false) Long buildingId, @RequestParam(required = false) String roomNo,
                                          @RequestParam(required = false) Integer status) {
        IPage<Room> p = roomService.page(pageNum, pageSize, buildingId, roomNo, status);
        return Result.success(PageResult.of(p)); }
    @GetMapping("/list") public Result<List<Room>> list(@RequestParam(required = false) Long bid) { return Result.success(bid != null ? roomService.listByBuilding(bid) : roomService.listAll()); }
    @GetMapping("/{id}") public Result<Room> get(@PathVariable Long id) { return Result.success(roomService.getById(id)); }
    @PostMapping public Result<Void> save(@RequestBody Room r) { roomService.save(r); return Result.success(); }
    @PutMapping public Result<Void> update(@RequestBody Room r) { roomService.update(r); return Result.success(); }
    @DeleteMapping("/{id}") public Result<Void> delete(@PathVariable Long id) { roomService.delete(id); return Result.success(); }
    @PutMapping("/status/{id}/{status}") public Result<Void> updateStatus(@PathVariable Long id, @PathVariable Integer status) { roomService.updateStatus(id, status); return Result.success(); }
}
