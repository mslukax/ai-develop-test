package com.rental.module.house.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.rental.common.exception.BusinessException;
import com.rental.module.house.entity.Building;
import com.rental.module.house.entity.Room;
import com.rental.module.house.mapper.BuildingMapper;
import com.rental.module.house.mapper.RoomMapper;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class RoomService {
    private final RoomMapper roomMapper;
    private final BuildingMapper buildingMapper;
    public RoomService(RoomMapper roomMapper, BuildingMapper buildingMapper) {
        this.roomMapper = roomMapper;
        this.buildingMapper = buildingMapper;
    }
    public IPage<Room> page(long pn, long ps, Long buildingId, String roomNo, Integer status) {
        return roomMapper.selectRoomPage(new Page<>(pn, ps), buildingId, roomNo, status); }
    public Room getById(Long id) { return roomMapper.selectById(id); }
    public void save(Room r) {
        checkRoomUnique(r.getRoomNo(), r.getBuildingId(), null);
        roomMapper.insert(r);
    }
    public void update(Room r) {
        checkRoomUnique(r.getRoomNo(), r.getBuildingId(), r.getId());
        roomMapper.updateById(r);
    }
    public void delete(Long id) { roomMapper.deleteById(id); }
    public void updateStatus(Long id, Integer st) {
        Room r = roomMapper.selectById(id);
        if (r == null) throw new BusinessException("房间不存在");
        r.setStatus(st); roomMapper.updateById(r); }
    public List<Room> listByBuilding(Long bid) {
        List<Room> rooms = roomMapper.selectList(new LambdaQueryWrapper<Room>().eq(Room::getBuildingId, bid).orderByAsc(Room::getRoomNo));
        fillBuildingNames(rooms);
        return rooms;
    }
    public List<Room> listAll() {
        List<Room> rooms = roomMapper.selectList(new LambdaQueryWrapper<Room>().orderByAsc(Room::getBuildingId).orderByAsc(Room::getRoomNo));
        fillBuildingNames(rooms);
        return rooms;
    }
    private void fillBuildingNames(List<Room> rooms) {
        if (rooms == null || rooms.isEmpty()) return;
        List<Long> ids = rooms.stream().map(Room::getBuildingId).distinct().collect(Collectors.toList());
        if (ids.isEmpty()) return;
        Map<Long, String> names = buildingMapper.selectBatchIds(ids).stream()
                .collect(Collectors.toMap(Building::getId, Building::getName, (a, b) -> a));
        rooms.forEach(r -> r.setBuildingName(names.get(r.getBuildingId())));
    }

    private void checkRoomUnique(String roomNo, Long buildingId, Long excludeId) {
        if (roomNo == null || roomNo.trim().isEmpty()) {
            throw new BusinessException("房间号不能为空");
        }
        if (buildingId == null) {
            throw new BusinessException("所属楼栋不能为空");
        }
        LambdaQueryWrapper<Room> w = new LambdaQueryWrapper<Room>()
                .eq(Room::getRoomNo, roomNo.trim())
                .eq(Room::getBuildingId, buildingId);
        if (excludeId != null) {
            w.ne(Room::getId, excludeId);
        }
        if (roomMapper.selectCount(w) > 0) {
            Building building = buildingMapper.selectById(buildingId);
            String buildingName = building != null ? building.getName() : "";
            throw new BusinessException(buildingName + roomNo.trim() + "重复");
        }
    }
    public int countByStatus(Integer st) { return roomMapper.countByStatus(st); }
    public long totalCount() { return roomMapper.selectCount(null); }
}
