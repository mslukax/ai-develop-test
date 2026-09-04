package com.rental.module.house.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.rental.common.exception.BusinessException;
import com.rental.module.house.entity.Building;
import com.rental.module.house.mapper.BuildingMapper;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class BuildingService {
    private final BuildingMapper buildingMapper;
    public BuildingService(BuildingMapper buildingMapper) { this.buildingMapper = buildingMapper; }
    public Page<Building> page(long pn, long ps, String name) {
        var w = new LambdaQueryWrapper<Building>();
        if (name != null && !name.isEmpty()) w.like(Building::getName, name);
        return buildingMapper.selectPage(new Page<>(pn, ps), w.orderByDesc(Building::getCreateTime)); }
    public List<Building> list() { return buildingMapper.selectList(null); }
    public Building getById(Long id) { return buildingMapper.selectById(id); }
    public void save(Building b) {
        checkNameUnique(b.getName(), null);
        buildingMapper.insert(b);
    }
    public void update(Building b) {
        checkNameUnique(b.getName(), b.getId());
        buildingMapper.updateById(b);
    }
    public void delete(Long id) { buildingMapper.deleteById(id); }

    private void checkNameUnique(String name, Long excludeId) {
        if (name == null || name.trim().isEmpty()) {
            throw new BusinessException("楼栋名称不能为空");
        }
        LambdaQueryWrapper<Building> w = new LambdaQueryWrapper<Building>()
                .eq(Building::getName, name.trim());
        if (excludeId != null) {
            w.ne(Building::getId, excludeId);
        }
        if (buildingMapper.selectCount(w) > 0) {
            throw new BusinessException("楼栋名称重复");
        }
    }
}
