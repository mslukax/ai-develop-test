package com.rental.module.system.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.rental.common.exception.BusinessException;
import com.rental.module.system.entity.DictData;
import com.rental.module.system.entity.DictType;
import com.rental.module.system.mapper.DictDataMapper;
import com.rental.module.system.mapper.DictTypeMapper;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class DictService {

    private final DictTypeMapper dictTypeMapper;
    private final DictDataMapper dictDataMapper;

    public DictService(DictTypeMapper dictTypeMapper, DictDataMapper dictDataMapper) {
        this.dictTypeMapper = dictTypeMapper;
        this.dictDataMapper = dictDataMapper;
    }

    public Page<DictType> typePage(long pageNum, long pageSize, String dictName) {
        LambdaQueryWrapper<DictType> w = new LambdaQueryWrapper<>();
        if (dictName != null && !dictName.isEmpty()) w.like(DictType::getDictName, dictName);
        return dictTypeMapper.selectPage(new Page<>(pageNum, pageSize), w.orderByDesc(DictType::getCreateTime));
    }

    public List<DictData> getDataByType(String dictType) {
        return dictDataMapper.selectByDictType(dictType);
    }

    public Page<DictData> dataPage(long pageNum, long pageSize, String dictType) {
        LambdaQueryWrapper<DictData> w = new LambdaQueryWrapper<>();
        if (dictType != null && !dictType.isEmpty()) w.eq(DictData::getDictType, dictType);
        return dictDataMapper.selectPage(new Page<>(pageNum, pageSize), w.orderByAsc(DictData::getSort));
    }

    public void saveType(DictType dt) {
        checkTypeUnique(dt.getDictName(), dt.getDictType(), null);
        dictTypeMapper.insert(dt);
    }
    public void updateType(DictType dt) {
        checkTypeUnique(dt.getDictName(), dt.getDictType(), dt.getId());
        dictTypeMapper.updateById(dt);
    }
    public void deleteType(Long id) { dictTypeMapper.deleteById(id); }
    public void saveData(DictData dd) {
        checkDataUnique(dd.getDictType(), dd.getDictLabel(), null);
        dictDataMapper.insert(dd);
    }
    public void updateData(DictData dd) {
        checkDataUnique(dd.getDictType(), dd.getDictLabel(), dd.getId());
        dictDataMapper.updateById(dd);
    }
    public void deleteData(Long id) { dictDataMapper.deleteById(id); }

    private void checkTypeUnique(String dictName, String dictType, Long excludeId) {
        if (dictName == null || dictName.trim().isEmpty() || dictType == null || dictType.trim().isEmpty()) {
            throw new BusinessException("字典名称和字典类型不能为空");
        }
        LambdaQueryWrapper<DictType> w = new LambdaQueryWrapper<DictType>()
                .eq(DictType::getDictName, dictName.trim())
                .eq(DictType::getDictType, dictType.trim());
        if (excludeId != null) {
            w.ne(DictType::getId, excludeId);
        }
        if (dictTypeMapper.selectCount(w) > 0) {
            throw new BusinessException("字典重复");
        }
    }

    private void checkDataUnique(String dictType, String dictLabel, Long excludeId) {
        if (dictType == null || dictType.trim().isEmpty() || dictLabel == null || dictLabel.trim().isEmpty()) {
            throw new BusinessException("字典类型和标签不能为空");
        }
        LambdaQueryWrapper<DictData> w = new LambdaQueryWrapper<DictData>()
                .eq(DictData::getDictType, dictType.trim())
                .eq(DictData::getDictLabel, dictLabel.trim());
        if (excludeId != null) {
            w.ne(DictData::getId, excludeId);
        }
        if (dictDataMapper.selectCount(w) > 0) {
            throw new BusinessException("字典重复");
        }
    }
}
